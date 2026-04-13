package com.negrete.mindflow.service;

import com.negrete.mindflow.dto.gamification.GamificationSummaryResponse;
import com.negrete.mindflow.entity.*;
import com.negrete.mindflow.event.TaskCompletedEvent;
import com.negrete.mindflow.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Servicio de gamificación. Escucha TaskCompletedEvent y aplica:
 * cálculo de XP, subida de nivel y actualización de streak.
 * Desacoplado del Task Service mediante Spring Application Events.
 * También expone el resumen de gamificación para el perfil del usuario.
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GamificationService {

    // Valores default si la tarea no tiene categoría configurada
    private static final int DEFAULT_BASE_POINTS = 10;
    private static final BigDecimal DEFAULT_MULTIPLIER_NN = new BigDecimal("2.0");
    private static final BigDecimal DEFAULT_MULTIPLIER_HAPPY = new BigDecimal("1.2");
    private static final int HAPPY_SCORE_THRESHOLD = 5;

    // Penalizaciones
    private static final int XP_STREAK_PENALTY = 10;
    public  static final int XP_NN_PENALTY     = 20;

    private final UserRepository userRepository;
    private final TaskLogRepository taskLogRepository;
    private final GamificationEventRepository gamificationEventRepository;
    private final CategoryPointsConfigRepository categoryPointsConfigRepository;
    private final LevelThresholdRepository levelThresholdRepository;

    // ── UC-01/02/03/04: Listener del evento ──────────────────
    // AFTER_COMMIT garantiza que la tarea ya esté committed antes de procesar

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onTaskCompleted(TaskCompletedEvent event) {
        log.debug("Procesando gamificación para tarea {} del usuario {}",
                event.getTaskId(), event.getUserId());

        User user = userRepository.findById(event.getUserId()).orElse(null);
        if (user == null)
            return;

        // 1. Calcular XP
        int xpEarned = calculateXp(event);

        // 2. Registrar evento TASK_COMPLETED
        gamificationEventRepository.save(GamificationEvent.builder()
                .userId(user.getUserId())
                .taskId(event.getTaskId())
                .eventType(GamificationEventType.TASK_COMPLETED)
                .pointsEarned(xpEarned)
                .multiplier(resolveMultiplier(event))
                .meta(Map.of("taskId", event.getTaskId(), "xpEarned", xpEarned))
                .build());

        // 3. Actualizar XP del usuario
        user.setExperiencePoints(user.getExperiencePoints() + xpEarned);

        // 4. Evaluar subida de nivel
        checkLevelUp(user);

        // 5. Actualizar streak
        updateStreak(user);

        userRepository.save(user);
    }

    // ── UC-06: Resumen ────────────────────────────────────────

    @Transactional(readOnly = true)
    public GamificationSummaryResponse getSummary(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado."));

        LevelThreshold currentLevel = levelThresholdRepository
                .findByLevel(user.getLevel())
                .orElse(new LevelThreshold(1, 0, "Principiante"));

        LevelThreshold nextLevel = levelThresholdRepository
                .findByLevel(user.getLevel() + 1)
                .orElse(null);

        int xpForNext = nextLevel != null ? nextLevel.getXpRequired() : user.getExperiencePoints();
        int xpProgress = user.getExperiencePoints() - currentLevel.getXpRequired();

        List<GamificationSummaryResponse.RecentEvent> recentEvents = gamificationEventRepository
                .findTop10ByUserIdOrderByCreatedAtDesc(user.getUserId())
                .stream()
                .map(e -> new GamificationSummaryResponse.RecentEvent(
                        e.getEventType(), e.getPointsEarned(), e.getCreatedAt()))
                .toList();

        return new GamificationSummaryResponse(
                user.getLevel(),
                currentLevel.getLabel(),
                user.getExperiencePoints(),
                xpForNext,
                Math.max(0, xpProgress),
                user.getStreakCount(),
                recentEvents);
    }

    // ── Helpers privados ──────────────────────────────────────

    private int calculateXp(TaskCompletedEvent event) {
        CategoryPointsConfig config = event.getCategoryId() != null
                ? categoryPointsConfigRepository.findById(event.getCategoryId()).orElse(null)
                : null;

        int base = config != null ? config.getBasePoints() : DEFAULT_BASE_POINTS;
        BigDecimal multNn = config != null ? config.getMultiplierNn() : DEFAULT_MULTIPLIER_NN;
        BigDecimal multHappy = config != null ? config.getMultiplierHappy() : DEFAULT_MULTIPLIER_HAPPY;

        BigDecimal xp = BigDecimal.valueOf(base);

        if (event.isNonNegotiable()) {
            xp = xp.multiply(multNn);
        }

        if (hasHappyScore(event.getTaskId())) {
            xp = xp.multiply(multHappy);
        }

        return xp.setScale(0, RoundingMode.HALF_UP).intValue();
    }

    private BigDecimal resolveMultiplier(TaskCompletedEvent event) {
        BigDecimal m = BigDecimal.ONE;
        if (event.isNonNegotiable())
            m = m.multiply(DEFAULT_MULTIPLIER_NN);
        if (hasHappyScore(event.getTaskId()))
            m = m.multiply(DEFAULT_MULTIPLIER_HAPPY);
        return m;
    }

    private boolean hasHappyScore(Integer taskId) {
        return taskLogRepository.findByTaskIdOrderByStartTimeDesc(taskId)
                .stream()
                .findFirst()
                .map(log -> log.getHappinessScore() != null
                        && log.getHappinessScore() >= HAPPY_SCORE_THRESHOLD)
                .orElse(false);
    }

    private void checkLevelUp(User user) {
        levelThresholdRepository.findByLevel(user.getLevel() + 1).ifPresent(next -> {
            if (user.getExperiencePoints() >= next.getXpRequired()) {
                user.setLevel(user.getLevel() + 1);
                gamificationEventRepository.save(GamificationEvent.builder()
                        .userId(user.getUserId())
                        .eventType(GamificationEventType.LEVEL_UP)
                        .pointsEarned(0)
                        .multiplier(BigDecimal.ONE)
                        .meta(Map.of("newLevel", user.getLevel()))
                        .build());
                log.info("Usuario {} subió al nivel {}", user.getUserId(), user.getLevel());
            }
        });
    }

    private void updateStreak(User user) {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        LocalDate last = user.getLastStreakDate();

        GamificationEventType streakEvent;

        if (last == null || last.isBefore(yesterday)) {
            boolean wasActiveStreak = last != null && user.getStreakCount() > 1;
            user.setStreakCount(1);
            streakEvent = GamificationEventType.STREAK_RESET;

            if (wasActiveStreak) {
                applyPenalty(user, XP_STREAK_PENALTY, "streak_reset");
            }
        } else if (last.equals(yesterday)) {
            // Día consecutivo
            user.setStreakCount(user.getStreakCount() + 1);
            streakEvent = GamificationEventType.STREAK_INCREMENT;
        } else {
            // Ya completó una tarea hoy — no contar doble
            return;
        }

        user.setLastStreakDate(today);

        gamificationEventRepository.save(GamificationEvent.builder()
                .userId(user.getUserId())
                .eventType(streakEvent)
                .pointsEarned(0)
                .multiplier(BigDecimal.ONE)
                .meta(Map.of("streakCount", user.getStreakCount()))
                .build());
    }

    // ── Penalizaciones (racha rota + tareas NN incumplidas) ───────────────────

    /**
     * Aplica una penalización de XP al usuario, registra el evento XP_PENALTY,
     * verifica bajada de nivel y persiste el usuario.
     * Llamado desde el listener de eventos (racha rota) y desde el scheduler diario.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void applyPenaltyAndSave(Integer userId, int xpLost, String reason) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return;
        applyPenalty(user, xpLost, reason);
        userRepository.save(user);
    }

    /** Descuenta XP (mínimo 0), registra el evento y evalúa bajada de nivel.
     *  No guarda el usuario — el llamador debe hacer save. */
    private void applyPenalty(User user, int xpLost, String reason) {
        int newXp = Math.max(0, user.getExperiencePoints() - xpLost);
        user.setExperiencePoints(newXp);

        gamificationEventRepository.save(GamificationEvent.builder()
                .userId(user.getUserId())
                .eventType(GamificationEventType.XP_PENALTY)
                .pointsEarned(-xpLost)
                .multiplier(BigDecimal.ONE)
                .meta(Map.of("xpLost", xpLost, "reason", reason))
                .build());

        checkLevelDown(user);
    }

    /** Baja de nivel si el XP actual queda por debajo del umbral del nivel actual.
     *  Protección de piso: nivel 1, XP 0. */
    private void checkLevelDown(User user) {
        if (user.getLevel() <= 1) return;

        levelThresholdRepository.findByLevel(user.getLevel()).ifPresent(current -> {
            if (user.getExperiencePoints() < current.getXpRequired()) {
                user.setLevel(user.getLevel() - 1);
                gamificationEventRepository.save(GamificationEvent.builder()
                        .userId(user.getUserId())
                        .eventType(GamificationEventType.LEVEL_DOWN)
                        .pointsEarned(0)
                        .multiplier(BigDecimal.ONE)
                        .meta(Map.of("newLevel", user.getLevel()))
                        .build());
                log.info("Usuario {} bajó al nivel {}", user.getUserId(), user.getLevel());
            }
        });
    }
}
