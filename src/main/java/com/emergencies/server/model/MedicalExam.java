package com.emergencies.server.model;

import com.emergencies.server.enums.MedicalExamState;
import com.emergencies.server.enums.MedicalExams;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Entidad PruebaDiagnostica.
 * Requisitos: RF-22 a RF-26 (gestión de pruebas diagnósticas).
 */
@Entity
@Table(name = "medical_exams")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MedicalExam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Patient paciente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MedicalExams pruebaMedica;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private MedicalExamState estado = MedicalExamState.SOLICITADA;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medico_solicitante_id")
    private MedicalStaff medicoSolicitante;

    @Column(columnDefinition = "TEXT")
    private String indicacion;  // Motivo de solicitud

    @Column(columnDefinition = "TEXT")
    private String resultado;  // Resultado de la prueba

    @Column(nullable = false)
    private LocalDateTime fechaSolicitud;

    @Column
    private LocalDateTime fechaEjecucion;

    @Column
    private LocalDateTime fechaResultado;

    @PrePersist
    protected void onCreate() {
        if (fechaSolicitud == null) {
            fechaSolicitud = LocalDateTime.now();
        }
    }
}
