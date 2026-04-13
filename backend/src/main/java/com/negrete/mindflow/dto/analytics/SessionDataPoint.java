package com.negrete.mindflow.dto.analytics;

/**
 * Punto de datos individual para el scatter plot de Flow (cognitivo vs felicidad).
 *
 * @param focusMinutes   Duración real de la sesión en minutos
 * @param cognitiveLoad  Carga cognitiva reportada (1–5)
 * @param happinessScore Felicidad reportada (1–5)
 */
public record SessionDataPoint(
        double focusMinutes,
        int cognitiveLoad,
        int happinessScore) {
}