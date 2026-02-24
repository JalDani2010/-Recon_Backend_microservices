package com.tekion.recon.task.service;

import com.tekion.recon.shared.enums.TaskPriority;
import com.tekion.recon.shared.enums.TaskStatus;
import com.tekion.recon.task.dto.TaskRequest;
import com.tekion.recon.task.dto.TaskResponse;
import com.tekion.recon.task.kafka.TaskEventProducer;
import com.tekion.recon.task.model.Task;
import com.tekion.recon.task.model.User;
import com.tekion.recon.task.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskEventProducer taskEventProducer;

    @Mock
    private UserService userService;

    @InjectMocks
    private TaskService taskService;

    private Task testTask;

    @BeforeEach
    void setUp() {
        testTask = Task.builder()
            .id(1L)
            .vehicleId(1L)
            .vin("1HGBH41JXMN109186")
            .title("Oil Change")
            .description("Change engine oil and filter")
            .status(TaskStatus.PENDING)
            .priority(TaskPriority.MEDIUM)
            .assignedToUserId(1L)
            .assignedToUsername("tech1")
            .estimatedHours(2.0)
            .createdAt(LocalDateTime.now())
            .build();
    }

    @Test
    void testCreateTask() {
        // Arrange
        TaskRequest request = TaskRequest.builder()
            .vehicleId(1L)
            .vin("1HGBH41JXMN109186")
            .title("Oil Change")
            .description("Change engine oil and filter")
            .priority(TaskPriority.MEDIUM)
            .estimatedHours(2.0)
            .build();

        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        // Act
        TaskResponse result = taskService.createTask(request);

        // Assert
        assertNotNull(result);
        assertEquals("Oil Change", result.getTitle());
        assertEquals(TaskStatus.PENDING, result.getStatus());
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void testGetTaskById() {
        // Arrange
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));

        // Act
        TaskResponse result = taskService.getTaskById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Oil Change", result.getTitle());
        verify(taskRepository, times(1)).findById(1L);
    }

    @Test
    void testGetTasksByVin() {
        // Arrange
        List<Task> tasks = Arrays.asList(testTask);
        when(taskRepository.findByVin("1HGBH41JXMN109186")).thenReturn(tasks);

        // Act
        List<TaskResponse> result = taskService.getTasksByVin("1HGBH41JXMN109186");

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("1HGBH41JXMN109186", result.get(0).getVin());
        verify(taskRepository, times(1)).findByVin("1HGBH41JXMN109186");
    }

    @Test
    void testGetTasksByStatus() {
        // Arrange
        List<Task> tasks = Arrays.asList(testTask);
        when(taskRepository.findByStatus(TaskStatus.PENDING)).thenReturn(tasks);

        // Act
        List<TaskResponse> result = taskService.getTasksByStatus(TaskStatus.PENDING);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.stream().allMatch(t -> t.getStatus() == TaskStatus.PENDING));
        verify(taskRepository, times(1)).findByStatus(TaskStatus.PENDING);
    }

    @Test
    void testUpdateTaskStatus() {
        // Arrange
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        // Act
        TaskResponse result = taskService.updateTaskStatus(1L, TaskStatus.COMPLETED, "Task completed", 2.5);

        // Assert
        assertNotNull(result);
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void testGetTaskById_NotFound() {
        // Arrange
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> {
            taskService.getTaskById(999L);
        });
    }

    @Test
    void testGetTasksByVehicleId() {
        // Arrange
        List<Task> tasks = Arrays.asList(testTask);
        when(taskRepository.findByVehicleId(1L)).thenReturn(tasks);

        // Act
        List<TaskResponse> result = taskService.getTasksByVehicleId(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getVehicleId());
        verify(taskRepository, times(1)).findByVehicleId(1L);
    }

    @Test
    void testAssignTask() {
        // Arrange
        User user = User.builder().id(2L).username("tech2").build();
        when(taskRepository.findById(1L)).thenReturn(Optional.of(testTask));
        when(userService.getUserById(2L)).thenReturn(user);
        when(taskRepository.save(any(Task.class))).thenReturn(testTask);

        // Act
        TaskResponse result = taskService.assignTask(1L, 2L);

        // Assert
        assertNotNull(result);
        verify(taskRepository, times(1)).findById(1L);
        verify(userService, times(1)).getUserById(2L);
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    void testGetAllTasks() {
        // Arrange
        List<Task> tasks = Arrays.asList(testTask);
        when(taskRepository.findAll()).thenReturn(tasks);

        // Act
        List<TaskResponse> result = taskService.getAllTasks();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(taskRepository, times(1)).findAll();
    }

    @Test
    void testGetTasksByAssignedUser() {
        // Arrange
        Long userId = 5L;
        Task task1 = Task.builder()
            .id(1L)
            .vehicleId(100L)
            .vin("VIN1")
            .title("Task 1")
            .status(TaskStatus.IN_PROGRESS)
            .assignedToUserId(userId)
            .assignedToUsername("user5")
            .build();

        Task task2 = Task.builder()
            .id(2L)
            .vehicleId(200L)
            .vin("VIN2")
            .title("Task 2")
            .status(TaskStatus.PENDING)
            .assignedToUserId(userId)
            .assignedToUsername("user5")
            .build();

        when(taskRepository.findByAssignedToUserId(userId)).thenReturn(Arrays.asList(task1, task2));

        // Act
        List<TaskResponse> result = taskService.getTasksByAssignedUser(userId);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(userId, result.get(0).getAssignedToUserId());
        assertEquals(userId, result.get(1).getAssignedToUserId());
        verify(taskRepository).findByAssignedToUserId(userId);
    }
}

