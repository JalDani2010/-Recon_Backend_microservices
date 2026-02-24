package com.tekion.recon.approval.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for AI recommendation response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiRecommendationResponse {

    private String recommendation; // "APPROVE" or "REJECT"
    private Double confidenceScore; // 0.0 to 1.0
    private String reasoning;
}

