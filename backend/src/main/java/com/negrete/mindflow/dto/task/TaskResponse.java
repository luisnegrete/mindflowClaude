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
 * Se utiliza en TaskController para devolver la representación de la tarea
 * al cliente después de crear, actualizar o consultar tareas.
 * El método estático from(Task task) facilita la conversión de la entidad Task
 * a esta clase de respuesta, asegurando que solo los campos necesarios se
 * incluyan en la respuesta JSON.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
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
        ZonedDateTime createdAt,
        Integer parentTaskId,
        Integer focusElapsedSeconds) {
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
                task.getCreatedAt(),
                task.getParentTaskId(),
                task.getFocusElapsedSeconds() != null ? task.getFocusElapsedSeconds() : 0);
    }
}