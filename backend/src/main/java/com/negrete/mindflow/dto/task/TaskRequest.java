package com.negrete.mindflow.dto.task;

import com.negrete.mindflow.entity.Task.Priority;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Map;

/**
 * Request para crear o actualizar una tarea con datos completos.
 * A diferencia de QuickTaskRequest, permite especificar todos los campos.
 * 
 * Las anotaciones de validación aseguran que el título sea obligatorio y no
 * supere los 255 caracteres, y que el tiempo estimado no sea negativo.
 * El campo rawData permite añadir metadatos no estructurados adicionales.
 * Se utiliza en TaskController.createTask y TaskController.updateTask para
 * manejar la creación y actualización de tareas con todos los detalles.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
public record TaskRequest(

                @NotBlank(message = "El título no puede estar vacío") @Size(max = 255, message = "El título no puede superar 255 caracteres") String title,

                String description,

                Priority priority,

                Boolean isNonNegotiable,

                @Min(value = 0, message = "El tiempo estimado no puede ser negativo") Integer estimatedMinutes,

                LocalDate targetDate,

                Integer categoryId,

                Map<String, Object> rawData) {
}