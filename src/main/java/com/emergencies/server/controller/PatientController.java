package com.emergencies.server.controller;

import com.emergencies.server.dto.PatientDto;
import com.emergencies.server.enums.AltaType;
import com.emergencies.server.enums.TriajeLevel;
import com.emergencies.server.service.PatientService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Controlador REST de gestión de pacientes.
 * Endpoints: /api/pacientes/**
 * Requisitos: RF-01 a RF-10.
 */
@RestController
@RequestMapping("/api/pacientes")
public class PatientController {

    private final PatientService pacienteService;

    public PatientController(PatientService pacienteService) {
        this.pacienteService = pacienteService;
    }

    /**
     * POST /api/pacientes/registrar
     * RF-01: Registrar nuevo paciente.
     */
    @PostMapping("/registrar")
    public ResponseEntity<PatientDto.Paciente> registrarPaciente(@RequestBody PatientDto.RegistroPacienteRequest request) {
        try {
            final PatientDto.Paciente paciente = pacienteService.registrarPaciente(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(paciente);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    /**
     * POST /api/pacientes/{id}/triaje
     * RF-06, RF-07: Asignar triaje.
     */
    @PostMapping("/{id}/triaje")
    public ResponseEntity<PatientDto.Paciente> asignarTriaje(@PathVariable Long id, @RequestParam TriajeLevel nivelMts, Authentication authentication) {
        try {
            final Long usuarioId = (Long) authentication.getPrincipal();
            final PatientDto.Paciente paciente = pacienteService.asignarTriaje(id, nivelMts, usuarioId);
            return ResponseEntity.ok(paciente);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * PUT /api/pacientes/{id}/triaje
     * RF-10: Modificar nivel de triaje.
     */
    @PutMapping("/{id}/triaje")
    public ResponseEntity<PatientDto.Paciente> modificarTriaje(@PathVariable Long id, @RequestParam TriajeLevel nuevoNivel, Authentication authentication) {
        try {
            final Long usuarioId = (Long) authentication.getPrincipal();
            final PatientDto.Paciente paciente = pacienteService.modificarTriaje(id, nuevoNivel, usuarioId);
            return ResponseEntity.ok(paciente);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * POST /api/pacientes/{id}/alta
     * RF-05: Dar de alta al paciente.
     */
    @PostMapping("/{id}/alta")
    public ResponseEntity<PatientDto.Paciente> darAlta(@PathVariable Long id, @RequestParam String diagnostico, @RequestParam AltaType tipoAlta) {
        try {
            final PatientDto.Paciente paciente = pacienteService.darAlta(id, diagnostico, tipoAlta);
            return ResponseEntity.ok(paciente);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * GET /api/pacientes/activos
     * RF-03: Listar pacientes activos ordenados por prioridad.
     */
    @GetMapping("/activos")
    public ResponseEntity<List<PatientDto.Paciente>> listarActivos() {
        final List<PatientDto.Paciente> pacientes = pacienteService.listarPacientesActivos();
        return ResponseEntity.ok(pacientes);
    }

    /**
     * GET /api/pacientes/{id}
     * Obtener paciente por ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PatientDto.Paciente> obtenerPorId(@PathVariable Long id) {
        try {
            final PatientDto.Paciente paciente = pacienteService.obtenerPorId(id);
            return ResponseEntity.ok(paciente);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * GET /api/pacientes/historial/{numeroIdentificacion}
     * RF-02: Consultar historial de un paciente.
     */
    @GetMapping("/historial/{numeroIdentificacion}")
    public ResponseEntity<List<PatientDto.Paciente>> consultarHistorial(@PathVariable String numeroIdentificacion) {
        final List<PatientDto.Paciente> historial = pacienteService.consultarHistorial(numeroIdentificacion);
        return ResponseEntity.ok(historial);
    }

    /**
     * GET /api/pacientes/mis-pacientes
     * Obtener pacientes asignados al profesional autenticado.
     */
    @GetMapping("/mis-pacientes")
    public ResponseEntity<List<PatientDto.Paciente>> obtenerMisPacientes(
            @RequestParam Long profesionalId,
            @RequestParam(defaultValue = "true") boolean esMedico) {
        final List<PatientDto.Paciente> pacientes = pacienteService.obtenerPacientesDeProfesional(profesionalId, esMedico);
        return ResponseEntity.ok(pacientes);
    }
}
