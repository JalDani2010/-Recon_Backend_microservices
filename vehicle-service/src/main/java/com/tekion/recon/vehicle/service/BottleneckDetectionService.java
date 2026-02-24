package com.tekion.recon.vehicle.service;

import com.tekion.recon.shared.enums.StageType;
import com.tekion.recon.vehicle.model.Vehicle;
import com.tekion.recon.vehicle.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BottleneckDetectionService {

    private final VehicleRepository vehicleRepository;

    // SLA thresholds in days
    private static final Map<StageType, Integer> SLA_THRESHOLDS = new HashMap<>() {{
        put(StageType.ACQUISITION, 1);
        put(StageType.INTERNAL_WORK, 3);
        put(StageType.VENDOR_WORK, 4);
        put(StageType.APPROVAL_PENDING, 2);
        put(StageType.READY_FOR_SALE, 1);
    }};

    public List<Vehicle> detectBottlenecks() {
        List<Vehicle> allVehicles = vehicleRepository.findByIsFrontlineReady(false);

        return allVehicles.stream()
            .filter(this::isBottleneck)
            .collect(Collectors.toList());
    }

    public boolean isBottleneck(Vehicle vehicle) {
        StageType stage = vehicle.getCurrentStage();

        if (stage == StageType.SOLD) {
            return false;
        }

        long daysInStage = Duration.between(
            vehicle.getStageEnteredAt(),
            LocalDateTime.now()
        ).toDays();

        Integer threshold = SLA_THRESHOLDS.get(stage);
        return threshold != null && daysInStage > threshold;
    }

    public Map<StageType, Long> getBottlenecksByStage() {
        List<Vehicle> bottlenecks = detectBottlenecks();

        return bottlenecks.stream()
            .collect(Collectors.groupingBy(
                Vehicle::getCurrentStage,
                Collectors.counting()
            ));
    }
}

