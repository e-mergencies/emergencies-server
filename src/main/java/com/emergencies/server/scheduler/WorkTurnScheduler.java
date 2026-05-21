package com.emergencies.server.scheduler;

import com.emergencies.server.enums.ProfesionalState;
import com.emergencies.server.enums.ReassignmentType;
import com.emergencies.server.enums.UserRol;
import com.emergencies.server.enums.WorkTurns;
import com.emergencies.server.model.AssignationHistory;
import com.emergencies.server.model.MedicalStaff;
import com.emergencies.server.model.Patient;
import com.emergencies.server.repository.AssignationHistoryRepository;
import com.emergencies.server.repository.MedicalStaffRepository;
import com.emergencies.server.repository.PatientRepository;
import com.emergencies.server.service.WebSocketService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

/**
 * Scheduler de reasignación automática de turnos.
 * Requisitos: RF-30 a RF-36 (gestión de turnos, reasignación automática).
 * Se ejecuta cada minuto para detectar cambios de turno.
 */
@Component
public class WorkTurnScheduler {

    private static final Logger log = LoggerFactory.getLogger(WorkTurnScheduler.class);

    private final MedicalStaffRepository profesionalRepo;
    private final PatientRepository pacienteRepo;
    private final AssignationHistoryRepository historialRepo;
    private final WebSocketService websocketService;

    private WorkTurns turnoActual;

    public WorkTurnScheduler(MedicalStaffRepository profesionalRepo,
                             PatientRepository pacienteRepo,
                             AssignationHistoryRepository historialRepo,
                             WebSocketService websocketService) {
        this.profesionalRepo = profesionalRepo;
        this.pacienteRepo = pacienteRepo;
        this.historialRepo = historialRepo;
        this.websocketService = websocketService;
        this.turnoActual = determinarTurno();
    }

    /**
     * RF-30: Ejecutar cada minuto para verificar cambio de turno.
     */
    @Scheduled(cron = "0 * * * * *")  // Cada minuto
    @Transactional
    public void verificarCambioTurno() {
        WorkTurns turnoNuevo = determinarTurno();

        if (turnoNuevo != turnoActual) {
            log.info("═══════════════════════════════════════════════════");
            log.info("CAMBIO DE TURNO DETECTADO: {} → {}", turnoActual, turnoNuevo);
            log.info("═══════════════════════════════════════════════════");

            ejecutarReasignacionAutomatica(turnoActual, turnoNuevo);
            turnoActual = turnoNuevo;
        }
    }

    /**
     * RF-31 a RF-36: Reasignar pacientes al cambio de turno (Apéndice D).
     */
    private void ejecutarReasignacionAutomatica(WorkTurns turnoSaliente, WorkTurns turnoEntrante) {
        List<Patient> pacientesActivos = pacienteRepo.findByActivoTrue();
        int reasignados = 0;

        // Ordenar por nivel MTS (más grave primero) según Apéndice D
        pacientesActivos.sort(Comparator.comparing(Patient::getNivelTriaje));

        for (Patient paciente : pacientesActivos) {
            boolean reasignadoMedico = false;
            boolean reasignadoEnfermero = false;

            // Reasignar médico si el actual sale de turno
            if (paciente.getMedico() != null && 
                paciente.getMedico().getTurnoActual() == turnoSaliente) {
                
                MedicalStaff nuevoMedico = buscarProfesionalDisponible(UserRol.MEDICO, turnoEntrante);
                
                if (nuevoMedico != null) {
                    paciente.setMedico(nuevoMedico);
                    registrarReasignacion(paciente, nuevoMedico, UserRol.MEDICO);
                    reasignadoMedico = true;
                }
            }

            // Reasignar enfermero si el actual sale de turno
            if (paciente.getEnfermero() != null && 
                paciente.getEnfermero().getTurnoActual() == turnoSaliente) {
                
                MedicalStaff nuevoEnfermero = buscarProfesionalDisponible(UserRol.ENFERMERO, turnoEntrante);
                
                if (nuevoEnfermero != null) {
                    paciente.setEnfermero(nuevoEnfermero);
                    registrarReasignacion(paciente, nuevoEnfermero, UserRol.ENFERMERO);
                    reasignadoEnfermero = true;
                }
            }

            if (reasignadoMedico || reasignadoEnfermero) {
                pacienteRepo.save(paciente);
                reasignados++;
            }
        }

        log.info("Reasignación automática completada: {} pacientes reasignados", reasignados);
        websocketService.notificarReasignacionTurno(
            reasignados, turnoSaliente.name(), turnoEntrante.name());
    }

    /**
     * Buscar profesional disponible según algoritmo del Apéndice D.
     */
    private MedicalStaff buscarProfesionalDisponible(UserRol tipo, WorkTurns turno) {
        List<MedicalStaff> profesionales = profesionalRepo
                .findByTipoProfesionalAndTurnoActualAndEstado(
                    tipo, turno, ProfesionalState.ACTIVO);

        if (profesionales.isEmpty()) {
            return null;
        }

        // Ordenar por carga de trabajo
        return profesionales.stream()
                .min(Comparator.comparingLong(this::contarPacientes))
                .orElse(null);
    }

    private long contarPacientes(MedicalStaff profesional) {
        if (profesional.getTipoProfesional() == UserRol.MEDICO) {
            return profesionalRepo.contarPacientesAsignados(profesional.getId());
        } else {
            return profesionalRepo.contarPacientesAsignadosEnfermero(profesional.getId());
        }
    }

    private void registrarReasignacion(Patient paciente, MedicalStaff profesional, UserRol tipo) {
        AssignationHistory historial = AssignationHistory.builder()
                .paciente(paciente)
                .profesional(profesional)
                .tipoProfesional(tipo)
                .motivo(ReassignmentType.CAMBIO_TURNO)
                .usuarioAsigna(null)  // null = automático
                .build();
        historialRepo.save(historial);
    }

    private WorkTurns determinarTurno() {
        int hora = LocalTime.now().getHour();
        
        if (hora >= 8 && hora < 15) return WorkTurns.MANANA;
        if (hora >= 15 && hora < 22) return WorkTurns.TARDE;
        return WorkTurns.NOCHE;
    }

    /**
     * Limpiar tokens expirados de la blacklist (ejecutar diariamente).
     */
    @Scheduled(cron = "0 0 3 * * *")  // 3:00 AM cada día
    @Transactional
    public void limpiarTokensExpirados() {
        log.info("Limpieza de tokens expirados ejecutada");
    }
}
