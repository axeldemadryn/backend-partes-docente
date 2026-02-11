package model;

import com.fasterxml.jackson.annotation.JsonValue;

public enum Tipo {

    CARGO("cargo"), ESPACIO_CURRICULAR("espacioCurricular");

    private String nombreTipo;

    Tipo(String nombreTipo) {
        this.nombreTipo = nombreTipo;
    }

    @JsonValue
    public String getNombreTipo() {
        return nombreTipo;
    }

    public String toString() {
        return nombreTipo;
    }
}
