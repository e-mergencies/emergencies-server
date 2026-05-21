package com.emergencies.server.enums;

/**
 * Estados de cama/box (Apéndice C del documento de requisitos RF-13).
 */
public enum BedStatus {
    LIBRE("Libre"),
    OCUPADA("Ocupada"),
    EN_LIMPIEZA("En limpieza");

    private final String descripcion;

    BedStatus(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() { return descripcion; }
}
