package com.tekion.recon.shared.events;

import com.tekion.recon.shared.enums.StageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehicleStageChangedEvent {
    
    private Long vehicleId;
    private String vin;
    private StageType previousStage;
    private StageType newStage;
    private String changedBy;
    private LocalDateTime changedAt;
    private String reason;
}

