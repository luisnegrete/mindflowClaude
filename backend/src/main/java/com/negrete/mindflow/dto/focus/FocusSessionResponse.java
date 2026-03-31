package com.negrete.mindflow.dto.focus;

import com.negrete.mindflow.focus.FocusSession;

import java.time.Instant;

/**
 * DTO para la respuesta de una sesión de enfoque (FocusSessionResponse).
 * Contiene información sobre el estado y el tiempo de una sesión de enfoque
 * activa.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
public record FocusSessionResponse(
        Integer taskId,
        FocusSession.SessionStatus status,
        Instant startTime,
        long elapsedSeconds,
        long totalPausedSeconds) {
    public static FocusSessionResponse from(FocusSession session) {
        return new FocusSessionResponse(
                session.getTaskId(),
                session.getStatus(),
                session.getStartTime(),
                session.elapsedSeconds(),
                session.getTotalPausedSeconds());
    }
}