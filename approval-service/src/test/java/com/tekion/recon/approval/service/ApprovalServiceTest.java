package com.tekion.recon.approval.service;

import com.tekion.recon.approval.dto.ApprovalRequest;
import com.tekion.recon.approval.dto.ApprovalResponse;
import com.tekion.recon.approval.kafka.ApprovalEventProducer;
import com.tekion.recon.approval.model.Approval;
import com.tekion.recon.approval.model.User;
import com.tekion.recon.approval.repository.ApprovalRepository;
import com.tekion.recon.approval.repository.UserRepository;
import com.tekion.recon.shared.enums.ApprovalStatus;
import com.tekion.recon.shared.enums.ApprovalType;
import com.tekion.recon.shared.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApprovalServiceTest {

    @Mock
    private ApprovalRepository approvalRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @Mock
    private AiRecommendationService aiRecommendationService;

    @Mock
    private ApprovalEventProducer approvalEventProducer;

    @InjectMocks
    private ApprovalService approvalService;

    private Approval testApproval;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
            .id(1L)
            .username("manager1")
            .fullName("Test Manager")
            .email("manager@test.com")
            .role(UserRole.RECON_MANAGER)
            .isActive(true)
            .build();

        testApproval = Approval.builder()
            .id(1L)
            .vehicleId(1L)
            .vin("1HGBH41JXMN109186")
            .type(ApprovalType.REPAIR_ESTIMATE)
            .title("Engine Repair")
            .description("Major engine repair required")
            .requestedAmount(2500.0)
            .status(ApprovalStatus.PENDING)
            .requestedByUserId(2L)
            .requestedByUsername("tech1")
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
    }

    @Test
    void testCreateApproval() {
        // Arrange
        ApprovalRequest request = ApprovalRequest.builder()
            .vehicleId(1L)
            .vin("1HGBH41JXMN109186")
            .type(ApprovalType.REPAIR_ESTIMATE)
            .title("Engine Repair")
            .description("Major engine repair required")
            .requestedAmount(2500.0)
            .requestedByUserId(1L)
            .build();

        com.tekion.recon.approval.dto.AiRecommendationResponse aiResponse =
            com.tekion.recon.approval.dto.AiRecommendationResponse.builder()
                .recommendation("APPROVE")
                .confidenceScore(0.85)
                .reasoning("Within budget")
                .build();

        when(userService.getUserById(1L)).thenReturn(testUser);
        when(aiRecommendationService.getRecommendation(any(Approval.class))).thenReturn(aiResponse);
        when(approvalRepository.save(any(Approval.class))).thenReturn(testApproval);

        // Act
        ApprovalResponse result = approvalService.createApproval(request);

        // Assert
        assertNotNull(result);
        assertEquals("Engine Repair", result.getTitle());
        assertEquals(ApprovalStatus.PENDING, result.getStatus());
        verify(approvalRepository, times(1)).save(any(Approval.class));
    }

    @Test
    void testGetApprovalById() {
        // Arrange
        when(approvalRepository.findById(1L)).thenReturn(Optional.of(testApproval));

        // Act
        ApprovalResponse result = approvalService.getApprovalById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Engine Repair", result.getTitle());
        verify(approvalRepository, times(1)).findById(1L);
    }

    @Test
    void testGetApprovalsByStatus() {
        // Arrange
        List<Approval> approvals = Arrays.asList(testApproval);
        when(approvalRepository.findByStatus(ApprovalStatus.PENDING)).thenReturn(approvals);

        // Act
        List<ApprovalResponse> result = approvalService.getApprovalsByStatus(ApprovalStatus.PENDING);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(ApprovalStatus.PENDING, result.get(0).getStatus());
        verify(approvalRepository, times(1)).findByStatus(ApprovalStatus.PENDING);
    }

    @Test
    void testMakeDecision() {
        // Arrange
        User approver = User.builder().id(2L).username("manager").build();
        when(approvalRepository.findById(1L)).thenReturn(Optional.of(testApproval));
        when(userService.getUserById(2L)).thenReturn(approver);
        when(approvalRepository.save(any(Approval.class))).thenReturn(testApproval);

        // Act
        ApprovalResponse result = approvalService.makeDecision(1L, ApprovalStatus.APPROVED, "Approved for repair", 2L);

        // Assert
        assertNotNull(result);
        verify(approvalRepository, times(1)).save(any(Approval.class));
    }

    @Test
    void testGetApprovalById_NotFound() {
        // Arrange
        when(approvalRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            approvalService.getApprovalById(999L);
        });
    }

    @Test
    void testGetPendingApprovals() {
        // Arrange
        List<Approval> approvals = Arrays.asList(testApproval);
        when(approvalRepository.findPendingApprovals()).thenReturn(approvals);

        // Act
        List<ApprovalResponse> result = approvalService.getPendingApprovals();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(ApprovalStatus.PENDING, result.get(0).getStatus());
        verify(approvalRepository, times(1)).findPendingApprovals();
    }

    @Test
    void testGetApprovalsByVehicleId() {
        // Arrange
        List<Approval> approvals = Arrays.asList(testApproval);
        when(approvalRepository.findByVehicleId(1L)).thenReturn(approvals);

        // Act
        List<ApprovalResponse> result = approvalService.getApprovalsByVehicleId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getVehicleId());
        verify(approvalRepository, times(1)).findByVehicleId(1L);
    }

    @Test
    void testGetAllApprovals() {
        // Arrange
        List<Approval> approvals = Arrays.asList(testApproval);
        when(approvalRepository.findAll()).thenReturn(approvals);

        // Act
        List<ApprovalResponse> result = approvalService.getAllApprovals();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(approvalRepository, times(1)).findAll();
    }

    @Test
    void testMakeDecision_Rejected() {
        // Arrange
        User approver = User.builder().id(2L).username("manager").build();
        when(approvalRepository.findById(1L)).thenReturn(Optional.of(testApproval));
        when(userService.getUserById(2L)).thenReturn(approver);
        when(approvalRepository.save(any(Approval.class))).thenReturn(testApproval);

        // Act
        ApprovalResponse result = approvalService.makeDecision(1L, ApprovalStatus.REJECTED, "Cost too high", 2L);

        // Assert
        assertNotNull(result);
        verify(approvalRepository, times(1)).save(any(Approval.class));
        verify(approvalEventProducer, times(1)).publishApprovalDecided(any());
    }

    @Test
    void testMakeDecision_ApprovalNotFound() {
        // Arrange
        when(approvalRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            approvalService.makeDecision(999L, ApprovalStatus.APPROVED, "Approved", 2L);
        });
        verify(approvalRepository, never()).save(any(Approval.class));
    }
}

