package com.negrete.mindflow.dto.focus;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * DTO para la solicitud de finalización de enfoque (StopFocusRequest). Contiene
 * información sobre la carga cognitiva, la puntuación de felicidad y una nota
 * opcional sobre interrupciones durante la sesión de enfoque.
 * Este DTO se utiliza en el endpoint POST /focus/stop para finalizar una sesión
 * de enfoque activa.
 * Los campos cognitiveLoad y happinessScore son obligatorios y deben ser
 * enteros
 * entre 1 y 5, representando la carga cognitiva percibida y la puntuación de
 * felicidad del usuario durante la sesión de enfoque, respectivamente. La
 * interrupciónNote es opcional
 * y puede contener cualquier texto que el usuario desee agregar sobre
 * interrupciones o eventos relevantes que ocurrieron durante la sesión de
 * enfoque. Esta información es crucial para el análisis de productividad y la
 * generación de insights en MindFlow.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */

public record StopFocusRequest(

        @NotNull @Min(1) @Max(5) Integer cognitiveLoad,

        @NotNull @Min(1) @Max(5) Integer happinessScore,

        // Nota opcional sobre interrupciones durante la sesión
        String interruptionNote) {
}
