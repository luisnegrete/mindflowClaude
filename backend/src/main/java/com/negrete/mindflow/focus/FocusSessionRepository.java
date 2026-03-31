package com.negrete.mindflow.focus;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.Optional;
import java.util.Set;

/**
 * Repositorio para gestionar las sesiones de enfoque (FocusSession) utilizando
 * Redis.
 * Cada sesión se almacena como un valor JSON con una clave basada en el userId.
 * Se mantiene un conjunto de userIds con sesiones activas para facilitar la
 * consulta.
 * Las sesiones tienen un TTL de 24 horas para evitar datos obsoletos en Redis.
 * Proporciona métodos para guardar, buscar por userId, eliminar y listar
 * userIds
 * con sesiones activas.
 * El uso de Redis permite una gestión eficiente de las sesiones de enfoque, con
 * baja latencia y escalabilidad, lo que es crucial para la funcionalidad de
 * Smart-Nudge en tiempo real.
 * 
 * @author José Luis Negrete
 * @version 1.0
 * @since 2024-06
 */

@Slf4j
@Repository
@RequiredArgsConstructor
public class FocusSessionRepository {

    private static final String SESSION_KEY = "focus:session:";
    private static final String ACTIVE_SET = "focus:active-sessions";
    private static final Duration SESSION_TTL = Duration.ofHours(24);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public void save(FocusSession session) {
        try {
            String key = SESSION_KEY + session.getUserId();
            String json = objectMapper.writeValueAsString(session);
            redisTemplate.opsForValue().set(key, json, SESSION_TTL);
            redisTemplate.opsForSet().add(ACTIVE_SET, session.getUserId().toString());
        } catch (Exception e) {
            log.error("Error guardando sesión en Redis", e);
            throw new RuntimeException("No se pudo persistir la sesión de enfoque.", e);
        }
    }

    public Optional<FocusSession> findByUserId(Integer userId) {
        try {
            String json = redisTemplate.opsForValue().get(SESSION_KEY + userId);
            if (json == null)
                return Optional.empty();
            return Optional.of(objectMapper.readValue(json, FocusSession.class));
        } catch (Exception e) {
            log.error("Error leyendo sesión de Redis para usuario {}", userId, e);
            return Optional.empty();
        }
    }

    public void delete(Integer userId) {
        redisTemplate.delete(SESSION_KEY + userId);
        redisTemplate.opsForSet().remove(ACTIVE_SET, userId.toString());
    }

    // Devuelve todos los userIds con sesión activa (para el scheduler)
    public Set<String> findAllActiveUserIds() {
        Set<String> members = redisTemplate.opsForSet().members(ACTIVE_SET);
        return members != null ? members : Set.of();
    }
}
