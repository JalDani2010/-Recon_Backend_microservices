package com.tekion.recon.vehicle.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for profit analysis
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfitAnalysisResponse {
    
    private String vin;
    private String make;
    private String model;
    private Integer year;
    
    // Purchase information
    private Double purchasePrice;
    private String purchaseDate;
    
    // Cost information
    private Double estimatedReconCost;
    private Double actualReconCost;
    private Double totalInvestment; // purchasePrice + actualReconCost
    
    // Sale information
    private Double targetSalePrice;
    private Double actualSalePrice;
    
    // Profit calculations
    private Double estimatedProfit; // targetSalePrice - (purchasePrice + estimatedReconCost)
    private Double actualProfit; // actualSalePrice - totalInvestment
    private Double profitMargin; // (actualProfit / actualSalePrice) * 100
    private Double roi; // (actualProfit / totalInvestment) * 100
    
    // Days tracking
    private Integer daysInRecon;
    private String currentStage;
    
    // Analysis
    private String profitStatus; // PROFITABLE, BREAK_EVEN, LOSS
    private String recommendation;
}

