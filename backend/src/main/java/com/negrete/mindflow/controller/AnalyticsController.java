package com.negrete.mindflow.controller;

import com.negrete.mindflow.dto.analytics.CategoryAnalyticsResponse;
import com.negrete.mindflow.dto.analytics.FlowIndexResponse;
import com.negrete.mindflow.dto.analytics.IncompleteTaskResponse;
import com.negrete.mindflow.dto.analytics.ProductivitySummaryResponse;
import com.negrete.mindflow.dto.analytics.SessionDataPoint;
import com.negrete.mindflow.dto.analytics.WeeklyIntentionResponse;
import com.negrete.mindflow.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controlador REST para analytics de productividad.
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
@Tag(name = "Analytics", description = "Métricas de productividad, Intención vs Realidad e Índice de Flow")
@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @Operation(summary = "Resumen general de productividad del usuario")
    @GetMapping("/summary")
    public ResponseEntity<ProductivitySummaryResponse> summary(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(analyticsService.getSummary(principal.getUsername()));
    }

    @Operation(summary = "Intención vs Realidad de una semana", description = "Pasa cualquier día de la semana en ?date=. Devuelve tareas planificadas vs completadas.")
    @GetMapping("/weekly")
    public ResponseEntity<WeeklyIntentionResponse> weekly(
            @AuthenticationPrincipal UserDetails principal,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now().toString()}") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(analyticsService.getWeeklyIntention(principal.getUsername(), date));
    }

    @Operation(summary = "Índice de Flow de los últimos 30 días", description = "Correlación entre tiempo de enfoque y bienestar: promedio de (minutos × happiness_score).")
    @GetMapping("/flow-index")
    public ResponseEntity<FlowIndexResponse> flowIndex(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(analyticsService.getFlowIndex(principal.getUsername()));
    }

    @Operation(summary = "Desglose de tareas completadas y tiempo real por categoría")
    @GetMapping("/categories")
    public ResponseEntity<List<CategoryAnalyticsResponse>> categories(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(analyticsService.getCategoryAnalytics(principal.getUsername()));
    }

    @Operation(summary = "Sesiones individuales de enfoque para scatter plot (últimos 30 días)")
    @GetMapping("/sessions")
    public ResponseEntity<List<SessionDataPoint>> sessions(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(analyticsService.getFocusSessions(principal.getUsername()));
    }

    @Operation(summary = "Tareas incompletas del usuario (PENDING, IN_PROGRESS, PAUSED)")
    @GetMapping("/incomplete-tasks")
    public ResponseEntity<List<IncompleteTaskResponse>> incompleteTasks(
            @AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(analyticsService.getIncompleteTasks(principal.getUsername()));
    }
}
