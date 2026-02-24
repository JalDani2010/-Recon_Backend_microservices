package com.tekion.recon.task.dto;

import com.tekion.recon.shared.enums.TaskPriority;
import com.tekion.recon.shared.enums.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for task response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {

    private Long id;
    private Long vehicleId;
    private String vin;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private Long assignedToUserId;
    private String assignedToUsername;
    private LocalDateTime dueDate;
    private LocalDateTime completedAt;
    private String completionNotes;
    private Double estimatedHours;
    private Double actualHours;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean isOverdue;
}

