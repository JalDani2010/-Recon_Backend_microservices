package com.tekion.recon.audit.service;

import com.tekion.recon.audit.model.AuditLog;
import com.tekion.recon.audit.repository.AuditLogRepository;
import com.tekion.recon.shared.enums.ActionType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for audit operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditLog createAuditLog(ActionType actionType, String entityType, Long entityId, 
                                   String eventData, String performedBy) {
        log.debug("Creating audit log: {} - {} - {}", actionType, entityType, entityId);
        
        AuditLog auditLog = AuditLog.builder()
            .actionType(actionType)
            .entityType(entityType)
            .entityId(entityId)
            .eventData(eventData)
            .performedBy(performedBy)
            .build();
        
        return auditLogRepository.save(auditLog);
    }

    public List<AuditLog> getAllAuditLogs() {
        return auditLogRepository.findAll();
    }

    public List<AuditLog> getAuditLogsByEntityType(String entityType) {
        return auditLogRepository.findByEntityType(entityType);
    }

    public List<AuditLog> getAuditLogsByEntityId(Long entityId) {
        return auditLogRepository.findByEntityId(entityId);
    }

    public List<AuditLog> getAuditLogsByActionType(ActionType actionType) {
        return auditLogRepository.findByActionType(actionType);
    }

    public List<AuditLog> getAuditLogsByUser(String username) {
        return auditLogRepository.findByPerformedBy(username);
    }

    public List<AuditLog> getAuditLogsByDateRange(LocalDateTime start, LocalDateTime end) {
        return auditLogRepository.findByTimestampBetween(start, end);
    }
}

