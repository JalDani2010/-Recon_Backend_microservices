package com.tekion.recon.audit.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tekion.recon.audit.service.AuditService;
import com.tekion.recon.shared.enums.ActionType;
import com.tekion.recon.shared.enums.ApprovalStatus;
import com.tekion.recon.shared.events.*;
import com.tekion.recon.shared.util.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer for all events
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class EventConsumer {

    private final AuditService auditService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = Constants.TOPIC_VEHICLE_STAGE_CHANGED, groupId = "audit-service-group")
    public void consumeVehicleStageChanged(VehicleStageChangedEvent event) {
        log.info("Consumed vehicle stage changed event: {}", event.getVehicleId());
        try {
            auditService.createAuditLog(
                ActionType.STAGE_CHANGED,
                "Vehicle",
                event.getVehicleId(),
                objectMapper.writeValueAsString(event),
                "system"
            );
        } catch (Exception e) {
            log.error("Error processing vehicle stage changed event", e);
        }
    }

    @KafkaListener(topics = Constants.TOPIC_TASK_COMPLETED, groupId = "audit-service-group")
    public void consumeTaskCompleted(TaskCompletedEvent event) {
        log.info("Consumed task completed event: {}", event.getTaskId());
        try {
            auditService.createAuditLog(
                ActionType.TASK_COMPLETED,
                "Task",
                event.getTaskId(),
                objectMapper.writeValueAsString(event),
                event.getCompletedBy()
            );
        } catch (Exception e) {
            log.error("Error processing task completed event", e);
        }
    }

    @KafkaListener(topics = Constants.TOPIC_APPROVAL_REQUESTED, groupId = "audit-service-group")
    public void consumeApprovalRequested(ApprovalRequestedEvent event) {
        log.info("Consumed approval requested event: {}", event.getApprovalId());
        try {
            auditService.createAuditLog(
                ActionType.APPROVAL_REQUESTED,
                "Approval",
                event.getApprovalId(),
                objectMapper.writeValueAsString(event),
                event.getRequestedBy()
            );
        } catch (Exception e) {
            log.error("Error processing approval requested event", e);
        }
    }

    @KafkaListener(topics = Constants.TOPIC_APPROVAL_DECIDED, groupId = "audit-service-group")
    public void consumeApprovalDecided(ApprovalDecidedEvent event) {
        log.info("Consumed approval decided event: {}", event.getApprovalId());
        try {
            ActionType actionType = event.getDecision() == ApprovalStatus.APPROVED
                ? ActionType.APPROVAL_APPROVED
                : ActionType.APPROVAL_REJECTED;

            auditService.createAuditLog(
                actionType,
                "Approval",
                event.getApprovalId(),
                objectMapper.writeValueAsString(event),
                event.getDecidedBy()
            );
        } catch (Exception e) {
            log.error("Error processing approval decided event", e);
        }
    }
}

