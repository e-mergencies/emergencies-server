package com.emergencies.server.security;

import com.emergencies.server.model.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * Utilidad para generar y validar tokens JWT.
 * Requisitos: RF-50, RF-51, RF-52 (JWT con HS256, expiración 8 h).
 */
@Component
public class JwtUtil {

    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-ms}")
    private long expirationMs;  // 8 horas en milisegundos

    /**
     * Genera un token JWT para un usuario autenticado.
     */
    public String generarToken(User usuario) {
        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + expirationMs);
        String jti = UUID.randomUUID().toString();

        return Jwts.builder()
                .subject(usuario.getId().toString())
                .claim("username", usuario.getUsername())
                .claim("rol", usuario.getRol().name())
                .issuedAt(ahora)
                .expiration(expiracion)
                .id(jti)  // JWT ID (para blacklist)
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    /**
     * Extrae el ID de usuario del token.
     */
    public Long extraerUsuarioId(String token) {
        final String subject = getClaims(token).getSubject();
        return Long.parseLong(subject);
    }

    /**
     * Extrae el JWT ID (jti) del token.
     */
    public String extraerJti(String token) {
        return getClaims(token).getId();
    }

    /**
     * Extrae el rol del usuario del token.
     */
    public String extraerRol(String token) {
        return getClaims(token).get("rol", String.class);
    }

    /**
     * Extrae la fecha de expiración del token.
     */
    public Date extraerExpiracion(String token) {
        return getClaims(token).getExpiration();
    }

    /**
     * Valida el token JWT.
     * @return true si el token es válido y no ha expirado.
     */
    public boolean validarToken(String token) {
        try {
            getClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.debug("Token expirado: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("Token no soportado: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.error("Token malformado: {}", e.getMessage());
        } catch (SecurityException e) {
            log.error("Firma del token inválida: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("Token vacío o nulo: {}", e.getMessage());
        }
        return false;
    }

    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSigningKey() {
        // Convertir el secret en una clave HMAC-SHA256 válida
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}
