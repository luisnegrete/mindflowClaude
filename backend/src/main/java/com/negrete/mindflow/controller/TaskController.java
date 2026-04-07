package com.negrete.mindflow.controller;

import com.negrete.mindflow.dto.task.QuickTaskRequest;
import com.negrete.mindflow.dto.task.StatusUpdateRequest;
import com.negrete.mindflow.dto.task.TaskRequest;
import com.negrete.mindflow.dto.task.TaskResponse;
import com.negrete.mindflow.service.TaskService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión de tareas.
 * Proporciona endpoints para crear, listar, obtener por ID, actualizar, cambiar
 * estado y eliminar tareas.
 * Todos los endpoints requieren autenticación JWT y operan sobre las tareas del
 * usuario autenticado.
 * Endpoints:
 * - POST /api/v1/tasks/quick: creación rápida de tarea con solo título
 * (RNF-01).
 * - POST /api/v1/tasks: creación completa de tarea con todos los campos.
 * - GET /api/v1/tasks: lista todas las tareas del usuario.
 * - GET /api/v1/tasks/{id}: obtiene una tarea por su ID.
 * - PUT /api/v1/tasks/{id}: actualiza todos los campos de una tarea.
 * - PATCH /api/v1/tasks/{id}/status: actualiza solo el estado de una tarea.
 * - DELETE /api/v1/tasks/{id}: elimina una tarea por su ID.
 * Cada método delega la lógica de negocio al TaskService, pasando el username
 * del usuario autenticado para garantizar que solo se acceda a las tareas
 * propias.
 * Respuestas de error (manejadas por GlobalExceptionHandler):
 * - 404 Not Found: tarea no encontrada o sin permisos.
 * - 400 Bad Request: validaciones fallidas (e.g., título vacío, estado
 * inválido).
 * - 409 Conflict: violaciones de reglas de negocio (e.g., transición de estado
 * inválida, tarea completada inmutable, límite de tareas NN).
 * Esta implementación proporciona una API REST completa para la gestión de
 * tareas, con un enfoque en la seguridad, validación y manejo de errores,
 * siguiendo las mejores prácticas de diseño de APIs.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "Gestión de tareas: Quick-In, CRUD y máquina de estados")
public class TaskController {

    private final TaskService taskService;

    // ── Quick-In: captura rápida ──────────────────────────────
    // RNF-01: respuesta <150ms, mínima fricción
    @PostMapping("/quick")
    @Operation(summary = "Quick-In: captura rápida con solo título")
    public ResponseEntity<TaskResponse> quickCreate(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody QuickTaskRequest request) {

        TaskResponse response = taskService.quickCreate(principal.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ── CRUD completo ─────────────────────────────────────────

    @PostMapping
    @Operation(summary = "Crear tarea completa")
    public ResponseEntity<TaskResponse> create(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody TaskRequest request) {

        TaskResponse response = taskService.create(principal.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Listar tareas del usuario, opcionalmente filtradas por status")
    public ResponseEntity<List<TaskResponse>> list(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam(required = false) com.negrete.mindflow.entity.TaskStatus status) {

        return ResponseEntity.ok(taskService.listByUser(principal.getUsername(), status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener tarea por ID")
    public ResponseEntity<TaskResponse> getById(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Integer id) {

        return ResponseEntity.ok(taskService.getById(principal.getUsername(), id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar tarea completa")
    public ResponseEntity<TaskResponse> update(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Integer id,
            @Valid @RequestBody TaskRequest request) {

        return ResponseEntity.ok(taskService.update(principal.getUsername(), id, request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Actualizar solo el estado de la tarea")
    public ResponseEntity<TaskResponse> updateStatus(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Integer id,
            @Valid @RequestBody StatusUpdateRequest request) {

        return ResponseEntity.ok(taskService.updateStatus(principal.getUsername(), id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar tarea por ID")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Integer id) {

        taskService.delete(principal.getUsername(), id);
        return ResponseEntity.noContent().build();
    }
}