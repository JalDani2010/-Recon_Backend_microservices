package com.tekion.recon.approval.dto;

import com.tekion.recon.shared.enums.ApprovalType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating an approval request
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalRequest {

    @NotNull(message = "Vehicle ID is required")
    private Long vehicleId;

    @NotBlank(message = "VIN is required")
    private String vin;

    @NotNull(message = "Approval type is required")
    private ApprovalType type;

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotNull(message = "Requested amount is required")
    @Positive(message = "Requested amount must be positive")
    private Double requestedAmount;

    @NotNull(message = "Requested by user ID is required")
    private Long requestedByUserId;
}

