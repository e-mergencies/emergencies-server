package com.emergencies.server.model;

import com.emergencies.server.enums.BedStatus;
import com.emergencies.server.enums.BedType;
import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad Cama/Box del servicio de urgencias.
 * Requisitos: RF-11 a RF-16 (gestión activa de camas).
 */
@Entity
@Table(name = "hospital_beds")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HospitalBeds {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String identificador;  // Ej: "BOX-01", "OBS-05"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BedType tipo;

    @Column(length = 50)
    private String ubicacion;  // Zona/planta

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BedStatus estado = BedStatus.LIBRE;

    @Builder.Default
    @Column(nullable = false)
    private Boolean activa = true;  // Permite deshabilitar temporalmente
}
