package com.emergencies.server.dto;

import com.emergencies.server.enums.UserRol;

/**
 * DTO para el módulo de autenticación (RF-49 a RF-55).
 */
public class AuthDto {

    /** Petición de login */
    public record LoginRequest(
        String username,
        String password
    ) {}

    /** Respuesta de login exitoso */
    public record LoginResponse(
        String token,
        String tipo,
        UsuarioDto usuario
    ) {}

    /** DTO de usuario (sin datos sensibles) */
    public record UsuarioDto(
        Long id,
        String username,
        UserRol rol,
        String nombreCompleto,
        Boolean activo
    ) {}

    /** Respuesta de error */
    public record ErrorResponse(
        int status,
        String mensaje,
        String detalles
    ) {}

    /** Respuesta de cuenta bloqueada */
    public record CuentaBloqueadaResponse(
        int status,
        String mensaje,
        long minutosRestantes
    ) {}
}
