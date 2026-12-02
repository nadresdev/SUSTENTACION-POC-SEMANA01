package com.lab.sqli;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Utilidad para crear una base H2 en memoria y cargar init.sql desde el classpath.
 * Cada nombre de base produce una instancia aislada (útil para tests independientes).
 */
public final class Database {

    private Database() {
    }

    /**
     * Abre una conexión a una base H2 en memoria e inicializa el esquema.
     * DB_CLOSE_DELAY=-1 mantiene la base viva mientras la JVM esté activa.
     */
    public static Connection openInMemory(String dbName) throws SQLException {
        String url = "jdbc:h2:mem:" + dbName + ";DB_CLOSE_DELAY=-1";
        Connection conn = DriverManager.getConnection(url, "sa", "");
        runInitScript(conn);
        return conn;
    }

    private static void runInitScript(Connection conn) throws SQLException {
        String script = readResource("/init.sql");
        // Script propio y de confianza: se separa por ';' (sin ';' dentro de literales).
        try (Statement st = conn.createStatement()) {
            for (String sentence : script.split(";")) {
                String sql = stripComments(sentence).trim();
                if (!sql.isEmpty()) {
                    st.execute(sql);
                }
            }
        }
    }

    private static String stripComments(String block) {
        StringBuilder sb = new StringBuilder();
        for (String line : block.split("\\R")) {
            if (!line.trim().startsWith("--")) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

    private static String readResource(String path) {
        try (InputStream in = Database.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("No se encontró " + path + " en el classpath");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Error leyendo " + path, e);
        }
    }
}
