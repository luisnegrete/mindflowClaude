package com.negrete.mindflow.dto.analytics;

/**
 * Índice de Flow: correlación entre tiempo de enfoque y bienestar.
 * Fórmula: promedio de (duration_minutes × happiness_score) últimos 30 días.
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
public record FlowIndexResponse(
        double flowIndex, // valor calculado
        double avgFocusMinutes, // promedio de minutos por sesión
        double avgHappinessScore, // promedio de happiness_score
        long totalSessionsAnalyzed) {
}