package com.tekion.recon.approval.repository;

import com.tekion.recon.approval.model.Approval;
import com.tekion.recon.shared.enums.ApprovalStatus;
import com.tekion.recon.shared.enums.ApprovalType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Approval entity
 */
@Repository
public interface ApprovalRepository extends JpaRepository<Approval, Long> {

    /**
     * Find approvals by vehicle ID
     */
    List<Approval> findByVehicleId(Long vehicleId);

    /**
     * Find approvals by VIN
     */
    List<Approval> findByVin(String vin);

    /**
     * Find approvals by status
     */
    List<Approval> findByStatus(ApprovalStatus status);

    /**
     * Find approvals by type
     */
    List<Approval> findByType(ApprovalType type);

    /**
     * Find approvals requested by user
     */
    List<Approval> findByRequestedByUserId(Long userId);

    /**
     * Find approvals approved by user
     */
    List<Approval> findByApprovedByUserId(Long userId);

    /**
     * Find pending approvals
     */
    @Query("SELECT a FROM Approval a WHERE a.status = 'PENDING' ORDER BY a.createdAt ASC")
    List<Approval> findPendingApprovals();

    /**
     * Find high-value pending approvals (amount > threshold)
     */
    @Query("SELECT a FROM Approval a WHERE a.status = 'PENDING' AND a.requestedAmount > :threshold ORDER BY a.requestedAmount DESC")
    List<Approval> findHighValuePendingApprovals(Double threshold);

    /**
     * Count approvals by status
     */
    Long countByStatus(ApprovalStatus status);

    /**
     * Count approvals by vehicle ID
     */
    Long countByVehicleId(Long vehicleId);
}

