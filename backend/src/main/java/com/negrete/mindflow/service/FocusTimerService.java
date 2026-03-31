package com.negrete.mindflow.service;

import com.negrete.mindflow.dto.focus.FocusSessionResponse;
import com.negrete.mindflow.dto.focus.NudgeMessage;
import com.negrete.mindflow.dto.focus.StartFocusRequest;
import com.negrete.mindflow.dto.focus.StopFocusRequest;
import com.negrete.mindflow.entity.Task;
import com.negrete.mindflow.entity.TaskLog;
import com.negrete.mindflow.entity.TaskStatus;
import com.negrete.mindflow.entity.User;
import com.negrete.mindflow.focus.FocusSession;
import com.negrete.mindflow.focus.FocusSessionRepository;
import com.negrete.mindflow.repository.TaskLogRepository;
import com.negrete.mindflow.repository.TaskRepository;
import com.negrete.mindflow.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

/**
 * Servicio para gestionar el temporizador de enfoque (Focus Timer) y la lógica
 * de Smart-Nudge.
 * Proporciona métodos para iniciar, pausar, reanudar, detener y consultar la
 * sesión de enfoque actual de un usuario.
 * Implementa un proceso programado que verifica la inactividad de las sesiones
 * activas y envía nudges o auto-pausa según corresponda.
 * Utiliza Redis para almacenar las sesiones de enfoque en tiempo real, y
 * PostgreSQL para registrar los logs de tareas completadas.
 * Este servicio es fundamental para la funcionalidad de enfoque de MindFlow,
 * permitiendo a los usuarios gestionar su tiempo de enfoque y recibir
 * recordatorios inteligentes para mejorar su productividad.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class FocusTimerService {

    private static final long NUDGE_THRESHOLD_SECONDS = 600; // 10 minutos
    private static final long AUTO_PAUSE_THRESHOLD_SECONDS = 720; // 12 minutos

    private final FocusSessionRepository sessionRepo;
    private final TaskRepository taskRepository;
    private final TaskLogRepository taskLogRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    // ── UC-01: Iniciar sesión ─────────────────────────────────

    @Transactional
    public FocusSessionResponse start(String email, StartFocusRequest request) {
        User user = resolveUser(email);

        sessionRepo.findByUserId(user.getUserId()).ifPresent(s -> {
            throw new IllegalStateException("Ya existe una sesión activa. Pausa o detén la sesión actual primero.");
        });

        Task task = taskRepository.findByTaskIdAndUserUserId(request.taskId(), user.getUserId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Tarea %d no encontrada.".formatted(request.taskId())));

        if (task.getStatus() == TaskStatus.COMPLETED) {
            throw new IllegalStateException("No se puede iniciar una sesión en una tarea completada.");
        }

        if (task.getStatus() == TaskStatus.RAW) {
            task.setStatus(TaskStatus.PENDING);
            taskRepository.save(task);
        }

        Instant now = Instant.now();
        FocusSession session = FocusSession.builder()
                .userId(user.getUserId())
                .taskId(task.getTaskId())
                .status(FocusSession.SessionStatus.ACTIVE)
                .startTime(now)
                .lastHeartbeat(now)
                .build();

        sessionRepo.save(session);
        return FocusSessionResponse.from(session);
    }

    // ── UC-04: Pausar ─────────────────────────────────────────

    public FocusSessionResponse pause(String email) {
        User user = resolveUser(email);
        FocusSession session = resolveSession(user.getUserId());

        if (session.getStatus() != FocusSession.SessionStatus.ACTIVE) {
            throw new IllegalStateException("Solo se puede pausar una sesión activa.");
        }

        session.setStatus(FocusSession.SessionStatus.PAUSED);
        session.setPausedAt(Instant.now());
        sessionRepo.save(session);
        return FocusSessionResponse.from(session);
    }

    // ── UC-05: Reanudar ───────────────────────────────────────

    public FocusSessionResponse resume(String email) {
        User user = resolveUser(email);
        FocusSession session = resolveSession(user.getUserId());

        if (session.getStatus() != FocusSession.SessionStatus.PAUSED) {
            throw new IllegalStateException("Solo se puede reanudar una sesión pausada.");
        }

        long pausedSeconds = Instant.now().getEpochSecond() - session.getPausedAt().getEpochSecond();
        session.setTotalPausedSeconds(session.getTotalPausedSeconds() + pausedSeconds);
        session.setStatus(FocusSession.SessionStatus.ACTIVE);
        session.setPausedAt(null);
        session.setNudgeSentAt(null);
        session.setLastHeartbeat(Instant.now());
        sessionRepo.save(session);
        return FocusSessionResponse.from(session);
    }

    // ── UC-06: Detener y registrar ────────────────────────────

    @Transactional
    public FocusSessionResponse stop(String email, StopFocusRequest request) {
        User user = resolveUser(email);
        FocusSession session = resolveSession(user.getUserId());

        Instant endTime = Instant.now();

        // Si estaba pausada, suma el tiempo de pausa actual
        if (session.getStatus() == FocusSession.SessionStatus.PAUSED && session.getPausedAt() != null) {
            long pausedSeconds = endTime.getEpochSecond() - session.getPausedAt().getEpochSecond();
            session.setTotalPausedSeconds(session.getTotalPausedSeconds() + pausedSeconds);
        }

        // Crear task_log en PostgreSQL
        TaskLog taskLog = TaskLog.builder()
                .taskId(session.getTaskId())
                .userId(user.getUserId())
                .startTime(ZonedDateTime.ofInstant(session.getStartTime(), ZoneOffset.UTC))
                .endTime(ZonedDateTime.ofInstant(endTime, ZoneOffset.UTC))
                .cognitiveLoad(request.cognitiveLoad())
                .happinessScore(request.happinessScore())
                .interruptionNote(request.interruptionNote())
                .logSource(TaskLog.LogSource.TIMER)
                .build();

        taskLogRepository.save(taskLog);

        // Marcar tarea como IN_PROGRESS si no lo estaba
        taskRepository.findByTaskIdAndUserUserId(session.getTaskId(), user.getUserId())
                .ifPresent(task -> {
                    if (task.getStatus() == TaskStatus.PENDING) {
                        task.setStatus(TaskStatus.IN_PROGRESS);
                        taskRepository.save(task);
                    }
                });

        session.setStatus(FocusSession.SessionStatus.COMPLETED);
        sessionRepo.delete(user.getUserId());

        return FocusSessionResponse.from(session);
    }

    // ── UC-07: Consultar sesión actual ────────────────────────

    public FocusSessionResponse getSession(String email) {
        User user = resolveUser(email);
        FocusSession session = resolveSession(user.getUserId());
        return FocusSessionResponse.from(session);
    }

    // ── UC-02: Heartbeat ──────────────────────────────────────

    public void heartbeat(String email) {
        User user = resolveUser(email);
        sessionRepo.findByUserId(user.getUserId()).ifPresent(session -> {
            if (session.getStatus() == FocusSession.SessionStatus.ACTIVE) {
                session.setLastHeartbeat(Instant.now());
                session.setNudgeSentAt(null); // cancela cualquier nudge pendiente
                sessionRepo.save(session);
            }
        });
    }

    // ── UC-03: Smart-Nudge (scheduler) ───────────────────────

    @Scheduled(fixedRate = 60_000) // cada minuto
    public void checkInactivity() {
        Instant now = Instant.now();

        for (String userIdStr : sessionRepo.findAllActiveUserIds()) {
            try {
                Integer userId = Integer.parseInt(userIdStr);
                sessionRepo.findByUserId(userId).ifPresent(session -> {
                    if (session.getStatus() != FocusSession.SessionStatus.ACTIVE)
                        return;

                    long secondsSinceHeartbeat = now.getEpochSecond()
                            - session.getLastHeartbeat().getEpochSecond();

                    if (secondsSinceHeartbeat >= AUTO_PAUSE_THRESHOLD_SECONDS) {
                        // Auto-pausa por inactividad
                        session.setStatus(FocusSession.SessionStatus.PAUSED);
                        session.setPausedAt(now);
                        sessionRepo.save(session);

                        sendToUser(userId, new NudgeMessage(
                                "AUTO_PAUSE",
                                "Tu sesión fue pausada automáticamente por inactividad.",
                                session.elapsedSeconds()));
                        log.info("Auto-pause aplicado al usuario {}", userId);

                    } else if (secondsSinceHeartbeat >= NUDGE_THRESHOLD_SECONDS
                            && session.getNudgeSentAt() == null) {
                        // Enviar nudge (solo una vez)
                        session.setNudgeSentAt(now);
                        sessionRepo.save(session);

                        sendToUser(userId, new NudgeMessage(
                                "NUDGE",
                                "¿Sigues ahí? Llevas 10 minutos sin actividad.",
                                session.elapsedSeconds()));
                    }
                });
            } catch (Exception e) {
                log.error("Error procesando inactividad para userId {}", userIdStr, e);
            }
        }
    }

    // ── Helpers ───────────────────────────────────────────────

    private void sendToUser(Integer userId, NudgeMessage message) {
        messagingTemplate.convertAndSendToUser(
                userId.toString(), "/queue/focus", message);
    }

    private User resolveUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado: " + email));
    }

    private FocusSession resolveSession(Integer userId) {
        return sessionRepo.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "No hay sesión de enfoque activa."));
    }
}
