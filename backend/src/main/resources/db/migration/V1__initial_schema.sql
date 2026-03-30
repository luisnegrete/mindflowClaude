-- ############################################################
-- MindFlow — Flyway Migration V1
-- Nombre: V1__initial_schema.sql
--
-- FLYWAY: Este archivo se ejecuta UNA SOLA VEZ por entorno.
-- Flyway lo registra en flyway_schema_history y no lo repite.
--
-- DEV LOCAL: El schema ya fue aplicado por Docker init
-- (init/01_schema.sql). Flyway lo detecta via baseline-on-migrate
-- y no lo re-ejecuta. Ver application.yml → flyway.baseline-version.
--
-- PRODUCCIÓN / CI: Flyway aplica este archivo desde cero
-- sobre una BD vacía.
-- ############################################################

-- Extensiones útiles
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ######################################################
-- MINDFLOW — ESQUEMA UNIFICADO v1.3
-- Fecha: 25 Marzo 2026
-- Author: José Luis Negrete
--
-- Cambios respecto a v1.2:
--   GAP-01: tasks.planning_week para trazabilidad semanal
--   GAP-02: task_logs.user_id para performance en analytics
--   GAP-03: streak_freeze_expires_at + streak_freeze_count
--   GAP-04: trigger fn_create_category_points_config
--   GAP-05: seed data completo niveles 1–10
--   OBS-01: duration_seconds como columna generada
--   OBS-02: badge_key NOT NULL en user_achievements
-- ######################################################


-- ######################################################
-- 1. IDENTIDAD Y PREFERENCIAS (Nivel de Usuario)
-- ######################################################

CREATE TABLE IF NOT EXISTS users (
    user_id                 SERIAL PRIMARY KEY,
    username                VARCHAR(50)  UNIQUE NOT NULL,
    email                   VARCHAR(100) UNIQUE NOT NULL,
    password_hash           TEXT NOT NULL,
    level                   INTEGER DEFAULT 1,
    experience_points       INTEGER DEFAULT 0,
    streak_count            INTEGER NOT NULL DEFAULT 0,

    -- GAP-03: freeze con expiración y contador de freezes disponibles
    streak_frozen           BOOLEAN  NOT NULL DEFAULT FALSE,
    streak_freeze_expires_at DATE,                            -- NULL = no hay freeze activo
    streak_freeze_count     INTEGER  NOT NULL DEFAULT 0,      -- freezes acumulados/disponibles

    last_streak_date        DATE,
    created_at              TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON COLUMN users.streak_frozen           IS 'TRUE si hay un freeze activo consumiendo streak_freeze_count';
COMMENT ON COLUMN users.streak_freeze_expires_at IS 'Fecha hasta la que el freeze protege la racha. NULL si no hay freeze activo.';
COMMENT ON COLUMN users.streak_freeze_count     IS 'Número de freezes disponibles que el usuario ha acumulado.';


CREATE TABLE IF NOT EXISTS categories (
    category_id  SERIAL PRIMARY KEY,
    user_id      INTEGER REFERENCES users(user_id) ON DELETE CASCADE,
    name         VARCHAR(50) NOT NULL,
    color_code   VARCHAR(7)  DEFAULT '#3B82F6',
    is_default   BOOLEAN     DEFAULT FALSE
);


CREATE TABLE IF NOT EXISTS user_preferences (
    user_id                 INTEGER PRIMARY KEY REFERENCES users(user_id) ON DELETE CASCADE,
    default_category_id     INTEGER REFERENCES categories(category_id) ON DELETE SET NULL,
    daily_capacity_min      INTEGER NOT NULL DEFAULT 480,
    inactivity_timeout_s    INTEGER NOT NULL DEFAULT 600,
    streak_threshold_pct    INTEGER NOT NULL DEFAULT 70
                            CHECK (streak_threshold_pct BETWEEN 1 AND 100),
    celebrations_enabled    BOOLEAN NOT NULL DEFAULT TRUE,
    sound_enabled           BOOLEAN NOT NULL DEFAULT TRUE,
    updated_at              TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);


-- ######################################################
-- 2. GESTIÓN DE TAREAS (El Cerebro Externo)
-- ######################################################

CREATE TABLE IF NOT EXISTS tasks (
    task_id           SERIAL PRIMARY KEY,
    user_id           INTEGER NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    category_id       INTEGER REFERENCES categories(category_id) ON DELETE SET NULL,
    title             VARCHAR(255) NOT NULL,
    description       TEXT,
    priority          VARCHAR(10) CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH')),
    is_non_negotiable BOOLEAN DEFAULT FALSE,
    status            VARCHAR(20) DEFAULT 'RAW'
                      CHECK (status IN ('RAW', 'PENDING', 'IN_PROGRESS', 'PAUSED', 'COMPLETED')),

    raw_data          JSONB,

    estimated_minutes INTEGER DEFAULT 0,
    target_date       DATE,

    -- GAP-01: semana de planificación original (lunes de la semana).
    -- Se establece cuando la tarea entra al contenedor semanal y NO cambia
    -- aunque la tarea sea replanificada. Permite medir Intención vs. Realidad.
    planning_week     DATE,

    completed_at      TIMESTAMP WITH TIME ZONE,
    created_at        TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON COLUMN tasks.planning_week IS 'Lunes de la semana en que la tarea fue comprometida originalmente. Inmutable tras su asignación. Permite analytics de intención vs. realidad.';


-- ######################################################
-- 3. EJECUCIÓN Y ANALÍTICA (Métricas de Flow)
-- ######################################################

CREATE TABLE IF NOT EXISTS task_logs (
    log_id            SERIAL PRIMARY KEY,
    task_id           INTEGER NOT NULL REFERENCES tasks(task_id) ON DELETE CASCADE,

    -- GAP-02: user_id denormalizado para evitar JOIN en queries de analytics.
    -- Debe mantenerse sincronizado con tasks.user_id al insertar.
    user_id           INTEGER NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,

    start_time        TIMESTAMP WITH TIME ZONE NOT NULL,
    end_time          TIMESTAMP WITH TIME ZONE,

    -- OBS-01: columna generada para evitar inconsistencias entre end_time y duration_seconds.
    -- El valor se recalcula automáticamente si end_time cambia.
    duration_seconds  INTEGER GENERATED ALWAYS AS (
                          EXTRACT(EPOCH FROM (end_time - start_time))::INTEGER
                      ) STORED,

    cognitive_load    INTEGER CHECK (cognitive_load BETWEEN 1 AND 5),
    happiness_score   INTEGER CHECK (happiness_score BETWEEN 1 AND 5),
    interruption_note VARCHAR(255),
    log_source        VARCHAR(20) DEFAULT 'TIMER'
                      CHECK (log_source IN ('TIMER', 'MANUAL', 'WEBSOCKET_RECOVERY'))
);

COMMENT ON COLUMN task_logs.user_id          IS 'Denormalizado de tasks.user_id para performance en analytics. Ver GAP-02.';
COMMENT ON COLUMN task_logs.duration_seconds IS 'Columna generada. Se calcula automáticamente a partir de end_time - start_time.';


-- ######################################################
-- 4. MOTOR DE GAMIFICACIÓN (Engagement)
-- ######################################################

CREATE TABLE IF NOT EXISTS level_thresholds (
    level       INTEGER PRIMARY KEY CHECK (level >= 1),
    xp_required INTEGER NOT NULL,
    label       VARCHAR(50)
);


CREATE TABLE IF NOT EXISTS category_points_config (
    category_id      INTEGER PRIMARY KEY REFERENCES categories(category_id) ON DELETE CASCADE,
    base_points      INTEGER     NOT NULL DEFAULT 10,
    multiplier_nn    NUMERIC(3,2) NOT NULL DEFAULT 2.0,
    multiplier_happy NUMERIC(3,2) NOT NULL DEFAULT 1.2
);


CREATE TABLE IF NOT EXISTS user_achievements (
    achievement_id    SERIAL PRIMARY KEY,
    user_id           INTEGER REFERENCES users(user_id) ON DELETE CASCADE,

    -- OBS-02: badge_key NOT NULL — es el identificador de negocio del logro.
    badge_key         VARCHAR(60)  NOT NULL,

    badge_name        VARCHAR(100) NOT NULL,
    badge_description VARCHAR(255),
    points_awarded    INTEGER      NOT NULL DEFAULT 0,
    unlocked_at       TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    seen_by_user      BOOLEAN      NOT NULL DEFAULT FALSE
);


CREATE TABLE IF NOT EXISTS gamification_events (
    event_id      SERIAL PRIMARY KEY,
    user_id       INTEGER NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    task_id       INTEGER REFERENCES tasks(task_id) ON DELETE SET NULL,
    event_type    VARCHAR(30) NOT NULL
                  CHECK (event_type IN (
                      'TASK_COMPLETED',
                      'STREAK_INCREMENT',
                      'STREAK_RESET',
                      'STREAK_FREEZE_USED',
                      'LEVEL_UP',
                      'BADGE_UNLOCKED'
                  )),
    points_earned INTEGER     NOT NULL DEFAULT 0,
    multiplier    NUMERIC(3,2) NOT NULL DEFAULT 1.0,
    meta          JSONB,
    created_at    TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON COLUMN gamification_events.event_type IS 'STREAK_FREEZE_USED añadido en v1.3 para trazabilidad del consumo de freezes.';


-- ######################################################
-- 5. LÓGICA DE NEGOCIO (Triggers e Índices)
-- ######################################################

-- --------------------------------------------------------
-- Límite de 3 No Negociables por usuario/día
-- --------------------------------------------------------
CREATE OR REPLACE FUNCTION fn_check_non_negotiable_limit()
RETURNS TRIGGER AS $$
DECLARE
    active_count INTEGER;
BEGIN
    IF NEW.is_non_negotiable = TRUE AND NEW.status != 'COMPLETED' THEN
        SELECT COUNT(*) INTO active_count
        FROM tasks
        WHERE user_id           = NEW.user_id
          AND target_date       = NEW.target_date
          AND is_non_negotiable = TRUE
          AND status            != 'COMPLETED'
          AND task_id           != COALESCE(NEW.task_id, -1);

        IF active_count >= 3 THEN
            RAISE EXCEPTION 'MINDFLOW_NN_LIMIT: Máximo 3 No Negociables alcanzado.'
                USING ERRCODE = 'P0001';
        END IF;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_non_negotiable_limit
    BEFORE INSERT OR UPDATE OF is_non_negotiable, status, target_date ON tasks
    FOR EACH ROW EXECUTE FUNCTION fn_check_non_negotiable_limit();


-- --------------------------------------------------------
-- GAP-04: Auto-inicialización de category_points_config
-- Se dispara en cada INSERT en categories para garantizar
-- que toda categoría nueva tenga una configuración de puntos.
-- --------------------------------------------------------
CREATE OR REPLACE FUNCTION fn_create_category_points_config()
RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO category_points_config (category_id, base_points, multiplier_nn, multiplier_happy)
    VALUES (NEW.category_id, 10, 2.0, 1.2)
    ON CONFLICT DO NOTHING;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_category_points_init
    AFTER INSERT ON categories
    FOR EACH ROW EXECUTE FUNCTION fn_create_category_points_config();


-- --------------------------------------------------------
-- GAP-03: Expiración automática de streak freeze
-- Evalúa en cada UPDATE de users si el freeze expiró
-- y lo desactiva automáticamente.
-- --------------------------------------------------------
CREATE OR REPLACE FUNCTION fn_expire_streak_freeze()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.streak_frozen = TRUE
       AND NEW.streak_freeze_expires_at IS NOT NULL
       AND NEW.streak_freeze_expires_at < CURRENT_DATE THEN

        NEW.streak_frozen            := FALSE;
        NEW.streak_freeze_expires_at := NULL;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_expire_streak_freeze
    BEFORE UPDATE OF streak_frozen, streak_freeze_expires_at ON users
    FOR EACH ROW EXECUTE FUNCTION fn_expire_streak_freeze();


-- --------------------------------------------------------
-- Índices de Rendimiento
-- --------------------------------------------------------
CREATE INDEX idx_tasks_user_status    ON tasks(user_id, status);
CREATE INDEX idx_tasks_target_date    ON tasks(target_date);
CREATE INDEX idx_tasks_planning_week  ON tasks(user_id, planning_week);   -- GAP-01
CREATE INDEX idx_tasks_raw_data       ON tasks USING GIN (raw_data);
CREATE INDEX idx_task_logs_task       ON task_logs(task_id);
CREATE INDEX idx_task_logs_user_time  ON task_logs(user_id, start_time);  -- GAP-02
CREATE INDEX idx_gamif_events_user    ON gamification_events(user_id, created_at);
CREATE INDEX idx_achievements_user    ON user_achievements(user_id, unlocked_at);


-- ######################################################
-- 6. DATOS SEMILLA (Seed Data)
-- ######################################################

-- GAP-05: Seed data completo niveles 1–10
-- Fórmula: xp_required = ROUND(100 × level^1.5)
INSERT INTO level_thresholds (level, xp_required, label) VALUES
    (1,      0, 'Principiante'),
    (2,    200, 'Aprendiz'),
    (3,    520, 'Constante'),
    (4,    980, 'Enfocado'),
    (5,   1581, 'Concentrado'),
    (6,   2255, 'Disciplinado'),
    (7,   3055, 'Persistente'),
    (8,   3988, 'Avanzado'),
    (9,   5055, 'Experto'),
    (10,  6708, 'Maestro')
ON CONFLICT DO NOTHING;

-- Verificación: imprime un mensaje en los logs de Docker
DO $$
BEGIN
  RAISE NOTICE 'MindFlow schema v1.3 — inicialización completada';
END $$;
