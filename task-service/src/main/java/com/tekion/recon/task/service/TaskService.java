package com.tekion.recon.task.service;

import com.tekion.recon.shared.enums.TaskStatus;
import com.tekion.recon.shared.events.TaskCompletedEvent;
import com.tekion.recon.task.dto.TaskRequest;
import com.tekion.recon.task.dto.TaskResponse;
import com.tekion.recon.task.kafka.TaskEventProducer;
import com.tekion.recon.task.model.Task;
import com.tekion.recon.task.model.User;
import com.tekion.recon.task.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for task operations
 * Follows Single Responsibility Principle - handles only task business logic
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserService userService;
    private final TaskEventProducer taskEventProducer;

    /**
     * Create a new task
     */
    @Transactional
    public TaskResponse createTask(TaskRequest request) {
        log.info("Creating task for vehicle ID: {}", request.getVehicleId());

        Task task = Task.builder()
            .vehicleId(request.getVehicleId())
            .vin(request.getVin())
            .title(request.getTitle())
            .description(request.getDescription())
            .status(TaskStatus.PENDING)
            .priority(request.getPriority())
            .dueDate(request.getDueDate())
            .estimatedHours(request.getEstimatedHours())
            .build();

        // Assign to user if provided
        if (request.getAssignedToUserId() != null) {
            User user = userService.getUserById(request.getAssignedToUserId());
            task.setAssignedToUserId(user.getId());
            task.setAssignedToUsername(user.getUsername());
        }

        Task savedTask = taskRepository.save(task);
        log.info("Task created with ID: {}", savedTask.getId());

        return toTaskResponse(savedTask);
    }

    /**
     * Get all tasks
     */
    public List<TaskResponse> getAllTasks() {
        log.debug("Fetching all tasks");
        return taskRepository.findAll()
            .stream()
            .map(this::toTaskResponse)
            .collect(Collectors.toList());
    }

    /**
     * Get task by ID
     */
    public TaskResponse getTaskById(Long taskId) {
        log.debug("Fetching task with ID: {}", taskId);
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new RuntimeException("Task not found with ID: " + taskId));
        return toTaskResponse(task);
    }

    /**
     * Get tasks by vehicle ID
     */
    public List<TaskResponse> getTasksByVehicleId(Long vehicleId) {
        log.debug("Fetching tasks for vehicle ID: {}", vehicleId);
        return taskRepository.findByVehicleId(vehicleId)
            .stream()
            .map(this::toTaskResponse)
            .collect(Collectors.toList());
    }

    /**
     * Get tasks by VIN
     */
    public List<TaskResponse> getTasksByVin(String vin) {
        log.debug("Fetching tasks for VIN: {}", vin);
        return taskRepository.findByVin(vin)
            .stream()
            .map(this::toTaskResponse)
            .collect(Collectors.toList());
    }

    /**
     * Get tasks by status
     */
    public List<TaskResponse> getTasksByStatus(TaskStatus status) {
        log.debug("Fetching tasks with status: {}", status);
        return taskRepository.findByStatus(status)
            .stream()
            .map(this::toTaskResponse)
            .collect(Collectors.toList());
    }

    /**
     * Get tasks assigned to user
     */
    public List<TaskResponse> getTasksByAssignedUser(Long userId) {
        log.debug("Fetching tasks assigned to user ID: {}", userId);
        return taskRepository.findByAssignedToUserId(userId)
            .stream()
            .map(this::toTaskResponse)
            .collect(Collectors.toList());
    }

    /**
     * Assign task to user
     */
    @Transactional
    public TaskResponse assignTask(Long taskId, Long userId) {
        log.info("Assigning task {} to user {}", taskId, userId);

        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new RuntimeException("Task not found with ID: " + taskId));

        User user = userService.getUserById(userId);

        task.setAssignedToUserId(user.getId());
        task.setAssignedToUsername(user.getUsername());
        task.setStatus(TaskStatus.IN_PROGRESS);

        Task savedTask = taskRepository.save(task);
        log.info("Task {} assigned to user {}", taskId, user.getUsername());

        return toTaskResponse(savedTask);
    }

    /**
     * Update task status
     */
    @Transactional
    public TaskResponse updateTaskStatus(Long taskId, TaskStatus status, String completionNotes, Double actualHours) {
        log.info("Updating task {} status to {}", taskId, status);

        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new RuntimeException("Task not found with ID: " + taskId));

        task.setStatus(status);

        if (status == TaskStatus.COMPLETED) {
            task.setCompletedAt(LocalDateTime.now());
            task.setCompletionNotes(completionNotes);
            task.setActualHours(actualHours);

            // Publish task completed event
            publishTaskCompletedEvent(task);
        }

        Task savedTask = taskRepository.save(task);
        log.info("Task {} status updated to {}", taskId, status);

        return toTaskResponse(savedTask);
    }

    /**
     * Publish task completed event to Kafka
     */
    private void publishTaskCompletedEvent(Task task) {
        TaskCompletedEvent event = TaskCompletedEvent.builder()
            .taskId(task.getId())
            .vehicleId(task.getVehicleId())
            .vin(task.getVin())
            .taskTitle(task.getTitle())
            .completedAt(task.getCompletedAt())
            .completedBy(task.getAssignedToUsername())
            .actualHours(task.getActualHours())
            .build();

        taskEventProducer.publishTaskCompleted(event);
    }

    /**
     * Convert Task entity to TaskResponse DTO
     */
    private TaskResponse toTaskResponse(Task task) {
        boolean isOverdue = task.getDueDate() != null 
            && task.getDueDate().isBefore(LocalDateTime.now())
            && task.getStatus() != TaskStatus.COMPLETED;

        return TaskResponse.builder()
            .id(task.getId())
            .vehicleId(task.getVehicleId())
            .vin(task.getVin())
            .title(task.getTitle())
            .description(task.getDescription())
            .status(task.getStatus())
            .priority(task.getPriority())
            .assignedToUserId(task.getAssignedToUserId())
            .assignedToUsername(task.getAssignedToUsername())
            .dueDate(task.getDueDate())
            .completedAt(task.getCompletedAt())
            .completionNotes(task.getCompletionNotes())
            .estimatedHours(task.getEstimatedHours())
            .actualHours(task.getActualHours())
            .createdAt(task.getCreatedAt())
            .updatedAt(task.getUpdatedAt())
            .isOverdue(isOverdue)
            .build();
    }
}

