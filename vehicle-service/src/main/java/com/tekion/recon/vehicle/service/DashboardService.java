package com.tekion.recon.vehicle.service;

import com.tekion.recon.shared.enums.StageType;
import com.tekion.recon.vehicle.dto.DashboardResponse;
import com.tekion.recon.vehicle.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Service for dashboard operations
 * Follows Single Responsibility Principle - handles only dashboard business logic
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardService {

    private final VehicleRepository vehicleRepository;
    private final BottleneckDetectionService bottleneckDetectionService;

    /**
     * Get dashboard metrics
     * @return DashboardResponse with all metrics
     */
    public DashboardResponse getDashboardMetrics() {
        log.debug("Fetching dashboard metrics");

        long totalVehicles = calculateTotalVehicles();
        long pendingApprovals = calculatePendingApprovals();
        long bottlenecks = calculateBottlenecks();
        Double avgDaysInRecon = calculateAverageDaysInRecon();
        Map<String, Long> vehiclesByStage = calculateVehiclesByStage();

        return DashboardResponse.builder()
            .totalVehicles(totalVehicles)
            .pendingApprovals(pendingApprovals)
            .bottlenecks(bottlenecks)
            .avgDaysInRecon(avgDaysInRecon)
            .vehiclesByStage(vehiclesByStage)
            .build();
    }

    /**
     * Calculate total vehicles in recon
     */
    private long calculateTotalVehicles() {
        return vehicleRepository.findByIsFrontlineReady(false).size();
    }

    /**
     * Calculate pending approvals
     * TODO: Will be implemented when Approval Service is integrated
     */
    private long calculatePendingApprovals() {
        return 0L;
    }

    /**
     * Calculate bottlenecks
     */
    private long calculateBottlenecks() {
        return bottleneckDetectionService.detectBottlenecks().size();
    }

    /**
     * Calculate average days in recon
     */
    private Double calculateAverageDaysInRecon() {
        Double average = vehicleRepository.calculateAverageDaysInRecon();
        return average != null ? average : 0.0;
    }

    /**
     * Calculate vehicles grouped by stage
     */
    private Map<String, Long> calculateVehiclesByStage() {
        Map<String, Long> vehiclesByStage = new HashMap<>();
        
        for (StageType stage : StageType.values()) {
            if (stage != StageType.SOLD) {
                Long count = vehicleRepository.countByStage(stage);
                vehiclesByStage.put(stage.name(), count);
            }
        }
        
        return vehiclesByStage;
    }
}

