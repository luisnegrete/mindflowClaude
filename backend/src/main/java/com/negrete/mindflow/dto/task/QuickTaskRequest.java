package com.negrete.mindflow.dto.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Map;

/**
 * Request para Quick-In: captura rápida con fricción mínima.
 * Solo el título es requerido. Todo lo demás es opcional.
 * El campo rawData permite añadir metadatos no estructurados.
 * 
 * RNF-01: respuesta <150ms, mínima fricción.
 * Se utiliza en TaskController.quickCreate para crear tareas de forma rápida
 * sin necesidad de llenar todos los campos de TaskRequest.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
public record QuickTaskRequest(

                @NotBlank(message = "El título no puede estar vacío") @Size(max = 255, message = "El título no puede superar 255 caracteres") String title,

                // Metadatos adicionales en formato libre (voz, imagen, URL, etc.)
                Map<String, Object> rawData) {
}