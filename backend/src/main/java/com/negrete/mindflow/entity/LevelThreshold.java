package com.negrete.mindflow.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad JPA que mapea `level_thresholds`.
 * Define cuánto XP acumulado se necesita para alcanzar cada nivel.
 * Fórmula del seed: xp_required = ROUND(100 × level^1.5)
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
@Entity
@Table(name = "level_thresholds")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LevelThreshold {

    @Id
    private Integer level;

    @Column(name = "xp_required", nullable = false)
    private Integer xpRequired;

    @Column(length = 50)
    private String label;
}