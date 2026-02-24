package com.tekion.recon.shared.events;

import com.tekion.recon.shared.enums.ApprovalStatus;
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
public class ApprovalDecidedEvent {
    
    private Long approvalId;
    private Long vehicleId;
    private String vin;
    private ApprovalType type;
    private BigDecimal amount;
    private ApprovalStatus decision;
    private String decidedBy;
    private LocalDateTime decidedAt;
    private String comments;
}

