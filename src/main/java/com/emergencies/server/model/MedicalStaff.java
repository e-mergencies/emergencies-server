package com.emergencies.server.model;
import com.emergencies.server.enums.ProfesionalState;
import com.emergencies.server.enums.UserRol;
import com.emergencies.server.enums.WorkTurns;
import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad ProfesionalSanitario (médicos y enfermería).
 * Requisitos: RF-17 a RF-21 (asignación), RF-27 a RF-29 (turnos).
 */
@Entity
@Table(name = "medical_staff")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MedicalStaff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRol tipoProfesional;  // MEDICO o ENFERMERIA

    @Column(length = 100)
    private String especialidad;

    @Column(length = 20)
    private String numeroColegial;

    // ── Gestión de turnos (RF-27 a RF-29) ──
    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private WorkTurns turnoActual;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private ProfesionalState estado = ProfesionalState.ACTIVO;
}
