package com.tekion.recon.vehicle.service;

import com.tekion.recon.shared.enums.StageType;
import com.tekion.recon.vehicle.model.BlockerType;
import com.tekion.recon.vehicle.model.Vehicle;
import com.tekion.recon.vehicle.repository.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EtaPredictionServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @InjectMocks
    private EtaPredictionService etaPredictionService;

    private Vehicle createVehicle(StageType stage, BlockerType blockerType) {
        return Vehicle.builder()
            .vin("VIN123")
            .make("Honda")
            .model("Accord")
            .year(2022)
            .currentStage(stage)
            .blockerType(blockerType)
            .stageEnteredAt(LocalDateTime.now())
            .purchaseDate(LocalDate.now().minusDays(5))
            .isFrontlineReady(false)
            .build();
    }

    @Test
    void testPredictCompletionDate_AcquisitionStage_NoBlocker() {
        // Arrange
        Vehicle vehicle = createVehicle(StageType.ACQUISITION, BlockerType.NONE);

        // Act
        LocalDate eta = etaPredictionService.predictCompletionDate(vehicle);

        // Assert
        // ACQUISITION (0.5) + INTERNAL_WORK (2.0) + VENDOR_WORK (3.0) + APPROVAL_PENDING (1.0) + READY_FOR_SALE (0.5) = 7.0 days
        LocalDate expected = LocalDate.now().plusDays(7);
        assertEquals(expected, eta);
    }

    @Test
    void testPredictCompletionDate_InternalWorkStage_NoBlocker() {
        // Arrange
        Vehicle vehicle = createVehicle(StageType.INTERNAL_WORK, BlockerType.NONE);

        // Act
        LocalDate eta = etaPredictionService.predictCompletionDate(vehicle);

        // Assert
        // INTERNAL_WORK (2.0) + VENDOR_WORK (3.0) + APPROVAL_PENDING (1.0) + READY_FOR_SALE (0.5) = 6.5 days -> ceil = 7
        LocalDate expected = LocalDate.now().plusDays(7);
        assertEquals(expected, eta);
    }

    @Test
    void testPredictCompletionDate_WithPartsHoldBlocker() {
        // Arrange
        Vehicle vehicle = createVehicle(StageType.INTERNAL_WORK, BlockerType.PARTS_HOLD);

        // Act
        LocalDate eta = etaPredictionService.predictCompletionDate(vehicle);

        // Assert
        // 6.5 days + 2.0 days (PARTS_HOLD) = 8.5 days -> ceil = 9
        LocalDate expected = LocalDate.now().plusDays(9);
        assertEquals(expected, eta);
    }

    @Test
    void testPredictCompletionDate_WithVendorDelayBlocker() {
        // Arrange
        Vehicle vehicle = createVehicle(StageType.VENDOR_WORK, BlockerType.VENDOR_DELAY);

        // Act
        LocalDate eta = etaPredictionService.predictCompletionDate(vehicle);

        // Assert
        // VENDOR_WORK (3.0) + APPROVAL_PENDING (1.0) + READY_FOR_SALE (0.5) = 4.5 days
        // + 3.0 days (VENDOR_DELAY) = 7.5 days -> ceil = 8
        LocalDate expected = LocalDate.now().plusDays(8);
        assertEquals(expected, eta);
    }

    @Test
    void testPredictCompletionDate_WithApprovalPendingBlocker() {
        // Arrange
        Vehicle vehicle = createVehicle(StageType.APPROVAL_PENDING, BlockerType.APPROVAL_PENDING);

        // Act
        LocalDate eta = etaPredictionService.predictCompletionDate(vehicle);

        // Assert
        // APPROVAL_PENDING (1.0) + READY_FOR_SALE (0.5) = 1.5 days
        // + 1.0 day (APPROVAL_PENDING blocker) = 2.5 days -> ceil = 3
        LocalDate expected = LocalDate.now().plusDays(3);
        assertEquals(expected, eta);
    }

    @Test
    void testPredictCompletionDate_WithTechnicianUnavailableBlocker() {
        // Arrange
        Vehicle vehicle = createVehicle(StageType.INTERNAL_WORK, BlockerType.TECHNICIAN_UNAVAILABLE);

        // Act
        LocalDate eta = etaPredictionService.predictCompletionDate(vehicle);

        // Assert
        // 6.5 days + 1.5 days (TECHNICIAN_UNAVAILABLE) = 8.0 days
        LocalDate expected = LocalDate.now().plusDays(8);
        assertEquals(expected, eta);
    }

    @Test
    void testPredictCompletionDate_WithBudgetExceededBlocker() {
        // Arrange
        Vehicle vehicle = createVehicle(StageType.VENDOR_WORK, BlockerType.BUDGET_EXCEEDED);

        // Act
        LocalDate eta = etaPredictionService.predictCompletionDate(vehicle);

        // Assert
        // 4.5 days + 2.5 days (BUDGET_EXCEEDED) = 7.0 days
        LocalDate expected = LocalDate.now().plusDays(7);
        assertEquals(expected, eta);
    }

    @Test
    void testPredictCompletionDate_SoldVehicle() {
        // Arrange
        Vehicle vehicle = createVehicle(StageType.SOLD, BlockerType.NONE);

        // Act
        LocalDate eta = etaPredictionService.predictCompletionDate(vehicle);

        // Assert
        assertEquals(LocalDate.now(), eta);
    }

    @Test
    void testPredictCompletionDate_ReadyForSaleStage() {
        // Arrange
        Vehicle vehicle = createVehicle(StageType.READY_FOR_SALE, BlockerType.NONE);

        // Act
        LocalDate eta = etaPredictionService.predictCompletionDate(vehicle);

        // Assert
        // READY_FOR_SALE (0.5) = 0.5 days -> ceil = 1
        LocalDate expected = LocalDate.now().plusDays(1);
        assertEquals(expected, eta);
    }
}

