package com.lab.sqli;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Demostración VISUAL del laboratorio de SQL Injection.
 *
 * Levanta un servidor web local (http://localhost:8080) con un formulario de
 * "búsqueda de usuario". La misma entrada se procesa con las dos implementaciones
 * y la página muestra, lado a lado:
 *   - el SQL que realmente se ejecuta,
 *   - cuántas filas devuelve cada una.
 *
 * Objetivo didáctico: ver cómo un atacante escribe una entrada que deja de ser
 * un "dato" y pasa a ser "código" en la versión vulnerable, y cómo la versión
 * parametrizada neutraliza exactamente la misma entrada.
 *
 * Ejecutar en STS: clic derecho en DemoWeb.java -> Run As -> Java Application.
 * Luego abrir el navegador en http://localhost:8080
 *
 * Solo para uso LOCAL de laboratorio (escucha en loopback, datos ficticios).
 */
public class DemoWeb {

    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException, SQLException {
        // Una sola conexión H2 en memoria para toda la demo.
        Connection conn = Database.openInMemory("sqli_demo_web");

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", PORT), 0);
        server.createContext("/", exchange -> handle(exchange, conn));
        server.setExecutor(null);
        server.start();

        System.out.println("Demo lista en  ->  http://localhost:" + PORT);
        System.out.println("(Ctrl+C para detener)");
    }

    private static void handle(HttpExchange exchange, Connection conn) throws IOException {
        String entrada = paramUsuario(exchange.getRequestURI().getRawQuery());
        String html;
        try {
            html = render(conn, entrada);
        } catch (SQLException e) {
            // Un atacante también provoca errores a propósito; aquí se muestran tal cual.
            html = page(entrada, "<p class='err'>Error SQL: " + escape(e.getMessage()) + "</p>");
        }
        byte[] body = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        exchange.sendResponseHeaders(200, body.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body);
        }
    }

    private static String render(Connection conn, String entrada) throws SQLException {
        if (entrada == null) {
            return page("", "<p class='hint'>Escribe un nombre de usuario y pulsa Buscar.</p>");
        }

        VulnerableRepository vulnerable = new VulnerableRepository(conn);
        SafeRepository safe = new SafeRepository(conn);

        String sqlVulnerable = "SELECT id, username, email, rol, info_sensible FROM usuarios WHERE username = '"
                + entrada + "'";
        List<Usuario> rv = vulnerable.findByUsername(entrada);
        List<Usuario> rs = safe.findByUsername(entrada);

        String resultado =
            "<div class='cols'>"
          + columna("❌ Vulnerable (Statement + concatenación)", "bad",
                    escape(sqlVulnerable), rv)
          + columna("✅ Segura (PreparedStatement + '?')", "good",
                    "SELECT ... WHERE username = ?  →  [1] = \"" + escape(entrada) + "\"", rs)
          + "</div>"
          + "<p class='verdict'>Vulnerable devolvió <b>" + rv.size()
          + "</b> fila(s); la segura devolvió <b>" + rs.size() + "</b>.</p>";

        return page(entrada, resultado);
    }

    private static String columna(String titulo, String css, String sql, List<Usuario> filas) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='col ").append(css).append("'>");
        sb.append("<h3>").append(titulo).append("</h3>");
        sb.append("<pre>").append(sql).append("</pre>");
        sb.append("<p>").append(filas.size()).append(" fila(s):</p>");
        sb.append("<table><tr><th>id</th><th>username</th><th>email</th><th>rol</th>"
                + "<th class='sens'>info_sensible</th></tr>");
        for (Usuario u : filas) {
            sb.append("<tr><td>").append(u.id()).append("</td><td>")
              .append(escape(u.username())).append("</td><td>")
              .append(escape(u.email())).append("</td><td>")
              .append(escape(u.rol())).append("</td><td class='sens'>")
              .append(escape(u.infoSensible())).append("</td></tr>");
        }
        sb.append("</table></div>");
        return sb.toString();
    }

    private static String page(String entrada, String contenido) {
        return "<!DOCTYPE html><html lang='es'><head><meta charset='utf-8'>"
          + "<title>Laboratorio SQL Injection</title><style>"
          + "body{font-family:system-ui,Arial,sans-serif;max-width:980px;margin:24px auto;padding:0 16px;color:#1b1b1b}"
          + "h1{font-size:1.4rem} input[type=text]{width:360px;padding:8px;font-size:1rem}"
          + "button{padding:8px 16px;font-size:1rem;cursor:pointer}"
          + ".payloads code{background:#eee;padding:2px 6px;border-radius:4px;cursor:pointer}"
          + ".cols{display:flex;gap:16px;margin-top:20px} .col{flex:1;border:1px solid #ccc;border-radius:8px;padding:12px}"
          + ".bad{background:#fff5f5;border-color:#e0b4b4} .good{background:#f4fbf4;border-color:#b4d8b4}"
          + "pre{white-space:pre-wrap;background:#1e1e1e;color:#e6e6e6;padding:10px;border-radius:6px;font-size:.85rem}"
          + "table{border-collapse:collapse;width:100%;font-size:.85rem} th,td{border:1px solid #ccc;padding:4px 6px;text-align:left}"
          + ".verdict{margin-top:16px;font-size:1.05rem} .hint,.err{color:#555} .err{color:#b00}"
          + ".note{background:#fffbe6;border:1px solid #e6d8a0;padding:10px;border-radius:6px;font-size:.9rem}"
          + ".sens{background:#fde8e8;font-weight:bold}"
          + "</style></head><body>"
          + "<h1>Laboratorio SQL Injection — Statement vs PreparedStatement</h1>"
          + "<p class='note'>Entorno local con datos ficticios. Escribe una entrada como lo haría un atacante y compara el resultado.</p>"
          + "<form method='get' action='/'>"
          + "<input type='text' name='usuario' value='" + escape(entrada == null ? "" : entrada)
          + "' placeholder='p. ej. bob'/> <button type='submit'>Buscar</button>"
          + "</form>"
          + "<p class='payloads'>Entradas de prueba (clic para copiar al campo): "
          + "<code onclick=\"s(this)\">bob</code> "
          + "<code onclick=\"s(this)\">x' OR '1'='1</code> "
          + "<code onclick=\"s(this)\">bob'--</code></p>"
          + contenido
          + "<script>function s(e){document.querySelector(\"input[name=usuario]\").value=e.textContent;}</script>"
          + "</body></html>";
    }

    /** Escapa HTML para que el navegador muestre la entrada como texto, no como marcado. */
    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private static String paramUsuario(String rawQuery) {
        if (rawQuery == null || rawQuery.isEmpty()) return null;
        Map<String, String> params = new HashMap<>();
        for (String pair : rawQuery.split("&")) {
            int i = pair.indexOf('=');
            if (i > 0) {
                String k = URLDecoder.decode(pair.substring(0, i), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(pair.substring(i + 1), StandardCharsets.UTF_8);
                params.put(k, v);
            }
        }
        return params.get("usuario");
    }
}
