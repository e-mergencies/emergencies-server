package com.emergencies.server.model;

import com.emergencies.server.enums.UserRol;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entidad Usuario del sistema SGUH.
 * Requisitos: RF-49 a RF-55 (módulo de autenticación).
 */
@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String passwordHash;  // BCrypt hash con factor 12

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRol rol;

    @Column(nullable = false, length = 100)
    private String nombreCompleto;

    @Builder.Default
    @Column(nullable = false)
    private Boolean activo = true;

    // ── Control de bloqueo de cuenta (RF-53) ──
    @Builder.Default
    @Column(nullable = false)
    private Integer intentosFallidos = 0;

    @Column
    private LocalDateTime bloqueadoHasta;  // null si no está bloqueado

    // ── Auditoría ──
    @Column
    private LocalDateTime ultimoAcceso;

    @Column(updatable = false)
    private LocalDateTime fechaCreacion;

    @PrePersist
    protected void onCreate() {
        fechaCreacion = LocalDateTime.now();
    }

    public boolean isBlocked() {
        if (bloqueadoHasta == null) return false;
        return LocalDateTime.now().isBefore(bloqueadoHasta);
    }

    public void failedLogIn() {
        this.intentosFallidos++;
        if (this.intentosFallidos >= 5) {
            this.bloqueadoHasta = LocalDateTime.now().plusMinutes(30);
        }
    }

    public void resetFailedLogIn() {
        this.intentosFallidos = 0;
        this.bloqueadoHasta = null;
    }
}