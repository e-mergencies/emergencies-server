package com.emergencies.server.dto;

import com.emergencies.server.enums.MedicalExamState;
import com.emergencies.server.enums.MedicalExams;

import java.time.LocalDateTime;

/**
 * DTOs para gestión de pruebas diagnósticas (RF-22 a RF-26).
 */
public class MedicalExamDto {

    /**
     * Solicitar nueva prueba
     */
    public record SolicitarPruebaRequest(
            Long pacienteId,
            MedicalExams pruebaMedica,
            String indicacion
    ) {
    }

    /**
     * Actualizar estado de prueba
     */
    public record ActualizarPruebaRequest(
            Long pruebaId,
            MedicalExamState nuevoEstado,
            String resultado  // Solo si estado = COMPLETADA
    ) {
    }

    /**
     * DTO de prueba
     */
    public record PruebaDto(
            Long id,
            Long pacienteId,
            String pacienteNombre,
            MedicalExams pruebaMedica,
            MedicalExamState estado,
            String indicacion,
            String resultado,
            LocalDateTime fechaSolicitud,
            LocalDateTime fechaEjecucion,
            LocalDateTime fechaResultado,
            Long medicoSolicitanteId,
            String medicoSolicitanteNombre
    ) {
    }
}
