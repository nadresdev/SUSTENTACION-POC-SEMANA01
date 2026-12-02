package com.lab.sqli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SqlInjectionTest {

    private static final int TOTAL_USUARIOS = 5; // filas insertadas en init.sql (incluye 'bob' repetido)
    private static final String ENTRADA_PRUEBA = "x' OR '1'='1";

    private Connection conn;
    private VulnerableRepository vulnerable;
    private SafeRepository safe;

    @BeforeEach
    void setUp() throws SQLException {
        // Base aislada por test para evitar dependencias entre ejecuciones.
        conn = Database.openInMemory("test_" + UUID.randomUUID());
        vulnerable = new VulnerableRepository(conn);
        safe = new SafeRepository(conn);
    }

    @AfterEach
    void tearDown() throws SQLException {
        conn.close();
    }

    @Test
    @DisplayName("Entrada normal: ambas implementaciones devuelven las mismas filas de 'bob'")
    void entradaNormal_ambasDevuelvenLoMismo() throws SQLException {
        List<Usuario> rv = vulnerable.findByUsername("bob");
        List<Usuario> rs = safe.findByUsername("bob");

        // Hay dos cuentas con username 'bob' (usuario repetido en init.sql).
        assertEquals(2, rs.size());
        assertTrue(rs.stream().allMatch(u -> u.username().equals("bob")));
        // Ante una entrada legítima, vulnerable y segura devuelven lo mismo.
        assertEquals(rv, rs);
    }

    @Test
    @DisplayName("Tautología: la versión vulnerable devuelve todas las filas")
    void entradaPrueba_vulnerableExponeTodasLasFilas() throws SQLException {
        List<Usuario> rv = vulnerable.findByUsername(ENTRADA_PRUEBA);

        // Demuestra el fallo: la condición WHERE fue alterada.
        assertEquals(TOTAL_USUARIOS, rv.size(),
                "La concatenación permitió convertir el WHERE en siempre verdadero");
    }

    @Test
    @DisplayName("Tautología: la versión segura bloquea el efecto y devuelve 0 filas")
    void entradaPrueba_seguraBloqueaElEfecto() throws SQLException {
        List<Usuario> rs = safe.findByUsername(ENTRADA_PRUEBA);

        assertTrue(rs.isEmpty(),
                "PreparedStatement debe tratar la entrada como literal: no existe ese username");
    }

    @Test
    @DisplayName("Comentario SQL (--) en la entrada: la versión segura no lo interpreta")
    void comentarioSql_seguraLoTrataComoTexto() throws SQLException {
        // En la vulnerable esto anularía la comilla de cierre; aquí es solo texto.
        List<Usuario> rs = safe.findByUsername("bob'--");
        assertTrue(rs.isEmpty());
    }
}
