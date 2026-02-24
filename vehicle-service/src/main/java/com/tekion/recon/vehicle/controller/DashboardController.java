package com.tekion.recon.vehicle.controller;

import com.tekion.recon.vehicle.dto.DashboardResponse;
import com.tekion.recon.vehicle.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Dashboard operations
 * Follows SOLID principles:
 * - Single Responsibility: Only handles HTTP requests/responses
 * - Dependency Inversion: Depends on service abstraction, not repositories
 * - Open/Closed: Can be extended without modification
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Slf4j
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Get dashboard metrics
     * @return Dashboard response with all metrics
     */
    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard() {
        log.info("GET /api/dashboard - Fetching dashboard metrics");
        return ResponseEntity.ok().body(dashboardService.getDashboardMetrics());
    }
}

