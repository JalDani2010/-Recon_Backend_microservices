package com.tekion.recon.task.controller;

import com.tekion.recon.shared.enums.TaskPriority;
import com.tekion.recon.shared.enums.TaskStatus;
import com.tekion.recon.task.dto.*;
import com.tekion.recon.task.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    @Mock
    private TaskService taskService;

    @InjectMocks
    private TaskController taskController;

    private TaskResponse testTaskResponse;

    @BeforeEach
    void setUp() {
        testTaskResponse = TaskResponse.builder()
            .id(1L)
            .vehicleId(1L)
            .vin("1HGBH41JXMN109186")
            .title("Test Task")
            .description("Test Description")
            .status(TaskStatus.PENDING)
            .priority(TaskPriority.HIGH)
            .createdAt(LocalDateTime.now())
            .build();
    }

    @Test
    void testGetAllTasks() {
        List<TaskResponse> tasks = Arrays.asList(testTaskResponse);
        when(taskService.getAllTasks()).thenReturn(tasks);

        ResponseEntity<List<TaskResponse>> response = taskController.getAllTasks();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("Test Task", response.getBody().get(0).getTitle());
        verify(taskService).getAllTasks();
    }

    @Test
    void testGetTaskById() {
        when(taskService.getTaskById(1L)).thenReturn(testTaskResponse);

        ResponseEntity<TaskResponse> response = taskController.getTaskById(1L);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("Test Task", response.getBody().getTitle());
        verify(taskService).getTaskById(1L);
    }

    @Test
    void testCreateTask() {
        TaskRequest request = TaskRequest.builder()
            .vehicleId(1L)
            .title("New Task")
            .description("New Description")
            .priority(TaskPriority.HIGH)
            .build();

        TaskResponse createdTask = TaskResponse.builder()
            .id(2L)
            .vehicleId(1L)
            .title("New Task")
            .description("New Description")
            .status(TaskStatus.PENDING)
            .priority(TaskPriority.HIGH)
            .build();

        when(taskService.createTask(any(TaskRequest.class))).thenReturn(createdTask);

        ResponseEntity<TaskResponse> response = taskController.createTask(request);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("New Task", response.getBody().getTitle());
        verify(taskService).createTask(any(TaskRequest.class));
    }

    @Test
    void testGetTasksByVehicleId() {
        List<TaskResponse> tasks = Arrays.asList(testTaskResponse);
        when(taskService.getTasksByVehicleId(1L)).thenReturn(tasks);

        ResponseEntity<List<TaskResponse>> response = taskController.getTasksByVehicleId(1L);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(taskService).getTasksByVehicleId(1L);
    }

    @Test
    void testGetTasksByVin() {
        List<TaskResponse> tasks = Arrays.asList(testTaskResponse);
        when(taskService.getTasksByVin("1HGBH41JXMN109186")).thenReturn(tasks);

        ResponseEntity<List<TaskResponse>> response = taskController.getTasksByVin("1HGBH41JXMN109186");

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(taskService).getTasksByVin("1HGBH41JXMN109186");
    }

    @Test
    void testGetTasksByStatus() {
        List<TaskResponse> tasks = Arrays.asList(testTaskResponse);
        when(taskService.getTasksByStatus(TaskStatus.PENDING)).thenReturn(tasks);

        ResponseEntity<List<TaskResponse>> response = taskController.getTasksByStatus(TaskStatus.PENDING);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(TaskStatus.PENDING, response.getBody().get(0).getStatus());
        verify(taskService).getTasksByStatus(TaskStatus.PENDING);
    }

    @Test
    void testAssignTask() {
        AssignTaskRequest request = AssignTaskRequest.builder()
            .userId(2L)
            .build();

        TaskResponse assignedTask = TaskResponse.builder()
            .id(1L)
            .vehicleId(1L)
            .title("Test Task")
            .status(TaskStatus.IN_PROGRESS)
            .assignedToUserId(2L)
            .build();

        when(taskService.assignTask(anyLong(), anyLong())).thenReturn(assignedTask);

        ResponseEntity<TaskResponse> response = taskController.assignTask(1L, request);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2L, response.getBody().getAssignedToUserId());
        verify(taskService).assignTask(1L, 2L);
    }

    @Test
    void testUpdateTaskStatus() {
        UpdateTaskStatusRequest request = UpdateTaskStatusRequest.builder()
            .status(TaskStatus.COMPLETED)
            .completionNotes("Task completed successfully")
            .actualHours(5.0)
            .build();

        TaskResponse updatedTask = TaskResponse.builder()
            .id(1L)
            .vehicleId(1L)
            .title("Test Task")
            .status(TaskStatus.COMPLETED)
            .completionNotes("Task completed successfully")
            .actualHours(5.0)
            .build();

        when(taskService.updateTaskStatus(anyLong(), any(TaskStatus.class), anyString(), anyDouble()))
            .thenReturn(updatedTask);

        ResponseEntity<TaskResponse> response = taskController.updateTaskStatus(1L, request);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(TaskStatus.COMPLETED, response.getBody().getStatus());
        verify(taskService).updateTaskStatus(1L, TaskStatus.COMPLETED, "Task completed successfully", 5.0);
    }
}


