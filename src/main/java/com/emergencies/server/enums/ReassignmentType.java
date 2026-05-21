package com.emergencies.server.enums;

/** Motivos de reasignación según Apéndice B */
public enum ReassignmentType {
    AUTOMATICA,      // Asignación inicial tras triaje
    CAMBIO_TURNO,    // Reasignación por scheduler al cambiar turno
    MANUAL_JEFE,     // Reasignación manual por jefe de guardia
    SIN_PERSONAL     // Sin personal disponible
}
