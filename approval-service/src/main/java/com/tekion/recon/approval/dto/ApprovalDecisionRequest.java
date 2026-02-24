package com.tekion.recon.approval.dto;

import com.tekion.recon.shared.enums.ApprovalStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for approval decision (approve/reject)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalDecisionRequest {

    @NotNull(message = "Decision is required (APPROVED or REJECTED)")
    private ApprovalStatus decision;

    private String decisionNotes;

    @NotNull(message = "Approver user ID is required")
    private Long approvedByUserId;
}

