package com.emergencies.server.model;

import com.emergencies.server.enums.AuthResult;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidad AuditoriaAuth (log de intentos de autenticación).
 * Requisitos: RF-54, RF-55 (auditoría de accesos).
 */
@Entity
@Table(name = "auth_logs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuthLogs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 50)
    private String username;  // Puede ser inválido, por eso no es FK

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private AuthResult resultado;

    @Column(length = 45)
    private String ipOrigen;

    @Column(nullable = false)
    private LocalDateTime fechaHora;

    @Column(length = 200)
    private String detalles;  // Mensaje de error adicional sí procede

    @PrePersist
    protected void onCreate() {
        if (fechaHora == null) {
            fechaHora = LocalDateTime.now();
        }
    }
}
