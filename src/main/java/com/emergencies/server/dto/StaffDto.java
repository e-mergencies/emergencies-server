package com.emergencies.server.dto;

public class StaffDto {

    public record ProfesionalDto(
            Long id,
            String nombre,
            String apellidos,
            String rol,
            String especialidad,
            String turnoActual,
            String estado,
            int pacientesAsignados,
            String zonaAsignada
    ) {}
}