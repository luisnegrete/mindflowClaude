package com.negrete.mindflow.dto.gamification;

import com.negrete.mindflow.entity.GamificationEventType;

import java.time.ZonedDateTime;
import java.util.List;

/**
 * Respuesta del resumen de gamificación del usuario.
 * Incluye nivel actual, XP, progreso al siguiente nivel y streak.
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
public record GamificationSummaryResponse(
        int level,
        String levelLabel,
        int experiencePoints,
        int xpForNextLevel, // XP requerido para el siguiente nivel
        int xpProgress, // XP acumulado desde el nivel actual
        int streakCount,
        List<RecentEvent> recentEvents) {
    public record RecentEvent(
            GamificationEventType eventType,
            int pointsEarned,
            ZonedDateTime createdAt) {
    }
}