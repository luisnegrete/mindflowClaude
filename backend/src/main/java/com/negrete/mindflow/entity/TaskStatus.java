package com.negrete.mindflow.entity;

/**
 * Estados posibles de una tarea en MindFlow.
 *
 * Máquina de estados:
 * RAW → PENDING → IN_PROGRESS → COMPLETED
 * ↕
 * PAUSED
 *
 * RAW — captura rápida sin estructura (Quick-In)
 * PENDING — enriquecida, lista para planificar
 * IN_PROGRESS — en ejecución activa
 * PAUSED — pausada durante el Modo Enfoque
 * COMPLETED — finalizada (inmutable)
 * 
 * Las transiciones de estado se validan en el servicio para garantizar la
 * integridad del flujo de trabajo. Por ejemplo, no se puede pasar de RAW a
 * IN_PROGRESS sin pasar por PENDING, y una tarea COMPLETED no puede cambiar de
 * estado.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
public enum TaskStatus {
    RAW,
    PENDING,
    IN_PROGRESS,
    PAUSED,
    COMPLETED,
    DEFERRED
}