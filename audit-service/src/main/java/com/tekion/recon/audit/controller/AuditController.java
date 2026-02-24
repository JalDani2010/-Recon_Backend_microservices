package com.tekion.recon.audit.controller;

import com.tekion.recon.audit.model.AuditLog;
import com.tekion.recon.audit.service.AuditService;
import com.tekion.recon.shared.enums.ActionType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * REST Controller for Audit operations
 */
@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
@Slf4j
public class AuditController {

    private final AuditService auditService;

    @GetMapping
    public ResponseEntity<List<AuditLog>> getAllAuditLogs() {
        log.info("GET /api/audit - Fetching all audit logs");
        return ResponseEntity.ok().body(auditService.getAllAuditLogs());
    }

    @GetMapping("/entity-type/{entityType}")
    public ResponseEntity<List<AuditLog>> getAuditLogsByEntityType(@PathVariable String entityType) {
        log.info("GET /api/audit/entity-type/{} - Fetching audit logs", entityType);
        return ResponseEntity.ok().body(auditService.getAuditLogsByEntityType(entityType));
    }

    @GetMapping("/entity/{entityId}")
    public ResponseEntity<List<AuditLog>> getAuditLogsByEntityId(@PathVariable Long entityId) {
        log.info("GET /api/audit/entity/{} - Fetching audit logs", entityId);
        return ResponseEntity.ok().body(auditService.getAuditLogsByEntityId(entityId));
    }

    @GetMapping("/action/{actionType}")
    public ResponseEntity<List<AuditLog>> getAuditLogsByActionType(@PathVariable ActionType actionType) {
        log.info("GET /api/audit/action/{} - Fetching audit logs", actionType);
        return ResponseEntity.ok().body(auditService.getAuditLogsByActionType(actionType));
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<List<AuditLog>> getAuditLogsByUser(@PathVariable String username) {
        log.info("GET /api/audit/user/{} - Fetching audit logs", username);
        return ResponseEntity.ok().body(auditService.getAuditLogsByUser(username));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<AuditLog>> getAuditLogsByDateRange(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end
    ) {
        log.info("GET /api/audit/date-range - Fetching audit logs from {} to {}", start, end);
        return ResponseEntity.ok().body(auditService.getAuditLogsByDateRange(start, end));
    }
}

