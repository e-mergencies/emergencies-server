package com.emergencies.server.repository;

import com.emergencies.server.enums.ProfesionalState;
import com.emergencies.server.enums.UserRol;
import com.emergencies.server.enums.WorkTurns;
import com.emergencies.server.model.MedicalStaff;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicalStaffRepository extends JpaRepository<MedicalStaff, Long> {

    Optional<MedicalStaff> findByUsuarioId(Long usuarioId);

    // RF-17, RF-18: Profesionales disponibles para asignación (Apéndice D)
    List<MedicalStaff> findByTipoProfesionalAndTurnoActualAndEstado(UserRol tipoProfesional, WorkTurns turno, ProfesionalState estado);

    @Query("SELECT ms FROM MedicalStaff ms JOIN FETCH ms.usuario u WHERE ms.turnoActual = :turno")
    List<MedicalStaff> findByTurnoActualWithUsuario(WorkTurns turno);

    // Contar pacientes asignados (para algoritmo de balanceo)
    @Query("SELECT COUNT(p) FROM Patient p WHERE p.activo = true AND p.medico.id = :profesionalId")
    long contarPacientesAsignados(Long profesionalId);

    @Query("SELECT COUNT(p) FROM Patient p WHERE p.activo = true AND p.enfermero.id = :profesionalId")
    long contarPacientesAsignadosEnfermero(Long profesionalId);
}
