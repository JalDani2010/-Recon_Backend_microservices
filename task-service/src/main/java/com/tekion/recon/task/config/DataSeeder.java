package com.tekion.recon.task.config;

import com.tekion.recon.shared.enums.TaskPriority;
import com.tekion.recon.shared.enums.TaskStatus;
import com.tekion.recon.task.model.Task;
import com.tekion.recon.task.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Data seeder for Task Service
 * Seeds sample tasks for testing
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final TaskRepository taskRepository;

    @Override
    public void run(String... args) {
        if (taskRepository.count() == 0) {
            log.info("Seeding database with sample tasks...");
            seedTasks();
            log.info("Database seeding completed!");
        } else {
            log.info("Database already contains tasks. Skipping seeding.");
        }
    }

    private void seedTasks() {
        // Tasks for Vehicle ID 1 (VIN: 1HGBH41JXMN109186)
        createTask(1L, "1HGBH41JXMN109186", "Initial Inspection", 
            "Complete initial vehicle inspection", TaskStatus.COMPLETED, TaskPriority.HIGH, 1L, "manager", 2.0, 1.5);
        
        createTask(1L, "1HGBH41JXMN109186", "Oil Change", 
            "Change engine oil and filter", TaskStatus.COMPLETED, TaskPriority.MEDIUM, 2L, "technician", 1.0, 0.8);

        // Tasks for Vehicle ID 2 (VIN: 2HGFG12878H542890)
        createTask(2L, "2HGFG12878H542890", "Replace Brake Pads", 
            "Front and rear brake pad replacement", TaskStatus.IN_PROGRESS, TaskPriority.HIGH, 2L, "technician", 3.0, null);
        
        createTask(2L, "2HGFG12878H542890", "Tire Rotation", 
            "Rotate all four tires", TaskStatus.PENDING, TaskPriority.LOW, null, null, 1.0, null);

        // Tasks for Vehicle ID 3 (VIN: 3VWFE21C04M000001)
        createTask(3L, "3VWFE21C04M000001", "Transmission Service", 
            "Transmission fluid change and inspection", TaskStatus.IN_PROGRESS, TaskPriority.HIGH, 2L, "technician", 4.0, null);
        
        createTask(3L, "3VWFE21C04M000001", "Detail Interior", 
            "Deep clean interior and seats", TaskStatus.PENDING, TaskPriority.MEDIUM, null, null, 2.0, null);

        // Tasks for Vehicle ID 4 (VIN: 4T1BF1FK5CU123456)
        createTask(4L, "4T1BF1FK5CU123456", "Paint Touch-up", 
            "Touch up minor paint scratches", TaskStatus.PENDING, TaskPriority.MEDIUM, null, null, 3.0, null);

        // Tasks for Vehicle ID 5 (VIN: 5YJSA1E14HF123456)
        createTask(5L, "5YJSA1E14HF123456", "Final Quality Check", 
            "Complete final quality inspection", TaskStatus.COMPLETED, TaskPriority.HIGH, 1L, "manager", 1.5, 1.5);

        // Tasks for Vehicle ID 6 (VIN: 1FTFW1ET5DFC10312)
        createTask(6L, "1FTFW1ET5DFC10312", "Battery Replacement", 
            "Replace old battery", TaskStatus.IN_PROGRESS, TaskPriority.HIGH, 2L, "technician", 1.0, null);
        
        createTask(6L, "1FTFW1ET5DFC10312", "Alignment Check", 
            "Check and adjust wheel alignment", TaskStatus.PENDING, TaskPriority.MEDIUM, null, null, 1.5, null);

        log.info("Created 10 sample tasks");
    }

    private void createTask(
        Long vehicleId,
        String vin,
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        Long assignedToUserId,
        String assignedToUsername,
        Double estimatedHours,
        Double actualHours
    ) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dueDate = now.plusDays(3);
        LocalDateTime completedAt = status == TaskStatus.COMPLETED ? now.minusDays(1) : null;

        Task task = Task.builder()
            .vehicleId(vehicleId)
            .vin(vin)
            .title(title)
            .description(description)
            .status(status)
            .priority(priority)
            .assignedToUserId(assignedToUserId)
            .assignedToUsername(assignedToUsername)
            .dueDate(dueDate)
            .completedAt(completedAt)
            .estimatedHours(estimatedHours)
            .actualHours(actualHours)
            .build();

        taskRepository.save(task);
    }
}

