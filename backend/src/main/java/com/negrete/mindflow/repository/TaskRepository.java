package com.negrete.mindflow.repository;

import com.negrete.mindflow.entity.Task;
import com.negrete.mindflow.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio para la entidad Task, con métodos personalizados para consultas
 * comunes.
 * - findByUserUserIdOrderByCreatedAtDesc: Obtiene tareas de un usuario
 * ordenadas por fecha de creación.
 * - findByUserUserIdAndStatusOrderByCreatedAtDesc: Filtra tareas por estado.
 * - findByTaskIdAndUserUserId: Verifica la propiedad de la tarea antes de
 * modificarla (seguridad).
 * - countActiveByUserId: Cuenta tareas activas para un usuario (para dashboard
 * futuro).
 * - findByUserUserIdAndPlanningWeekOrderByIsNonNegotiableDescPriorityAsc:
 * Obtiene tareas de la semana de planificación, ordenadas por no negociable y
 * prioridad.
 * - findCandidatesForSmartPick: Obtiene tareas candidatas para Smart Pick con
 * grupos de prioridad: (1) hoy, (2) IN_PROGRESS/PAUSED, (3) inbox, (4) rezagadas.
 * Dentro de cada grupo: NN primero, HIGH→MEDIUM→LOW, luego createdAt.
 * - sumActualMinutesCompletedForDate: Minutos reales de tareas COMPLETED hoy
 * (focus_elapsed_seconds/60 si disponible, else estimated_minutes).
 * - sumEstimatedMinutesActiveForDate: Minutos estimados de tareas activas hoy
 * (PENDING, IN_PROGRESS, PAUSED).
 * - countByUserUserId: Cuenta total de tareas creadas por el usuario.
 * - countByUserUserIdAndStatus: Cuenta total de tareas completadas por el
 * usuario.
 * - countByUserUserIdAndPlanningWeek: Cuenta tareas planificadas en una semana
 * (con planning_week asignado).
 * - countCompletedByUserIdAndPlanningWeek: Cuenta tareas completadas de una
 * semana
 * específica.
 * - sumPlannedMinutesForWeek: Suma de minutos planificados para una semana.
 * 
 * Nota: Se asume que la entidad Task tiene las relaciones y campos necesarios
 * para estas consultas (user, createdAt, status, targetDate, isNonNegotiable,
 * priority, estimatedMinutes, etc.).
 *
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */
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

        // Tareas de la semana de planificación
        List<Task> findByUserUserIdAndPlanningWeekOrderByIsNonNegotiableDescPriorityAsc(
                        Integer userId, LocalDate planningWeek);

        // Tareas candidatas para Smart Pick — grupos de prioridad:
        //   1. Planificadas para hoy (PENDING, targetDate = hoy)
        //   2. En curso o pausadas (IN_PROGRESS / PAUSED)
        //   3. Inbox (RAW sin planningWeek, o PENDING sin targetDate)
        //   4. Rezagadas (PENDING, targetDate < hoy)
        // Dentro de cada grupo: NN primero, luego HIGH→MEDIUM→LOW, luego createdAt.
        @Query("""
                        SELECT t FROM Task t
                        WHERE t.user.userId = :userId
                          AND (
                            t.status IN ('IN_PROGRESS', 'PAUSED')
                            OR (t.status = 'PENDING' AND (t.targetDate IS NULL OR t.targetDate <= :today))
                            OR (t.status = 'RAW' AND t.targetDate IS NULL AND t.planningWeek IS NULL)
                          )
                        ORDER BY
                          CASE
                            WHEN t.targetDate = :today AND t.status = 'PENDING'     THEN 1
                            WHEN t.status IN ('IN_PROGRESS', 'PAUSED')              THEN 2
                            WHEN t.targetDate IS NULL                               THEN 3
                            ELSE 4
                          END ASC,
                          t.isNonNegotiable DESC,
                          t.priority ASC,
                          t.createdAt ASC
                        """)
        List<Task> findCandidatesForSmartPick(@Param("userId") Integer userId, @Param("today") LocalDate today);

        // Minutos planificados para una fecha: suma de estimated_minutes de TODAS las tareas
        // del día (cualquier estado). Usado por Smart Pick para saber cuánto del día
        // ya está comprometido según el plan, sin importar tiempo real invertido.
        @Query("""
                        SELECT COALESCE(SUM(t.estimatedMinutes), 0) FROM Task t
                        WHERE t.user.userId = :userId
                          AND t.targetDate = :date
                        """)
        int sumEstimatedMinutesAllForDate(@Param("userId") Integer userId, @Param("date") LocalDate date);

        // Minutos consumidos por tareas COMPLETED hoy:
        // usa tiempo real (focusElapsedSeconds/60) si está disponible,
        // o estimatedMinutes como fallback (tarea completada sin Focus Mode).
        @Query("""
                        SELECT COALESCE(SUM(
                            CASE WHEN t.focusElapsedSeconds > 0
                                 THEN ROUND(t.focusElapsedSeconds / 60.0)
                                 ELSE COALESCE(t.estimatedMinutes, 0)
                            END
                        ), 0) FROM Task t
                        WHERE t.user.userId = :userId
                          AND t.targetDate = :date
                          AND t.status = 'COMPLETED'
                        """)
        int sumActualMinutesCompletedForDate(@Param("userId") Integer userId, @Param("date") LocalDate date);

        // Minutos comprometidos por tareas aún activas hoy (PENDING, IN_PROGRESS, PAUSED):
        // usa estimatedMinutes porque todavía no han terminado.
        @Query("""
                        SELECT COALESCE(SUM(t.estimatedMinutes), 0) FROM Task t
                        WHERE t.user.userId = :userId
                          AND t.targetDate = :date
                          AND t.status IN ('PENDING', 'IN_PROGRESS', 'PAUSED')
                        """)
        int sumEstimatedMinutesActiveForDate(@Param("userId") Integer userId, @Param("date") LocalDate date);

        // Total de tareas creadas por el usuario
        long countByUserUserId(Integer userId);

        // Total de tareas completadas por el usuario
        long countByUserUserIdAndStatus(Integer userId, TaskStatus status);

        // Tareas planificadas en una semana (con planning_week asignado)
        long countByUserUserIdAndPlanningWeek(Integer userId, LocalDate planningWeek);

        // Tareas completadas de una semana específica
        @Query("""
                        SELECT COUNT(t) FROM Task t
                        WHERE t.user.userId = :userId
                          AND t.planningWeek = :planningWeek
                          AND t.status = 'COMPLETED'
                        """)
        long countCompletedByUserIdAndPlanningWeek(
                        @Param("userId") Integer userId,
                        @Param("planningWeek") LocalDate planningWeek);

        // Suma de minutos planificados para una semana
        @Query("""
                        SELECT COALESCE(SUM(t.estimatedMinutes), 0) FROM Task t
                        WHERE t.user.userId = :userId
                          AND t.planningWeek = :planningWeek
                        """)
        long sumPlannedMinutesForWeek(
                        @Param("userId") Integer userId,
                        @Param("planningWeek") LocalDate planningWeek);

        // Tareas COMPLETED agrupadas por categoría para analytics (native query)
        @Query(nativeQuery = true, value = """
                        SELECT t.category_id,
                               COUNT(DISTINCT t.task_id)            AS tasks_completed,
                               COALESCE(SUM(tl.duration_seconds), 0) AS total_focus_seconds
                        FROM tasks t
                        LEFT JOIN task_logs tl ON tl.task_id = t.task_id
                        WHERE t.user_id = :userId
                          AND t.status = 'COMPLETED'
                        GROUP BY t.category_id
                        """)
        List<Object[]> countCompletedByCategoryForUser(@Param("userId") Integer userId);

        // Tareas COMPLETED de una categoría específica (para drill-down analytics)
        List<Task> findByUserUserIdAndCategoryIdAndStatusOrderByCompletedAtDesc(
                        Integer userId, Integer categoryId, TaskStatus status);

        // Tareas COMPLETED sin categoría (categoryId = NULL)
        List<Task> findByUserUserIdAndCategoryIdIsNullAndStatusOrderByCompletedAtDesc(
                        Integer userId, TaskStatus status);

        // Tareas rezagadas: PENDING, IN_PROGRESS o PAUSED con targetDate anterior a hoy
        @Query("""
                        SELECT t FROM Task t
                        WHERE t.user.userId = :userId
                          AND t.status IN ('PENDING', 'IN_PROGRESS', 'PAUSED')
                          AND t.targetDate < :today
                        ORDER BY t.targetDate ASC, t.isNonNegotiable DESC
                        """)
        List<Task> findOverdueTasks(
                        @Param("userId") Integer userId,
                        @Param("today") LocalDate today);

        // Conteo de No Negociables activos para un usuario en una fecha dada (excluye COMPLETED)
        @Query("""
                        SELECT COUNT(t) FROM Task t
                        WHERE t.user.userId = :userId
                          AND t.isNonNegotiable = true
                          AND t.targetDate = :date
                          AND t.status <> com.negrete.mindflow.entity.TaskStatus.COMPLETED
                        """)
        long countNonNegotiableForDate(
                        @Param("userId") Integer userId,
                        @Param("date") LocalDate date);

        // Tareas incompletas (PENDING, IN_PROGRESS, PAUSED) ordenadas por urgencia
        @Query("""
                        SELECT t FROM Task t
                        WHERE t.user.userId = :userId
                          AND t.status IN ('PENDING', 'IN_PROGRESS', 'PAUSED')
                        ORDER BY
                          CASE t.status
                            WHEN 'IN_PROGRESS' THEN 1
                            WHEN 'PAUSED'      THEN 2
                            ELSE 3
                          END ASC,
                          CASE t.priority
                            WHEN 'HIGH'   THEN 1
                            WHEN 'MEDIUM' THEN 2
                            ELSE 3
                          END ASC,
                          t.createdAt ASC
                        """)
        List<Task> findIncompleteTasks(@Param("userId") Integer userId);

        // Scheduler de penalizaciones: devuelve [userId, taskCount] de usuarios
        // con tareas No Negociables sin completar en la fecha indicada.
        @Query("""
                        SELECT t.user.userId, COUNT(t)
                        FROM Task t
                        WHERE t.isNonNegotiable = true
                          AND t.targetDate = :date
                          AND t.status <> com.negrete.mindflow.entity.TaskStatus.COMPLETED
                        GROUP BY t.user.userId
                        """)
        List<Object[]> findUsersWithIncompleteNonNegotiableTasks(@Param("date") LocalDate date);
}