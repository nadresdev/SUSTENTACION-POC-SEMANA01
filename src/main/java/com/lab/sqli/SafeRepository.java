package com.lab.sqli;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * ✅ BUENA PRÁCTICA: consulta parametrizada con java.sql.PreparedStatement.
 *
 * ¿Por qué H2 trata la entrada estrictamente como valor literal?
 *  1. connection.prepareStatement(sql) envía al motor la plantilla con el
 *     marcador '?'. H2 la parsea y compila en ese momento, cuando todavía
 *     NO hay ningún dato del usuario. La estructura de la consulta
 *     (SELECT ... WHERE username = <parámetro>) queda fijada.
 *  2. ps.setString(1, valor) no inserta texto en el SQL: enlaza (bind) un
 *     valor de tipo VARCHAR al parámetro ya compilado.
 *  3. Al ejecutar, H2 compara la columna username con ese valor tal cual,
 *     carácter por carácter. Comillas, OR, --, ; son solo caracteres dentro
 *     de una cadena; nunca vuelven a pasar por el parser SQL.
 *
 * Con username = x' OR '1'='1, H2 busca literalmente un usuario cuyo nombre
 * sea la cadena  x' OR '1'='1  → no existe → 0 filas.
 */
public class SafeRepository {

    private static final String FIND_BY_USERNAME =
            "SELECT id, username, email, rol, info_sensible FROM usuarios WHERE username = ?";

    private final Connection connection;

    public SafeRepository(Connection connection) {
        this.connection = connection;
    }

    public List<Usuario> findByUsername(String username) throws SQLException {
        // Didáctico: se muestra la plantilla y, por separado, el valor enlazado.
        System.out.println("  [SEGURO]     SQL plantilla  -> " + FIND_BY_USERNAME);
        System.out.println("  [SEGURO]     Parámetro [1]  -> \"" + username + "\" (tratado como VARCHAR literal)");

        List<Usuario> result = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(FIND_BY_USERNAME)) {
            ps.setString(1, username); // ✅ el dato viaja separado del comando
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new Usuario(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("email"),
                            rs.getString("rol"),
                            rs.getString("info_sensible")));
                }
            }
        }
        return result;
    }
}
