package com.tekion.recon.vehicle.dto;

import com.tekion.recon.shared.enums.StageType;
import com.tekion.recon.vehicle.model.BlockerType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleResponse {
    private Long id;
    private String vin;
    private String make;
    private String model;
    private Integer year;
    private String color;
    private Integer mileage;
    private LocalDate purchaseDate;
    private Double purchasePrice;
    private Double targetSalePrice;
    private Double actualSalePrice;
    private LocalDate saleDate;
    private StageType currentStage;
    private LocalDateTime stageEnteredAt;
    private LocalDate estimatedCompletionDate;
    private Double estimatedCost;
    private Double actualCost;
    private Boolean isFrontlineReady;
    private BlockerType blockerType;
    private String blockerDescription;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long daysInRecon;
    private Long daysInCurrentStage;
}

