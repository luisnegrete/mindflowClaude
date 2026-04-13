package com.negrete.mindflow.service;

import com.negrete.mindflow.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Scheduler diario que aplica penalizaciones de XP a usuarios que
 * no completaron sus tareas No Negociables al cierre del día (23:55).
 *
 * Penalización: −20 XP por tarea NN incumplida.
 *
 * @author José Luis Negrete
 * @version 1.0
 * @since 2026-04
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DailyPenaltyScheduler {

    private final TaskRepository taskRepository;
    private final GamificationService gamificationService;

    @Scheduled(cron = "0 55 23 * * *")
    public void applyNonNegotiablePenalties() {
        LocalDate today = LocalDate.now();
        log.info("Scheduler NN penalties — evaluando tareas del {}", today);

        List<Object[]> rows = taskRepository.findUsersWithIncompleteNonNegotiableTasks(today);

        for (Object[] row : rows) {
            Integer userId  = ((Number) row[0]).intValue();
            long    taskCount = ((Number) row[1]).longValue();
            int     xpLost  = (int) (taskCount * GamificationService.XP_NN_PENALTY);

            log.info("Usuario {} — {} tarea(s) NN incumplida(s), penalización: -{} XP",
                    userId, taskCount, xpLost);

            gamificationService.applyPenaltyAndSave(userId, xpLost, "nn_task_incomplete");
        }

        log.info("Scheduler NN penalties completado — {} usuario(s) penalizados", rows.size());
    }
}
