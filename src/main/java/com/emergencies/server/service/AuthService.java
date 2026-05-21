package com.emergencies.server.service;

import com.emergencies.server.dto.AuthDto;
import com.emergencies.server.enums.AuthResult;
import com.emergencies.server.model.AuthLogs;
import com.emergencies.server.model.TokenBlacklist;
import com.emergencies.server.model.User;
import com.emergencies.server.repository.AuthLogsRepository;
import com.emergencies.server.repository.TokenBlacklistRepository;
import com.emergencies.server.repository.UserRepository;
import com.emergencies.server.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Servicio de autenticación.
 * Requisitos: RF-49 a RF-55 (login cifrado, JWT, bloqueo, auditoría).
 */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository usuarioRepo;
    private final AuthLogsRepository auditoriaRepo;
    private final TokenBlacklistRepository blacklistRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository usuarioRepo,
                      AuthLogsRepository auditoriaRepo,
                      TokenBlacklistRepository blacklistRepo,
                      PasswordEncoder passwordEncoder,
                      JwtUtil jwtUtil) {
        this.usuarioRepo = usuarioRepo;
        this.auditoriaRepo = auditoriaRepo;
        this.blacklistRepo = blacklistRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Autenticar usuario y generar token JWT.
     * CU-01: Login del sistema.
     */
    @Transactional
    public AuthDto.LoginResponse login(AuthDto.LoginRequest request, HttpServletRequest httpRequest) {
        String ip = extraerIp(httpRequest);

        // Buscar usuario
        User usuario = usuarioRepo.findByUsername(request.username())
                .orElse(null);

        // Usuario no existe o credenciales incorrectas
        if (usuario == null || !passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            registrarAuditoria(request.username(), AuthResult.FAILURE, ip, "Credenciales incorrectas");
            
            // Si el usuario existe, incrementar intentos fallidos
            if (usuario != null) {
                usuario.failedLogIn();
                usuarioRepo.save(usuario);
                
                if (usuario.isBlocked()) {
                    throw new CuentaBloqueadaException(usuario.getBloqueadoHasta());
                }
            }
            
            throw new CredencialesIncorrectasException("Usuario o contraseña incorrectos");
        }

        // Verificar si está bloqueado (RF-53)
        if (usuario.isBlocked()) {
            registrarAuditoria(usuario.getUsername(), AuthResult.BLOCKED, ip,
                "Cuenta bloqueada hasta " + usuario.getBloqueadoHasta());
            throw new CuentaBloqueadaException(usuario.getBloqueadoHasta());
        }

        // Verificar si está activo
        if (!usuario.getActivo()) {
            registrarAuditoria(usuario.getUsername(), AuthResult.FAILURE, ip, "Cuenta inactiva");
            throw new CredencialesIncorrectasException("Cuenta inactiva");
        }

        // Login exitoso: resetear intentos fallidos y generar token
        usuario.resetFailedLogIn();
        usuario.setUltimoAcceso(LocalDateTime.now());
        usuarioRepo.save(usuario);

        String token = jwtUtil.generarToken(usuario);

        registrarAuditoria(usuario.getUsername(), AuthResult.SUCCESS, ip, "Login exitoso");
        log.info("Login exitoso: usuario={}, rol={}", usuario.getUsername(), usuario.getRol());

        return new AuthDto.LoginResponse(token, "Bearer", mapearUsuarioDto(usuario));
    }

    /**
     * Cerrar sesión y añadir token a blacklist (RF-52).
     */
    @Transactional
    public void logout(String token) {
        String jti = jwtUtil.extraerJti(token);
        LocalDateTime expiracion = jwtUtil.extraerExpiracion(token)
                .toInstant()
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDateTime();

        TokenBlacklist blacklistEntry = TokenBlacklist.builder()
                .jti(jti)
                .fechaExpiracion(expiracion)
                .build();

        blacklistRepo.save(blacklistEntry);
        log.info("Token añadido a blacklist: jti={}", jti);
    }

    /**
     * Obtener información del usuario autenticado.
     */
    public AuthDto.UsuarioDto obtenerUsuarioActual(Long usuarioId) {
        User usuario = usuarioRepo.findById(usuarioId)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado"));
        return mapearUsuarioDto(usuario);
    }

    // ── MÉTODOS PRIVADOS ──

    private void registrarAuditoria(String username, AuthResult resultado, String ip, String detalles) {
        AuthLogs auditoria = AuthLogs.builder()
                .username(username)
                .resultado(resultado)
                .ipOrigen(ip)
                .detalles(detalles)
                .build();
        auditoriaRepo.save(auditoria);
    }

    private String extraerIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    private AuthDto.UsuarioDto mapearUsuarioDto(User usuario) {
        return new AuthDto.UsuarioDto(
            usuario.getId(),
            usuario.getUsername(),
            usuario.getRol(),
            usuario.getNombreCompleto(),
            usuario.getActivo()
        );
    }

    // ── EXCEPCIONES ──

    public static class CredencialesIncorrectasException extends RuntimeException {
        public CredencialesIncorrectasException(String mensaje) {
            super(mensaje);
        }
    }

    public static class CuentaBloqueadaException extends RuntimeException {
        private final LocalDateTime bloqueadoHasta;

        public CuentaBloqueadaException(LocalDateTime bloqueadoHasta) {
            super("Cuenta bloqueada");
            this.bloqueadoHasta = bloqueadoHasta;
        }

        public long getMinutosRestantes() {
            return Duration.between(LocalDateTime.now(), bloqueadoHasta).toMinutes();
        }
    }
}
