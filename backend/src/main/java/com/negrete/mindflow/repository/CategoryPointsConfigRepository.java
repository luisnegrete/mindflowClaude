package com.negrete.mindflow.repository;

import com.negrete.mindflow.entity.CategoryPointsConfig;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio para `category_points_config`.
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
public interface CategoryPointsConfigRepository extends JpaRepository<CategoryPointsConfig, Integer> {
}