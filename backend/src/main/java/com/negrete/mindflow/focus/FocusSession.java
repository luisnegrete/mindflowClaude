package com.negrete.mindflow.focus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Clase que representa una sesión de enfoque (FocusSession) para un usuario y
 * una tarea específica.
 * Contiene información sobre el estado de la sesión, tiempos de inicio, pausa y
 * reanuda, así como el cálculo del tiempo transcurrido.
 * La sesión puede estar en estado ACTIVE, PAUSED o COMPLETED.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FocusSession {

    private Integer userId;
    private Integer taskId;

    @Builder.Default
    private SessionStatus status = SessionStatus.ACTIVE;

    private Instant startTime;
    private Instant pausedAt;

    @Builder.Default
    private long totalPausedSeconds = 0;

    // Tiempo acumulado de sesiones anteriores para esta tarea
    @Builder.Default
    private long accumulatedSeconds = 0;

    private Instant lastHeartbeat;

    // Se marca cuando el Smart-Nudge fue enviado (para detectar timeout)
    private Instant nudgeSentAt;

    // ── Cálculo de tiempo transcurrido ─────────────────────────
    public long elapsedSeconds() {
        Instant end = (status == SessionStatus.PAUSED && pausedAt != null)
                ? pausedAt
                : Instant.now();
        long currentSessionSeconds = (end.getEpochSecond() - startTime.getEpochSecond()) - totalPausedSeconds;
        return accumulatedSeconds + currentSessionSeconds;
    }

    public enum SessionStatus {
        ACTIVE, PAUSED, COMPLETED
    }
}
