package com.tekion.recon.vehicle.service;

import com.tekion.recon.shared.enums.StageType;
import com.tekion.recon.vehicle.dto.DashboardResponse;
import com.tekion.recon.vehicle.model.Vehicle;
import com.tekion.recon.vehicle.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private BottleneckDetectionService bottleneckDetectionService;

    @InjectMocks
    private DashboardService dashboardService;

    private Vehicle createVehicle(String vin, StageType stage) {
        return Vehicle.builder()
            .vin(vin)
            .make("Honda")
            .model("Accord")
            .year(2022)
            .currentStage(stage)
            .stageEnteredAt(LocalDateTime.now())
            .purchaseDate(LocalDate.now().minusDays(5))
            .isFrontlineReady(false)
            .build();
    }

    @Test
    void testGetDashboardMetrics_WithVehicles() {
        // Arrange
        List<Vehicle> vehicles = Arrays.asList(
            createVehicle("VIN1", StageType.ACQUISITION),
            createVehicle("VIN2", StageType.INTERNAL_WORK),
            createVehicle("VIN3", StageType.VENDOR_WORK)
        );

        List<Vehicle> bottlenecks = Arrays.asList(
            createVehicle("VIN1", StageType.ACQUISITION)
        );

        when(vehicleRepository.findByIsFrontlineReady(false)).thenReturn(vehicles);
        when(bottleneckDetectionService.detectBottlenecks()).thenReturn(bottlenecks);
        when(vehicleRepository.calculateAverageDaysInRecon()).thenReturn(5.5);
        when(vehicleRepository.countByStage(any(StageType.class))).thenReturn(1L);

        // Act
        DashboardResponse metrics = dashboardService.getDashboardMetrics();

        // Assert
        assertNotNull(metrics);
        assertEquals(3L, metrics.getTotalVehicles());
        assertEquals(1L, metrics.getBottlenecks());
        assertEquals(5.5, metrics.getAvgDaysInRecon());
        verify(vehicleRepository, times(1)).findByIsFrontlineReady(false);
        verify(bottleneckDetectionService, times(1)).detectBottlenecks();
        verify(vehicleRepository, times(1)).calculateAverageDaysInRecon();
    }

    @Test
    void testGetDashboardMetrics_NoVehicles() {
        // Arrange
        when(vehicleRepository.findByIsFrontlineReady(false)).thenReturn(Collections.emptyList());
        when(bottleneckDetectionService.detectBottlenecks()).thenReturn(Collections.emptyList());
        when(vehicleRepository.calculateAverageDaysInRecon()).thenReturn(null);
        when(vehicleRepository.countByStage(any(StageType.class))).thenReturn(0L);

        // Act
        DashboardResponse metrics = dashboardService.getDashboardMetrics();

        // Assert
        assertNotNull(metrics);
        assertEquals(0L, metrics.getTotalVehicles());
        assertEquals(0L, metrics.getBottlenecks());
        assertEquals(0.0, metrics.getAvgDaysInRecon());
    }

    @Test
    void testGetDashboardMetrics_WithNullAverage() {
        // Arrange
        List<Vehicle> vehicles = Arrays.asList(createVehicle("VIN1", StageType.ACQUISITION));

        when(vehicleRepository.findByIsFrontlineReady(false)).thenReturn(vehicles);
        when(bottleneckDetectionService.detectBottlenecks()).thenReturn(Collections.emptyList());
        when(vehicleRepository.calculateAverageDaysInRecon()).thenReturn(null);
        when(vehicleRepository.countByStage(any(StageType.class))).thenReturn(1L);

        // Act
        DashboardResponse metrics = dashboardService.getDashboardMetrics();

        // Assert
        assertNotNull(metrics);
        assertEquals(1L, metrics.getTotalVehicles());
        assertEquals(0.0, metrics.getAvgDaysInRecon());
    }
}

