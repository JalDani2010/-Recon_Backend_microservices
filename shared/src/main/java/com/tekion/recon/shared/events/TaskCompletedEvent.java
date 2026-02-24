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
public class TaskCompletedEvent {
    
    private Long taskId;
    private Long vehicleId;
    private String vin;
    private StageType stage;
    private String taskTitle;
    private String completedBy;
    private LocalDateTime completedAt;
    private Double actualHours;
}

