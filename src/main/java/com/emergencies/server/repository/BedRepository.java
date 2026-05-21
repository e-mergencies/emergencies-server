package com.emergencies.server.repository;

import com.emergencies.server.enums.BedStatus;
import com.emergencies.server.enums.BedType;
import com.emergencies.server.model.HospitalBeds;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BedRepository extends JpaRepository<HospitalBeds, Long> {
    
    List<HospitalBeds> findByActivaTrue();
    
    List<HospitalBeds> findByActivaTrueAndEstado(BedStatus estado);
    
    // RF-12: Buscar cama libre para asignación automática
    List<HospitalBeds> findByActivaTrueAndEstadoAndTipo(BedStatus estado, BedType tipo);
    
    long countByEstado(BedStatus estado);
    
    long countByEstadoAndTipo(BedStatus estado, BedType tipo);
}
