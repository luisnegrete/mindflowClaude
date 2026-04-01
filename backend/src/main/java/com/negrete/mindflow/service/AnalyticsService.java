package com.negrete.mindflow.service;

import com.negrete.mindflow.dto.analytics.FlowIndexResponse;
import com.negrete.mindflow.dto.analytics.ProductivitySummaryResponse;
import com.negrete.mindflow.dto.analytics.WeeklyIntentionResponse;
import com.negrete.mindflow.entity.TaskLog;
import com.negrete.mindflow.entity.TaskStatus;
import com.negrete.mindflow.entity.User;
import com.negrete.mindflow.repository.TaskLogRepository;
import com.negrete.mindflow.repository.TaskRepository;
import com.negrete.mindflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

/**
 * Servicio de analytics. Calcula métricas de productividad, intención vs
 * realidad y el Índice de Flow del usuario.
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private static final int FLOW_INDEX_DAYS = 30;

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final TaskLogRepository taskLogRepository;

    // ── UC-01: Resumen de productividad ───────────────────────

    @Transactional(readOnly = true)
    public ProductivitySummaryResponse getSummary(String email) {
        User user = resolveUser(email);

        long totalCreated = taskRepository.countByUserUserId(user.getUserId());
        long totalCompleted = taskRepository.countByUserUserIdAndStatus(
                user.getUserId(), TaskStatus.COMPLETED);

        double completionRate = totalCreated > 0
                ? (double) totalCompleted / totalCreated * 100.0
                : 0.0;

        long focusSeconds = taskLogRepository.sumFocusSecondsByUserId(user.getUserId());

        return new ProductivitySummaryResponse(
                totalCreated,
                totalCompleted,
                Math.round(completionRate * 10.0) / 10.0,
                focusSeconds / 60,
                user.getStreakCount(),
                user.getLevel(),
                user.getExperiencePoints());
    }

    // ── UC-02: Intención vs Realidad semanal ──────────────────

    @Transactional(readOnly = true)
    public WeeklyIntentionResponse getWeeklyIntention(String email, LocalDate anyDayOfWeek) {
        User user = resolveUser(email);
        LocalDate monday = anyDayOfWeek.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate sunday = monday.plusDays(6);

        long planned = taskRepository.countByUserUserIdAndPlanningWeek(user.getUserId(), monday);
        long completed = taskRepository.countCompletedByUserIdAndPlanningWeek(user.getUserId(), monday);

        double fulfillmentRate = planned > 0
                ? Math.round((double) completed / planned * 1000.0) / 10.0
                : 0.0;

        long plannedMinutes = taskRepository.sumPlannedMinutesForWeek(user.getUserId(), monday);
        long focusSeconds = taskLogRepository.sumFocusSecondsForWeek(user.getUserId(), monday);

        return new WeeklyIntentionResponse(
                monday, sunday,
                planned, completed,
                fulfillmentRate,
                plannedMinutes,
                focusSeconds / 60);
    }

    // ── UC-03: Índice de Flow ─────────────────────────────────

    @Transactional(readOnly = true)
    public FlowIndexResponse getFlowIndex(String email) {
        User user = resolveUser(email);

        ZonedDateTime since = ZonedDateTime.now(ZoneOffset.UTC).minusDays(FLOW_INDEX_DAYS);
        List<TaskLog> logs = taskLogRepository.findLogsForFlowIndex(user.getUserId(), since);

        if (logs.isEmpty()) {
            return new FlowIndexResponse(0.0, 0.0, 0.0, 0);
        }

        double totalFlow = 0.0;
        double totalMinutes = 0.0;
        double totalHappiness = 0.0;

        for (TaskLog log : logs) {
            double minutes = log.getDurationSeconds() / 60.0;
            double happiness = log.getHappinessScore();
            totalFlow += minutes * happiness;
            totalMinutes += minutes;
            totalHappiness += happiness;
        }

        long count = logs.size();
        double flowIndex = Math.round(totalFlow / count * 10.0) / 10.0;
        double avgMinutes = Math.round(totalMinutes / count * 10.0) / 10.0;
        double avgHappiness = Math.round(totalHappiness / count * 10.0) / 10.0;

        return new FlowIndexResponse(flowIndex, avgMinutes, avgHappiness, count);
    }

    // ── Helper ────────────────────────────────────────────────

    private User resolveUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado."));
    }
}