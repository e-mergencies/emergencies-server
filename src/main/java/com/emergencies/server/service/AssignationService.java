package com.emergencies.server.service;

import com.emergencies.server.enums.*;
import com.emergencies.server.model.*;
import com.emergencies.server.repository.AssignationHistoryRepository;
import com.emergencies.server.repository.BedRepository;
import com.emergencies.server.repository.MedicalStaffRepository;
import com.emergencies.server.repository.PatientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

/**
 * Servicio de asignación automática de camas y profesionales.
 * Requisitos: RF-12, RF-17 a RF-21, RF-30 a RF-37 (algoritmo del Apéndice D).
 */
@Service
public class AssignationService {

    private static final Logger log = LoggerFactory.getLogger(AssignationService.class);

    private final BedRepository camaRepo;
    private final PatientRepository pacienteRepo;
    private final MedicalStaffRepository profesionalRepo;
    private final AssignationHistoryRepository historialRepo;

    public AssignationService(BedRepository camaRepo,
                              PatientRepository pacienteRepo,
                              MedicalStaffRepository profesionalRepo,
                              AssignationHistoryRepository historialRepo) {
        this.camaRepo = camaRepo;
        this.pacienteRepo = pacienteRepo;
        this.profesionalRepo = profesionalRepo;
        this.historialRepo = historialRepo;
    }

    /**
     * RF-12: Asignar cama automáticamente según nivel MTS y disponibilidad.
     */
    @Transactional
    public void asignarCamaAutomatica(Patient paciente) {
        if (paciente.getCama() != null) {
            log.debug("Paciente {} ya tiene cama asignada", paciente.getId());
            return;
        }

        // Determinar tipo de cama según nivel MTS
        BedType tipoCama = determinarTipoCamaPorNivel(paciente.getNivelTriaje());

        // Buscar cama libre del tipo adecuado
        List<HospitalBeds> camasDisponibles = camaRepo.findByActivaTrueAndEstadoAndTipo(
            BedStatus.LIBRE, tipoCama);

        if (camasDisponibles.isEmpty()) {
            // Intentar con otro tipo de cama si no hay del preferido
            log.warn("No hay camas disponibles de tipo {}, buscando alternativas", tipoCama);
            camasDisponibles = camaRepo.findByActivaTrueAndEstado(BedStatus.LIBRE);
        }

        if (camasDisponibles.isEmpty()) {
            log.error("No hay camas disponibles para paciente {}", paciente.getId());
            return;
        }

        // Asignar primera cama disponible
        HospitalBeds cama = camasDisponibles.getFirst();
        cama.setEstado(BedStatus.OCUPADA);
        camaRepo.save(cama);

        paciente.setCama(cama);
        paciente.setHoraAsignacionCama(LocalDateTime.now());
        pacienteRepo.save(paciente);

        log.info("Cama asignada: paciente={}, cama={}, tipo={}", 
            paciente.getId(), cama.getIdentificador(), tipoCama);
    }

    /**
     * RF-17, RF-18: Asignar médico y enfermero automáticamente (Apéndice D).
     */
    @Transactional
    public void asignarProfesionalesAutomatico(Patient paciente) {
        WorkTurns turnoActual = obtenerTurnoActual();

        // Asignar médico
        MedicalStaff medico = buscarProfesionalDisponible(UserRol.MEDICO, turnoActual);
        
        if (medico != null) {
            paciente.setMedico(medico);
            registrarAsignacion(paciente, medico, UserRol.MEDICO, ReassignmentType.AUTOMATICA, null);
            log.info("Médico asignado: paciente={}, medico={}", 
                paciente.getId(), medico.getUsuario().getNombreCompleto());
        } else {
            log.warn("No hay médicos disponibles para paciente {}", paciente.getId());
        }

        // Asignar enfermero
        MedicalStaff enfermero = buscarProfesionalDisponible(UserRol.ENFERMERO, turnoActual);
        
        if (enfermero != null) {
            paciente.setEnfermero(enfermero);
            registrarAsignacion(paciente, enfermero, UserRol.ENFERMERO, ReassignmentType.AUTOMATICA, null);
            log.info("Enfermero asignado: paciente={}, enfermero={}", 
                paciente.getId(), enfermero.getUsuario().getNombreCompleto());
        } else {
            log.warn("No hay enfermeros disponibles para paciente {}", paciente.getId());
        }

        pacienteRepo.save(paciente);
    }

    /**
     * RF-37: Reasignación manual por jefe de guardia.
     */
    @Transactional
    public void reasignarManual(Long pacienteId, Long profesionalId, UserRol tipoProfesional, Long usuarioId) {
        Patient paciente = pacienteRepo.findById(pacienteId)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));

        MedicalStaff profesional = profesionalRepo.findById(profesionalId)
                .orElseThrow(() -> new IllegalArgumentException("Profesional no encontrado"));

        User usuarioAsigna = new User();
        usuarioAsigna.setId(usuarioId);

        if (tipoProfesional == UserRol.MEDICO) {
            paciente.setMedico(profesional);
        } else if (tipoProfesional == UserRol.ENFERMERO) {
            paciente.setEnfermero(profesional);
        }

        registrarAsignacion(paciente, profesional, tipoProfesional, ReassignmentType.MANUAL_JEFE, usuarioAsigna);
        
        pacienteRepo.save(paciente);
        log.info("Reasignación manual: paciente={}, profesional={}, tipo={}", 
            pacienteId, profesionalId, tipoProfesional);
    }

    /**
     * Algoritmo de búsqueda de profesional disponible (Apéndice D).
     * Filtra por turno activo, estado ACTIVO, y ordena por:
     * 1. Número de pacientes asignados (ascendente)
     * 2. Hora de inicio de turno (FIFO)
     */
    private MedicalStaff buscarProfesionalDisponible(UserRol tipoProfesional, WorkTurns turno) {
        List<MedicalStaff> profesionales = profesionalRepo
                .findByTipoProfesionalAndTurnoActualAndEstado(tipoProfesional, turno, ProfesionalState.ACTIVO);

        if (profesionales.isEmpty()) {
            return null;
        }

        // Ordenar por carga de trabajo (número de pacientes asignados)
        return profesionales.stream()
                .min(Comparator
                    .<MedicalStaff>comparingLong(p -> contarPacientesAsignados(p, tipoProfesional))
                    .thenComparingLong(MedicalStaff::getId)) // FIFO por ID como desempate
                .orElse(null);
    }

    private long contarPacientesAsignados(MedicalStaff profesional, UserRol tipo) {
        if (UserRol.MEDICO.equals(tipo)) {
            return profesionalRepo.contarPacientesAsignados(profesional.getId());
        } else {
            return profesionalRepo.contarPacientesAsignadosEnfermero(profesional.getId());
        }
    }

    private void registrarAsignacion(Patient paciente, MedicalStaff profesional,
                                     UserRol tipoProfesional, ReassignmentType motivo,
                                     User usuarioAsigna) {
        AssignationHistory historial = AssignationHistory.builder()
                .paciente(paciente)
                .profesional(profesional)
                .tipoProfesional(tipoProfesional)
                .motivo(motivo)
                .usuarioAsigna(usuarioAsigna)
                .build();
        historialRepo.save(historial);
    }

    private BedType determinarTipoCamaPorNivel(TriajeLevel nivel) {
        return switch (nivel) {
            case NIVEL_1, NIVEL_2 -> BedType.BOX_ATENCION;
            case NIVEL_3 -> BedType.CAMA_OBSERVACION;
            case NIVEL_4, NIVEL_5 -> BedType.SALA_ESPERA_ASISTIDA;
        };
    }

    private WorkTurns obtenerTurnoActual() {
        int hora = LocalTime.now().getHour();
        
        if (hora >= 8 && hora < 15) return WorkTurns.MANANA;
        if (hora >= 15 && hora < 22) return WorkTurns.TARDE;
        return WorkTurns.NOCHE;
    }
}
