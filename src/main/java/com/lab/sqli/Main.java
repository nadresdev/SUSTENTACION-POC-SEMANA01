package com.lab.sqli;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Punto de entrada del laboratorio.
 *
 * La demostración funciona EXCLUSIVAMENTE con la entrada que el usuario escribe
 * en el formulario web (http://localhost:8080). No hay entradas de ejemplo
 * incrustadas en el código: cada búsqueda la decide quien usa la página, igual
 * que ocurriría con un formulario real expuesto a un atacante.
 *
 * Ejecutar en STS: clic derecho sobre Main.java -> Run As -> Java Application.
 * Luego abrir el navegador en http://localhost:8080
 */
public class Main {

    public static void main(String[] args) throws IOException, SQLException {
        // Toda la lógica de entrada vive en el formulario web.
        DemoWeb.main(args);
    }
}
