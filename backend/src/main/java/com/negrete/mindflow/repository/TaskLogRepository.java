package com.negrete.mindflow.repository;

import com.negrete.mindflow.entity.TaskLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.ZonedDateTime;
import java.util.List;

/**
 * Repositorio para gestionar los logs de tareas (TaskLog) en la base de datos.
 * Proporciona métodos para buscar logs por taskId ordenados por tiempo de
 * inicio
 * descendente, y para sumar el tiempo total de enfoque por userId.
 * Este repositorio es crucial para registrar cada sesión de enfoque completada,
 * lo que permite el análisis de productividad y la generación de insights en
 * MindFlow.
 * Además, se incluyen consultas específicas para calcular métricas de
 * productividad y el Flow Index, que son fundamentales para las funcionalidades
 * de analytics en la aplicación.
 * Nota: Asegúrate de que las entidades TaskLog y Task estén correctamente
 * definidas
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */

public interface TaskLogRepository extends JpaRepository<TaskLog, Integer> {

    List<TaskLog> findByTaskIdOrderByStartTimeDesc(Integer taskId);

    // Suma de tiempo de enfoque del usuario (para analytics futuros en S8)
    @Query("SELECT COALESCE(SUM(tl.durationSeconds), 0) FROM TaskLog tl WHERE tl.userId = :userId")
    long sumFocusSecondsByUserId(@Param("userId") Integer userId);

    // Suma total de segundos de enfoque del usuario (ya existe, mantenerlo)
    // long sumFocusSecondsByUserId(@Param("userId") Integer userId);

    // Logs de los últimos N días para Flow Index
    @Query("""
            SELECT tl FROM TaskLog tl
            WHERE tl.userId = :userId
              AND tl.startTime >= :since
              AND tl.durationSeconds IS NOT NULL
              AND tl.happinessScore IS NOT NULL
            """)
    List<TaskLog> findLogsForFlowIndex(
            @Param("userId") Integer userId,
            @Param("since") ZonedDateTime since);

    // Sesiones individuales con cognitiveLoad + happinessScore para scatter plot
    @Query("""
            SELECT tl FROM TaskLog tl
            WHERE tl.userId = :userId
              AND tl.startTime >= :since
              AND tl.durationSeconds IS NOT NULL
              AND tl.cognitiveLoad IS NOT NULL
              AND tl.happinessScore IS NOT NULL
            ORDER BY tl.startTime DESC
            """)
    List<TaskLog> findSessionsForScatter(
            @Param("userId") Integer userId,
            @Param("since") ZonedDateTime since);

    // Suma de focus de una semana específica (por tareas completadas esa semana)
    @Query("""
            SELECT COALESCE(SUM(tl.durationSeconds), 0) FROM TaskLog tl
            JOIN Task t ON tl.taskId = t.taskId
            WHERE tl.userId = :userId
              AND t.planningWeek = :planningWeek
            """)
    long sumFocusSecondsForWeek(
            @Param("userId") Integer userId,
            @Param("planningWeek") java.time.LocalDate planningWeek);
}
