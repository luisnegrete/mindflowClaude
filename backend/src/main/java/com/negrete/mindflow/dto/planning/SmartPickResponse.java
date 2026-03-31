package com.negrete.mindflow.dto.planning;

import com.negrete.mindflow.dto.task.TaskResponse;

import java.time.LocalDate;
import java.util.List;

/**
 * Sugerencias de tareas para el día actual basadas en capacidad disponible.
 * Incluye:
 * - date: fecha de las sugerencias (normalmente hoy).
 * - dailyCapacityMinutes: capacidad total del usuario para el día (default
 * 480).
 * - minutesAlreadyPlanned: minutos ya comprometidos para hoy (tareas con
 * target_date = hoy y estado PENDING o IN_PROGRESS).
 * - minutesAvailable: capacidad restante (capacity - already planned).
 * - suggestions: lista de tareas sugeridas para llenar la capacidad disponible,
 * ordenadas por no negociable, prioridad y fecha de creación.
 * Se asume que el controlador calculará estos valores a partir de las tareas
 * del usuario y la configuración de capacidad.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
public record SmartPickResponse(
        LocalDate date,
        int dailyCapacityMinutes, // capacidad total del usuario (default 480)
        int minutesAlreadyPlanned, // ya comprometidos para hoy
        int minutesAvailable, // capacidad - ya planificados
        List<TaskResponse> suggestions) {
}
