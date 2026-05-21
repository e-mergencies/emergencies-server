package com.emergencies.server.service;

import com.emergencies.server.dto.BedDto;
import com.emergencies.server.enums.BedStatus;
import com.emergencies.server.model.HospitalBeds;
import com.emergencies.server.repository.BedRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de gestión de camas/boxes.
 * Requisitos: RF-11 a RF-16 (gestión activa de camas).
 */
@Service
public class HospitalBedService {

    private static final Logger log = LoggerFactory.getLogger(HospitalBedService.class);

    private final BedRepository camaRepo;
    private final WebSocketService websocketService;

    public HospitalBedService(BedRepository camaRepo, WebSocketService websocketService) {
        this.camaRepo = camaRepo;
        this.websocketService = websocketService;
    }

    /**
     * RF-11: Crear nueva cama/box (solo administrador).
     */
    @Transactional
    public BedDto.CamaDto crearCama(BedDto.CamaRequest request) {
        HospitalBeds cama = HospitalBeds.builder()
                .identificador(request.identificador())
                .tipo(request.tipoCama())
                .ubicacion(request.ubicacion())
                .estado(BedStatus.LIBRE)
                .activa(true)
                .build();

        cama = camaRepo.save(cama);
        log.info("Cama creada: id={}, identificador={}, tipo={}", 
            cama.getId(), cama.getIdentificador(), cama.getTipo());

        return mapearDto(cama);
    }

    /**
     * RF-14: Cambiar estado de cama.
     */
    @Transactional
    public BedDto.CamaDto cambiarEstado(Long camaId, BedStatus nuevoEstado) {
        HospitalBeds cama = camaRepo.findById(camaId)
                .orElseThrow(() -> new IllegalArgumentException("Cama no encontrada"));

        BedStatus estadoAnterior = cama.getEstado();
        cama.setEstado(nuevoEstado);
        cama = camaRepo.save(cama);

        log.info("Estado de cama cambiado: cama={}, {} → {}", 
            cama.getIdentificador(), estadoAnterior, nuevoEstado);

        websocketService.notificarCambioEstadoCama(
            cama.getId(), cama.getIdentificador(), nuevoEstado.name());

        return mapearDto(cama);
    }

    /**
     * RF-13: Listar todas las camas con su estado en tiempo real.
     */
    public List<BedDto.CamaDto> listarTodas() {
        return camaRepo.findByActivaTrue()
                .stream()
                .map(this::mapearDto)
                .collect(Collectors.toList());
    }

    /**
     * Obtener cama por ID.
     */
    public BedDto.CamaDto obtenerPorId(Long id) {
        return camaRepo.findById(id)
                .map(this::mapearDto)
                .orElseThrow(() -> new IllegalArgumentException("Cama no encontrada"));
    }

    /**
     * Deshabilitar cama (solo administrador).
     */
    @Transactional
    public void deshabilitarCama(Long camaId) {
        HospitalBeds cama = camaRepo.findById(camaId)
                .orElseThrow(() -> new IllegalArgumentException("Cama no encontrada"));

        cama.setActiva(false);
        camaRepo.save(cama);
        log.info("Cama deshabilitada: {}", cama.getIdentificador());
    }

    // ── MAPEO DTO ──

    private BedDto.CamaDto mapearDto(HospitalBeds hospitalBeds) {
        return new BedDto.CamaDto(
            hospitalBeds.getId(),
            hospitalBeds.getIdentificador(),
            hospitalBeds.getTipo(),
            hospitalBeds.getUbicacion(),
            hospitalBeds.getEstado(),
            hospitalBeds.getActiva(),
            null,
            null
        );
    }
}
