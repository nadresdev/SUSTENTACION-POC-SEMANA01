package com.lab.sqli;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * ⚠️ MALA PRÁCTICA — NO COPIAR EN CÓDIGO REAL ⚠️
 *
 * Esta clase construye SQL concatenando la entrada del usuario dentro del texto
 * de la consulta y lo ejecuta con java.sql.Statement.
 *
 * ¿Por qué se rompe la separación entre COMANDO y DATO?
 *  - El motor (H2) recibe UNA sola cadena de texto y la analiza (parsea) completa.
 *  - En el momento del parseo no existe forma de saber qué parte escribió el
 *    programador (el comando) y qué parte vino del usuario (el dato).
 *  - Si el dato contiene caracteres con significado sintáctico — una comilla
 *    simple ('), operadores (OR, AND), comentarios (--) — el parser los
 *    interpreta como PARTE DEL COMANDO.
 *  - Resultado: el usuario puede cerrar el literal antes de tiempo y añadir
 *    lógica propia, p. ej. convertir la condición WHERE en una tautología.
 *
 * Ejemplo con username = x' OR '1'='1
 *   Plantilla : SELECT ... WHERE username = '<entrada>'
 *   Resultado : SELECT ... WHERE username = 'x' OR '1'='1'
 *   El WHERE ahora es siempre verdadero → devuelve TODAS las filas.
 */
public class VulnerableRepository {

    private final Connection connection;

    public VulnerableRepository(Connection connection) {
        this.connection = connection;
    }

    public List<Usuario> findByUsername(String username) throws SQLException {
        // ❌ Concatenación directa: el dato pasa a formar parte del código SQL.
        String sql = "SELECT id, username, email, rol, info_sensible FROM usuarios WHERE username = '"
                + username + "'";

        // Solo para fines didácticos: mostrar la sentencia final que verá el parser.
        // (En producción, nunca registres SQL con datos de usuario: riesgo de fuga de datos en logs.)
        System.out.println("  [VULNERABLE] SQL ejecutado -> " + sql);

        List<Usuario> result = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                result.add(new Usuario(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("rol"),
                        rs.getString("info_sensible")));
            }
        }
        return result;
    }
}
