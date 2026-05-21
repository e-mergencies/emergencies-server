package com.emergencies.server.dto;

import com.emergencies.server.enums.AltaType;
import com.emergencies.server.enums.BedStatus;
import com.emergencies.server.enums.BedType;
import com.emergencies.server.enums.TriajeLevel;
import java.util.Map;

/**
 * DTO para módulo de estadísticas (RF-38 a RF-48).
 */
public class StatsDto {

    /** Estadísticas completas del servicio */
    public record EstadisticasDto(
        EstadisticasCamasDto camas,
        EstadisticasPacientesDto pacientes,
        EstadisticasPruebasDto pruebas,
        EstadisticasAltasDto altas,
        EstadisticasTiemposDto tiempos,  // Solo para jefe/admin
        EstadisticasCargaDto carga  // Solo para jefe/admin
    ) {}

    /** Estadísticas de camas */
    public record EstadisticasCamasDto(
        long libres,
        long ocupadas,
        long enLimpieza,
        Map<BedType, Long> porTipo,
        Map<BedStatus, Long> porEstado
    ) {}

    /** Estadísticas de pacientes */
    public record EstadisticasPacientesDto(
        long enEspera,
        long total,
        Map<TriajeLevel, Long> porNivelMts
    ) {}

    /* Estadísticas de pruebas */
    public record EstadisticasPruebasDto(
        long solicitadas,
        long enProceso,
        long completadas,
        long total
    ) {}

    /** Estadísticas de altas */
    public record EstadisticasAltasDto(
        long totalTurno,
        Map<AltaType, Long> porTipo
    ) {}

    /** Tiempos medios de espera (solo jefe/admin) */
    public record EstadisticasTiemposDto(
        Map<TriajeLevel, Double> tiempoMedioPorNivel,  // minutos
        Map<TriajeLevel, Integer> umbralTeoricoMinutos
    ) {}

    /** Carga por profesional (solo jefe/admin) */
    public record EstadisticasCargaDto(
        Map<String, Integer> pacientesPorMedico,
        Map<String, Integer> pacientesPorEnfermero,
        Map<String, Integer> pruebasPendientesPorProfesional
    ) {}
}
