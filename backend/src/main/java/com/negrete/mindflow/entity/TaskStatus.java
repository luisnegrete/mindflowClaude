package com.negrete.mindflow.entity;

/**
 * Estados posibles de una tarea en MindFlow.
 *
 * Máquina de estados:
 *   RAW → PENDING → IN_PROGRESS → COMPLETED
 *                 ↕
 *               PAUSED
 *
 * RAW       — captura rápida sin estructura (Quick-In)
 * PENDING   — enriquecida, lista para planificar
 * IN_PROGRESS — en ejecución activa
 * PAUSED    — pausada durante el Modo Enfoque
 * COMPLETED — finalizada (inmutable)
 */
public enum TaskStatus {
    RAW,
    PENDING,
    IN_PROGRESS,
    PAUSED,
    COMPLETED
}