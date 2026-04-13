package com.negrete.mindflow.entity;

/**
 * Tipos de eventos de gamificación registrados en `gamification_events`.
 * Refleja el CHECK constraint del schema v1.3.
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
public enum GamificationEventType {
    TASK_COMPLETED,
    STREAK_INCREMENT,
    STREAK_RESET,
    STREAK_FREEZE_USED,
    LEVEL_UP,
    LEVEL_DOWN,
    XP_PENALTY,
    BADGE_UNLOCKED
}