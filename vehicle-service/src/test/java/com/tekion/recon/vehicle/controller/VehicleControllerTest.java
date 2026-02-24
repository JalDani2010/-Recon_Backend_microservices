package com.tekion.recon.vehicle.controller;

import com.tekion.recon.shared.enums.StageType;
import com.tekion.recon.vehicle.dto.*;
import com.tekion.recon.vehicle.model.User;
import com.tekion.recon.vehicle.service.UserService;
import com.tekion.recon.vehicle.service.VehicleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VehicleControllerTest {

    @Mock
    private VehicleService vehicleService;

    @Mock
    private UserService userService;

    @InjectMocks
    private VehicleController vehicleController;

    private VehicleResponse testVehicleResponse;
    private User testUser;

    @BeforeEach
    void setUp() {
        testVehicleResponse = VehicleResponse.builder()
            .id(1L)
            .vin("1HGBH41JXMN109186")
            .make("Honda")
            .model("Accord")
            .year(2020)
            .color("Silver")
            .mileage(45000)
            .purchaseDate(LocalDate.now().minusDays(5))
            .currentStage(StageType.ACQUISITION)
            .daysInCurrentStage(2L)
            .estimatedCompletionDate(LocalDate.now().plusDays(7))
            .build();

        testUser = User.builder()
            .id(1L)
            .username("testuser")
            .build();
    }

    @Test
    void testGetAllVehicles() {
        List<VehicleResponse> vehicles = Arrays.asList(testVehicleResponse);
        when(vehicleService.getAllVehiclesInRecon()).thenReturn(vehicles);

        ResponseEntity<List<VehicleResponse>> response = vehicleController.getAllVehicles();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("1HGBH41JXMN109186", response.getBody().get(0).getVin());
        verify(vehicleService).getAllVehiclesInRecon();
    }

    @Test
    void testGetVehicleByVin() {
        when(vehicleService.getVehicleByVin("1HGBH41JXMN109186")).thenReturn(testVehicleResponse);

        ResponseEntity<VehicleResponse> response = vehicleController.getVehicleByVin("1HGBH41JXMN109186");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("1HGBH41JXMN109186", response.getBody().getVin());
        assertEquals("Honda", response.getBody().getMake());
        verify(vehicleService).getVehicleByVin("1HGBH41JXMN109186");
    }

    @Test
    void testGetVehiclesByStage() {
        List<VehicleResponse> vehicles = Arrays.asList(testVehicleResponse);
        when(vehicleService.getVehiclesByStage(StageType.ACQUISITION)).thenReturn(vehicles);

        ResponseEntity<List<VehicleResponse>> response = vehicleController.getVehiclesByStage(StageType.ACQUISITION);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(StageType.ACQUISITION, response.getBody().get(0).getCurrentStage());
        verify(vehicleService).getVehiclesByStage(StageType.ACQUISITION);
    }

    @Test
    void testAddVehicle() {
        VehicleRequest request = VehicleRequest.builder()
            .vin("NEW_VIN_123")
            .make("Toyota")
            .model("Camry")
            .year(2023)
            .color("Blue")
            .mileage(0)
            .purchaseDate(LocalDate.now())
            .build();

        VehicleResponse response = VehicleResponse.builder()
            .id(2L)
            .vin("NEW_VIN_123")
            .make("Toyota")
            .model("Camry")
            .year(2023)
            .currentStage(StageType.ACQUISITION)
            .build();

        when(userService.getUserByIdOrDefault(anyLong())).thenReturn(testUser);
        when(vehicleService.addVehicle(any(VehicleRequest.class), any(User.class))).thenReturn(response);

        ResponseEntity<VehicleResponse> result = vehicleController.addVehicle(request, 1L);

        assertNotNull(result);
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals("NEW_VIN_123", result.getBody().getVin());
        assertEquals("Toyota", result.getBody().getMake());
        verify(userService).getUserByIdOrDefault(1L);
        verify(vehicleService).addVehicle(any(VehicleRequest.class), any(User.class));
    }

    @Test
    void testGetVehicleTimeline() {
        TimelineResponse timelineResponse = TimelineResponse.builder()
            .vin("1HGBH41JXMN109186")
            .currentStage("ACQUISITION")
            .daysInCurrentStage(2L)
            .build();
        when(vehicleService.getVehicleTimeline("1HGBH41JXMN109186")).thenReturn(timelineResponse);

        ResponseEntity<TimelineResponse> response = vehicleController.getVehicleTimeline("1HGBH41JXMN109186");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("1HGBH41JXMN109186", response.getBody().getVin());
        verify(vehicleService).getVehicleTimeline("1HGBH41JXMN109186");
    }

    @Test
    void testUpdateVehicleStage() {
        UpdateStageRequest request = UpdateStageRequest.builder()
            .newStage(StageType.INTERNAL_WORK)
            .build();

        VehicleResponse updatedResponse = VehicleResponse.builder()
            .id(1L)
            .vin("1HGBH41JXMN109186")
            .make("Honda")
            .model("Accord")
            .year(2020)
            .currentStage(StageType.INTERNAL_WORK)
            .build();

        when(userService.getUserByIdOrDefault(anyLong())).thenReturn(testUser);
        when(vehicleService.updateVehicleStage(anyString(), any(StageType.class), any(User.class)))
            .thenReturn(updatedResponse);

        ResponseEntity<VehicleResponse> response = vehicleController.updateVehicleStage("1HGBH41JXMN109186", request, 1L);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(StageType.INTERNAL_WORK, response.getBody().getCurrentStage());
        verify(userService).getUserByIdOrDefault(1L);
        verify(vehicleService).updateVehicleStage("1HGBH41JXMN109186", StageType.INTERNAL_WORK, testUser);
    }

    @Test
    void testUpdateVehicleCosts() {
        UpdateCostRequest request = UpdateCostRequest.builder()
            .purchasePrice(15000.0)
            .estimatedCost(2000.0)
            .targetSalePrice(20000.0)
            .build();

        VehicleResponse updatedResponse = VehicleResponse.builder()
            .id(1L)
            .vin("1HGBH41JXMN109186")
            .make("Honda")
            .model("Accord")
            .year(2020)
            .currentStage(StageType.ACQUISITION)
            .build();

        when(userService.getUserByIdOrDefault(anyLong())).thenReturn(testUser);
        when(vehicleService.updateVehicleCosts(anyString(), any(UpdateCostRequest.class), any(User.class)))
            .thenReturn(updatedResponse);

        ResponseEntity<VehicleResponse> response = vehicleController.updateVehicleCosts("1HGBH41JXMN109186", request, 1L);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(userService).getUserByIdOrDefault(1L);
        verify(vehicleService).updateVehicleCosts("1HGBH41JXMN109186", request, testUser);
    }

    @Test
    void testGetProfitAnalysis() {
        ProfitAnalysisResponse profitAnalysis = ProfitAnalysisResponse.builder()
            .vin("1HGBH41JXMN109186")
            .purchasePrice(15000.0)
            .estimatedReconCost(2000.0)
            .targetSalePrice(20000.0)
            .estimatedProfit(3000.0)
            .roi(20.0)
            .build();
        when(vehicleService.getProfitAnalysis("1HGBH41JXMN109186")).thenReturn(profitAnalysis);

        ResponseEntity<ProfitAnalysisResponse> response = vehicleController.getProfitAnalysis("1HGBH41JXMN109186");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("1HGBH41JXMN109186", response.getBody().getVin());
        assertEquals(3000.0, response.getBody().getEstimatedProfit());
        verify(vehicleService).getProfitAnalysis("1HGBH41JXMN109186");
    }
}
