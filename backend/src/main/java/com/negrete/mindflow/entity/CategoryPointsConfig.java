package com.negrete.mindflow.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Entidad JPA que mapea `category_points_config`.
 * Define los puntos base y multiplicadores por categoría.
 * Si una tarea no tiene categoría, el servicio usa valores default.
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
@Entity
@Table(name = "category_points_config")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryPointsConfig {

    @Id
    @Column(name = "category_id")
    private Integer categoryId;

    @Column(name = "base_points", nullable = false)
    private Integer basePoints;

    @Column(name = "multiplier_nn", nullable = false)
    private BigDecimal multiplierNn;

    @Column(name = "multiplier_happy", nullable = false)
    private BigDecimal multiplierHappy;
}