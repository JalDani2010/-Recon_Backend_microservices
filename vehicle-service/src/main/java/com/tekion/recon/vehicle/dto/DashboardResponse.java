package com.tekion.recon.vehicle.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    private Long totalVehicles;
    private Long pendingApprovals;
    private Long bottlenecks;
    private Double avgDaysInRecon;
    private Map<String, Long> vehiclesByStage;
}

