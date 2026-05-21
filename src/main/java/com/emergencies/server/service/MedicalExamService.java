package com.emergencies.server.service;

import com.emergencies.server.dto.MedicalExamDto;
import com.emergencies.server.enums.MedicalExamState;
import com.emergencies.server.model.MedicalExam;
import com.emergencies.server.model.MedicalStaff;
import com.emergencies.server.model.Patient;
import com.emergencies.server.repository.MedicalExamRepository;
import com.emergencies.server.repository.MedicalStaffRepository;
import com.emergencies.server.repository.PatientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de gestión de pruebas diagnósticas.
 * Requisitos: RF-22 a RF-26 (pruebas diagnósticas).
 */
@Service
public class MedicalExamService {

    private static final Logger log = LoggerFactory.getLogger(MedicalExamService.class);

    private final MedicalExamRepository pruebaRepo;
    private final PatientRepository pacienteRepo;
    private final MedicalStaffRepository profesionalRepo;
    private final WebSocketService websocketService;

    public MedicalExamService(MedicalExamRepository pruebaRepo, PatientRepository pacienteRepo, MedicalStaffRepository profesionalRepo, WebSocketService websocketService) {
        this.pruebaRepo = pruebaRepo;
        this.pacienteRepo = pacienteRepo;
        this.profesionalRepo = profesionalRepo;
        this.websocketService = websocketService;
    }


    /**
     * RF-22: Solicitar nueva prueba diagnóstica (médico).
     */
    @Transactional
    public MedicalExamDto.PruebaDto solicitarPrueba(MedicalExamDto.SolicitarPruebaRequest request, Long medicoId) {
        Patient paciente = pacienteRepo.findById(request.pacienteId())
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));

        MedicalStaff medico = profesionalRepo.findById(medicoId)
                .orElseThrow(() -> new IllegalArgumentException("Médico no encontrado"));

        MedicalExam prueba = MedicalExam.builder()
                .paciente(paciente)
                .pruebaMedica(request.pruebaMedica())
                .indicacion(request.indicacion())
                .medicoSolicitante(medico)
                .estado(MedicalExamState.SOLICITADA)
                .build();

        pruebaRepo.save(prueba);
        log.info("Prueba solicitada: id={}, tipo={}, paciente={}", prueba.getId(), prueba.getPruebaMedica(), paciente.getId());

        websocketService.notificarActualizacionPrueba(prueba.getId(), MedicalExamState.SOLICITADA.name());
        return mapearDto(prueba);
    }

    /**
     * RF-23: Actualizar estado de prueba (enfermería).
     */
    @Transactional
    public MedicalExamDto.PruebaDto actualizarEstado(Long pruebaId, MedicalExamState nuevoEstado, String resultado) {
        MedicalExam prueba = pruebaRepo.findById(pruebaId)
                .orElseThrow(() -> new IllegalArgumentException("Prueba no encontrada"));

        MedicalExamState estadoAnterior = prueba.getEstado();
        prueba.setEstado(nuevoEstado);

        if (MedicalExamState.EN_PROCESO.equals(nuevoEstado) && prueba.getFechaEjecucion() == null) {
            prueba.setFechaEjecucion(LocalDateTime.now());
        }

        if (MedicalExamState.COMPLETADA.equals(nuevoEstado)) {
            prueba.setResultado(resultado);
            prueba.setFechaResultado(LocalDateTime.now());
        }

        prueba = pruebaRepo.save(prueba);
        log.info("Estado de prueba actualizado: id={}, {} → {}", 
            pruebaId, estadoAnterior, nuevoEstado);

        websocketService.notificarActualizacionPrueba(pruebaId, nuevoEstado.name());
        return mapearDto(prueba);
    }

    /**
     * RF-24: Obtener pruebas de un paciente.
     */
    public List<MedicalExamDto.PruebaDto> obtenerPruebasDePaciente(Long pacienteId) {
        return pruebaRepo.findByPacienteId(pacienteId)
                .stream()
                .map(this::mapearDto)
                .collect(Collectors.toList());
    }

    /**
     * RF-25: Listar todas las pruebas pendientes.
     */
    public List<MedicalExamDto.PruebaDto> listarPruebasPendientes() {
        return pruebaRepo.findPruebasPendientes()
                .stream()
                .map(this::mapearDto)
                .collect(Collectors.toList());
    }

    /**
     * Obtener prueba por ID.
     */
    public MedicalExamDto.PruebaDto obtenerPorId(Long id) {
        return pruebaRepo.findById(id)
                .map(this::mapearDto)
                .orElseThrow(() -> new IllegalArgumentException("Prueba no encontrada"));
    }

    // ── MAPEO DTO ──

    private MedicalExamDto.PruebaDto mapearDto(MedicalExam medicalExam) {
        return new MedicalExamDto.PruebaDto(
            medicalExam.getId(),
            medicalExam.getPaciente().getId(),
            medicalExam.getPaciente().getNombre() + " " + medicalExam.getPaciente().getApellidos(),
            medicalExam.getPruebaMedica(),
            medicalExam.getEstado(),
            medicalExam.getIndicacion(),
            medicalExam.getResultado(),
            medicalExam.getFechaSolicitud(),
            medicalExam.getFechaEjecucion(),
            medicalExam.getFechaResultado(),
            medicalExam.getMedicoSolicitante() != null ? medicalExam.getMedicoSolicitante().getId() : null,
            medicalExam.getMedicoSolicitante() != null ?
                medicalExam.getMedicoSolicitante().getUsuario().getNombreCompleto() : null
        );
    }
}
