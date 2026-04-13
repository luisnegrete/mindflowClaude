package com.negrete.mindflow.service;

import com.negrete.mindflow.dto.planning.SmartPickResponse;
import com.negrete.mindflow.dto.planning.WeekAssignRequest;
import com.negrete.mindflow.dto.planning.WeeklyContainerResponse;
import com.negrete.mindflow.dto.task.TaskResponse;
import com.negrete.mindflow.entity.Task;
import com.negrete.mindflow.entity.TaskStatus;
import com.negrete.mindflow.entity.User;
import com.negrete.mindflow.repository.TaskRepository;
import com.negrete.mindflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Servicio para la lógica de planificación de tareas.
 * Incluye:
 * - Asignar tareas a semanas de planificación (con validaciones de estado y
 * fechas).
 * - Obtener el contenedor semanal con tareas y metadatos.
 * - Smart Pick: sugerencias de tareas para el día actual basadas en capacidad
 * disponible.
 * Se asume que el controlador se encargará de la autenticación y pasará el
 * email del usuario para resolver su identidad.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */

@Service
@RequiredArgsConstructor
public class PlanningService {

    private static final int DEFAULT_DAILY_CAPACITY_MIN = 480; // 8 horas

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    // ── Asignar tarea a semana ────────────────────────────────

    @Transactional
    public TaskResponse assignToWeek(String email, Integer taskId, WeekAssignRequest request) {
        User user = resolveUser(email);
        Task task = resolveTask(taskId, user.getUserId());

        if (task.getStatus() == TaskStatus.COMPLETED) {
            throw new IllegalStateException("No se puede replanificar una tarea completada.");
        }

        LocalDate monday = toMonday(request.weekDate());

        // planning_week es inmutable: solo se asigna la primera vez
        if (task.getPlanningWeek() != null) {
            throw new IllegalStateException(
                    "La tarea ya fue asignada a la semana del " + task.getPlanningWeek() + " y no puede reasignarse.");
        }
        task.setPlanningWeek(monday);

        // targetDate sí puede actualizarse
        if (request.targetDate() != null) {
            LocalDate sunday = monday.plusDays(6);
            if (request.targetDate().isBefore(monday) || request.targetDate().isAfter(sunday)) {
                throw new IllegalArgumentException(
                        "targetDate debe estar dentro de la semana (%s – %s)."
                                .formatted(monday, sunday));
            }
            task.setTargetDate(request.targetDate());
        }

        // Si estaba en RAW, promover a PENDING al planificar
        if (task.getStatus() == TaskStatus.RAW) {
            task.setStatus(TaskStatus.PENDING);
        }

        return TaskResponse.from(taskRepository.save(task));
    }

    // ── Contenedor semanal ────────────────────────────────────

    @Transactional(readOnly = true)
    public WeeklyContainerResponse getWeeklyContainer(String email, LocalDate anyDayOfWeek) {
        User user = resolveUser(email);
        LocalDate monday = toMonday(anyDayOfWeek);
        LocalDate sunday = monday.plusDays(6);

        List<Task> tasks = taskRepository
                .findByUserUserIdAndPlanningWeekOrderByIsNonNegotiableDescPriorityAsc(
                        user.getUserId(), monday);

        List<TaskResponse> responses = tasks.stream().map(TaskResponse::from).toList();

        int totalMinutes = tasks.stream()
                .mapToInt(t -> t.getEstimatedMinutes() != null ? t.getEstimatedMinutes() : 0)
                .sum();

        long nnCount = tasks.stream().filter(Task::getIsNonNegotiable).count();

        return new WeeklyContainerResponse(
                monday, sunday,
                tasks.size(),
                totalMinutes,
                (int) nnCount,
                responses);
    }

    // ── Diferir tarea rezagada ────────────────────────────────

    @Transactional
    public TaskResponse deferTask(String email, Integer taskId) {
        User user = resolveUser(email);
        Task original = resolveTask(taskId, user.getUserId());

        LocalDate currentMonday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        if (original.getPlanningWeek() == null || !original.getPlanningWeek().isBefore(currentMonday)) {
            throw new IllegalStateException(
                    "Solo se pueden diferir tareas de semanas anteriores.");
        }

        if (original.getStatus() == TaskStatus.COMPLETED || original.getStatus() == TaskStatus.DEFERRED) {
            throw new IllegalStateException(
                    "La tarea ya está en estado " + original.getStatus() + " y no puede diferirse.");
        }

        // Marcar original como DEFERRED
        original.setStatus(TaskStatus.DEFERRED);
        taskRepository.save(original);

        // Crear clon con los mismos metadatos, sin semana asignada (vuelve al Inbox)
        Task clone = Task.builder()
                .user(user)
                .title(original.getTitle())
                .description(original.getDescription())
                .priority(original.getPriority())
                .isNonNegotiable(original.getIsNonNegotiable())
                .estimatedMinutes(original.getEstimatedMinutes())
                .categoryId(original.getCategoryId())
                .rawData(original.getRawData())
                .status(TaskStatus.RAW)
                .parentTaskId(original.getTaskId())
                .build();

        if (clone == null) throw new IllegalStateException("Error al construir el clon de la tarea.");
        return TaskResponse.from(taskRepository.save(clone));
    }

    // ── Tareas rezagadas ──────────────────────────────────────

    @Transactional(readOnly = true)
    public List<TaskResponse> getOverdueTasks(String email) {
        User user = resolveUser(email);
        LocalDate currentMonday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return taskRepository.findOverdueTasks(user.getUserId(), currentMonday)
                .stream().map(TaskResponse::from).toList();
    }

    // ── Smart Pick ────────────────────────────────────────────
    // Sugerencias de tareas para el día actual basadas en capacidad disponible.

    @Transactional(readOnly = true)
    public SmartPickResponse smartPick(String email) {
        User user = resolveUser(email);
        LocalDate today = LocalDate.now();

        // Capacidad comprometida = tiempo real de tareas COMPLETED + estimado de tareas activas.
        // Mismo criterio que DayColumn: libera capacidad cuando las tareas terminan
        // más rápido de lo estimado, manteniéndolo consistente con lo que ve el usuario.
        int completedMinutes = taskRepository.sumActualMinutesCompletedForDate(user.getUserId(), today);
        int activeMinutes    = taskRepository.sumEstimatedMinutesActiveForDate(user.getUserId(), today);
        int alreadyPlanned   = completedMinutes + activeMinutes;
        int available = Math.max(0, DEFAULT_DAILY_CAPACITY_MIN - alreadyPlanned);

        // Grupos de prioridad:
        //   1 = planificadas para hoy (PENDING + targetDate = hoy)
        //   2 = activas (IN_PROGRESS / PAUSED)
        //   3 = inbox (targetDate nulo)
        //   4 = rezagadas (targetDate < hoy)
        // Dentro de cada grupo: NN primero, HIGH→MEDIUM→LOW→sin prioridad, luego createdAt.
        // Se ordena en Java porque ORDER BY priority ASC en SQL es alfabético
        // (HIGH, LOW, MEDIUM) y no respeta el orden de negocio.
        Map<String, Integer> priorityRank = Map.of("HIGH", 1, "MEDIUM", 2, "LOW", 3);

        List<Task> candidates = taskRepository
                .findCandidatesForSmartPick(user.getUserId(), today)
                .stream()
                .sorted(Comparator
                        .comparingInt((Task t) -> {
                            if (today.equals(t.getTargetDate()) && t.getStatus() == TaskStatus.PENDING) return 1;
                            if (t.getStatus() == TaskStatus.IN_PROGRESS || t.getStatus() == TaskStatus.PAUSED) return 2;
                            if (t.getTargetDate() == null) return 3;
                            return 4; // rezagadas
                        })
                        .thenComparing(Task::getIsNonNegotiable, Comparator.reverseOrder())
                        .thenComparingInt(t -> t.getPriority() != null
                                ? priorityRank.getOrDefault(t.getPriority().name(), 4)
                                : 4)
                        .thenComparing(Task::getCreatedAt))
                .toList();

        // Selecciona tareas hasta llenar la capacidad disponible.
        // Las tareas con targetDate = hoy ya están contadas en alreadyPlanned,
        // por lo que no se suman a accumulated (evita doble conteo).
        List<TaskResponse> suggestions = new ArrayList<>();

        for (Task candidate : candidates) {
            int estimated = candidate.getEstimatedMinutes() != null
                    ? candidate.getEstimatedMinutes()
                    : 0;

            boolean alreadyPlannedToday = today.equals(candidate.getTargetDate());
            boolean isActive = candidate.getStatus() == TaskStatus.IN_PROGRESS
                    || candidate.getStatus() == TaskStatus.PAUSED;
            // Sin tiempo estimado: se incluye para que el usuario lo asigne en el panel
            boolean hasNoEstimate = estimated == 0;
            // Con tiempo estimado: solo si cabe en la capacidad disponible del día
            boolean fitsCapacity = estimated <= available;

            if (alreadyPlannedToday || isActive || hasNoEstimate || fitsCapacity) {
                suggestions.add(TaskResponse.from(candidate));
            }
        }

        return new SmartPickResponse(
                today,
                DEFAULT_DAILY_CAPACITY_MIN,
                alreadyPlanned,
                available,
                suggestions);
    }

    // ── Helpers ───────────────────────────────────────────────

    // Normaliza cualquier fecha de la semana al lunes correspondiente
    private LocalDate toMonday(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    // Resuelve usuario por email, lanza excepción si no existe
    private User resolveUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado: " + email));
    }

    // Resuelve tarea por ID y usuario, lanza excepción si no existe o no pertenece
    // al usuario
    private Task resolveTask(Integer taskId, Integer userId) {
        return taskRepository.findByTaskIdAndUserUserId(taskId, userId)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException(
                        "Tarea %d no encontrada o no pertenece al usuario.".formatted(taskId)));
    }
}
