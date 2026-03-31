package com.negrete.mindflow.dto.task;

import com.negrete.mindflow.entity.TaskStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Request para transición de estado de una tarea.
 * El servicio valida que la transición sea válida según la máquina de estados.
 * Se utiliza en TaskController.updateStatus para actualizar solo el estado de
 * una tarea sin modificar otros campos.
 * Si la transición no es válida, el servicio lanza una excepción que se traduce
 * en un 409 Conflict.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
public record StatusUpdateRequest(

                @NotNull(message = "El nuevo estado es requerido") TaskStatus status) {
}