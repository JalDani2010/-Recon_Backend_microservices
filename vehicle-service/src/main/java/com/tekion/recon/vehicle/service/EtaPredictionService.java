package com.tekion.recon.vehicle.service;

import com.tekion.recon.shared.enums.StageType;
import com.tekion.recon.vehicle.model.BlockerType;
import com.tekion.recon.vehicle.model.Vehicle;
import com.tekion.recon.vehicle.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EtaPredictionService {

    private final VehicleRepository vehicleRepository;

    // Average stage durations in days (based on historical data)
    private static final Map<StageType, Double> AVERAGE_STAGE_DURATION = new HashMap<>() {{
        put(StageType.ACQUISITION, 0.5);
        put(StageType.INTERNAL_WORK, 2.0);
        put(StageType.VENDOR_WORK, 3.0);
        put(StageType.APPROVAL_PENDING, 1.0);
        put(StageType.READY_FOR_SALE, 0.5);
    }};

    public LocalDate predictCompletionDate(Vehicle vehicle) {
        StageType currentStage = vehicle.getCurrentStage();

        if (currentStage == StageType.SOLD) {
            return LocalDate.now();
        }

        double remainingDays = calculateRemainingDays(currentStage);

        // Adjust for blockers
        if (vehicle.getBlockerType() != null && vehicle.getBlockerType() != BlockerType.NONE) {
            remainingDays += getBlockerDelay(vehicle.getBlockerType());
        }

        return LocalDate.now().plusDays((long) Math.ceil(remainingDays));
    }

    private double calculateRemainingDays(StageType currentStage) {
        double total = 0.0;
        boolean countingStarted = false;

        for (StageType stage : StageType.values()) {
            if (stage == currentStage) {
                countingStarted = true;
            }
            if (countingStarted && stage != StageType.SOLD) {
                total += AVERAGE_STAGE_DURATION.getOrDefault(stage, 1.0);
            }
        }

        return total;
    }

    private double getBlockerDelay(BlockerType blockerType) {
        return switch (blockerType) {
            case PARTS_HOLD -> 2.0;
            case VENDOR_DELAY -> 3.0;
            case APPROVAL_PENDING -> 1.0;
            case TECHNICIAN_UNAVAILABLE -> 1.5;
            case BUDGET_EXCEEDED -> 2.5;
            default -> 0.0;
        };
    }
}

