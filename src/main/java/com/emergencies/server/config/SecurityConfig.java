package com.emergencies.server.config;

import com.emergencies.server.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuración de Spring Security con JWT.
 * Requisitos: RF-49 a RF-55 (autenticación cifrada, JWT, bloqueo de cuenta).
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        // Endpoint de login público
                        .requestMatchers("/api/auth/login").permitAll()
                        .requestMatchers("/api/auth/logout").authenticated()
                        // WebSocket público
                        .requestMatchers("/wss/**").permitAll()

                        // Panel de urgencias
                        .requestMatchers("/api/pacientes/**").hasAnyRole(
                                "ADMISION", "MEDICO", "ENFERMERIA", "JEFE_GUARDIA", "ADMINISTRADOR")

                        // Triaje
                        .requestMatchers("/api/triaje/**").hasAnyRole(
                                "ADMISION", "JEFE_GUARDIA", "ADMINISTRADOR")

                        // Pruebas diagnósticas
                        .requestMatchers("/api/pruebas/**").hasAnyRole(
                                "MEDICO", "ENFERMERIA", "JEFE_GUARDIA", "ADMINISTRADOR")

                        // Estadísticas
                        .requestMatchers("/api/estadisticas/**").authenticated()

                        // Personal en turno - TODOS los usuarios autenticados
                        .requestMatchers("/api/staff/**").authenticated()

                        // Gestión de turnos
                        .requestMatchers("/api/turnos/**").hasAnyRole(
                                "JEFE_GUARDIA", "ADMINISTRADOR")

                        // Administración
                        .requestMatchers("/api/admin/**").hasRole("ADMINISTRADOR")

                        // Cualquier otra petición requiere autenticación
                        .anyRequest().authenticated()
                )

                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
