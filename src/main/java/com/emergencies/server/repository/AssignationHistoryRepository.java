package com.emergencies.server.repository;

import com.emergencies.server.enums.ReassignmentType;
import com.emergencies.server.model.AssignationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AssignationHistoryRepository extends JpaRepository<AssignationHistory, Long> {
    
    List<AssignationHistory> findByPacienteId(Long pacienteId);
    
    List<AssignationHistory> findByProfesionalId(Long profesionalId);
    
    // Estadísticas: reasignaciones del día
    @Query("SELECT ha FROM AssignationHistory ha WHERE ha.fechaAsignacion >= :fechaInicio")
    List<AssignationHistory> findReasignacionesDesde(LocalDateTime fechaInicio);
    
    // Contar reasignaciones por motivo (estadísticas)
    long countByMotivoAndFechaAsignacionAfter(ReassignmentType motivo, LocalDateTime fecha);
}
