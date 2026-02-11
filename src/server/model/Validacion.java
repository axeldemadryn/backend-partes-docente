package model;

import com.fasterxml.jackson.annotation.JsonValue;

public enum Validacion {
    VALIDA("Válida"), NO_VALIDA("No Válida");

    private String licenciaValidacion;

    Validacion(String licenciaValidacion) {
        this.licenciaValidacion = licenciaValidacion;
    }

    @JsonValue
    public String getLicenciaValidacion() {
        return licenciaValidacion;
    }

    public String toString() {
        return licenciaValidacion;
    }
}
