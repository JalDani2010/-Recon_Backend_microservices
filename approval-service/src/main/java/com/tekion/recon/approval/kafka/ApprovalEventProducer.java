package com.tekion.recon.approval.kafka;

import com.tekion.recon.shared.events.ApprovalDecidedEvent;
import com.tekion.recon.shared.events.ApprovalRequestedEvent;
import com.tekion.recon.shared.util.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Kafka producer for approval events
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ApprovalEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Publish approval requested event
     */
    public void publishApprovalRequested(ApprovalRequestedEvent event) {
        log.info("Publishing approval requested event for approval ID: {}", event.getApprovalId());
        kafkaTemplate.send(Constants.TOPIC_APPROVAL_REQUESTED, event.getApprovalId().toString(), event);
        log.debug("Approval requested event published successfully");
    }

    /**
     * Publish approval decided event
     */
    public void publishApprovalDecided(ApprovalDecidedEvent event) {
        log.info("Publishing approval decided event for approval ID: {}", event.getApprovalId());
        kafkaTemplate.send(Constants.TOPIC_APPROVAL_DECIDED, event.getApprovalId().toString(), event);
        log.debug("Approval decided event published successfully");
    }
}

