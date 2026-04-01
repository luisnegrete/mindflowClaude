package com.negrete.mindflow.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * Evento publicado cuando una tarea cambia a estado COMPLETED.
 * Desacopla el Task Service del Gamification Service siguiendo
 * el patrón Observer de Spring.
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
@Getter
public class TaskCompletedEvent extends ApplicationEvent {

    private final Integer userId;
    private final Integer taskId;
    private final boolean isNonNegotiable;
    private final Integer categoryId;

    public TaskCompletedEvent(Object source, Integer userId, Integer taskId,
            boolean isNonNegotiable, Integer categoryId) {
        super(source);
        this.userId = userId;
        this.taskId = taskId;
        this.isNonNegotiable = isNonNegotiable;
        this.categoryId = categoryId;
    }
}