package com.tekion.recon.approval.controller;

import com.tekion.recon.approval.dto.ApprovalDecisionRequest;
import com.tekion.recon.approval.dto.ApprovalRequest;
import com.tekion.recon.approval.dto.ApprovalResponse;
import com.tekion.recon.approval.service.ApprovalService;
import com.tekion.recon.shared.enums.ApprovalStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Approval operations
 * Follows SOLID principles:
 * - Single Responsibility: Only handles HTTP requests/responses
 * - Dependency Inversion: Depends on ApprovalService interface, not implementation
 */
@RestController
@RequestMapping("/api/approvals")
@RequiredArgsConstructor
@Slf4j
public class ApprovalController {

    private final ApprovalService approvalService;

    /**
     * Create a new approval request
     * POST /api/approvals
     */
    @PostMapping
    public ResponseEntity<ApprovalResponse> createApproval(@Valid @RequestBody ApprovalRequest request) {
        log.info("POST /api/approvals - Creating approval request for vehicle ID: {}", request.getVehicleId());
        return ResponseEntity.ok().body(approvalService.createApproval(request));
    }

    /**
     * Get all approvals
     * GET /api/approvals
     */
    @GetMapping
    public ResponseEntity<List<ApprovalResponse>> getAllApprovals() {
        log.info("GET /api/approvals - Fetching all approvals");
        return ResponseEntity.ok().body(approvalService.getAllApprovals());
    }

    /**
     * Get approval by ID
     * GET /api/approvals/{approvalId}
     */
    @GetMapping("/{approvalId}")
    public ResponseEntity<ApprovalResponse> getApprovalById(@PathVariable Long approvalId) {
        log.info("GET /api/approvals/{} - Fetching approval by ID", approvalId);
        return ResponseEntity.ok().body(approvalService.getApprovalById(approvalId));
    }

    /**
     * Get approvals by vehicle ID
     * GET /api/approvals/vehicle/{vehicleId}
     */
    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<List<ApprovalResponse>> getApprovalsByVehicleId(@PathVariable Long vehicleId) {
        log.info("GET /api/approvals/vehicle/{} - Fetching approvals by vehicle ID", vehicleId);
        return ResponseEntity.ok().body(approvalService.getApprovalsByVehicleId(vehicleId));
    }

    /**
     * Get approvals by status
     * GET /api/approvals/status/{status}
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ApprovalResponse>> getApprovalsByStatus(@PathVariable ApprovalStatus status) {
        log.info("GET /api/approvals/status/{} - Fetching approvals by status", status);
        return ResponseEntity.ok().body(approvalService.getApprovalsByStatus(status));
    }

    /**
     * Get pending approvals
     * GET /api/approvals/pending
     */
    @GetMapping("/pending")
    public ResponseEntity<List<ApprovalResponse>> getPendingApprovals() {
        log.info("GET /api/approvals/pending - Fetching pending approvals");
        return ResponseEntity.ok().body(approvalService.getPendingApprovals());
    }

    /**
     * Make approval decision (approve or reject)
     * PUT /api/approvals/{approvalId}/decide
     */
    @PutMapping("/{approvalId}/decide")
    public ResponseEntity<ApprovalResponse> makeDecision(
        @PathVariable Long approvalId,
        @Valid @RequestBody ApprovalDecisionRequest request
    ) {
        log.info("PUT /api/approvals/{}/decide - Making decision: {}", approvalId, request.getDecision());
        return ResponseEntity.ok().body(
            approvalService.makeDecision(
                approvalId,
                request.getDecision(),
                request.getDecisionNotes(),
                request.getApprovedByUserId()
            )
        );
    }
}

