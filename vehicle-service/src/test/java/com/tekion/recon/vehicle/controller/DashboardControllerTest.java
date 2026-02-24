package com.tekion.recon.vehicle.controller;

import com.tekion.recon.vehicle.dto.DashboardResponse;
import com.tekion.recon.vehicle.service.DashboardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardControllerTest {

    @Mock
    private DashboardService dashboardService;

    @InjectMocks
    private DashboardController dashboardController;

    private DashboardResponse testDashboardResponse;

    @BeforeEach
    void setUp() {
        testDashboardResponse = DashboardResponse.builder()
            .totalVehicles(10L)
            .pendingApprovals(3L)
            .bottlenecks(2L)
            .avgDaysInRecon(5.5)
            .build();
    }

    @Test
    void testGetDashboard() {
        when(dashboardService.getDashboardMetrics()).thenReturn(testDashboardResponse);

        ResponseEntity<DashboardResponse> response = dashboardController.getDashboard();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getTotalVehicles());
        assertEquals(5.5, response.getBody().getAvgDaysInRecon());
        verify(dashboardService).getDashboardMetrics();
    }
}

