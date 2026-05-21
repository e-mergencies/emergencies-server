package com.emergencies.server.dto;

import com.emergencies.server.enums.BedStatus;
import com.emergencies.server.enums.BedType;

/**
 * DTOs para gestión de camas (RF-11 a RF-16).
 */
public class BedDto {

    /** Crear/actualizar cama */
    public record CamaRequest(
        String identificador,
        BedType tipoCama,
        String ubicacion
    ) {}

    /** Cambiar estado de cama */
    public record CambioEstadoCamaRequest(
        Long camaId,
        BedStatus bedState
    ) {}

    /** DTO de cama */
    public record CamaDto(
        Long id,
        String identificador,
        BedType tipoCama,
        String ubicacion,
        BedStatus bedState,
        Boolean activa,
        Long pacienteId,  // null si está libre
        String pacienteNombre
    ) {}
}
