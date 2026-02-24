package com.tekion.recon.vehicle.service;

import com.tekion.recon.shared.enums.StageType;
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
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BottleneckDetectionServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private BottleneckDetectionService bottleneckDetectionService;

    private Vehicle createVehicle(String vin, StageType stage, int daysInStage) {
        return Vehicle.builder()
            .vin(vin)
            .make("Honda")
            .model("Accord")
            .year(2022)
            .currentStage(stage)
            .stageEnteredAt(LocalDateTime.now().minusDays(daysInStage))
            .purchaseDate(LocalDate.now().minusDays(10))
            .isFrontlineReady(false)
            .build();
    }

    @Test
    void testDetectBottlenecks_WithBottlenecks() {
        // Arrange - Create vehicles exceeding SLA
        Vehicle v1 = createVehicle("VIN1", StageType.ACQUISITION, 2); // SLA: 1 day, exceeds
        Vehicle v2 = createVehicle("VIN2", StageType.INTERNAL_WORK, 5); // SLA: 3 days, exceeds
        Vehicle v3 = createVehicle("VIN3", StageType.VENDOR_WORK, 1); // SLA: 4 days, within
        
        when(vehicleRepository.findByIsFrontlineReady(false))
            .thenReturn(Arrays.asList(v1, v2, v3));

        // Act
        List<Vehicle> bottlenecks = bottleneckDetectionService.detectBottlenecks();

        // Assert
        assertEquals(2, bottlenecks.size());
        assertTrue(bottlenecks.contains(v1));
        assertTrue(bottlenecks.contains(v2));
        assertFalse(bottlenecks.contains(v3));
        verify(vehicleRepository, times(1)).findByIsFrontlineReady(false);
    }

    @Test
    void testDetectBottlenecks_NoBottlenecks() {
        // Arrange - All vehicles within SLA
        Vehicle v1 = createVehicle("VIN1", StageType.ACQUISITION, 0);
        Vehicle v2 = createVehicle("VIN2", StageType.INTERNAL_WORK, 2);
        
        when(vehicleRepository.findByIsFrontlineReady(false))
            .thenReturn(Arrays.asList(v1, v2));

        // Act
        List<Vehicle> bottlenecks = bottleneckDetectionService.detectBottlenecks();

        // Assert
        assertEquals(0, bottlenecks.size());
    }

    @Test
    void testIsBottleneck_ExceedsSLA() {
        // Arrange
        Vehicle vehicle = createVehicle("VIN1", StageType.ACQUISITION, 2); // SLA: 1 day

        // Act
        boolean isBottleneck = bottleneckDetectionService.isBottleneck(vehicle);

        // Assert
        assertTrue(isBottleneck);
    }

    @Test
    void testIsBottleneck_WithinSLA() {
        // Arrange
        Vehicle vehicle = createVehicle("VIN1", StageType.INTERNAL_WORK, 2); // SLA: 3 days

        // Act
        boolean isBottleneck = bottleneckDetectionService.isBottleneck(vehicle);

        // Assert
        assertFalse(isBottleneck);
    }

    @Test
    void testIsBottleneck_SoldVehicle() {
        // Arrange
        Vehicle vehicle = createVehicle("VIN1", StageType.SOLD, 10);

        // Act
        boolean isBottleneck = bottleneckDetectionService.isBottleneck(vehicle);

        // Assert
        assertFalse(isBottleneck);
    }

    @Test
    void testGetBottlenecksByStage() {
        // Arrange
        Vehicle v1 = createVehicle("VIN1", StageType.ACQUISITION, 2);
        Vehicle v2 = createVehicle("VIN2", StageType.ACQUISITION, 3);
        Vehicle v3 = createVehicle("VIN3", StageType.INTERNAL_WORK, 5);
        Vehicle v4 = createVehicle("VIN4", StageType.VENDOR_WORK, 1); // Within SLA
        
        when(vehicleRepository.findByIsFrontlineReady(false))
            .thenReturn(Arrays.asList(v1, v2, v3, v4));

        // Act
        Map<StageType, Long> bottlenecksByStage = bottleneckDetectionService.getBottlenecksByStage();

        // Assert
        assertEquals(2, bottlenecksByStage.size());
        assertEquals(2L, bottlenecksByStage.get(StageType.ACQUISITION));
        assertEquals(1L, bottlenecksByStage.get(StageType.INTERNAL_WORK));
        assertNull(bottlenecksByStage.get(StageType.VENDOR_WORK));
    }
}

