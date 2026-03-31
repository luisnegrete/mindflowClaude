package com.negrete.mindflow.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

/**
 * Entidad JPA que mapea la tabla `task_logs` del schema v1.3.
 *
 * duration_seconds es una columna GENERATED ALWAYS en PostgreSQL
 * (calculada automáticamente). Hibernate no debe intentar insertarla.
 * La entidad incluye campos para almacenar información sobre la tarea, el
 * usuario, tiempos de inicio y fin, duración calculada, carga cognitiva,
 * puntuación de felicidad, notas de interrupción y la fuente del log (timer,
 * manual o recuperación por WebSocket).
 * Esta entidad se utiliza para registrar cada sesión de enfoque completada, lo
 * que es crucial para el análisis de productividad y la generación de insights
 * en MindFlow.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
@Entity
@Table(name = "task_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private Integer logId;

    @Column(name = "task_id", nullable = false)
    private Integer taskId;

    // Denormalizado de tasks.user_id (ver GAP-02 en schema)
    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "start_time", nullable = false)
    private ZonedDateTime startTime;

    @Column(name = "end_time")
    private ZonedDateTime endTime;

    // GENERATED ALWAYS: solo lectura, PostgreSQL lo calcula automáticamente
    @Column(name = "duration_seconds", insertable = false, updatable = false)
    private Integer durationSeconds;

    @Column(name = "cognitive_load")
    private Integer cognitiveLoad;

    @Column(name = "happiness_score")
    private Integer happinessScore;

    @Column(name = "interruption_note", length = 255)
    private String interruptionNote;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "log_source", length = 20)
    private LogSource logSource = LogSource.TIMER;

    public enum LogSource {
        TIMER, MANUAL, WEBSOCKET_RECOVERY
    }
}
