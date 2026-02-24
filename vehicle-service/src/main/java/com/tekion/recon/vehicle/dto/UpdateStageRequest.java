package com.tekion.recon.vehicle.dto;

import com.tekion.recon.shared.enums.StageType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStageRequest {
    
    @NotNull(message = "New stage is required")
    private StageType newStage;
    
    private String notes;
}

