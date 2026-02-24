package com.tekion.recon.task.controller;

import com.tekion.recon.shared.enums.TaskStatus;
import com.tekion.recon.task.dto.AssignTaskRequest;
import com.tekion.recon.task.dto.TaskRequest;
import com.tekion.recon.task.dto.TaskResponse;
import com.tekion.recon.task.dto.UpdateTaskStatusRequest;
import com.tekion.recon.task.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Task operations
 * Follows SOLID principles:
 * - Single Responsibility: Only handles HTTP requests/responses
 * - Dependency Inversion: Depends on service abstraction, not repositories
 * - Open/Closed: Can be extended without modification
 */
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Slf4j
public class TaskController {

    private final TaskService taskService;

    /**
     * Create a new task
     * @param request Task creation request
     * @return Created task
     */
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskRequest request) {
        log.info("POST /api/tasks - Creating task for vehicle ID: {}", request.getVehicleId());
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.createTask(request));
    }

    /**
     * Get all tasks
     * @return List of all tasks
     */
    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks() {
        log.info("GET /api/tasks - Fetching all tasks");
        return ResponseEntity.ok().body(taskService.getAllTasks());
    }

    /**
     * Get task by ID
     * @param taskId Task ID
     * @return Task details
     */
    @GetMapping("/{taskId}")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long taskId) {
        log.info("GET /api/tasks/{} - Fetching task by ID", taskId);
        return ResponseEntity.ok().body(taskService.getTaskById(taskId));
    }

    /**
     * Get tasks by vehicle ID
     * @param vehicleId Vehicle ID
     * @return List of tasks for the vehicle
     */
    @GetMapping("/vehicle/{vehicleId}")
    public ResponseEntity<List<TaskResponse>> getTasksByVehicleId(@PathVariable Long vehicleId) {
        log.info("GET /api/tasks/vehicle/{} - Fetching tasks by vehicle ID", vehicleId);
        return ResponseEntity.ok().body(taskService.getTasksByVehicleId(vehicleId));
    }

    /**
     * Get tasks by VIN
     * @param vin Vehicle Identification Number
     * @return List of tasks for the VIN
     */
    @GetMapping("/vin/{vin}")
    public ResponseEntity<List<TaskResponse>> getTasksByVin(@PathVariable String vin) {
        log.info("GET /api/tasks/vin/{} - Fetching tasks by VIN", vin);
        return ResponseEntity.ok().body(taskService.getTasksByVin(vin));
    }

    /**
     * Get tasks by status
     * @param status Task status
     * @return List of tasks with the specified status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<TaskResponse>> getTasksByStatus(@PathVariable TaskStatus status) {
        log.info("GET /api/tasks/status/{} - Fetching tasks by status", status);
        return ResponseEntity.ok().body(taskService.getTasksByStatus(status));
    }

    /**
     * Get tasks assigned to user
     * @param userId User ID
     * @return List of tasks assigned to the user
     */
    @GetMapping("/assigned/{userId}")
    public ResponseEntity<List<TaskResponse>> getTasksByAssignedUser(@PathVariable Long userId) {
        log.info("GET /api/tasks/assigned/{} - Fetching tasks assigned to user", userId);
        return ResponseEntity.ok().body(taskService.getTasksByAssignedUser(userId));
    }

    /**
     * Assign task to user
     * @param taskId Task ID
     * @param request Assignment request
     * @return Updated task
     */
    @PutMapping("/{taskId}/assign")
    public ResponseEntity<TaskResponse> assignTask(
        @PathVariable Long taskId,
        @Valid @RequestBody AssignTaskRequest request
    ) {
        log.info("PUT /api/tasks/{}/assign - Assigning task to user {}", taskId, request.getUserId());
        return ResponseEntity.ok().body(taskService.assignTask(taskId, request.getUserId()));
    }

    /**
     * Update task status
     * @param taskId Task ID
     * @param request Status update request
     * @return Updated task
     */
    @PutMapping("/{taskId}/status")
    public ResponseEntity<TaskResponse> updateTaskStatus(
        @PathVariable Long taskId,
        @Valid @RequestBody UpdateTaskStatusRequest request
    ) {
        log.info("PUT /api/tasks/{}/status - Updating task status to {}", taskId, request.getStatus());
        return ResponseEntity.ok().body(
            taskService.updateTaskStatus(
                taskId, 
                request.getStatus(), 
                request.getCompletionNotes(), 
                request.getActualHours()
            )
        );
    }
}

