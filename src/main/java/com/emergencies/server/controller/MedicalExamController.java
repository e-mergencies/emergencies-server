package com.emergencies.server.controller;

import com.emergencies.server.dto.MedicalExamDto;
import com.emergencies.server.enums.MedicalExamState;
import com.emergencies.server.service.MedicalExamService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Controlador REST de pruebas diagnósticas.
 * RF-22 a RF-26.
 */
@RestController
@RequestMapping("/api/pruebas")
public class MedicalExamController {

    private final MedicalExamService pruebaService;

    public MedicalExamController(MedicalExamService pruebaService) {
        this.pruebaService = pruebaService;
    }

    @PostMapping("/solicitar")
    public ResponseEntity<MedicalExamDto.PruebaDto> solicitar(@RequestBody MedicalExamDto.SolicitarPruebaRequest request, @RequestParam Long medicoId) {
        try {
            final MedicalExamDto.PruebaDto prueba = pruebaService.solicitarPrueba(request, medicoId);
            return ResponseEntity.status(HttpStatus.CREATED).body(prueba);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<MedicalExamDto.PruebaDto> actualizarEstado(@PathVariable Long id, @RequestParam MedicalExamState nuevoEstado, @RequestParam(required = false) String resultado) {
        try {
            final MedicalExamDto.PruebaDto prueba = pruebaService.actualizarEstado(id, nuevoEstado, resultado);
            return ResponseEntity.ok(prueba);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/paciente/{pacienteId}")
    public ResponseEntity<List<MedicalExamDto.PruebaDto>> obtenerPorPaciente(@PathVariable Long pacienteId) {
        return ResponseEntity.ok(pruebaService.obtenerPruebasDePaciente(pacienteId));
    }

    @GetMapping("/pendientes")
    public ResponseEntity<List<MedicalExamDto.PruebaDto>> listarPendientes() {
        return ResponseEntity.ok(pruebaService.listarPruebasPendientes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicalExamDto.PruebaDto> obtener(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(pruebaService.obtenerPorId(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
