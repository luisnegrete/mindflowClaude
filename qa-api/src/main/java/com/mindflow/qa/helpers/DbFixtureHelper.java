package com.mindflow.qa.helpers;

import com.mindflow.qa.config.Environment;

import java.sql.*;

/**
 * Acceso JDBC directo a la BD del backend para inyectar estado previo en escenarios
 * de gamificación que no son alcanzables sólo vía API (streak date, level, XP).
 *
 * Usa las mismas variables de entorno que el backend:
 *   SPRING_DATASOURCE_URL / SPRING_DATASOURCE_USERNAME / SPRING_DATASOURCE_PASSWORD
 */
public class DbFixtureHelper {

    private static Connection connection;

    private static Connection conn() {
        try {
            if (connection == null || !connection.isValid(2)) {
                String url      = Environment.get("SPRING_DATASOURCE_URL");
                String username = Environment.get("SPRING_DATASOURCE_USERNAME");
                String password = Environment.get("SPRING_DATASOURCE_PASSWORD");

                if (url == null || url.isBlank()) {
                    throw new IllegalStateException(
                        "SPRING_DATASOURCE_URL no está configurada. " +
                        "Ejecuta con QA_ENV_FILE=.env.qa (apunta a localhost:5433, BD QA).");
                }
                if (url.contains(":5432/")) {
                    throw new IllegalStateException(
                        "SPRING_DATASOURCE_URL apunta al puerto 5432 (BD de desarrollo). " +
                        "Los fixtures de QA deben usar localhost:5433. " +
                        "Ejecuta con QA_ENV_FILE=.env.qa");
                }

                connection = DriverManager.getConnection(url, username, password);
            }
            return connection;
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo abrir conexión JDBC para fixtures de BD", e);
        }
    }

    // ── Lookup ────────────────────────────────────────────────────────────────

    public static int getUserIdByEmail(String email) {
        try (PreparedStatement ps = conn().prepareStatement(
                "SELECT user_id FROM users WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("user_id");
            }
            throw new IllegalStateException("Usuario no encontrado en BD: " + email);
        } catch (SQLException e) {
            throw new RuntimeException("Error buscando userId por email", e);
        }
    }

    // ── Fixtures de gamificación ──────────────────────────────────────────────

    /** TC-GAMIF-004: racha activa del día anterior → last_streak_date = ayer, streak_count = 1 */
    public static void setStreakActive(int userId) {
        exec(userId,
            "UPDATE users SET last_streak_date = CURRENT_DATE - 1, streak_count = 1 WHERE user_id = ?");
    }

    /**
     * TC-GAMIF-006: XP = 195 → al completar tarea (+10) → 205 ≥ 200 (umbral nivel 2) → LEVEL_UP
     * Umbral nivel 2 = 200 (level_thresholds seed).
     */
    public static void setNearLevelUp(int userId) {
        exec(userId, "UPDATE users SET experience_points = 195 WHERE user_id = ?");
    }

    /** TC-GAMIF-007: racha activa rota (streak_count > 1, last_streak_date = anteayer) */
    public static void setBrokenStreak(int userId) {
        exec(userId,
            "UPDATE users SET streak_count = 2, last_streak_date = CURRENT_DATE - 2 WHERE user_id = ?");
    }

    /** TC-GAMIF-008: primer día de racha rota (streak_count = 1 → wasActiveStreak = false → sin penalización) */
    public static void setSingleDayBrokenStreak(int userId) {
        exec(userId,
            "UPDATE users SET streak_count = 1, last_streak_date = CURRENT_DATE - 2 WHERE user_id = ?");
    }

    /** TC-GAMIF-009: XP bajo + racha rota → verifica que XP no baje de 0 */
    public static void setLowXpBrokenStreak(int userId) {
        exec(userId,
            "UPDATE users SET experience_points = 5, streak_count = 2, last_streak_date = CURRENT_DATE - 2 WHERE user_id = ?");
    }

    /**
     * TC-GAMIF-010: level=2, XP=195 (< umbral 200) + racha rota →
     *   completa tarea: +10 → 205; penalty -10 → 195 < 200 → LEVEL_DOWN.
     * Nota: XP=195 con level=2 es estado inconsistente intencional para el test.
     */
    public static void setLevel2NearMinBrokenStreak(int userId) {
        exec(userId,
            "UPDATE users SET level = 2, experience_points = 195, streak_count = 2, last_streak_date = CURRENT_DATE - 2 WHERE user_id = ?");
    }

    /** TC-GAMIF-011: level=1 + racha rota → checkLevelDown retorna sin acción (piso = nivel 1) */
    public static void setLevel1BrokenStreak(int userId) {
        exec(userId,
            "UPDATE users SET level = 1, streak_count = 2, last_streak_date = CURRENT_DATE - 2 WHERE user_id = ?");
    }

    /** TC-GAMIF-012: inserta evento XP_PENALTY preexistente en el historial del usuario */
    public static void insertXpPenaltyEvent(int userId) {
        try (PreparedStatement ps = conn().prepareStatement(
                "INSERT INTO gamification_events (user_id, event_type, points_earned) VALUES (?, 'XP_PENALTY', -10)")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error insertando evento XP_PENALTY para userId=" + userId, e);
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static void exec(int userId, String sql) {
        try (PreparedStatement ps = conn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            int rows = ps.executeUpdate();
            if (rows == 0) {
                throw new IllegalStateException(
                    "Fixture no afectó ninguna fila. userId=" + userId + " | SQL: " + sql);
            }
        } catch (SQLException e) {
            throw new RuntimeException("DB fixture falló — userId=" + userId + " | SQL: " + sql, e);
        }
    }
}
