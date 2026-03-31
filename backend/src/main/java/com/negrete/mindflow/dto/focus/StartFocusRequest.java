package com.negrete.mindflow.dto.focus;

import jakarta.validation.constraints.NotNull;

/**
 * DTO para la solicitud de inicio de enfoque (StartFocusRequest). Contiene el
 * ID de la tarea que el usuario desea enfocar.
 * Este DTO se utiliza en el endpoint POST /focus/start para iniciar una nueva
 * sesión de enfoque.
 * El campo taskId es obligatorio y debe ser un entero que corresponda a una
 * tarea existente del usuario autenticado.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
public record StartFocusRequest(
        @NotNull(message = "El ID de la tarea es requerido") Integer taskId) {
}
