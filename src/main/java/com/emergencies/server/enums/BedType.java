package com.emergencies.server.enums;

/**
 * Tipos de cama/box del servicio de urgencias (RF-11).
 */
public enum BedType {
    BOX_ATENCION("Box de atención"),
    CAMA_OBSERVACION("Cama de observación"),
    SALA_ESPERA_ASISTIDA("Sala de espera asistida");

    private final String descripcion;

    BedType(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() { return descripcion; }
}
