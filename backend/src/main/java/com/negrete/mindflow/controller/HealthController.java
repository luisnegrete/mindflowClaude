package com.negrete.mindflow.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.time.Instant;
import java.util.Map;

/**
 * Endpoint de verificación de salud de la API.
 *
 * Propósito S2: confirmar que Spring Boot arrancó correctamente,
 * que Flyway aplicó las migraciones y que la conexión a BD existe.
 *
 * Responde en GET /api/v1/health con el estado de la app y la versión.
 * Se puede probar desde VSCode con el archivo http/health.http.
 *
 * Este endpoint permanece en producción — es útil para el healthcheck
 * de Docker y para los pipelines de CI/CD en S17.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Health", description = "Endpoint de verificación de salud de la API")
public class HealthController {

    @Value("${spring.application.name}")
    private String appName;

    @GetMapping("/health")
    @Operation(summary = "Verificar salud de la API", description = "Confirma que Spring Boot arrancó, Flyway aplicó migraciones y conexión a BD existe. Responde con estado, nombre de app, versión y timestamp.")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "app", appName,
                "version", "0.0.1-SNAPSHOT",
                "timestamp", Instant.now().toString()));
    }
}
