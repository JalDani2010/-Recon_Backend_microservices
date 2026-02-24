package com.tekion.recon.approval.dto;

import com.tekion.recon.shared.enums.ApprovalStatus;
import com.tekion.recon.shared.enums.ApprovalType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for approval response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalResponse {

    private Long id;
    private Long vehicleId;
    private String vin;
    private ApprovalType type;
    private String title;
    private String description;
    private Double requestedAmount;
    private ApprovalStatus status;
    private Long requestedByUserId;
    private String requestedByUsername;
    private Long approvedByUserId;
    private String approvedByUsername;
    private LocalDateTime decidedAt;
    private String decisionNotes;
    private String aiRecommendation;
    private Double aiConfidenceScore;
    private String aiReasoning;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

