package com.emergencies.server.repository;

import com.emergencies.server.enums.TriajeLevel;
import com.emergencies.server.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByNumeroIdentificacion(String numeroIdentificacion);

    // RF-03: Listado de pacientes activos ordenados por prioridad y hora
    @Query("SELECT p FROM Patient p WHERE p.activo = true ORDER BY p.nivelTriaje ASC, p.horaLlegada ASC")
    List<Patient> findAllActivosOrdenadosPorPrioridad();

    List<Patient> findByActivoTrue();

    List<Patient> findByActivoTrueAndNivelTriaje(TriajeLevel triajeLevel);

    // Pacientes sin médico asignado (en espera)
    @Query("SELECT p FROM Patient p WHERE p.activo = true AND p.medico IS NULL")
    List<Patient> findPacientesEnEspera();

    // Pacientes asignados a un profesional
    @Query("SELECT p FROM Patient p WHERE p.activo = true AND p.medico.id = :profesionalId")
    List<Patient> findByMedicoId(Long profesionalId);

    @Query("SELECT p FROM Patient p WHERE p.activo = true AND p.enfermero.id = :profesionalId")
    List<Patient> findByEnfermeroId(Long profesionalId);

    // Estadísticas del turno actual (últimas 8 horas)
    @Query("SELECT p FROM Patient p WHERE p.horaAlta >= :desde")
    List<Patient> findAltasDelTurno(@Param("desde") java.time.LocalDateTime desde);
}
