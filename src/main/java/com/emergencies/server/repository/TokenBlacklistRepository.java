package com.emergencies.server.repository;

import com.emergencies.server.model.TokenBlacklist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface TokenBlacklistRepository extends JpaRepository<TokenBlacklist, Long> {
    
    boolean existsByJti(String jti);
    
    // Limpiar tokens expirados periódicamente
    @Modifying
    @Query("DELETE FROM TokenBlacklist tb WHERE tb.fechaExpiracion < :ahora")
    void eliminarTokensExpirados(LocalDateTime ahora);
}
