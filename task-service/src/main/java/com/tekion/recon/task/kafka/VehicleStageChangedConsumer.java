package com.tekion.recon.task.kafka;

import com.tekion.recon.shared.events.VehicleStageChangedEvent;
import com.tekion.recon.shared.util.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Kafka consumer for vehicle stage changed events
 * Listens to vehicle stage changes and can trigger task creation
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class VehicleStageChangedConsumer {

    /**
     * Listen to vehicle stage changed events
     */
    @KafkaListener(
        topics = Constants.TOPIC_VEHICLE_STAGE_CHANGED,
        groupId = "task-service-group"
    )
    public void handleVehicleStageChanged(VehicleStageChangedEvent event) {
        log.info("Received vehicle stage changed event: VIN={}, Previous Stage={}, New Stage={}",
            event.getVin(), event.getPreviousStage(), event.getNewStage());

        // TODO: Auto-create tasks based on stage changes
        // For example, when vehicle enters INTERNAL_WORK stage, create inspection tasks
        // This can be implemented in future iterations
    }
}

