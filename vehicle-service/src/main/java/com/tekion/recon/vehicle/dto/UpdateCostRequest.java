package com.tekion.recon.vehicle.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Request DTO for updating vehicle costs
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCostRequest {

    @PositiveOrZero(message = "Purchase price must be zero or positive")
    private Double purchasePrice;

    @PositiveOrZero(message = "Target sale price must be zero or positive")
    private Double targetSalePrice;

    @PositiveOrZero(message = "Estimated cost must be zero or positive")
    private Double estimatedCost;

    @PositiveOrZero(message = "Actual cost must be zero or positive")
    private Double actualCost;

    @PositiveOrZero(message = "Actual sale price must be zero or positive")
    private Double actualSalePrice;

    private LocalDate saleDate;

    private String notes;
}

