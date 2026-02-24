package com.tekion.recon.approval.repository;

import com.tekion.recon.approval.config.TestConfig;
import com.tekion.recon.approval.model.Approval;
import com.tekion.recon.shared.enums.ApprovalStatus;
import com.tekion.recon.shared.enums.ApprovalType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(excludeAutoConfiguration = KafkaAutoConfiguration.class)
@ActiveProfiles("test")
@Import(TestConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class ApprovalRepositoryTest {
    
    @Autowired
    private ApprovalRepository approvalRepository;
    
    @BeforeEach
    void setUp() {
        approvalRepository.deleteAll();
    }
    
    @Test
    void testFindByStatus() {
        // Arrange
        Approval approval1 = createTestApproval(1L, "VIN1", ApprovalStatus.PENDING);
        Approval approval2 = createTestApproval(2L, "VIN2", ApprovalStatus.PENDING);
        Approval approval3 = createTestApproval(3L, "VIN3", ApprovalStatus.APPROVED);
        
        approvalRepository.saveAll(Arrays.asList(approval1, approval2, approval3));
        
        // Act
        List<Approval> result = approvalRepository.findByStatus(ApprovalStatus.PENDING);
        
        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(a -> a.getStatus() == ApprovalStatus.PENDING));
    }
    
    @Test
    void testFindByVehicleId() {
        // Arrange
        Approval approval1 = createTestApproval(1L, "VIN1", ApprovalStatus.PENDING);
        Approval approval2 = createTestApproval(1L, "VIN1", ApprovalStatus.APPROVED);
        Approval approval3 = createTestApproval(2L, "VIN2", ApprovalStatus.PENDING);
        
        approvalRepository.saveAll(Arrays.asList(approval1, approval2, approval3));
        
        // Act
        List<Approval> result = approvalRepository.findByVehicleId(1L);
        
        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(a -> a.getVehicleId().equals(1L)));
    }
    
    @Test
    void testFindPendingApprovals() {
        // Arrange
        Approval approval1 = createTestApproval(1L, "VIN1", ApprovalStatus.PENDING);
        Approval approval2 = createTestApproval(2L, "VIN2", ApprovalStatus.PENDING);
        Approval approval3 = createTestApproval(3L, "VIN3", ApprovalStatus.APPROVED);
        Approval approval4 = createTestApproval(4L, "VIN4", ApprovalStatus.REJECTED);
        
        approvalRepository.saveAll(Arrays.asList(approval1, approval2, approval3, approval4));
        
        // Act
        List<Approval> result = approvalRepository.findPendingApprovals();
        
        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(a -> a.getStatus() == ApprovalStatus.PENDING));
    }
    
    @Test
    void testFindByRequestedByUserId() {
        // Arrange
        Approval approval1 = createTestApproval(1L, "VIN1", ApprovalStatus.PENDING);
        approval1.setRequestedByUserId(10L);
        Approval approval2 = createTestApproval(2L, "VIN2", ApprovalStatus.APPROVED);
        approval2.setRequestedByUserId(10L);
        Approval approval3 = createTestApproval(3L, "VIN3", ApprovalStatus.PENDING);
        approval3.setRequestedByUserId(20L);
        
        approvalRepository.saveAll(Arrays.asList(approval1, approval2, approval3));
        
        // Act
        List<Approval> result = approvalRepository.findByRequestedByUserId(10L);
        
        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(a -> a.getRequestedByUserId().equals(10L)));
    }
    
    private Approval createTestApproval(Long vehicleId, String vin, ApprovalStatus status) {
        return Approval.builder()
            .vehicleId(vehicleId)
            .vin(vin)
            .type(ApprovalType.REPAIR_ESTIMATE)
            .title("Test Approval")
            .description("Test description")
            .requestedAmount(1000.0)
            .status(status)
            .requestedByUserId(1L)
            .requestedByUsername("tech1")
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
    }
}

