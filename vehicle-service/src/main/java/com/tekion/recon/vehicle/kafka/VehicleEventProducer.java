package com.tekion.recon.vehicle.kafka;

import com.tekion.recon.shared.events.VehicleStageChangedEvent;
import com.tekion.recon.shared.util.Constants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class VehicleEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishStageChanged(VehicleStageChangedEvent event) {
        log.info("Publishing vehicle stage changed event: {}", event);
        kafkaTemplate.send(Constants.TOPIC_VEHICLE_STAGE_CHANGED, event.getVin(), event);
    }
}

