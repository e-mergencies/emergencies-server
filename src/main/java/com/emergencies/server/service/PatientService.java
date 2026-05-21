package com.emergencies.server.service;

import com.emergencies.server.dto.PatientDto;
import com.emergencies.server.enums.AltaType;
import com.emergencies.server.enums.BedStatus;
import com.emergencies.server.enums.TriajeLevel;
import com.emergencies.server.model.HospitalBeds;
import com.emergencies.server.model.Patient;
import com.emergencies.server.model.User;
import com.emergencies.server.repository.BedRepository;
import com.emergencies.server.repository.PatientRepository;
import com.emergencies.server.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de gestión de pacientes.
 * Requisitos: RF-01 a RF-10 (pacientes y triaje).
 */
@Service
public class PatientService {

    private static final Logger log = LoggerFactory.getLogger(PatientService.class);

    private final PatientRepository pacienteRepo;
    private final UserRepository usuarioRepo;
    private final BedRepository camaRepo;
    private final AssignationService assignationService;
    private final WebSocketService websocketService;

    public PatientService(PatientRepository pacienteRepo,
                          UserRepository usuarioRepo,
                          BedRepository camaRepo,
                          AssignationService assignationService,
                          WebSocketService websocketService) {
        this.pacienteRepo = pacienteRepo;
        this.usuarioRepo = usuarioRepo;
        this.camaRepo = camaRepo;
        this.assignationService = assignationService;
        this.websocketService = websocketService;
    }

    /**
     * RF-01: Registrar nuevo paciente.
     */
    @Transactional
    public PatientDto.Paciente registrarPaciente(PatientDto.RegistroPacienteRequest request) {
        // Verificar si el paciente ya está activo
        pacienteRepo.findByNumeroIdentificacion(request.numeroIdentificacion())
                .filter(Patient::getActivo)
                .ifPresent(p -> {
                    throw new IllegalStateException(
                        "El paciente ya tiene un episodio activo en urgencias");
                });

        Patient paciente = Patient.builder()
                .nombre(request.nombre())
                .apellidos(request.apellidos())
                .fechaNacimiento(request.fechaNacimiento())
                .numeroIdentificacion(request.numeroIdentificacion())
                .motivoConsulta(request.motivoConsulta())
                .activo(true)
                .build();

        paciente = pacienteRepo.save(paciente);
        log.info("Paciente registrado: id={}, nombre={} {}", 
            paciente.getId(), paciente.getNombre(), paciente.getApellidos());

        websocketService.notificarNuevoPaciente(paciente);
        return mapearDto(paciente);
    }

    /**
     * RF-06, RF-07: Asignar triaje (Manchester Triage System).
     */
    @Transactional
    public PatientDto.Paciente asignarTriaje(Long pacienteId, TriajeLevel nivelMts, Long usuarioId) {
        Patient paciente = pacienteRepo.findById(pacienteId)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));

        if (!paciente.getActivo()) {
            throw new IllegalStateException("No se puede asignar triaje a un paciente dado de alta");
        }

        User usuario = usuarioRepo.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        // Registrar triaje con auditoría
        paciente.setNivelTriaje(nivelMts);
        paciente.setHoraTriaje(LocalDateTime.now());
        paciente.setUsuarioTriaje(usuario);

        paciente = pacienteRepo.save(paciente);
        log.info("Triaje asignado: paciente={}, nivel={}, usuario={}", 
            pacienteId, nivelMts, usuario.getUsername());

        // RF-12: Asignar cama automáticamente tras el triaje
        assignationService.asignarCamaAutomatica(paciente);

        // RF-17, RF-18: Asignar médico y enfermero automáticamente
        assignationService.asignarProfesionalesAutomatico(paciente);

        websocketService.notificarTriajeAsignado(paciente);
        return mapearDto(pacienteRepo.findById(pacienteId).orElseThrow());
    }

    /**
     * RF-10: Modificar nivel de triaje (solo médico o jefe de guardia).
     */
    @Transactional
    public PatientDto.Paciente modificarTriaje(Long pacienteId, TriajeLevel nuevoNivel, Long usuarioId) {
        Patient paciente = pacienteRepo.findById(pacienteId)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));

        User usuario = usuarioRepo.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        TriajeLevel nivelAnterior = paciente.getNivelTriaje();
        paciente.setNivelTriaje(nuevoNivel);
        paciente.setUsuarioTriaje(usuario);
        paciente = pacienteRepo.save(paciente);

        log.warn("Triaje modificado: paciente={}, {} → {}, usuario={}", 
            pacienteId, nivelAnterior, nuevoNivel, usuario.getUsername());

        websocketService.notificarTriajeModificado(paciente);
        return mapearDto(paciente);
    }

    /**
     * RF-05: Dar de alta al paciente.
     */
    @Transactional
    public PatientDto.Paciente darAlta(Long pacienteId, String diagnostico, AltaType tipoAlta) {
        Patient paciente = pacienteRepo.findById(pacienteId)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));

        if (!paciente.getActivo()) {
            throw new IllegalStateException("El paciente ya está dado de alta");
        }

        paciente.setDiagnosticoFinal(diagnostico);
        paciente.setTipoAlta(tipoAlta);
        paciente.setHoraAlta(LocalDateTime.now());
        paciente.setActivo(false);

        // Liberar la cama automáticamente (RF-05)
        if (paciente.getCama() != null) {
            HospitalBeds cama = paciente.getCama();
            cama.setEstado(BedStatus.EN_LIMPIEZA);
            camaRepo.save(cama);
            log.info("Cama {} pasada a EN_LIMPIEZA tras alta", cama.getIdentificador());
        }

        paciente = pacienteRepo.save(paciente);
        log.info("Alta registrada: paciente={}, tipo={}", pacienteId, tipoAlta);

        websocketService.notificarAlta(paciente);
        return mapearDto(paciente);
    }

    /**
     * RF-03: Obtener listado de pacientes activos ordenados por prioridad.
     */
    @Transactional(readOnly = true)
    public List<PatientDto.Paciente> listarPacientesActivos() {
        return pacienteRepo.findAllActivosOrdenadosPorPrioridad()
                .stream()
                .map(this::mapearDto)
                .collect(Collectors.toList());
    }

    /**
     * RF-02: Consultar historial de un paciente.
     */
    @Transactional(readOnly = true)
    public List<PatientDto.Paciente> consultarHistorial(String numeroIdentificacion) {
        return pacienteRepo.findByNumeroIdentificacion(numeroIdentificacion)
                .map(p -> List.of(mapearDto(p)))
                .orElse(List.of());
    }

    /**
     * Obtener paciente por ID.
     */
    @Transactional(readOnly = true)
    public PatientDto.Paciente obtenerPorId(Long id) {
        return pacienteRepo.findById(id)
                .map(this::mapearDto)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));
    }

    /**
     * Obtener pacientes asignados a un profesional.
     */
    @Transactional(readOnly = true)
    public List<PatientDto.Paciente> obtenerPacientesDeProfesional(Long profesionalId, boolean esMedico) {
        List<Patient> pacientes = esMedico
            ? pacienteRepo.findByMedicoId(profesionalId)
            : pacienteRepo.findByEnfermeroId(profesionalId);
        
        return pacientes.stream()
                .map(this::mapearDto)
                .collect(Collectors.toList());
    }

    // ── MAPEO DTO ──

    private PatientDto.Paciente mapearDto(Patient p) {
        return new PatientDto.Paciente(
            p.getId(),
            p.getNombre(),
            p.getApellidos(),
            p.getFechaNacimiento(),
            p.getNumeroIdentificacion(),
            p.getMotivoConsulta(),
            p.getNivelTriaje(),
            p.getHoraLlegada(),
            p.getHoraTriaje(),
            p.getHoraAsignacionCama(),
            p.getHoraAlta(),
            p.getCama() != null ? p.getCama().getId() : null,
            p.getCama() != null ? p.getCama().getIdentificador() : null,
            p.getMedico() != null ? p.getMedico().getId() : null,
            p.getMedico() != null ? p.getMedico().getUsuario().getNombreCompleto() : null,
            p.getEnfermero() != null ? p.getEnfermero().getId() : null,
            p.getEnfermero() != null ? p.getEnfermero().getUsuario().getNombreCompleto() : null,
            p.getActivo(),
            p.getDiagnosticoFinal(),
            p.getTipoAlta()
        );
    }
}
