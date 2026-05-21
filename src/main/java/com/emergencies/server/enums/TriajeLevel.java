package com.emergencies.server.enums;

/**
 * Niveles del Sistema de Triaje de Manchester (MTS).
 * Apéndice A del documento de requisitos.
 */
public enum TriajeLevel {
    NIVEL_1("Inmediato",     "#D32F2F", 0),    // Rojo
    NIVEL_2("Muy urgente",   "#F57C00", 10),   // Naranja
    NIVEL_3("Urgente",       "#F9A825", 30),   // Amarillo
    NIVEL_4("Menos urgente", "#388E3C", 60),   // Verde
    NIVEL_5("No urgente",    "#1565C0", 120);  // Azul

    private final String nombre;
    private final String colorHex;
    private final int tiempoMaxMinutos;

    TriajeLevel(String nombre, String colorHex, int tiempoMaxMinutos) {
        this.nombre           = nombre;
        this.colorHex         = colorHex;
        this.tiempoMaxMinutos = tiempoMaxMinutos;
    }

    public String getNombre()           { return nombre; }
    public String getColorHex()         { return colorHex; }
    public int getTiempoMaxMinutos()    { return tiempoMaxMinutos; }
}
