package com.negrete.mindflow.controller;

import com.negrete.mindflow.service.FocusTimerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;

/**
 * Controlador WebSocket para manejar los latidos (heartbeats) de las sesiones
 * de enfoque en tiempo real. Este controlador recibe mensajes STOMP enviados
 * por los clientes cada 30 segundos a través del endpoint /app/focus/heartbeat.
 * El propósito de este controlador es actualizar el estado de la sesión de
 * enfoque activa del usuario en el servidor, lo que permite detectar si el
 * usuario sigue activo o si ha perdido la conexión. Al recibir un latido, el
 * controlador delega la lógica de actualización al FocusTimerService, que se
 * encarga de mantener el estado de la sesión de enfoque y de manejar cualquier
 * lógica relacionada con la expiración de sesiones inactivas. Este mecanismo es
 * esencial para garantizar que las sesiones de enfoque se gestionen
 * correctamente y que los usuarios reciban notificaciones oportunas sobre el
 * estado de sus sesiones, mejorando así la experiencia de usuario y la
 * efectividad de la aplicación MindFlow.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */

@Controller
@RequiredArgsConstructor
@Tag(name = "Focus WebSocket", description = "Controlador WebSocket para manejar latidos de sesiones de enfoque en tiempo real")
public class FocusWebSocketController {

    private final FocusTimerService focusTimerService;

    // El cliente envía un frame STOMP a /app/focus/heartbeat cada 30s
    @MessageMapping("/focus/heartbeat")
    @Operation(summary = "Enviar latido de sesión de enfoque")
    public void heartbeat(@AuthenticationPrincipal UserDetails principal) {
        if (principal != null) {
            focusTimerService.heartbeat(principal.getUsername());
        }
    }
}