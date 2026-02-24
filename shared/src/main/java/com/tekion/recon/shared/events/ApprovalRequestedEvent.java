package com.tekion.recon.shared.events;

import com.tekion.recon.shared.enums.ApprovalType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalRequestedEvent {
    
    private Long approvalId;
    private Long vehicleId;
    private String vin;
    private ApprovalType type;
    private BigDecimal amount;
    private String description;
    private String requestedBy;
    private LocalDateTime requestedAt;
    private String aiRecommendation;
}

