package com.negrete.mindflow.dto.planning;

import com.negrete.mindflow.dto.task.TaskResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * Respuesta del contenedor semanal.
 * Incluye las tareas de la semana y metadatos de carga.
 * Se asume que el controlador calculará weekStart (lunes) y weekEnd (domingo) a
 * partir de la semana de planificación.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
public record WeeklyContainerResponse(
        LocalDate weekStart, // lunes de la semana
        LocalDate weekEnd, // domingo de la semana
        int totalTasks,
        int totalEstimatedMinutes,
        int nonNegotiableCount,
        List<TaskResponse> tasks) {
}
