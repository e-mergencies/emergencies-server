package com.emergencies.server.enums;

/** Tipos de pruebas diagnósticas según RF-22 */
public enum MedicalExams {
    ANALITICA_SANGRE("Analítica de sangre"),
    RADIOGRAFIA("Radiografía"),
    ECG("Electrocardiograma"),
    TAC("TAC"),
    ECOGRAFIA("Ecografía"),
    RESONANCIA("Resonancia magnética");

    private final String descripcion;

    MedicalExams(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() { return descripcion; }
}
