package com.negrete.mindflow.repository;

import com.negrete.mindflow.entity.Task;
import com.negrete.mindflow.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Integer> {

    // Tareas de un usuario ordenadas por fecha de creación (más reciente primero)
    List<Task> findByUserUserIdOrderByCreatedAtDesc(Integer userId);

    // Filtrar por estado
    List<Task> findByUserUserIdAndStatusOrderByCreatedAtDesc(Integer userId, TaskStatus status);

    // Verificar propiedad antes de modificar (seguridad)
    Optional<Task> findByTaskIdAndUserUserId(Integer taskId, Integer userId);

    // Conteo de tareas activas (para dashboard futuro)
    @Query("SELECT COUNT(t) FROM Task t WHERE t.user.userId = :userId AND t.status <> 'COMPLETED'")
    long countActiveByUserId(@Param("userId") Integer userId);
}