package com.negrete.mindflow.controller;

import com.negrete.mindflow.dto.planning.SmartPickResponse;
import com.negrete.mindflow.dto.planning.WeekAssignRequest;
import com.negrete.mindflow.dto.planning.WeeklyContainerResponse;
import com.negrete.mindflow.dto.task.TaskResponse;
import com.negrete.mindflow.service.PlanningService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controlador para la planificación de tareas.
 * Incluye:
 * - Asignar tareas a semanas de planificación.
 * - Obtener el contenedor semanal con tareas y metadatos.
 * - Smart Pick: sugerencias de tareas para el día actual basadas en capacidad
 * disponible.
 * Se asume que la autenticación se maneja a nivel de seguridad y el controlador
 * recibe el email del usuario autenticado para resolver su identidad.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
@RestController
@RequestMapping("/api/v1/planning")
@RequiredArgsConstructor
@Tag(name = "Planning", description = "Contenedor semanal, asignación de semana y Smart Pick")
public class PlanningController {

    private final PlanningService planningService;

    // Asignar tarea a una semana
    @PutMapping("/tasks/{id}/week")
    @Operation(summary = "Asignar tarea a una semana")
    public ResponseEntity<TaskResponse> assignToWeek(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Integer id,
            @Valid @RequestBody WeekAssignRequest request) {

        return ResponseEntity.ok(
                planningService.assignToWeek(principal.getUsername(), id, request));
    }

    // Contenedor semanal — ?date=2026-03-31 (cualquier día de la semana)
    @GetMapping("/week")
    @Operation(summary = "Obtener contenedor semanal", description = "Pasa cualquier día de la semana en ?date=. Devuelve tareas planificadas, capacidad y metadatos.")
    public ResponseEntity<WeeklyContainerResponse> getWeek(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now().toString()}") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        return ResponseEntity.ok(
                planningService.getWeeklyContainer(principal.getUsername(), date));
    }

    // Diferir tarea rezagada — crea clon en RAW y marca original como DEFERRED
    @PostMapping("/tasks/{id}/defer")
    @Operation(summary = "Diferir tarea rezagada", description = "Marca la tarea original como DEFERRED y crea un clon en estado RAW para retomar en otra semana.")
    public ResponseEntity<TaskResponse> deferTask(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                planningService.deferTask(principal.getUsername(), id));
    }

    // Tareas rezagadas — PENDING/IN_PROGRESS/PAUSED de semanas anteriores
    @GetMapping("/overdue")
    @Operation(summary = "Tareas rezagadas", description = "Devuelve tareas PENDING, IN_PROGRESS o PAUSED cuya semana de planificación ya pasó.")
    public ResponseEntity<List<TaskResponse>> getOverdueTasks(
            @AuthenticationPrincipal UserDetails principal) {

        return ResponseEntity.ok(
                planningService.getOverdueTasks(principal.getUsername()));
    }

    // Smart Pick para hoy
    @GetMapping("/smart-pick")
    @Operation(summary = "Smart Pick para hoy", description = "Sugerencias de tareas para el día actual basadas en capacidad disponible, sin target_date o con target_date <= hoy, estado PENDING, ordenadas por no negociable, prioridad y fecha de creación.")
    public ResponseEntity<SmartPickResponse> smartPick(
            @AuthenticationPrincipal UserDetails principal) {

        return ResponseEntity.ok(planningService.smartPick(principal.getUsername()));
    }
}
