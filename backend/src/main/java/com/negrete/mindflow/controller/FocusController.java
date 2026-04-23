package com.negrete.mindflow.controller;

import com.negrete.mindflow.dto.focus.FocusSessionResponse;
import com.negrete.mindflow.dto.focus.StartFocusRequest;
import com.negrete.mindflow.dto.focus.StopFocusRequest;
import com.negrete.mindflow.service.FocusTimerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la gestión de sesiones de enfoque (Focus Sessions) en
 * la aplicación MindFlow. Este controlador maneja las solicitudes relacionadas
 * con el inicio, pausa, reanudación y finalización de sesiones de enfoque, así
 * como la consulta del estado actual de una sesión activa.
 * Cada endpoint está protegido y requiere que el usuario esté autenticado,
 * utilizando la información del usuario autenticado para asociar las sesiones
 * de enfoque con el usuario correcto. El controlador delega la lógica de
 * negocio a FocusTimerService, que se encarga de gestionar el estado y los
 * tiempos de las sesiones de enfoque.
 * Endpoints:
 * - POST /focus/start: Inicia una nueva sesión de enfoque para una tarea
 * específica.
 * - POST /focus/pause: Pausa la sesión de enfoque activa.
 * - POST /focus/resume: Reanuda una sesión de enfoque pausada.
 * - POST /focus/stop: Finaliza la sesión de enfoque activa, registrando la
 * carga cognitiva, la puntuación de felicidad y cualquier nota sobre
 * interrupciones.
 * - GET /focus/session: Obtiene el estado actual de la sesión de enfoque activa
 * del usuario.
 * Cada método del controlador devuelve un ResponseEntity con un
 * FocusSessionResponse que contiene la información relevante sobre la sesión de
 * enfoque, como el estado actual, el tiempo transcurrido y cualquier otra
 * información pertinente. Este controlador es esencial para la funcionalidad de
 * gestión de sesiones de enfoque en MindFlow, permitiendo a los usuarios
 * controlar y monitorear su productividad en tiempo real.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */

@RestController
@RequestMapping("/api/v1/focus")
@RequiredArgsConstructor
@Tag(name = "Focus", description = "Gestión de sesiones de enfoque: iniciar, pausar, reanudar, finalizar y consultar sesión activa")
public class FocusController {

    private final FocusTimerService focusTimerService;

    @PostMapping("/start")
    @Operation(summary = "Iniciar sesión de enfoque")
    public ResponseEntity<FocusSessionResponse> start(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody StartFocusRequest request) {
        return ResponseEntity.ok(focusTimerService.start(principal.getUsername(), request));
    }

    @PostMapping("/pause")
    @Operation(summary = "Pausar sesión de enfoque")
    public ResponseEntity<FocusSessionResponse> pause(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(focusTimerService.pause(principal.getUsername()));
    }

    @PostMapping("/resume")
    @Operation(summary = "Reanudar sesión de enfoque")
    public ResponseEntity<FocusSessionResponse> resume(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(focusTimerService.resume(principal.getUsername()));
    }

    @PostMapping("/stop")
    @Operation(summary = "Finalizar sesión de enfoque")
    public ResponseEntity<FocusSessionResponse> stop(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody StopFocusRequest request) {
        return ResponseEntity.ok(focusTimerService.stop(principal.getUsername(), request));
    }

    @PostMapping("/abandon")
    @Operation(summary = "Abandonar sesión de enfoque (registra TaskLog parcial, tarea queda PAUSED)")
    public ResponseEntity<Void> abandon(
            @AuthenticationPrincipal UserDetails principal) {
        focusTimerService.abandon(principal.getUsername());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/heartbeat")
    @Operation(summary = "Registrar actividad del usuario (fallback REST para el heartbeat WebSocket)")
    public ResponseEntity<Void> heartbeat(
            @AuthenticationPrincipal UserDetails principal) {
        focusTimerService.heartbeat(principal.getUsername());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/session")
    @Operation(summary = "Obtener sesión de enfoque activa. 204 si no hay sesión activa.")
    public ResponseEntity<FocusSessionResponse> getSession(
            @AuthenticationPrincipal UserDetails principal) {
        return focusTimerService.getSession(principal.getUsername())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }
}