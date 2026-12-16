package com.LUNA.commons.enums;


public enum EstadoRegistro {
    ACTIVO("Registro vigente"),
    ELIMINADO("Eliminado lógicamente");

    private final String descripcion;

    EstadoRegistro(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
