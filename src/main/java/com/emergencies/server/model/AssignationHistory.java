package com.emergencies.server.model;

import com.emergencies.server.enums.ReassignmentType;
import com.emergencies.server.enums.UserRol;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidad Historial de Asignación (auditoría de asignaciones).
 * Requisitos: RF-20, RF-31, RF-36 (registro de todas las asignaciones).
 */
@Entity
@Table(name = "assignation_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignationHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Patient paciente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profesional_id", nullable = false)
    private MedicalStaff profesional;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRol tipoProfesional;  // MEDICO o ENFERMERA

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReassignmentType motivo;

    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime fechaAsignacion = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_asigna_id")
    private User usuarioAsigna;  // Quien ejecutó la reasignación (null si automática)
}
