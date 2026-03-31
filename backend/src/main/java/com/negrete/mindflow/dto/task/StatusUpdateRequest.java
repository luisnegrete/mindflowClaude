package com.negrete.mindflow.dto.task;

import com.negrete.mindflow.entity.TaskStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Request para transición de estado de una tarea.
 * El servicio valida que la transición sea válida según la máquina de estados.
 */
public record StatusUpdateRequest(

        @NotNull(message = "El nuevo estado es requerido")
        TaskStatus status
) {}