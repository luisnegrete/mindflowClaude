-- V5: Añade LEVEL_DOWN y XP_PENALTY al CHECK constraint de gamification_events
-- Necesario para soportar penalizaciones de XP por racha rota y tareas No Negociables incumplidas.

ALTER TABLE gamification_events
    DROP CONSTRAINT IF EXISTS gamification_events_event_type_check;

ALTER TABLE gamification_events
    ADD CONSTRAINT gamification_events_event_type_check
    CHECK (event_type IN (
        'TASK_COMPLETED',
        'STREAK_INCREMENT',
        'STREAK_RESET',
        'STREAK_FREEZE_USED',
        'LEVEL_UP',
        'LEVEL_DOWN',
        'XP_PENALTY',
        'BADGE_UNLOCKED'
    ));
