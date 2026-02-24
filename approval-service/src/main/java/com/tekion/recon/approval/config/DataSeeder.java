package com.tekion.recon.approval.config;

import com.tekion.recon.approval.model.Approval;
import com.tekion.recon.approval.model.User;
import com.tekion.recon.approval.repository.ApprovalRepository;
import com.tekion.recon.approval.repository.UserRepository;
import com.tekion.recon.shared.enums.ApprovalStatus;
import com.tekion.recon.shared.enums.ApprovalType;
import com.tekion.recon.shared.enums.UserRole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Data seeder for Approval Service
 * Seeds sample users and approvals for testing
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ApprovalRepository approvalRepository;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            log.info("Seeding database with sample data...");
            seedUsers();
            seedApprovals();
            log.info("Database seeding completed!");
        } else {
            log.info("Database already contains data. Skipping seeding.");
        }
    }

    private void seedUsers() {
        // Check if users already exist (they might be created by auth-service)
        if (userRepository.findByUsername("manager").isPresent()) {
            log.info("Users already exist. Skipping user seeding.");
            return;
        }

        User manager = User.builder()
            .username("manager")
            .fullName("John Manager")
            .email("manager@tekion.com")
            .role(UserRole.RECON_MANAGER)
            .isActive(true)
            .build();

        User technician = User.builder()
            .username("technician")
            .fullName("Mike Technician")
            .email("technician@tekion.com")
            .role(UserRole.TECHNICIAN)
            .isActive(true)
            .build();

        User admin = User.builder()
            .username("admin")
            .fullName("Admin User")
            .email("admin@tekion.com")
            .role(UserRole.ADMIN)
            .isActive(true)
            .build();

        userRepository.save(manager);
        userRepository.save(technician);
        userRepository.save(admin);

        log.info("Created 3 sample users");
    }

    private void seedApprovals() {
        LocalDateTime now = LocalDateTime.now();

        // Pending approvals
        createApproval(1L, "1HGBH41JXMN109186", ApprovalType.REPAIR_ESTIMATE,
            "Budget Override for Major Repairs", "Engine replacement required",
            6500.0, ApprovalStatus.PENDING, 2L, "technician", null, null, null, null,
            "REJECT", 0.85, "Budget override amount exceeds $5000 threshold. Requires senior management review.");

        createApproval(2L, "2HGFG12878H542890", ApprovalType.REPAIR_ESTIMATE,
            "High Repair Cost Approval", "Transmission repair needed",
            3500.0, ApprovalStatus.PENDING, 2L, "technician", null, null, null, null,
            "REJECT", 0.75, "Repair cost exceeds $3000. Consider selling vehicle as-is or getting second opinion.");

        createApproval(3L, "3VWFE21C04M000001", ApprovalType.VENDOR_SELECTION, 
            "Vendor Selection for Paint Job", "Select vendor for paint work", 
            800.0, ApprovalStatus.PENDING, 2L, "technician", null, null, null, null,
            "APPROVE", 0.90, "Low-value vendor selection. Standard approval recommended.");

        // Approved approvals
        createApproval(4L, "4T1BF1FK5CU123456", ApprovalType.PRICE_ADJUSTMENT, 
            "Price Adjustment for Quick Sale", "Reduce price by $300", 
            300.0, ApprovalStatus.APPROVED, 2L, "technician", 1L, "manager", now.minusDays(1), "Approved for quick sale",
            "APPROVE", 0.95, "Minor price adjustment within acceptable range.");

        createApproval(5L, "5YJSA1E14HF123456", ApprovalType.VENDOR_SELECTION, 
            "Vendor Selection for Detailing", "Select detailing vendor", 
            500.0, ApprovalStatus.APPROVED, 2L, "technician", 1L, "manager", now.minusDays(2), "Standard approval",
            "APPROVE", 0.90, "Low-value vendor selection. Standard approval recommended.");

        // Rejected approvals
        createApproval(6L, "1FTFW1ET5DFC10312", ApprovalType.REPAIR_ESTIMATE,
            "Budget Override for Extensive Repairs", "Multiple major repairs needed",
            8000.0, ApprovalStatus.REJECTED, 2L, "technician", 1L, "manager", now.minusDays(3), "Cost too high, recommend selling as-is",
            "REJECT", 0.85, "Budget override amount exceeds $5000 threshold. Requires senior management review.");

        log.info("Created 6 sample approvals");
    }

    private void createApproval(
        Long vehicleId, String vin, ApprovalType type, String title, String description,
        Double requestedAmount, ApprovalStatus status, Long requestedByUserId, String requestedByUsername,
        Long approvedByUserId, String approvedByUsername, LocalDateTime decidedAt, String decisionNotes,
        String aiRecommendation, Double aiConfidenceScore, String aiReasoning
    ) {
        Approval approval = Approval.builder()
            .vehicleId(vehicleId)
            .vin(vin)
            .type(type)
            .title(title)
            .description(description)
            .requestedAmount(requestedAmount)
            .status(status)
            .requestedByUserId(requestedByUserId)
            .requestedByUsername(requestedByUsername)
            .approvedByUserId(approvedByUserId)
            .approvedByUsername(approvedByUsername)
            .decidedAt(decidedAt)
            .decisionNotes(decisionNotes)
            .aiRecommendation(aiRecommendation)
            .aiConfidenceScore(aiConfidenceScore)
            .aiReasoning(aiReasoning)
            .build();

        approvalRepository.save(approval);
    }
}

