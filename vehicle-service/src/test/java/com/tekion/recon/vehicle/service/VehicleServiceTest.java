package com.tekion.recon.vehicle.service;

import com.tekion.recon.vehicle.model.BlockerType;
import com.tekion.recon.shared.enums.StageType;
import com.tekion.recon.vehicle.dto.UpdateCostRequest;
import com.tekion.recon.vehicle.dto.VehicleRequest;
import com.tekion.recon.vehicle.dto.VehicleResponse;
import com.tekion.recon.vehicle.kafka.VehicleEventProducer;
import com.tekion.recon.vehicle.model.User;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {
    
    @Mock
    private VehicleRepository vehicleRepository;
    
    @Mock
    private EtaPredictionService etaPredictionService;
    
    @Mock
    private VehicleEventProducer vehicleEventProducer;
    
    @InjectMocks
    private VehicleService vehicleService;
    
    private Vehicle testVehicle;
    
    @BeforeEach
    void setUp() {
        testVehicle = Vehicle.builder()
            .id(1L)
            .vin("1HGBH41JXMN109186")
            .make("Honda")
            .model("Accord")
            .year(2022)
            .currentStage(StageType.INTERNAL_WORK)
            .stageEnteredAt(LocalDateTime.now())
            .purchaseDate(LocalDate.now().minusDays(5))
            .isFrontlineReady(false)
            .blockerType(BlockerType.NONE)
            .estimatedCost(1200.0)
            .actualCost(0.0)
            .build();
    }
    
    @Test
    void testGetVehicleByVin_Success() {
        // Arrange
        when(vehicleRepository.findByVin("1HGBH41JXMN109186"))
            .thenReturn(Optional.of(testVehicle));
        
        // Act
        VehicleResponse result = vehicleService.getVehicleByVin("1HGBH41JXMN109186");
        
        // Assert
        assertNotNull(result);
        assertEquals("Honda", result.getMake());
        assertEquals("Accord", result.getModel());
        assertEquals(2022, result.getYear());
        verify(vehicleRepository, times(1)).findByVin("1HGBH41JXMN109186");
    }
    
    @Test
    void testGetVehicleByVin_NotFound() {
        // Arrange
        when(vehicleRepository.findByVin("INVALID_VIN"))
            .thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            vehicleService.getVehicleByVin("INVALID_VIN");
        });
    }
    
    @Test
    void testGetAllVehiclesInRecon() {
        // Arrange
        List<Vehicle> vehicles = Arrays.asList(testVehicle);
        when(vehicleRepository.findByIsFrontlineReady(false))
            .thenReturn(vehicles);
        
        // Act
        List<VehicleResponse> result = vehicleService.getAllVehiclesInRecon();
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Honda", result.get(0).getMake());
        verify(vehicleRepository, times(1)).findByIsFrontlineReady(false);
    }
    
    @Test
    void testGetVehiclesByStage() {
        // Arrange
        List<Vehicle> vehicles = Arrays.asList(testVehicle);
        when(vehicleRepository.findByCurrentStage(StageType.INTERNAL_WORK))
            .thenReturn(vehicles);

        // Act
        List<VehicleResponse> result = vehicleService.getVehiclesByStage(StageType.INTERNAL_WORK);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(StageType.INTERNAL_WORK, result.get(0).getCurrentStage());
        verify(vehicleRepository, times(1)).findByCurrentStage(StageType.INTERNAL_WORK);
    }

    @Test
    void testGetAllVehiclesInRecon_EmptyList() {
        // Arrange
        when(vehicleRepository.findByIsFrontlineReady(false))
            .thenReturn(Arrays.asList());

        // Act
        List<VehicleResponse> result = vehicleService.getAllVehiclesInRecon();

        // Assert
        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    void testAddVehicle() {
        // Arrange
        VehicleRequest request = VehicleRequest.builder()
            .vin("NEW_VIN_123")
            .make("Toyota")
            .model("Camry")
            .year(2023)
            .color("Blue")
            .mileage(0)
            .purchaseDate(LocalDate.now())
            .build();

        User user = User.builder()
            .id(1L)
            .username("testuser")
            .build();

        Vehicle savedVehicle = Vehicle.builder()
            .id(1L)
            .vin("NEW_VIN_123")
            .make("Toyota")
            .model("Camry")
            .year(2023)
            .currentStage(StageType.ACQUISITION)
            .stageEnteredAt(LocalDateTime.now())
            .purchaseDate(LocalDate.now())
            .isFrontlineReady(false)
            .build();

        when(vehicleRepository.findByVin("NEW_VIN_123")).thenReturn(Optional.empty());
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(savedVehicle);
        when(etaPredictionService.predictCompletionDate(any(Vehicle.class))).thenReturn(LocalDate.now().plusDays(7));

        // Act
        VehicleResponse result = vehicleService.addVehicle(request, user);

        // Assert
        assertNotNull(result);
        assertEquals("NEW_VIN_123", result.getVin());
        assertEquals("Toyota", result.getMake());
        verify(vehicleRepository).findByVin("NEW_VIN_123");
        verify(vehicleRepository).save(any(Vehicle.class));
    }

    @Test
    void testUpdateVehicleStage() {
        // Arrange
        String vin = "TEST_VIN";
        StageType newStage = StageType.INTERNAL_WORK;
        User user = User.builder()
            .id(1L)
            .username("testuser")
            .build();

        Vehicle vehicle = Vehicle.builder()
            .id(1L)
            .vin(vin)
            .make("Honda")
            .model("Accord")
            .year(2020)
            .currentStage(StageType.ACQUISITION)
            .stageEnteredAt(LocalDateTime.now().minusDays(2))
            .purchaseDate(LocalDate.now().minusDays(5))
            .isFrontlineReady(false)
            .estimatedCost(1000.0)
            .actualCost(0.0)
            .build();

        when(vehicleRepository.findByVin(vin)).thenReturn(Optional.of(vehicle));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(etaPredictionService.predictCompletionDate(any(Vehicle.class))).thenReturn(LocalDate.now().plusDays(5));

        // Act
        VehicleResponse result = vehicleService.updateVehicleStage(vin, newStage, user);

        // Assert
        assertNotNull(result);
        assertEquals(vin, result.getVin());
        verify(vehicleRepository).findByVin(vin);
        verify(vehicleRepository).save(any(Vehicle.class));
        verify(vehicleEventProducer).publishStageChanged(any());
    }

    @Test
    void testGetVehicleTimeline() {
        // Arrange
        String vin = "TIMELINE_VIN";
        Vehicle vehicle = Vehicle.builder()
            .id(1L)
            .vin(vin)
            .make("Toyota")
            .model("Camry")
            .year(2022)
            .currentStage(StageType.INTERNAL_WORK)
            .stageEnteredAt(LocalDateTime.now().minusDays(3))
            .createdAt(LocalDateTime.now().minusDays(10))
            .purchaseDate(LocalDate.now().minusDays(10))
            .isFrontlineReady(false)
            .build();

        when(vehicleRepository.findByVin(vin)).thenReturn(Optional.of(vehicle));

        // Act
        var result = vehicleService.getVehicleTimeline(vin);

        // Assert
        assertNotNull(result);
        assertEquals(vin, result.getVin());
        assertEquals(StageType.INTERNAL_WORK.name(), result.getCurrentStage());
        assertEquals(3, result.getDaysInCurrentStage());
        assertNotNull(result.getEvents());
        assertEquals(2, result.getEvents().size());
        verify(vehicleRepository).findByVin(vin);
    }

    @Test
    void testUpdateVehicleCosts() {
        // Arrange
        String vin = "COST_VIN";
        UpdateCostRequest request = UpdateCostRequest.builder()
            .purchasePrice(15000.0)
            .targetSalePrice(20000.0)
            .estimatedCost(2000.0)
            .actualCost(2500.0)
            .build();

        User user = User.builder()
            .id(1L)
            .username("testuser")
            .build();

        Vehicle vehicle = Vehicle.builder()
            .id(1L)
            .vin(vin)
            .make("Ford")
            .model("F-150")
            .year(2021)
            .currentStage(StageType.INTERNAL_WORK)
            .stageEnteredAt(LocalDateTime.now().minusDays(2))
            .purchaseDate(LocalDate.now().minusDays(5))
            .isFrontlineReady(false)
            .build();

        when(vehicleRepository.findByVin(vin)).thenReturn(Optional.of(vehicle));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        VehicleResponse result = vehicleService.updateVehicleCosts(vin, request, user);

        // Assert
        assertNotNull(result);
        assertEquals(vin, result.getVin());
        verify(vehicleRepository).findByVin(vin);
        verify(vehicleRepository).save(any(Vehicle.class));
    }

    @Test
    void testGetProfitAnalysis() {
        // Arrange
        String vin = "PROFIT_VIN";
        Vehicle vehicle = Vehicle.builder()
            .id(1L)
            .vin(vin)
            .make("Chevrolet")
            .model("Silverado")
            .year(2020)
            .currentStage(StageType.READY_FOR_SALE)
            .purchaseDate(LocalDate.now().minusDays(15))
            .purchasePrice(18000.0)
            .targetSalePrice(25000.0)
            .estimatedCost(2000.0)
            .actualCost(2200.0)
            .actualSalePrice(0.0)
            .isFrontlineReady(true)
            .build();

        when(vehicleRepository.findByVin(vin)).thenReturn(Optional.of(vehicle));

        // Act
        var result = vehicleService.getProfitAnalysis(vin);

        // Assert
        assertNotNull(result);
        assertEquals(vin, result.getVin());
        assertEquals("Chevrolet", result.getMake());
        assertEquals("Silverado", result.getModel());
        assertEquals(2020, result.getYear());
        assertEquals(18000.0, result.getPurchasePrice());
        assertEquals(2200.0, result.getActualReconCost());
        assertEquals(20200.0, result.getTotalInvestment()); // 18000 + 2200
        assertEquals(25000.0, result.getTargetSalePrice());
        assertEquals(4800.0, result.getActualProfit()); // 25000 - 20200
        assertEquals("PROFITABLE", result.getProfitStatus());
        assertNotNull(result.getRecommendation());
        verify(vehicleRepository).findByVin(vin);
    }

}

