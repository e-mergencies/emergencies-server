package com.emergencies.server.controller;

import com.emergencies.server.dto.BedDto;
import com.emergencies.server.enums.BedStatus;
import com.emergencies.server.service.HospitalBedService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * Controlador REST de gestión de camas.
 * RF-11 a RF-16.
 */
@RestController
@RequestMapping("/api/camas")
public class HospitalBedController {

    private final HospitalBedService camaService;

    public HospitalBedController(HospitalBedService camaService) {
        this.camaService = camaService;
    }

    @PostMapping
    public ResponseEntity<BedDto.CamaDto> crear(@RequestBody BedDto.CamaRequest request) {
        final BedDto.CamaDto cama = camaService.crearCama(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(cama);
    }

    @PutMapping("/{id}/estado")
    public ResponseEntity<BedDto.CamaDto> cambiarEstado(@PathVariable Long id, @RequestParam BedStatus nuevoEstado) {
        try {
            final BedDto.CamaDto cama = camaService.cambiarEstado(id, nuevoEstado);
            return ResponseEntity.ok(cama);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<BedDto.CamaDto>> listar() {
        return ResponseEntity.ok(camaService.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BedDto.CamaDto> obtener(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(camaService.obtenerPorId(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deshabilitar(@PathVariable Long id) {
        camaService.deshabilitarCama(id);
        return ResponseEntity.noContent().build();
    }
}
