package com.negrete.mindflow.dto.task;

import com.negrete.mindflow.entity.Task;
import com.negrete.mindflow.entity.Task.Priority;
import com.negrete.mindflow.entity.TaskStatus;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Map;

/**
 * Respuesta de tarea. Incluye todos los campos públicos.
 * No expone user_id completo — solo el taskId y los datos de la tarea.
 */
public record TaskResponse(
        Integer taskId,
        String title,
        String description,
        Priority priority,
        Boolean isNonNegotiable,
        TaskStatus status,
        Integer estimatedMinutes,
        LocalDate targetDate,
        LocalDate planningWeek,
        Integer categoryId,
        Map<String, Object> rawData,
        ZonedDateTime completedAt,
        ZonedDateTime createdAt
) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getTaskId(),
                task.getTitle(),
                task.getDescription(),
                task.getPriority(),
                task.getIsNonNegotiable(),
                task.getStatus(),
                task.getEstimatedMinutes(),
                task.getTargetDate(),
                task.getPlanningWeek(),
                task.getCategoryId(),
                task.getRawData(),
                task.getCompletedAt(),
                task.getCreatedAt()
        );
    }
}