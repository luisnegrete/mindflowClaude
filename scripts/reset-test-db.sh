#!/bin/bash
# =============================================================================
# reset-test-db.sh — Limpia la BD y Redis para empezar pruebas desde cero
# Uso: ./scripts/reset-test-db.sh
# Requiere: psql y redis-cli disponibles en PATH
# =============================================================================

set -e

# ── Colores ──────────────────────────────────────────────────────────────────
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
CYAN='\033[0;36m'
NC='\033[0m'

echo ""
echo -e "${CYAN}╔══════════════════════════════════════════╗${NC}"
echo -e "${CYAN}║   MindFlow — Reset de entorno de pruebas ║${NC}"
echo -e "${CYAN}╚══════════════════════════════════════════╝${NC}"
echo ""

# ── Configuración de conexión ─────────────────────────────────────────────────
# Ajusta estos valores según tu entorno local.
# Si usas variables de entorno del .env, puedes exportarlas antes de correr el script.

DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-5432}"
DB_NAME="${DB_NAME:-mindflow}"
DB_USER="${DB_USER:-postgres}"

REDIS_HOST="${REDIS_HOST:-localhost}"
REDIS_PORT="${REDIS_PORT:-6379}"

echo -e "${YELLOW}Configuración:${NC}"
echo "  PostgreSQL : ${DB_USER}@${DB_HOST}:${DB_PORT}/${DB_NAME}"
echo "  Redis      : ${REDIS_HOST}:${REDIS_PORT}"
echo ""

# ── Confirmación ──────────────────────────────────────────────────────────────
read -p "¿Confirmas que quieres borrar TODOS los datos de prueba? (s/N): " confirm
if [[ "$confirm" != "s" && "$confirm" != "S" ]]; then
    echo -e "${YELLOW}Operación cancelada.${NC}"
    exit 0
fi
echo ""

# ── 1. Limpiar PostgreSQL ─────────────────────────────────────────────────────
echo -e "${CYAN}[1/2] Limpiando PostgreSQL...${NC}"

psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$DB_NAME" <<SQL

-- Orden: primero las tablas con FK hacia users/tasks, luego las principales
TRUNCATE TABLE
    gamification_events,
    task_logs,
    tasks,
    users
RESTART IDENTITY CASCADE;

-- Tablas de configuración (datos de referencia — NO se borran en pruebas normales)
-- level_thresholds        → datos semilla, no tocar
-- category_points_config  → datos semilla, no tocar

SELECT 'Tablas limpiadas correctamente.' AS resultado;

-- Verificación rápida
SELECT
    'users'              AS tabla, COUNT(*) AS filas FROM users   UNION ALL
SELECT 'tasks',              COUNT(*) FROM tasks                  UNION ALL
SELECT 'task_logs',          COUNT(*) FROM task_logs              UNION ALL
SELECT 'gamification_events',COUNT(*) FROM gamification_events;

SQL

echo -e "${GREEN}  ✓ PostgreSQL limpiado${NC}"
echo ""

# ── 2. Limpiar Redis ──────────────────────────────────────────────────────────
echo -e "${CYAN}[2/2] Limpiando Redis...${NC}"

# Elimina únicamente las claves de MindFlow (focus sessions y active-sessions set)
# para no afectar otros proyectos que puedan compartir el mismo Redis local.

redis-cli -h "$REDIS_HOST" -p "$REDIS_PORT" --scan --pattern "focus:*" | \
    xargs -r redis-cli -h "$REDIS_HOST" -p "$REDIS_PORT" DEL

DELETED_KEYS=$(redis-cli -h "$REDIS_HOST" -p "$REDIS_PORT" --scan --pattern "focus:*" | wc -l | tr -d ' ')
echo -e "${GREEN}  ✓ Redis limpiado (claves focus:* eliminadas)${NC}"
echo ""

# ── Resumen ───────────────────────────────────────────────────────────────────
echo -e "${GREEN}╔══════════════════════════════════════════╗${NC}"
echo -e "${GREEN}║   Reset completado. Listo para Bruno.    ║${NC}"
echo -e "${GREEN}╚══════════════════════════════════════════╝${NC}"
echo ""
echo -e "${YELLOW}Próximos pasos en Bruno:${NC}"
echo "  1. Seleccionar entorno 'local'"
echo "  2. Ejecutar TC-AUTH-001 (registro) → propaga accessToken"
echo "  3. Ejecutar TC-AUTH-004 (login)    → refresca accessToken si es necesario"
echo "  4. Continuar con el módulo que quieras probar"
echo ""