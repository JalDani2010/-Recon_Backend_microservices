package com.tekion.recon.approval.service;

import com.tekion.recon.approval.dto.AiRecommendationResponse;
import com.tekion.recon.approval.model.Approval;
import com.tekion.recon.shared.enums.ApprovalType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Service for AI recommendation integration
 * Follows Single Responsibility Principle - handles only AI recommendation logic
 * 
 * NOTE: This is a simplified version for MVP
 * In production, this would call the AI Service via REST API
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiRecommendationService {

    @Value("${ai.service.url:http://localhost:8084}")
    private String aiServiceUrl;

    private final WebClient.Builder webClientBuilder;

    /**
     * Get AI recommendation for approval
     * Calls Python AI Service for intelligent recommendations
     * Falls back to rule-based logic if AI Service is unavailable
     */
    public AiRecommendationResponse getRecommendation(Approval approval) {
        log.info("Getting AI recommendation for approval ID: {}", approval.getId());

        // Call Python AI Service (TASK 11 - Updated to use Python AI)
        return callAiService(approval);
    }

    /**
     * Generate rule-based recommendation (MVP version)
     */
    private AiRecommendationResponse generateRuleBasedRecommendation(Approval approval) {
        String recommendation;
        Double confidenceScore;
        String reasoning;

        Double amount = approval.getRequestedAmount();
        ApprovalType type = approval.getType();

        // Rule-based logic
        if (type == ApprovalType.REPAIR_ESTIMATE && amount > 5000) {
            recommendation = "REJECT";
            confidenceScore = 0.85;
            reasoning = "Repair estimate amount exceeds $5000 threshold. Requires senior management review.";
        } else if (type == ApprovalType.REPAIR_ESTIMATE && amount > 3000) {
            recommendation = "REJECT";
            confidenceScore = 0.75;
            reasoning = "Repair cost exceeds $3000. Consider selling vehicle as-is or getting second opinion.";
        } else if (type == ApprovalType.VENDOR_SELECTION && amount < 1000) {
            recommendation = "APPROVE";
            confidenceScore = 0.90;
            reasoning = "Low-value vendor selection. Standard approval recommended.";
        } else if (type == ApprovalType.PRICE_ADJUSTMENT && amount < 500) {
            recommendation = "APPROVE";
            confidenceScore = 0.95;
            reasoning = "Minor price adjustment within acceptable range.";
        } else {
            recommendation = "APPROVE";
            confidenceScore = 0.70;
            reasoning = "Standard approval request within normal parameters.";
        }

        log.info("AI Recommendation: {} (Confidence: {})", recommendation, confidenceScore);

        return AiRecommendationResponse.builder()
            .recommendation(recommendation)
            .confidenceScore(confidenceScore)
            .reasoning(reasoning)
            .build();
    }

    /**
     * Call Python AI Service for recommendation
     * TASK 11: Updated to call Python AI Service (port 8084)
     * Falls back to rule-based logic if service is unavailable
     */
    private AiRecommendationResponse callAiService(Approval approval) {
        try {
            log.info("Calling Python AI Service at: {}/api/ai/recommend-approval", aiServiceUrl);

            WebClient webClient = webClientBuilder.baseUrl(aiServiceUrl).build();

            AiRecommendationResponse response = webClient.post()
                .uri("/api/ai/recommend-approval")
                .bodyValue(approval)
                .retrieve()
                .bodyToMono(AiRecommendationResponse.class)
                .block();

            log.info("Python AI Service response: {} (confidence: {})",
                response.getRecommendation(), response.getConfidenceScore());

            return response;

        } catch (Exception e) {
            log.error("Error calling Python AI Service: {}. Falling back to rule-based recommendation.",
                e.getMessage());
            // Fallback to rule-based recommendation
            return generateRuleBasedRecommendation(approval);
        }
    }
}

