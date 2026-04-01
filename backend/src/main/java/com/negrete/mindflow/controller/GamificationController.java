package com.negrete.mindflow.controller;

import com.negrete.mindflow.dto.gamification.GamificationSummaryResponse;
import com.negrete.mindflow.service.GamificationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para el módulo de gamificación.
 * Expone el resumen de XP, nivel y streak del usuario autenticado.
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
@RestController
@RequestMapping("/api/v1/gamification")
@RequiredArgsConstructor
@Tag(name = "Gamification", description = "Resumen de XP, nivel y streak del usuario")
public class GamificationController {

    private final GamificationService gamificationService;

    @GetMapping("/summary")
    @Operation(summary = "Obtener resumen de gamificación")
    public ResponseEntity<GamificationSummaryResponse> summary(
            @AuthenticationPrincipal UserDetails principal) {

        return ResponseEntity.ok(
                gamificationService.getSummary(principal.getUsername()));
    }
}
