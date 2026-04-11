package com.negrete.mindflow.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Map;

/**
 * Entidad JPA que mapea la tabla `tasks` del schema v1.3.
 *
 * El campo raw_data (JSONB) permite captura rápida sin estructura
 * definida — filosofía "Fricción Cero" del Quick-In.
 * El campo planning_week se asigna al momento de la planificación (S5) y es
 * inmutable
 * para permitir análisis de intención vs realidad.
 * La relación con User es ManyToOne, ya que un usuario puede tener múltiples
 * tareas.
 * La categoría se maneja como un Integer nullable, ya que la asociación se
 * realiza en S5 (Planning) y no es obligatoria al crear la tarea.
 * El uso de Lombok reduce el boilerplate de getters, setters, constructores,
 * etc., facilitando el desarrollo y mantenimiento de la clase.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
@Entity
@Table(name = "tasks")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "task_id")
    private Integer taskId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // category_id: nullable, se asocia en S5 (Planning)
    @Column(name = "category_id")
    private Integer categoryId;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Priority priority;

    @Builder.Default
    @Column(name = "is_non_negotiable", nullable = false)
    private Boolean isNonNegotiable = false;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStatus status = TaskStatus.RAW;

    // JSONB: captura de datos sin estructura para Quick-In
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "raw_data", columnDefinition = "jsonb")
    private Map<String, Object> rawData;

    @Builder.Default
    @Column(name = "estimated_minutes")
    private Integer estimatedMinutes = 0;

    @Column(name = "target_date")
    private LocalDate targetDate;

    // Inmutable tras su asignación — para analytics Intención vs Realidad
    @Column(name = "planning_week")
    private LocalDate planningWeek;

    // FK nullable a sí misma — trazabilidad de clones por diferimiento
    @Column(name = "parent_task_id")
    private Integer parentTaskId;

    @Builder.Default
    @Column(name = "focus_elapsed_seconds", nullable = false)
    private Integer focusElapsedSeconds = 0;

    @Column(name = "completed_at")
    private ZonedDateTime completedAt;

    @Builder.Default
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt = ZonedDateTime.now();

    // ──────────────────────────────────────────────────────────
    // Enum anidado para prioridad (refleja el CHECK del schema)
    // ──────────────────────────────────────────────────────────
    public enum Priority {
        LOW, MEDIUM, HIGH
    }
}