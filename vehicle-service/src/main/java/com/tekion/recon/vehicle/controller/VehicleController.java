package com.tekion.recon.vehicle.controller;

import com.tekion.recon.shared.enums.StageType;
import com.tekion.recon.vehicle.dto.*;
import com.tekion.recon.vehicle.model.User;
import com.tekion.recon.vehicle.service.UserService;
import com.tekion.recon.vehicle.service.VehicleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Vehicle operations
 * Follows SOLID principles:
 * - Single Responsibility: Only handles HTTP requests/responses
 * - Dependency Inversion: Depends on service abstractions, not repositories
 * - Open/Closed: Can be extended without modification
 */
@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
@Slf4j
public class VehicleController {

    private final VehicleService vehicleService;
    private final UserService userService;

    /**
     * Get all vehicles in recon
     * @return List of vehicles
     */
    @GetMapping
    public ResponseEntity<List<VehicleResponse>> getAllVehicles() {
        log.info("GET /api/vehicles - Fetching all vehicles");
        return ResponseEntity.ok().body(vehicleService.getAllVehiclesInRecon());
    }

    /**
     * Add a new vehicle to recon
     * @param request Vehicle creation request
     * @param userId User ID from header
     * @return Created vehicle details
     */
    @PostMapping
    public ResponseEntity<VehicleResponse> addVehicle(
        @Valid @RequestBody VehicleRequest request,
        @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        log.info("POST /api/vehicles - Adding new vehicle with VIN: {} by user {}",
            request.getVin(), userId);

        User user = userService.getUserByIdOrDefault(userId);
        VehicleResponse response = vehicleService.addVehicle(request, user);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get vehicle by VIN
     * @param vin Vehicle Identification Number
     * @return Vehicle details
     */
    @GetMapping("/{vin}")
    public ResponseEntity<VehicleResponse> getVehicleByVin(@PathVariable String vin) {
        log.info("GET /api/vehicles/{} - Fetching vehicle by VIN", vin);
        return ResponseEntity.ok().body(vehicleService.getVehicleByVin(vin));
    }

    /**
     * Get vehicle timeline
     * @param vin Vehicle Identification Number
     * @return Vehicle timeline with events
     */
    @GetMapping("/{vin}/timeline")
    public ResponseEntity<TimelineResponse> getVehicleTimeline(@PathVariable String vin) {
        log.info("GET /api/vehicles/{}/timeline - Fetching vehicle timeline", vin);
        return ResponseEntity.ok().body(vehicleService.getVehicleTimeline(vin));
    }

    /**
     * Get vehicles by stage
     * @param stage Stage type
     * @return List of vehicles in the specified stage
     */
    @GetMapping("/stage/{stage}")
    public ResponseEntity<List<VehicleResponse>> getVehiclesByStage(@PathVariable StageType stage) {
        log.info("GET /api/vehicles/stage/{} - Fetching vehicles by stage", stage);
        return ResponseEntity.ok().body(vehicleService.getVehiclesByStage(stage));
    }

    /**
     * Update vehicle stage
     * @param vin Vehicle Identification Number
     * @param request Update stage request
     * @param userId User ID from header
     * @return Updated vehicle details
     */
    @PutMapping("/{vin}/stage")
    public ResponseEntity<VehicleResponse> updateVehicleStage(
        @PathVariable String vin,
        @Valid @RequestBody UpdateStageRequest request,
        @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        log.info("PUT /api/vehicles/{}/stage - Updating stage to {} by user {}",
            vin, request.getNewStage(), userId);

        User user = userService.getUserByIdOrDefault(userId);

        VehicleResponse response = vehicleService.updateVehicleStage(
            vin,
            request.getNewStage(),
            user
        );

        return ResponseEntity.ok().body(response);
    }

    /**
     * Update vehicle costs
     * @param vin Vehicle Identification Number
     * @param request Update cost request
     * @param userId User ID from header
     * @return Updated vehicle details
     */
    @PutMapping("/{vin}/costs")
    public ResponseEntity<VehicleResponse> updateVehicleCosts(
        @PathVariable String vin,
        @Valid @RequestBody UpdateCostRequest request,
        @RequestHeader(value = "X-User-Id", defaultValue = "1") Long userId
    ) {
        log.info("PUT /api/vehicles/{}/costs - Updating costs by user {}", vin, userId);

        User user = userService.getUserByIdOrDefault(userId);
        VehicleResponse response = vehicleService.updateVehicleCosts(vin, request, user);

        return ResponseEntity.ok().body(response);
    }

    /**
     * Get profit analysis for a vehicle
     * @param vin Vehicle Identification Number
     * @return Profit analysis with ROI calculations
     */
    @GetMapping("/{vin}/profit-analysis")
    public ResponseEntity<ProfitAnalysisResponse> getProfitAnalysis(@PathVariable String vin) {
        log.info("GET /api/vehicles/{}/profit-analysis - Fetching profit analysis", vin);
        return ResponseEntity.ok().body(vehicleService.getProfitAnalysis(vin));
    }
}

