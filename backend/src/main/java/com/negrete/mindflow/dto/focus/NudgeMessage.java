package com.negrete.mindflow.dto.focus;

/**
 * Mensaje enviado al cliente por WebSocket cuando se detecta inactividad.
 * type: NUDGE (aviso) | AUTO_PAUSE (pausa ejecutada automáticamente)
 * message: texto descriptivo del evento elapsedSeconds: tiempo transcurrido en
 * la sesión de enfoque al momento del evento
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
public record NudgeMessage(
        String type,
        String message,
        long elapsedSeconds) {
}