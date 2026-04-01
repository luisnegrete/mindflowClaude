package com.negrete.mindflow.repository;

import com.negrete.mindflow.entity.GamificationEvent;
import com.negrete.mindflow.entity.GamificationEventType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositorio para `gamification_events`.
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
public interface GamificationEventRepository extends JpaRepository<GamificationEvent, Integer> {

    List<GamificationEvent> findTop10ByUserIdOrderByCreatedAtDesc(Integer userId);

    List<GamificationEvent> findByUserIdAndEventTypeOrderByCreatedAtDesc(
            Integer userId, GamificationEventType eventType);
}