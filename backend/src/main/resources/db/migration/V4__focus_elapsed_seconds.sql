-- S13: Persistir tiempo acumulado de enfoque por tarea
ALTER TABLE tasks
    ADD COLUMN focus_elapsed_seconds INTEGER NOT NULL DEFAULT 0;