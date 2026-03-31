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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    // ── Máquina de estados ────────────────────────────────────
    // Define las transiciones válidas: origen → destinos permitidos
    private static final Map<TaskStatus, Set<TaskStatus>> VALID_TRANSITIONS = Map.of(
            TaskStatus.RAW,         EnumSet.of(TaskStatus.PENDING),
            TaskStatus.PENDING,     EnumSet.of(TaskStatus.IN_PROGRESS, TaskStatus.RAW),
            TaskStatus.IN_PROGRESS, EnumSet.of(TaskStatus.PAUSED, TaskStatus.COMPLETED),
            TaskStatus.PAUSED,      EnumSet.of(TaskStatus.IN_PROGRESS),
            TaskStatus.COMPLETED,   EnumSet.noneOf(TaskStatus.class)
    );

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
    public List<TaskResponse> listByUser(String email) {
        User user = resolveUser(email);
        return taskRepository
                .findByUserUserIdOrderByCreatedAtDesc(user.getUserId())
                .stream()
                .map(TaskResponse::from)
                .toList();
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
        task.setEstimatedMinutes(request.estimatedMinutes() != null ? request.estimatedMinutes() : task.getEstimatedMinutes());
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