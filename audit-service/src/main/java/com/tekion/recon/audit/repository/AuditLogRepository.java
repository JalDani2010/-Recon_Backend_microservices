package com.tekion.recon.audit.repository;

import com.tekion.recon.audit.model.AuditLog;
import com.tekion.recon.shared.enums.ActionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for AuditLog entity
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByEntityType(String entityType);
    
    List<AuditLog> findByEntityId(Long entityId);
    
    List<AuditLog> findByActionType(ActionType actionType);
    
    List<AuditLog> findByPerformedBy(String performedBy);
    
    List<AuditLog> findByTimestampBetween(LocalDateTime start, LocalDateTime end);
}

