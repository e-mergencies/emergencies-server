package com.emergencies.server.model;

import com.emergencies.server.enums.AltaType;
import com.emergencies.server.enums.TriajeLevel;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entidad Paciente.
 * Requisitos: RF-01 a RF-05 (gestión de pacientes).
 */
@Entity
@Table(name = "patients")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Datos personales (RF-01) ──
    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellidos;

    @Column(nullable = false)
    private LocalDate fechaNacimiento;

    @Column(nullable = false, unique = true, length = 20)
    private String numeroIdentificacion;  // DNI/tarjeta sanitaria

    @Column(columnDefinition = "TEXT")
    private String motivoConsulta;

    // ── Triaje (RF-06, RF-07) ──
    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private TriajeLevel nivelTriaje;

    @Column
    private LocalDateTime horaTriaje;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_triaje_id")
    private User usuarioTriaje;  // Quien asignó el triaje

    // ── Tiempos del flujo (RF-04) ──
    @Column(nullable = false)
    private LocalDateTime horaLlegada;

    @Column
    private LocalDateTime horaAsignacionCama;

    @Column
    private LocalDateTime horaAlta;

    // ── Asignación de recursos ──
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cama_id")
    private HospitalBeds cama;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medico_id")
    private MedicalStaff medico;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "enfermero_id")
    private MedicalStaff enfermero;

    // ── Alta (RF-05) ──
    @Column(columnDefinition = "TEXT")
    private String diagnosticoFinal;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private AltaType tipoAlta;

    @Builder.Default
    @Column(nullable = false)
    private Boolean activo = true;  // false tras dar el alta

    @PrePersist
    protected void onCreate() {
        if (horaLlegada == null) {
            horaLlegada = LocalDateTime.now();
        }
    }
}
