package com.negrete.mindflow.dto.analytics;

/**
 * Desglose de productividad por categoría del sistema.
 *
 * @param categoryId      ID de la categoría
 * @param name            Nombre de la categoría
 * @param colorCode       Color hexadecimal (#RRGGBB)
 * @param tasksCompleted  Tareas completadas en esta categoría
 * @param totalFocusMinutes Minutos reales de enfoque registrados vía Focus Mode
 */
import java.util.List;

public record CategoryAnalyticsResponse(
        Integer categoryId,
        String name,
        String colorCode,
        long tasksCompleted,
        long totalFocusMinutes,
        List<AnalyticsTaskSummary> tasks) {
}