-- Cambios por tareas rezagadas

-- 1. Campo parent_task_id: FK nullable a sí misma para trazabilidad de clones
ALTER TABLE tasks
    ADD COLUMN IF NOT EXISTS parent_task_id INTEGER REFERENCES tasks(task_id) ON DELETE SET NULL;

-- 2. Ampliar el CHECK constraint de status para incluir DEFERRED
--    Postgres auto-nombra el constraint anónimo como tasks_status_check
ALTER TABLE tasks DROP CONSTRAINT IF EXISTS tasks_status_check;
ALTER TABLE tasks
    ADD CONSTRAINT tasks_status_check
    CHECK (status IN ('RAW', 'PENDING', 'IN_PROGRESS', 'PAUSED', 'COMPLETED', 'DEFERRED'));