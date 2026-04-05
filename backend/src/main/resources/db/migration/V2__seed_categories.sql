-- =============================================================================
-- V2__seed_categories.sql
-- Categorías de sistema (user_id = NULL): disponibles para todos los usuarios.
-- El trigger trg_category_points_init crea automáticamente una entrada en
-- category_points_config (base_points=10, multiplier_nn=2.0, multiplier_happy=1.2)
-- por cada fila insertada aquí.
-- =============================================================================

INSERT INTO categories (user_id, name, color_code, is_default) VALUES
    (NULL, 'Trabajo',      '#3B82F6', FALSE),
    (NULL, 'Personal',     '#10B981', FALSE),
    (NULL, 'Salud',        '#EF4444', FALSE),
    (NULL, 'Aprendizaje',  '#8B5CF6', FALSE),
    (NULL, 'Finanzas',     '#F59E0B', FALSE),
    (NULL, 'Proyectos',    '#06B6D4', FALSE),
    (NULL, 'Familia',      '#EC4899', FALSE),
    (NULL, 'Ocio',         '#84CC16', FALSE);