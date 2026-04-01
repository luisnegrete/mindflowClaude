package com.negrete.mindflow.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.ZonedDateTime;
import java.util.Map;

/**
 * Entidad JPA que mapea la tabla `gamification_events` del schema v1.3.
 * Registra cada acción de gamificación para trazabilidad y analytics.
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
@Entity
@Table(name = "gamification_events")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GamificationEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id")
    private Integer eventId;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "task_id")
    private Integer taskId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 30)
    private GamificationEventType eventType;

    @Builder.Default
    @Column(name = "points_earned", nullable = false)
    private Integer pointsEarned = 0;

    @Builder.Default
    @Column(name = "multiplier", nullable = false)
    private java.math.BigDecimal multiplier = java.math.BigDecimal.ONE;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> meta;

    @Builder.Default
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt = ZonedDateTime.now();
}