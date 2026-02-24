package com.tekion.recon.task.kafka;

import com.tekion.recon.shared.events.TaskCompletedEvent;
import com.tekion.recon.shared.util.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Kafka producer for task events
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TaskEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    /**
     * Publish task completed event
     */
    public void publishTaskCompleted(TaskCompletedEvent event) {
        log.info("Publishing task completed event: {}", event);
        kafkaTemplate.send(Constants.TOPIC_TASK_COMPLETED, event.getVin(), event);
    }
}

