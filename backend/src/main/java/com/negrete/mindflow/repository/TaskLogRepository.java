package com.negrete.mindflow.repository;

import com.negrete.mindflow.entity.TaskLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repositorio para gestionar los logs de tareas (TaskLog) en la base de datos.
 * Proporciona métodos para buscar logs por taskId ordenados por tiempo de
 * inicio
 * descendente, y para sumar el tiempo total de enfoque por userId.
 * Este repositorio es crucial para registrar cada sesión de enfoque completada,
 * lo que permite el análisis de productividad y la generación de insights en
 * MindFlow.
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
}
