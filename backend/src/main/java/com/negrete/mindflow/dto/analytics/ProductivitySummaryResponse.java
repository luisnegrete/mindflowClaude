package com.negrete.mindflow.dto.analytics;

/**
 * Resumen general de productividad del usuario.
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
public record ProductivitySummaryResponse(
        long totalTasksCreated,
        long totalTasksCompleted,
        double completionRate, // porcentaje: completadas / creadas × 100
        long totalFocusMinutes, // suma de duration_seconds / 60
        int currentStreak,
        int currentLevel,
        int experiencePoints) {
}
