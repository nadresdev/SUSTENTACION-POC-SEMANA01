package com.lab.sqli;

/** Modelo inmutable de una fila de la tabla usuarios. */
public record Usuario(int id, String username, String email, String rol, String infoSensible) {

    @Override
    public String toString() {
        return String.format("#%d %-6s %-18s %-8s %s", id, username, email, rol, infoSensible);
    }
}
