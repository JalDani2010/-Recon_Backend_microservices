package com.tekion.recon.task.repository;

import com.tekion.recon.shared.enums.TaskPriority;
import com.tekion.recon.shared.enums.TaskStatus;
import com.tekion.recon.task.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Task entity
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    /**
     * Find tasks by vehicle ID
     */
    List<Task> findByVehicleId(Long vehicleId);

    /**
     * Find tasks by VIN
     */
    List<Task> findByVin(String vin);

    /**
     * Find tasks by status
     */
    List<Task> findByStatus(TaskStatus status);

    /**
     * Find tasks by assigned user ID
     */
    List<Task> findByAssignedToUserId(Long userId);

    /**
     * Find tasks by priority
     */
    List<Task> findByPriority(TaskPriority priority);

    /**
     * Find overdue tasks (due date passed and not completed)
     */
    @Query("SELECT t FROM Task t WHERE t.dueDate < :now AND t.status != 'COMPLETED'")
    List<Task> findOverdueTasks(LocalDateTime now);

    /**
     * Find tasks by status and assigned user
     */
    List<Task> findByStatusAndAssignedToUserId(TaskStatus status, Long userId);

    /**
     * Count tasks by status
     */
    Long countByStatus(TaskStatus status);

    /**
     * Count tasks by vehicle ID
     */
    Long countByVehicleId(Long vehicleId);

    /**
     * Find high priority pending tasks
     */
    @Query("SELECT t FROM Task t WHERE t.priority = 'HIGH' AND t.status = 'PENDING' ORDER BY t.createdAt ASC")
    List<Task> findHighPriorityPendingTasks();
}

