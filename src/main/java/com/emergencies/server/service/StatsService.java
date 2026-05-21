package com.emergencies.server.service;

import com.emergencies.server.dto.StatsDto;
import com.emergencies.server.enums.*;
import com.emergencies.server.model.Patient;
import com.emergencies.server.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Servicio de estadísticas en tiempo real.
 * Requisitos: RF-38 a RF-48 (módulo de estadísticas - Apéndice E).
 */
@Service
@Transactional(readOnly = true)
public class StatsService {

    private final BedRepository camaRepo;
    private final PatientRepository pacienteRepo;
    private final MedicalExamRepository pruebaRepo;
    private final AssignationHistoryRepository historialRepo;
    private final MedicalStaffRepository profesionalRepo;

    public StatsService(BedRepository camaRepo,
                        PatientRepository pacienteRepo,
                        MedicalExamRepository pruebaRepo,
                        AssignationHistoryRepository historialRepo,
                        MedicalStaffRepository profesionalRepo) {
        this.camaRepo = camaRepo;
        this.pacienteRepo = pacienteRepo;
        this.pruebaRepo = pruebaRepo;
        this.historialRepo = historialRepo;
        this.profesionalRepo = profesionalRepo;
    }

    /**
     * Obtener estadísticas completas del servicio.
     * @param esJefeOAdmin true si el usuario es jefe de guardia o administrador
     */
    public StatsDto.EstadisticasDto obtenerEstadisticasCompletas(boolean esJefeOAdmin) {
        return new StatsDto.EstadisticasDto(
            obtenerEstadisticasCamas(),
            obtenerEstadisticasPacientes(),
            obtenerEstadisticasPruebas(),
            obtenerEstadisticasAltas(),
            esJefeOAdmin ? obtenerEstadisticasTiempos() : null,
            esJefeOAdmin ? obtenerEstadisticasCarga() : null
        );
    }

    /**
     * RF-38, RF-39: Estadísticas de camas.
     */
    private StatsDto.EstadisticasCamasDto obtenerEstadisticasCamas() {
        long libres = camaRepo.countByEstado(BedStatus.LIBRE);
        long ocupadas = camaRepo.countByEstado(BedStatus.OCUPADA);
        long enLimpieza = camaRepo.countByEstado(BedStatus.EN_LIMPIEZA);

        Map<BedType, Long> porTipo = new HashMap<>();
        for (BedType tipo : BedType.values()) {
            long count = camaRepo.countByEstadoAndTipo(BedStatus.OCUPADA, tipo);
            porTipo.put(tipo, count);
        }

        Map<BedStatus, Long> porEstado = new HashMap<>();
        porEstado.put(BedStatus.LIBRE, libres);
        porEstado.put(BedStatus.OCUPADA, ocupadas);
        porEstado.put(BedStatus.EN_LIMPIEZA, enLimpieza);

        return new StatsDto.EstadisticasCamasDto(
            libres, ocupadas, enLimpieza, porTipo, porEstado
        );
    }

    /**
     * RF-40: Estadísticas de pacientes.
     */
    private StatsDto.EstadisticasPacientesDto obtenerEstadisticasPacientes() {
        List<Patient> activos = pacienteRepo.findByActivoTrue();
        long enEspera = pacienteRepo.findPacientesEnEspera().size();

        Map<TriajeLevel, Long> porNivel = activos.stream()
                .filter(p -> p.getNivelTriaje() != null)
                .collect(Collectors.groupingBy(
                    Patient::getNivelTriaje,
                    Collectors.counting()
                ));

        return new StatsDto.EstadisticasPacientesDto(
            enEspera,
            activos.size(),
            porNivel
        );
    }

    /**
     * RF-41: Estadísticas de pruebas.
     */
    private StatsDto.EstadisticasPruebasDto obtenerEstadisticasPruebas() {
        long solicitadas = pruebaRepo.countByEstado(MedicalExamState.SOLICITADA);
        long enProceso = pruebaRepo.countByEstado(MedicalExamState.EN_PROCESO);
        long completadas = pruebaRepo.countByEstado(MedicalExamState.COMPLETADA);
        long total = solicitadas + enProceso + completadas;

        return new StatsDto.EstadisticasPruebasDto(
            solicitadas, enProceso, completadas, total
        );
    }

    /**
     * RF-42: Estadísticas de altas del turno.
     */
    private StatsDto.EstadisticasAltasDto obtenerEstadisticasAltas() {
        List<Patient> altas = pacienteRepo.findAltasDelTurno(LocalDateTime.now().minusHours(8));

        Map<AltaType, Long> porTipo = altas.stream()
                .filter(p -> p.getTipoAlta() != null)
                .collect(Collectors.groupingBy(Patient::getTipoAlta, Collectors.counting()));

        return new StatsDto.EstadisticasAltasDto(
            altas.size(),
            porTipo
        );
    }

    /**
     * RF-43: Tiempos medios de espera por nivel MTS (solo jefe/admin).
     */
    private StatsDto.EstadisticasTiemposDto obtenerEstadisticasTiempos() {
        List<Patient> activos = pacienteRepo.findByActivoTrue();

        Map<TriajeLevel, Double> tiempoMedio = new HashMap<>();
        Map<TriajeLevel, Integer> umbralTeorico = new HashMap<>();

        for (TriajeLevel nivel : TriajeLevel.values()) {
            List<Patient> pacientesNivel = activos.stream()
                    .filter(p -> p.getNivelTriaje() == nivel && p.getHoraTriaje() != null)
                    .toList();

            if (!pacientesNivel.isEmpty()) {
                double mediaMinutos = pacientesNivel.stream()
                        .mapToLong(p -> Duration.between(
                            p.getHoraTriaje(), LocalDateTime.now()).toMinutes())
                        .average()
                        .orElse(0.0);
                tiempoMedio.put(nivel, mediaMinutos);
            }

            umbralTeorico.put(nivel, nivel.getTiempoMaxMinutos());
        }

        return new StatsDto.EstadisticasTiemposDto(
            tiempoMedio, umbralTeorico
        );
    }

    /**
     * RF-44: Carga de trabajo por profesional (solo jefe/admin).
     */
    private StatsDto.EstadisticasCargaDto obtenerEstadisticasCarga() {
        Map<String, Integer> pacientesPorMedico = new HashMap<>();
        Map<String, Integer> pacientesPorEnfermero = new HashMap<>();
        Map<String, Integer> pruebasPendientes = new HashMap<>();

        List<Patient> activos = pacienteRepo.findByActivoTrue();

        // Agrupar por médico
        activos.stream()
                .filter(p -> p.getMedico() != null)
                .collect(Collectors.groupingBy(
                    p -> p.getMedico().getUsuario().getNombreCompleto(),
                    Collectors.counting()
                ))
                .forEach((nombre, count) -> pacientesPorMedico.put(nombre, count.intValue()));

        // Agrupar por enfermero
        activos.stream()
                .filter(p -> p.getEnfermero() != null)
                .collect(Collectors.groupingBy(
                    p -> p.getEnfermero().getUsuario().getNombreCompleto(),
                    Collectors.counting()
                ))
                .forEach((nombre, count) -> pacientesPorEnfermero.put(nombre, count.intValue()));

        return new StatsDto.EstadisticasCargaDto(
            pacientesPorMedico,
            pacientesPorEnfermero,
            pruebasPendientes
        );
    }
}
