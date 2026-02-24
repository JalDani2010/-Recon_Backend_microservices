package com.tekion.recon.vehicle.service;

import com.tekion.recon.shared.enums.StageType;
import com.tekion.recon.shared.events.VehicleStageChangedEvent;
import com.tekion.recon.vehicle.dto.*;
import com.tekion.recon.vehicle.kafka.VehicleEventProducer;
import com.tekion.recon.vehicle.model.User;
import com.tekion.recon.vehicle.model.Vehicle;
import com.tekion.recon.vehicle.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final EtaPredictionService etaPredictionService;
    private final VehicleEventProducer vehicleEventProducer;

    public List<VehicleResponse> getAllVehiclesInRecon() {
        return vehicleRepository.findByIsFrontlineReady(false)
            .stream()
            .map(this::toVehicleResponse)
            .collect(Collectors.toList());
    }

    public VehicleResponse getVehicleByVin(String vin) {
        Vehicle vehicle = vehicleRepository.findByVin(vin)
            .orElseThrow(() -> new RuntimeException("Vehicle not found: " + vin));
        return toVehicleResponse(vehicle);
    }

    public List<VehicleResponse> getVehiclesByStage(StageType stage) {
        return vehicleRepository.findByCurrentStage(stage)
            .stream()
            .map(this::toVehicleResponse)
            .collect(Collectors.toList());
    }

    @Transactional
    public VehicleResponse addVehicle(VehicleRequest request, User user) {
        // Check if vehicle already exists
        if (vehicleRepository.findByVin(request.getVin()).isPresent()) {
            throw new RuntimeException("Vehicle with VIN " + request.getVin() + " already exists");
        }

        // Create new vehicle
        Vehicle vehicle = Vehicle.builder()
            .vin(request.getVin())
            .make(request.getMake())
            .model(request.getModel())
            .year(request.getYear())
            .color(request.getColor())
            .mileage(request.getMileage())
            .purchaseDate(request.getPurchaseDate())
            .currentStage(StageType.ACQUISITION)
            .stageEnteredAt(LocalDateTime.now())
            .isFrontlineReady(false)
            .estimatedCost(0.0)
            .actualCost(0.0)
            .build();

        // Predict completion date
        vehicle.setEstimatedCompletionDate(
            etaPredictionService.predictCompletionDate(vehicle)
        );

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        log.info("Vehicle {} added to recon by {}", request.getVin(), user.getUsername());

        return toVehicleResponse(savedVehicle);
    }

    @Transactional
    public VehicleResponse updateVehicleStage(String vin, StageType newStage, User user) {
        Vehicle vehicle = vehicleRepository.findByVin(vin)
            .orElseThrow(() -> new RuntimeException("Vehicle not found: " + vin));

        StageType oldStage = vehicle.getCurrentStage();
        vehicle.setCurrentStage(newStage);
        vehicle.setStageEnteredAt(LocalDateTime.now());

        // Update ETA
        vehicle.setEstimatedCompletionDate(
            etaPredictionService.predictCompletionDate(vehicle)
        );

        // Check if vehicle is ready for sale
        if (newStage == StageType.READY_FOR_SALE) {
            vehicle.setIsFrontlineReady(true);
        }

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        // Publish Kafka event
        VehicleStageChangedEvent event = VehicleStageChangedEvent.builder()
            .vehicleId(vehicle.getId())
            .vin(vehicle.getVin())
            .previousStage(oldStage)
            .newStage(newStage)
            .changedBy(user.getUsername())
            .changedAt(LocalDateTime.now())
            .build();

        vehicleEventProducer.publishStageChanged(event);

        log.info("Vehicle {} stage changed from {} to {} by {}",
            vin, oldStage, newStage, user.getUsername());

        return toVehicleResponse(savedVehicle);
    }

    public TimelineResponse getVehicleTimeline(String vin) {
        Vehicle vehicle = vehicleRepository.findByVin(vin)
            .orElseThrow(() -> new RuntimeException("Vehicle not found: " + vin));

        long daysInCurrentStage = Duration.between(
            vehicle.getStageEnteredAt(),
            LocalDateTime.now()
        ).toDays();

        // For now, return a simple timeline with the current stage
        // In a full implementation, this would fetch from audit service
        TimelineResponse.TimelineEvent currentStageEvent = TimelineResponse.TimelineEvent.builder()
            .timestamp(vehicle.getStageEnteredAt())
            .action("STAGE_ENTERED")
            .description("Vehicle entered " + vehicle.getCurrentStage() + " stage")
            .performedBy("system")
            .isAiAction(false)
            .build();

        TimelineResponse.TimelineEvent createdEvent = TimelineResponse.TimelineEvent.builder()
            .timestamp(vehicle.getCreatedAt())
            .action("VEHICLE_CREATED")
            .description("Vehicle added to recon system")
            .performedBy("system")
            .isAiAction(false)
            .build();

        return TimelineResponse.builder()
            .vin(vin)
            .currentStage(vehicle.getCurrentStage().name())
            .daysInCurrentStage(daysInCurrentStage)
            .events(List.of(createdEvent, currentStageEvent))
            .build();
    }

    private VehicleResponse toVehicleResponse(Vehicle vehicle) {
        long daysInRecon = Duration.between(
            vehicle.getPurchaseDate().atStartOfDay(),
            LocalDateTime.now()
        ).toDays();

        long daysInCurrentStage = Duration.between(
            vehicle.getStageEnteredAt(),
            LocalDateTime.now()
        ).toDays();

        return VehicleResponse.builder()
            .id(vehicle.getId())
            .vin(vehicle.getVin())
            .make(vehicle.getMake())
            .model(vehicle.getModel())
            .year(vehicle.getYear())
            .color(vehicle.getColor())
            .mileage(vehicle.getMileage())
            .purchaseDate(vehicle.getPurchaseDate())
            .purchasePrice(vehicle.getPurchasePrice())
            .targetSalePrice(vehicle.getTargetSalePrice())
            .actualSalePrice(vehicle.getActualSalePrice())
            .saleDate(vehicle.getSaleDate())
            .currentStage(vehicle.getCurrentStage())
            .stageEnteredAt(vehicle.getStageEnteredAt())
            .estimatedCompletionDate(vehicle.getEstimatedCompletionDate())
            .estimatedCost(vehicle.getEstimatedCost())
            .actualCost(vehicle.getActualCost())
            .isFrontlineReady(vehicle.getIsFrontlineReady())
            .blockerType(vehicle.getBlockerType())
            .blockerDescription(vehicle.getBlockerDescription())
            .createdAt(vehicle.getCreatedAt())
            .updatedAt(vehicle.getUpdatedAt())
            .daysInRecon(daysInRecon)
            .daysInCurrentStage(daysInCurrentStage)
            .build();
    }

    /**
     * Update vehicle costs
     */
    @Transactional
    public VehicleResponse updateVehicleCosts(String vin, UpdateCostRequest request, User user) {
        Vehicle vehicle = vehicleRepository.findByVin(vin)
            .orElseThrow(() -> new RuntimeException("Vehicle not found: " + vin));

        // Update purchase price
        if (request.getPurchasePrice() != null) {
            vehicle.setPurchasePrice(request.getPurchasePrice());
        }

        // Update target sale price
        if (request.getTargetSalePrice() != null) {
            vehicle.setTargetSalePrice(request.getTargetSalePrice());
        }

        // Update estimated cost
        if (request.getEstimatedCost() != null) {
            vehicle.setEstimatedCost(request.getEstimatedCost());
        }

        // Update actual cost
        if (request.getActualCost() != null) {
            vehicle.setActualCost(request.getActualCost());
        }

        // Update actual sale price
        if (request.getActualSalePrice() != null) {
            vehicle.setActualSalePrice(request.getActualSalePrice());
        }

        // Update sale date
        if (request.getSaleDate() != null) {
            vehicle.setSaleDate(request.getSaleDate());
        }

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        log.info("Updated costs for vehicle {} by user {}: purchase={}, target={}, estimated={}, actual={}, actualSale={}",
            vin, user.getUsername(), request.getPurchasePrice(), request.getTargetSalePrice(),
            request.getEstimatedCost(), request.getActualCost(), request.getActualSalePrice());

        return toVehicleResponse(savedVehicle);
    }

    /**
     * Get profit analysis for a vehicle
     */
    public ProfitAnalysisResponse getProfitAnalysis(String vin) {
        Vehicle vehicle = vehicleRepository.findByVin(vin)
            .orElseThrow(() -> new RuntimeException("Vehicle not found: " + vin));

        Double purchasePrice = vehicle.getPurchasePrice() != null ? vehicle.getPurchasePrice() : 0.0;
        Double estimatedCost = vehicle.getEstimatedCost() != null ? vehicle.getEstimatedCost() : 0.0;
        Double actualCost = vehicle.getActualCost() != null ? vehicle.getActualCost() : 0.0;
        Double targetSalePrice = vehicle.getTargetSalePrice() != null ? vehicle.getTargetSalePrice() : 0.0;
        Double actualSalePrice = vehicle.getActualSalePrice() != null ? vehicle.getActualSalePrice() : 0.0;

        Double totalInvestment = purchasePrice + actualCost;
        Double estimatedProfit = targetSalePrice - (purchasePrice + estimatedCost);
        Double actualProfit = actualSalePrice > 0 ? actualSalePrice - totalInvestment : targetSalePrice - totalInvestment;

        Double profitMargin = 0.0;
        Double roi = 0.0;
        String profitStatus = "UNKNOWN";
        String recommendation = "";

        if (actualSalePrice > 0) {
            profitMargin = (actualProfit / actualSalePrice) * 100;
            roi = (actualProfit / totalInvestment) * 100;
        } else if (targetSalePrice > 0) {
            profitMargin = (actualProfit / targetSalePrice) * 100;
            roi = totalInvestment > 0 ? (actualProfit / totalInvestment) * 100 : 0.0;
        }

        if (actualProfit > 0) {
            profitStatus = "PROFITABLE";
            recommendation = String.format("Good deal! Projected profit of $%.2f with %.1f%% margin.",
                actualProfit, profitMargin);
        } else if (actualProfit == 0) {
            profitStatus = "BREAK_EVEN";
            recommendation = "Break-even deal. Consider negotiating better sale price.";
        } else {
            profitStatus = "LOSS";
            recommendation = String.format("Not profitable. Projected loss of $%.2f. Consider wholesale auction.",
                Math.abs(actualProfit));
        }

        long daysInRecon = Duration.between(
            vehicle.getPurchaseDate().atStartOfDay(),
            LocalDateTime.now()
        ).toDays();

        return ProfitAnalysisResponse.builder()
            .vin(vehicle.getVin())
            .make(vehicle.getMake())
            .model(vehicle.getModel())
            .year(vehicle.getYear())
            .purchasePrice(purchasePrice)
            .purchaseDate(vehicle.getPurchaseDate().toString())
            .estimatedReconCost(estimatedCost)
            .actualReconCost(actualCost)
            .totalInvestment(totalInvestment)
            .targetSalePrice(targetSalePrice)
            .actualSalePrice(actualSalePrice)
            .estimatedProfit(estimatedProfit)
            .actualProfit(actualProfit)
            .profitMargin(profitMargin)
            .roi(roi)
            .daysInRecon((int) daysInRecon)
            .currentStage(vehicle.getCurrentStage().toString())
            .profitStatus(profitStatus)
            .recommendation(recommendation)
            .build();
    }
}

