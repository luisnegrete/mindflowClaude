package com.negrete.mindflow.service;

import com.negrete.mindflow.dto.task.QuickTaskRequest;
import com.negrete.mindflow.dto.task.StatusUpdateRequest;
import com.negrete.mindflow.dto.task.TaskRequest;
import com.negrete.mindflow.dto.task.TaskResponse;
import com.negrete.mindflow.entity.Task;
import com.negrete.mindflow.entity.TaskStatus;
import com.negrete.mindflow.entity.User;
import com.negrete.mindflow.repository.TaskRepository;
import com.negrete.mindflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Servicio de tareas. Contiene la lógica de negocio para gestionar tareas.
 * Implementa la máquina de estados para validar transiciones de estado.
 * Proporciona métodos para crear, listar, obtener por ID, actualizar, cambiar
 * estado y eliminar tareas.
 * Cada método recibe el email del usuario autenticado para garantizar que solo
 * se acceda a las tareas propias.
 * Las transiciones de estado válidas se definen en el mapa VALID_TRANSITIONS.
 * Si se intenta una transición no permitida, se lanza una excepción que se
 * traduce en un 409 Conflict.
 * Las tareas completadas son inmutables y no pueden ser modificadas ni cambiar
 * de estado.
 * Cuando una tarea cambia a COMPLETED, se publica un TaskCompletedEvent con los
 * detalles necesarios para que el GamificationService procese la gamificación
 * de forma desacoplada.
 * El método quickCreate permite crear una tarea con solo título y rawData,
 * ideal para integraciones rápidas o importación de datos, y asigna el estado
 * RAW por defecto.
 * En resumen, este servicio centraliza toda la lógica relacionada con la
 * gestión de tareas, asegurando que las reglas de negocio y las validaciones se
 * apliquen de manera consistente en toda la aplicación, y facilita la
 * integración con otros servicios como el de gamificación a través de eventos.
 * 
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final UserRepository userRepository;

    // ── Máquina de estados ────────────────────────────────────
    // Define las transiciones válidas: origen → destinos permitidos
    private static final Map<TaskStatus, Set<TaskStatus>> VALID_TRANSITIONS = Map.of(
            TaskStatus.RAW, EnumSet.of(TaskStatus.PENDING),
            TaskStatus.PENDING, EnumSet.of(TaskStatus.IN_PROGRESS, TaskStatus.RAW),
            TaskStatus.IN_PROGRESS, EnumSet.of(TaskStatus.PAUSED, TaskStatus.COMPLETED),
            TaskStatus.PAUSED, EnumSet.of(TaskStatus.IN_PROGRESS, TaskStatus.COMPLETED),
            TaskStatus.COMPLETED, EnumSet.noneOf(TaskStatus.class));

    // ── Quick-In ──────────────────────────────────────────────

    @Transactional
    public TaskResponse quickCreate(String email, QuickTaskRequest request) {
        User user = resolveUser(email);

        Task task = Task.builder()
                .user(user)
                .title(request.title())
                .rawData(request.rawData())
                .status(TaskStatus.RAW)
                .build();

        return TaskResponse.from(taskRepository.save(task));
    }

    // ── CRUD completo ─────────────────────────────────────────

    @Transactional
    public TaskResponse create(String email, TaskRequest request) {
        User user = resolveUser(email);

        if (Boolean.TRUE.equals(request.isNonNegotiable())) {
            LocalDate effectiveDate = request.targetDate() != null ? request.targetDate() : LocalDate.now();
            long count = taskRepository.countNonNegotiableForDate(user.getUserId(), effectiveDate);
            if (count >= 3) {
                throw new IllegalStateException(
                        "Límite de 3 No Negociables alcanzado para el día " + effectiveDate);
            }
        }

        Task task = Task.builder()
                .user(user)
                .title(request.title())
                .description(request.description())
                .priority(request.priority())
                .isNonNegotiable(request.isNonNegotiable() != null ? request.isNonNegotiable() : false)
                .estimatedMinutes(request.estimatedMinutes() != null ? request.estimatedMinutes() : 0)
                .targetDate(request.targetDate())
                .categoryId(request.categoryId())
                .rawData(request.rawData())
                .status(TaskStatus.PENDING)
                .build();

        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> listByUser(String email, TaskStatus status) {
        User user = resolveUser(email);
        List<Task> tasks = status != null
                ? taskRepository.findByUserUserIdAndStatusOrderByCreatedAtDesc(user.getUserId(), status)
                : taskRepository.findByUserUserIdOrderByCreatedAtDesc(user.getUserId());
        return tasks.stream().map(TaskResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse getById(String email, Integer taskId) {
        Task task = resolveTask(email, taskId);
        return TaskResponse.from(task);
    }

    @Transactional
    public TaskResponse update(String email, Integer taskId, TaskRequest request) {
        Task task = resolveTask(email, taskId);

        if (task.getStatus() == TaskStatus.COMPLETED) {
            throw new IllegalStateException("No se puede modificar una tarea completada.");
        }

        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setPriority(request.priority());
        task.setEstimatedMinutes(
                request.estimatedMinutes() != null ? request.estimatedMinutes() : task.getEstimatedMinutes());
        task.setTargetDate(request.targetDate());
        task.setCategoryId(request.categoryId());
        task.setRawData(request.rawData());

        if (request.isNonNegotiable() != null) {
            task.setIsNonNegotiable(request.isNonNegotiable());
        }

        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateStatus(String email, Integer taskId, StatusUpdateRequest request) {
        Task task = resolveTask(email, taskId);
        TaskStatus current = task.getStatus();
        TaskStatus target = request.status();

        if (!VALID_TRANSITIONS.get(current).contains(target)) {
            throw new IllegalStateException(
                    "Transición inválida: %s → %s".formatted(current, target));
        }

        task.setStatus(target);

        if (target == TaskStatus.COMPLETED) {
            task.setCompletedAt(ZonedDateTime.now());

            // Si la tarea no tiene fecha asignada (fue tomada desde inbox sin pasar por
            // assignToWeek), fijarla al día de hoy para que aparezca en el DayColumn.
            if (task.getTargetDate() == null) {
                LocalDate today = LocalDate.now();
                task.setTargetDate(today);
                if (task.getPlanningWeek() == null) {
                    task.setPlanningWeek(today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)));
                }
            }

            eventPublisher.publishEvent(new com.negrete.mindflow.event.TaskCompletedEvent(
                    this,
                    task.getUser().getUserId(),
                    task.getTaskId(),
                    task.getIsNonNegotiable(),
                    task.getCategoryId()));
        }

        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void delete(String email, Integer taskId) {
        Task task = resolveTask(email, taskId);
        taskRepository.delete(task);
    }

    // ── Helpers privados ──────────────────────────────────────

    private User resolveUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado: " + email));
    }

    private Task resolveTask(String email, Integer taskId) {
        User user = resolveUser(email);
        return taskRepository.findByTaskIdAndUserUserId(taskId, user.getUserId())
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException(
                        "Tarea %d no encontrada o no pertenece al usuario.".formatted(taskId)));
    }
}