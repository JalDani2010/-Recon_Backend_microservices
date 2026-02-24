package com.tekion.recon.approval.controller;

import com.tekion.recon.shared.enums.ApprovalStatus;
import com.tekion.recon.shared.enums.ApprovalType;
import com.tekion.recon.approval.dto.*;
import com.tekion.recon.approval.service.ApprovalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApprovalControllerTest {

    @Mock
    private ApprovalService approvalService;

    @InjectMocks
    private ApprovalController approvalController;

    private ApprovalResponse testApprovalResponse;

    @BeforeEach
    void setUp() {
        testApprovalResponse = ApprovalResponse.builder()
            .id(1L)
            .vehicleId(1L)
            .vin("1HGBH41JXMN109186")
            .type(ApprovalType.REPAIR_ESTIMATE)
            .title("Repair Estimate Approval")
            .description("Test description")
            .requestedAmount(5000.0)
            .status(ApprovalStatus.PENDING)
            .requestedByUserId(1L)
            .requestedByUsername("testuser")
            .createdAt(LocalDateTime.now())
            .build();
    }

    @Test
    void testGetAllApprovals() {
        List<ApprovalResponse> approvals = Arrays.asList(testApprovalResponse);
        when(approvalService.getAllApprovals()).thenReturn(approvals);

        ResponseEntity<List<ApprovalResponse>> response = approvalController.getAllApprovals();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(ApprovalType.REPAIR_ESTIMATE, response.getBody().get(0).getType());
        verify(approvalService).getAllApprovals();
    }

    @Test
    void testGetApprovalById() {
        when(approvalService.getApprovalById(1L)).thenReturn(testApprovalResponse);

        ResponseEntity<ApprovalResponse> response = approvalController.getApprovalById(1L);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals(ApprovalType.REPAIR_ESTIMATE, response.getBody().getType());
        verify(approvalService).getApprovalById(1L);
    }

    @Test
    void testCreateApproval() {
        ApprovalRequest request = ApprovalRequest.builder()
            .vehicleId(1L)
            .vin("1HGBH41JXMN109186")
            .type(ApprovalType.REPAIR_ESTIMATE)
            .title("Repair Estimate Approval")
            .description("Test description")
            .requestedAmount(5000.0)
            .requestedByUserId(1L)
            .build();

        ApprovalResponse createdApproval = ApprovalResponse.builder()
            .id(2L)
            .vehicleId(1L)
            .vin("1HGBH41JXMN109186")
            .type(ApprovalType.REPAIR_ESTIMATE)
            .title("Repair Estimate Approval")
            .status(ApprovalStatus.PENDING)
            .requestedAmount(5000.0)
            .build();

        when(approvalService.createApproval(any(ApprovalRequest.class))).thenReturn(createdApproval);

        ResponseEntity<ApprovalResponse> response = approvalController.createApproval(request);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(ApprovalType.REPAIR_ESTIMATE, response.getBody().getType());
        verify(approvalService).createApproval(any(ApprovalRequest.class));
    }

    @Test
    void testGetApprovalsByVehicleId() {
        List<ApprovalResponse> approvals = Arrays.asList(testApprovalResponse);
        when(approvalService.getApprovalsByVehicleId(1L)).thenReturn(approvals);

        ResponseEntity<List<ApprovalResponse>> response = approvalController.getApprovalsByVehicleId(1L);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(approvalService).getApprovalsByVehicleId(1L);
    }

    @Test
    void testGetApprovalsByStatus() {
        List<ApprovalResponse> approvals = Arrays.asList(testApprovalResponse);
        when(approvalService.getApprovalsByStatus(ApprovalStatus.PENDING)).thenReturn(approvals);

        ResponseEntity<List<ApprovalResponse>> response = approvalController.getApprovalsByStatus(ApprovalStatus.PENDING);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(ApprovalStatus.PENDING, response.getBody().get(0).getStatus());
        verify(approvalService).getApprovalsByStatus(ApprovalStatus.PENDING);
    }

    @Test
    void testGetPendingApprovals() {
        List<ApprovalResponse> approvals = Arrays.asList(testApprovalResponse);
        when(approvalService.getPendingApprovals()).thenReturn(approvals);

        ResponseEntity<List<ApprovalResponse>> response = approvalController.getPendingApprovals();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(ApprovalStatus.PENDING, response.getBody().get(0).getStatus());
        verify(approvalService).getPendingApprovals();
    }

    @Test
    void testMakeDecision_Approved() {
        ApprovalDecisionRequest request = ApprovalDecisionRequest.builder()
            .decision(ApprovalStatus.APPROVED)
            .decisionNotes("Approved by manager")
            .approvedByUserId(2L)
            .build();

        ApprovalResponse approvedResponse = ApprovalResponse.builder()
            .id(1L)
            .vehicleId(1L)
            .vin("1HGBH41JXMN109186")
            .type(ApprovalType.REPAIR_ESTIMATE)
            .title("Repair Estimate Approval")
            .status(ApprovalStatus.APPROVED)
            .requestedAmount(5000.0)
            .approvedByUserId(2L)
            .decisionNotes("Approved by manager")
            .build();

        when(approvalService.makeDecision(anyLong(), any(ApprovalStatus.class), anyString(), anyLong()))
            .thenReturn(approvedResponse);

        ResponseEntity<ApprovalResponse> response = approvalController.makeDecision(1L, request);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(ApprovalStatus.APPROVED, response.getBody().getStatus());
        assertEquals("Approved by manager", response.getBody().getDecisionNotes());
        verify(approvalService).makeDecision(1L, ApprovalStatus.APPROVED, "Approved by manager", 2L);
    }

    @Test
    void testMakeDecision_Rejected() {
        ApprovalDecisionRequest request = ApprovalDecisionRequest.builder()
            .decision(ApprovalStatus.REJECTED)
            .decisionNotes("Cost too high")
            .approvedByUserId(2L)
            .build();

        ApprovalResponse rejectedResponse = ApprovalResponse.builder()
            .id(1L)
            .vehicleId(1L)
            .vin("1HGBH41JXMN109186")
            .type(ApprovalType.REPAIR_ESTIMATE)
            .title("Repair Estimate Approval")
            .status(ApprovalStatus.REJECTED)
            .requestedAmount(5000.0)
            .approvedByUserId(2L)
            .decisionNotes("Cost too high")
            .build();

        when(approvalService.makeDecision(anyLong(), any(ApprovalStatus.class), anyString(), anyLong()))
            .thenReturn(rejectedResponse);

        ResponseEntity<ApprovalResponse> response = approvalController.makeDecision(1L, request);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(ApprovalStatus.REJECTED, response.getBody().getStatus());
        assertEquals("Cost too high", response.getBody().getDecisionNotes());
        verify(approvalService).makeDecision(1L, ApprovalStatus.REJECTED, "Cost too high", 2L);
    }
}
