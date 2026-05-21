package com.emergencies.server.controller;

import com.emergencies.server.dto.AuthDto;
import com.emergencies.server.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST de autenticación.
 * Endpoints: /api/auth/**
 * Requisitos: CU-01 (Login), RF-49 a RF-55.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * POST /api/auth/login
     * CU-01: Iniciar sesión y obtener token JWT.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthDto.LoginRequest request,
                                   HttpServletRequest httpRequest) {
        try {
            AuthDto.LoginResponse response = authService.login(request, httpRequest);
            return ResponseEntity.ok(response);
            
        } catch (AuthService.CredencialesIncorrectasException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new AuthDto.ErrorResponse(401, e.getMessage(), null));
                    
        } catch (AuthService.CuentaBloqueadaException e) {
            return ResponseEntity.status(423)  // 423 Locked
                    .body(new AuthDto.CuentaBloqueadaResponse(423, "Cuenta bloqueada temporalmente",
                        e.getMinutosRestantes()));
        } catch (Exception e) {
            log.error("Error en login: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AuthDto.ErrorResponse(500, "Error interno del servidor", null));
        }
    }

    /**
     * POST /api/auth/logout
     * Cerrar sesión e invalidar token.
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);  // Remover "Bearer "
            authService.logout(token);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Error en logout: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * GET /api/auth/me
     * Obtener información del usuario autenticado.
     */
    @GetMapping("/me")
    public ResponseEntity<AuthDto.UsuarioDto> obtenerUsuarioActual(
            @RequestAttribute("userId") Long usuarioId) {
        try {
            AuthDto.UsuarioDto usuario = authService.obtenerUsuarioActual(usuarioId);
            return ResponseEntity.ok(usuario);
        } catch (Exception e) {
            log.error("Error obteniendo usuario actual: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
