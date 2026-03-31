package com.negrete.mindflow.dto.planning;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * Request para asignar una tarea a una semana de planificación.
 * targetDate es opcional — se puede asignar al contenedor sin fecha exacta.
 * Se asume que el controlador normalizará weekDate al lunes de esa semana para
 * facilitar consultas posteriores.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
public record WeekAssignRequest(

        @NotNull(message = "La fecha de la semana es requerida") LocalDate weekDate, // cualquier día de la semana
                                                                                     // destino; se normaliza al lunes

        LocalDate targetDate // fecha exacta dentro de esa semana (opcional)
) {
}
