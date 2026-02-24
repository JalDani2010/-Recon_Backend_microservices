package com.tekion.recon.task.repository;

import com.tekion.recon.shared.enums.TaskPriority;
import com.tekion.recon.shared.enums.TaskStatus;
import com.tekion.recon.task.config.TestConfig;
import com.tekion.recon.task.model.Task;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(excludeAutoConfiguration = KafkaAutoConfiguration.class)
@ActiveProfiles("test")
@Import(TestConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class TaskRepositoryTest {
    
    @Autowired
    private TaskRepository taskRepository;
    
    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }
    
    @Test
    void testFindByVin() {
        // Arrange
        Task task1 = createTestTask("VIN123", "Task 1", TaskStatus.PENDING);
        Task task2 = createTestTask("VIN123", "Task 2", TaskStatus.IN_PROGRESS);
        Task task3 = createTestTask("VIN456", "Task 3", TaskStatus.PENDING);
        
        taskRepository.saveAll(Arrays.asList(task1, task2, task3));
        
        // Act
        List<Task> result = taskRepository.findByVin("VIN123");
        
        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(t -> t.getVin().equals("VIN123")));
    }
    
    @Test
    void testFindByStatus() {
        // Arrange
        Task task1 = createTestTask("VIN1", "Task 1", TaskStatus.PENDING);
        Task task2 = createTestTask("VIN2", "Task 2", TaskStatus.PENDING);
        Task task3 = createTestTask("VIN3", "Task 3", TaskStatus.COMPLETED);
        
        taskRepository.saveAll(Arrays.asList(task1, task2, task3));
        
        // Act
        List<Task> result = taskRepository.findByStatus(TaskStatus.PENDING);
        
        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(t -> t.getStatus() == TaskStatus.PENDING));
    }
    
    @Test
    void testFindByVehicleId() {
        // Arrange
        Task task1 = createTestTask("VIN1", "Task 1", TaskStatus.PENDING);
        task1.setVehicleId(1L);
        Task task2 = createTestTask("VIN2", "Task 2", TaskStatus.IN_PROGRESS);
        task2.setVehicleId(1L);
        Task task3 = createTestTask("VIN3", "Task 3", TaskStatus.PENDING);
        task3.setVehicleId(2L);
        
        taskRepository.saveAll(Arrays.asList(task1, task2, task3));
        
        // Act
        List<Task> result = taskRepository.findByVehicleId(1L);
        
        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(t -> t.getVehicleId().equals(1L)));
    }
    
    @Test
    void testFindByAssignedToUserId() {
        // Arrange
        Task task1 = createTestTask("VIN1", "Task 1", TaskStatus.PENDING);
        task1.setAssignedToUserId(10L);
        Task task2 = createTestTask("VIN2", "Task 2", TaskStatus.IN_PROGRESS);
        task2.setAssignedToUserId(10L);
        Task task3 = createTestTask("VIN3", "Task 3", TaskStatus.PENDING);
        task3.setAssignedToUserId(20L);
        
        taskRepository.saveAll(Arrays.asList(task1, task2, task3));
        
        // Act
        List<Task> result = taskRepository.findByAssignedToUserId(10L);
        
        // Assert
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(t -> t.getAssignedToUserId().equals(10L)));
    }
    
    private Task createTestTask(String vin, String title, TaskStatus status) {
        return Task.builder()
            .vehicleId(1L)
            .vin(vin)
            .title(title)
            .description("Test description")
            .status(status)
            .priority(TaskPriority.MEDIUM)
            .estimatedHours(2.0)
            .createdAt(LocalDateTime.now())
            .build();
    }
}

