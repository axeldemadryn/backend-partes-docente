package model;

import com.fasterxml.jackson.annotation.JsonValue;

public enum Turno {
    MANIANA("Mañana"), TARDE("Tarde"),
    VESPERTINO("Vespertino"), NOCHE("Noche");

    private String nombreTurno;

    Turno(String nombreTurno) {
        this.nombreTurno = nombreTurno;
    }

    @JsonValue
    public String getNombreTurno() {
        return nombreTurno;
    }

    public String toString() {
        return nombreTurno;
    } 
}
