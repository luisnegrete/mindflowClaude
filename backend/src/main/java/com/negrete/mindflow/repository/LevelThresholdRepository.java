package com.negrete.mindflow.repository;

import com.negrete.mindflow.entity.LevelThreshold;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio para `level_thresholds`.
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
public interface LevelThresholdRepository extends JpaRepository<LevelThreshold, Integer> {

    // Obtiene el umbral del siguiente nivel
    Optional<LevelThreshold> findByLevel(Integer level);
}