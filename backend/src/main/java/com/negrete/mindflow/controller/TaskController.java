package com.negrete.mindflow.controller;

import com.negrete.mindflow.dto.task.QuickTaskRequest;
import com.negrete.mindflow.dto.task.StatusUpdateRequest;
import com.negrete.mindflow.dto.task.TaskRequest;
import com.negrete.mindflow.dto.task.TaskResponse;
import com.negrete.mindflow.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    // ── Quick-In: captura rápida ──────────────────────────────
    // RNF-01: respuesta <150ms, mínima fricción
    @PostMapping("/quick")
    public ResponseEntity<TaskResponse> quickCreate(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody QuickTaskRequest request) {

        TaskResponse response = taskService.quickCreate(principal.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ── CRUD completo ─────────────────────────────────────────

    @PostMapping
    public ResponseEntity<TaskResponse> create(
            @AuthenticationPrincipal UserDetails principal,
            @Valid @RequestBody TaskRequest request) {

        TaskResponse response = taskService.create(principal.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<TaskResponse>> list(
            @AuthenticationPrincipal UserDetails principal) {

        return ResponseEntity.ok(taskService.listByUser(principal.getUsername()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getById(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Integer id) {

        return ResponseEntity.ok(taskService.getById(principal.getUsername(), id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> update(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Integer id,
            @Valid @RequestBody TaskRequest request) {

        return ResponseEntity.ok(taskService.update(principal.getUsername(), id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponse> updateStatus(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Integer id,
            @Valid @RequestBody StatusUpdateRequest request) {

        return ResponseEntity.ok(taskService.updateStatus(principal.getUsername(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserDetails principal,
            @PathVariable Integer id) {

        taskService.delete(principal.getUsername(), id);
        return ResponseEntity.noContent().build();
    }
}