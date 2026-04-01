package com.negrete.mindflow.dto.analytics;

import java.time.LocalDate;

/**
 * Comparativa semanal de Intención vs Realidad.
 * planning_week es inmutable en tasks — permite medir cumplimiento real.
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
public record WeeklyIntentionResponse(
        LocalDate weekStart,
        LocalDate weekEnd,
        long planned, // tareas con planning_week = esta semana
        long completed, // de las planificadas, cuántas se completaron
        double fulfillmentRate, // completed / planned × 100
        long totalPlannedMinutes,
        long totalFocusMinutes // suma real de task_logs de esa semana
) {
}