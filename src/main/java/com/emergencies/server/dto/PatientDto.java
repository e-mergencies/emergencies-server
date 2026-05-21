package com.emergencies.server.dto;

import com.emergencies.server.enums.AltaType;
import com.emergencies.server.enums.TriajeLevel;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO para gestión de pacientes (RF-01 a RF-05).
 */
public class PatientDto {

    /**
     * Registro de nuevo paciente
     */
    public record RegistroPacienteRequest(
            String nombre,
            String apellidos,
            LocalDate fechaNacimiento,
            String numeroIdentificacion,
            String motivoConsulta
    ) {
    }

    /**
     * Asignación de triaje
     */
    public record TriajeRequest(
            Long pacienteId,
            TriajeLevel nivelTriaje
    ) {
    }

    /**
     * Registro de alta
     */
    public record AltaRequest(
            Long pacienteId,
            String diagnosticoFinal,
            AltaType tipoAlta
    ) {
    }

    /**
     * DTO completo de paciente
     */
    public record Paciente(
            Long id,
            String nombre,
            String apellidos,
            LocalDate fechaNacimiento,
            String numeroIdentificacion,
            String motivoConsulta,
            TriajeLevel nivelTriaje,
            LocalDateTime horaLlegada,
            LocalDateTime horaTriaje,
            LocalDateTime horaAsignacionCama,
            LocalDateTime horaAlta,
            Long camaId,
            String camaIdentificador,
            Long medicoId,
            String medicoNombre,
            Long enfermeroId,
            String enfermeroNombre,
            Boolean activo,
            String diagnosticoFinal,
            AltaType tipoAlta
    ) {
    }

    /**
     * DTO resumido para listados
     */
    public record PacienteResumenDto(
            Long id,
            String nombre,
            String apellidos,
            TriajeLevel nivelTriaje,
            LocalDateTime horaLlegada,
            String camaIdentificador,
            Boolean activo
    ) {
    }
}
