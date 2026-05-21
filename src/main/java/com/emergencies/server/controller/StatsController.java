package com.emergencies.server.controller;

import com.emergencies.server.dto.StatsDto;
import com.emergencies.server.service.StatsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Objects;

/**
 * Controlador REST de estadísticas.
 * RF-38 a RF-48 (Apéndice E).
 */
@RestController
@RequestMapping("/api/estadisticas")
public class StatsController {

    private final StatsService estadisticasService;

    public StatsController(StatsService estadisticasService) {
        this.estadisticasService = estadisticasService;
    }

    /**
     * GET /api/estadisticas
     * Obtener estadísticas completas (nivel según rol).
     */
    @GetMapping
    public ResponseEntity<StatsDto.EstadisticasDto> obtenerEstadisticas(
            Authentication authentication) {
        
        // Determinar si el usuario es jefe de guardia o administrador
        boolean esJefeOAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).
                filter(Objects::nonNull).
                anyMatch(rol -> rol.equals("ROLE_JEFE_GUARDIA") || rol.equals("ROLE_ADMINISTRADOR"));

        StatsDto.EstadisticasDto stats =
            estadisticasService.obtenerEstadisticasCompletas(esJefeOAdmin);
        
        return ResponseEntity.ok(stats);
    }
}
