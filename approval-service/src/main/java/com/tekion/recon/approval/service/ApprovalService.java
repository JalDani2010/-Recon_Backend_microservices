package com.tekion.recon.approval.service;

import com.tekion.recon.approval.dto.AiRecommendationResponse;
import com.tekion.recon.approval.dto.ApprovalRequest;
import com.tekion.recon.approval.dto.ApprovalResponse;
import com.tekion.recon.approval.kafka.ApprovalEventProducer;
import com.tekion.recon.approval.model.Approval;
import com.tekion.recon.approval.model.User;
import com.tekion.recon.approval.repository.ApprovalRepository;
import com.tekion.recon.shared.enums.ApprovalStatus;
import com.tekion.recon.shared.events.ApprovalDecidedEvent;
import com.tekion.recon.shared.events.ApprovalRequestedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for approval operations
 * Follows Single Responsibility Principle - handles only approval business logic
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ApprovalService {

    private final ApprovalRepository approvalRepository;
    private final UserService userService;
    private final AiRecommendationService aiRecommendationService;
    private final ApprovalEventProducer approvalEventProducer;

    /**
     * Create a new approval request
     */
    @Transactional
    public ApprovalResponse createApproval(ApprovalRequest request) {
        log.info("Creating approval request for vehicle ID: {}", request.getVehicleId());

        User requestedBy = userService.getUserById(request.getRequestedByUserId());

        Approval approval = Approval.builder()
            .vehicleId(request.getVehicleId())
            .vin(request.getVin())
            .type(request.getType())
            .title(request.getTitle())
            .description(request.getDescription())
            .requestedAmount(request.getRequestedAmount())
            .status(ApprovalStatus.PENDING)
            .requestedByUserId(requestedBy.getId())
            .requestedByUsername(requestedBy.getUsername())
            .build();

        // Get AI recommendation
        AiRecommendationResponse aiRecommendation = aiRecommendationService.getRecommendation(approval);
        approval.setAiRecommendation(aiRecommendation.getRecommendation());
        approval.setAiConfidenceScore(aiRecommendation.getConfidenceScore());
        approval.setAiReasoning(aiRecommendation.getReasoning());

        Approval savedApproval = approvalRepository.save(approval);
        log.info("Approval created with ID: {}", savedApproval.getId());

        // Publish approval requested event
        publishApprovalRequestedEvent(savedApproval);

        return toApprovalResponse(savedApproval);
    }

    /**
     * Get all approvals
     */
    public List<ApprovalResponse> getAllApprovals() {
        log.debug("Fetching all approvals");
        return approvalRepository.findAll()
            .stream()
            .map(this::toApprovalResponse)
            .collect(Collectors.toList());
    }

    /**
     * Get approval by ID
     */
    public ApprovalResponse getApprovalById(Long approvalId) {
        log.debug("Fetching approval with ID: {}", approvalId);
        Approval approval = approvalRepository.findById(approvalId)
            .orElseThrow(() -> new RuntimeException("Approval not found with ID: " + approvalId));
        return toApprovalResponse(approval);
    }

    /**
     * Get approvals by vehicle ID
     */
    public List<ApprovalResponse> getApprovalsByVehicleId(Long vehicleId) {
        log.debug("Fetching approvals for vehicle ID: {}", vehicleId);
        return approvalRepository.findByVehicleId(vehicleId)
            .stream()
            .map(this::toApprovalResponse)
            .collect(Collectors.toList());
    }

    /**
     * Get approvals by status
     */
    public List<ApprovalResponse> getApprovalsByStatus(ApprovalStatus status) {
        log.debug("Fetching approvals with status: {}", status);
        return approvalRepository.findByStatus(status)
            .stream()
            .map(this::toApprovalResponse)
            .collect(Collectors.toList());
    }

    /**
     * Get pending approvals
     */
    public List<ApprovalResponse> getPendingApprovals() {
        log.debug("Fetching pending approvals");
        return approvalRepository.findPendingApprovals()
            .stream()
            .map(this::toApprovalResponse)
            .collect(Collectors.toList());
    }

    /**
     * Make approval decision (approve or reject)
     */
    @Transactional
    public ApprovalResponse makeDecision(Long approvalId, ApprovalStatus decision, String decisionNotes, Long approvedByUserId) {
        log.info("Making decision on approval {}: {}", approvalId, decision);

        if (decision != ApprovalStatus.APPROVED && decision != ApprovalStatus.REJECTED) {
            throw new IllegalArgumentException("Decision must be APPROVED or REJECTED");
        }

        Approval approval = approvalRepository.findById(approvalId)
            .orElseThrow(() -> new RuntimeException("Approval not found with ID: " + approvalId));

        if (approval.getStatus() != ApprovalStatus.PENDING) {
            throw new IllegalStateException("Approval is not in PENDING status");
        }

        User approvedBy = userService.getUserById(approvedByUserId);

        approval.setStatus(decision);
        approval.setDecidedAt(LocalDateTime.now());
        approval.setDecisionNotes(decisionNotes);
        approval.setApprovedByUserId(approvedBy.getId());
        approval.setApprovedByUsername(approvedBy.getUsername());

        Approval savedApproval = approvalRepository.save(approval);
        log.info("Approval {} decision: {}", approvalId, decision);

        // Publish approval decided event
        publishApprovalDecidedEvent(savedApproval);

        return toApprovalResponse(savedApproval);
    }

    /**
     * Publish approval requested event to Kafka
     */
    private void publishApprovalRequestedEvent(Approval approval) {
        ApprovalRequestedEvent event = ApprovalRequestedEvent.builder()
            .approvalId(approval.getId())
            .vehicleId(approval.getVehicleId())
            .vin(approval.getVin())
            .type(approval.getType())
            .amount(BigDecimal.valueOf(approval.getRequestedAmount()))
            .requestedBy(approval.getRequestedByUsername())
            .requestedAt(approval.getCreatedAt())
            .build();

        approvalEventProducer.publishApprovalRequested(event);
    }

    /**
     * Publish approval decided event to Kafka
     */
    private void publishApprovalDecidedEvent(Approval approval) {
        ApprovalDecidedEvent event = ApprovalDecidedEvent.builder()
            .approvalId(approval.getId())
            .vehicleId(approval.getVehicleId())
            .vin(approval.getVin())
            .decision(approval.getStatus())
            .decidedBy(approval.getApprovedByUsername())
            .decidedAt(approval.getDecidedAt())
            .build();

        approvalEventProducer.publishApprovalDecided(event);
    }

    /**
     * Convert Approval entity to ApprovalResponse DTO
     */
    private ApprovalResponse toApprovalResponse(Approval approval) {
        return ApprovalResponse.builder()
            .id(approval.getId())
            .vehicleId(approval.getVehicleId())
            .vin(approval.getVin())
            .type(approval.getType())
            .title(approval.getTitle())
            .description(approval.getDescription())
            .requestedAmount(approval.getRequestedAmount())
            .status(approval.getStatus())
            .requestedByUserId(approval.getRequestedByUserId())
            .requestedByUsername(approval.getRequestedByUsername())
            .approvedByUserId(approval.getApprovedByUserId())
            .approvedByUsername(approval.getApprovedByUsername())
            .decidedAt(approval.getDecidedAt())
            .decisionNotes(approval.getDecisionNotes())
            .aiRecommendation(approval.getAiRecommendation())
            .aiConfidenceScore(approval.getAiConfidenceScore())
            .aiReasoning(approval.getAiReasoning())
            .createdAt(approval.getCreatedAt())
            .updatedAt(approval.getUpdatedAt())
            .build();
    }
}

