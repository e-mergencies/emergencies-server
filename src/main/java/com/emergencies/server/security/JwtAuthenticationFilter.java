package com.emergencies.server.security;

import com.emergencies.server.repository.TokenBlacklistRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filtro que intercepta todas las peticiones HTTP para validar el token JWT.
 * Requisitos: RF-50, RF-51, RF-52.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtUtil jwtUtil;
    private final TokenBlacklistRepository blacklistRepo;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, TokenBlacklistRepository blacklistRepo) {
        this.jwtUtil = jwtUtil;
        this.blacklistRepo = blacklistRepo;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // Si no hay cabecera de autorización, continuar sin autenticar
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {
            // Validar firma y expiración
            if (!jwtUtil.validarToken(token)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"mensaje\":\"Token inválido o expirado\"}");
                return;
            }

            // Comprobar si está en blacklist (revocado)
            String jti = jwtUtil.extraerJti(token);
            if (blacklistRepo.existsByJti(jti)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("{\"mensaje\":\"Token revocado\"}");
                return;
            }

            // Extraer información del token
            Long usuarioId = jwtUtil.extraerUsuarioId(token);
            String rol = jwtUtil.extraerRol(token);

            // Crear autenticación con el rol
            var authority = new SimpleGrantedAuthority("ROLE_" + rol);
            var authentication = new UsernamePasswordAuthenticationToken(
                    usuarioId, null, List.of(authority)
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            log.debug("Usuario autenticado: ID={}, ROL={}", usuarioId, rol);

        } catch (Exception e) {
            log.error("Error procesando token JWT: {}", e.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"mensaje\":\"Error de autenticación\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
