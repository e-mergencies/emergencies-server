package com.emergencies.server.enums;

/** Turnos del personal según RF-27 */
public enum WorkTurns {
    MANANA("Mañana", 8, 15),    // 08:00-15:00
    TARDE("Tarde", 15, 22),     // 15:00-22:00
    NOCHE("Noche", 22, 8);      // 22:00-08:00

    private final String descripcion;
    private final int horaInicio;
    private final int horaFin;

    WorkTurns(String descripcion, int horaInicio, int horaFin) {
        this.descripcion = descripcion;
        this.horaInicio  = horaInicio;
        this.horaFin     = horaFin;
    }

    public String getDescripcion() { return descripcion; }
    public int getHoraInicio()     { return horaInicio; }
    public int getHoraFin()        { return horaFin; }
}
