package com.emergencies.server.repository;

import com.emergencies.server.enums.AuthResult;
import com.emergencies.server.model.AuthLogs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuthLogsRepository extends JpaRepository<AuthLogs, Long> {
    
    List<AuthLogs> findByUsername(String username);
    
    List<AuthLogs> findByUsernameAndResultadoAndFechaHoraAfter(
            String username, AuthResult resultado, LocalDateTime fechaDesde);
    
    // Para estadísticas de seguridad
    long countByResultadoAndFechaHoraAfter(AuthResult resultado, LocalDateTime fechaDesde);
}
