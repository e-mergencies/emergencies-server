package com.emergencies.server.repository;

import com.emergencies.server.enums.MedicalExamState;
import com.emergencies.server.model.MedicalExam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MedicalExamRepository extends JpaRepository<MedicalExam, Long> {
    
    List<MedicalExam> findByPacienteId(Long pacienteId);
    
    List<MedicalExam> findByEstado(MedicalExamState estado);
    
    // Pruebas pendientes (para estadísticas)
    @Query("SELECT me FROM MedicalExam me WHERE me.estado IN ('SOLICITADA', 'EN_PROCESO')")
    List<MedicalExam> findPruebasPendientes();
    
    long countByEstado(MedicalExamState estado);
}
