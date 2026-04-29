@gamification @logged
Feature: Gamificación — XP, niveles, racha y penalizaciones

  Background:
    Given el usuario está autenticado

  @TC-GAMIF-001
  Scenario: TC-GAMIF-001 — Summary con usuario nuevo
    When consulta el resumen de gamificación
    Then la respuesta es 200
    And el resumen tiene level 1 y experiencePoints 0 y streakCount 0

  @TC-GAMIF-002
  Scenario: TC-GAMIF-002 — XP correcto tras completar tarea normal (+10)
    Given una tarea en status "IN_PROGRESS"
    When cambia el status a "COMPLETED"
    And consulta el resumen de gamificación
    Then la respuesta es 200
    And el resumen contiene un evento "TASK_COMPLETED" con pointsEarned 10

  @TC-GAMIF-003
  Scenario: TC-GAMIF-003 — XP con multiplicador No Negociable (+20)
    Given una tarea no negociable en status "IN_PROGRESS"
    When cambia el status a "COMPLETED"
    And consulta el resumen de gamificación
    Then la respuesta es 200
    And el resumen contiene un evento "TASK_COMPLETED" con pointsEarned 20

  @TC-GAMIF-004
  Scenario: TC-GAMIF-004 — Streak incrementa al completar tarea
    Given el usuario tiene racha activa del día anterior
    And una tarea en status "IN_PROGRESS"
    When cambia el status a "COMPLETED"
    And consulta el resumen de gamificación
    Then la respuesta es 200
    And el resumen tiene streakCount mayor que 1

  @TC-GAMIF-005
  Scenario: TC-GAMIF-005 — Evento TASK_COMPLETED aparece en recentEvents
    Given una tarea en status "IN_PROGRESS"
    When cambia el status a "COMPLETED"
    And consulta el resumen de gamificación
    Then la respuesta es 200
    And el resumen contiene el evento "TASK_COMPLETED"

  @TC-GAMIF-006
  Scenario: TC-GAMIF-006 — Level Up al superar umbral de XP
    Given el usuario está cerca del umbral de subida de nivel
    And una tarea en status "IN_PROGRESS"
    When cambia el status a "COMPLETED"
    And consulta el resumen de gamificación
    Then la respuesta es 200
    And el resumen tiene level mayor que 1

  @TC-GAMIF-007
  Scenario: TC-GAMIF-007 — Racha activa rota penaliza -10 XP
    Given el usuario tiene racha activa rota
    And una tarea en status "IN_PROGRESS"
    When cambia el status a "COMPLETED"
    And consulta el resumen de gamificación
    Then la respuesta es 200
    And el resumen tiene streakCount 1
    And el resumen contiene un evento "XP_PENALTY" con pointsEarned -10

  @TC-GAMIF-008
  Scenario: TC-GAMIF-008 — Primer día de racha rota NO genera penalización
    Given el usuario tiene racha de un único día rota
    And una tarea en status "IN_PROGRESS"
    When cambia el status a "COMPLETED"
    And consulta el resumen de gamificación
    Then la respuesta es 200
    And el resumen no contiene eventos "XP_PENALTY"

  @TC-GAMIF-009
  Scenario: TC-GAMIF-009 — XP nunca baja de 0 (floor = 0)
    Given el usuario tiene XP bajo y racha activa rota
    And una tarea en status "IN_PROGRESS"
    When cambia el status a "COMPLETED"
    And consulta el resumen de gamificación
    Then la respuesta es 200
    And el resumen tiene experiencePoints mayor o igual a 0

  @TC-GAMIF-010
  Scenario: TC-GAMIF-010 — Pérdida de XP suficiente genera LEVEL_DOWN
    Given el usuario está en nivel 2 con XP cerca del umbral mínimo y racha rota
    And una tarea en status "IN_PROGRESS"
    When cambia el status a "COMPLETED"
    And consulta el resumen de gamificación
    Then la respuesta es 200
    And el resumen contiene el evento "LEVEL_DOWN"

  @TC-GAMIF-011
  Scenario: TC-GAMIF-011 — Nivel mínimo = 1, no baja de nivel 1
    Given el usuario en nivel 1 con racha activa rota
    And una tarea en status "IN_PROGRESS"
    When cambia el status a "COMPLETED"
    And consulta el resumen de gamificación
    Then la respuesta es 200
    And el resumen tiene level 1
    And el resumen no contiene eventos "LEVEL_DOWN"

  @TC-GAMIF-012
  Scenario: TC-GAMIF-012 — GET /gamification/summary muestra XP_PENALTY en recentEvents
    Given el usuario tiene un evento XP_PENALTY en su historial
    When consulta el resumen de gamificación
    Then la respuesta es 200
    And el resumen contiene un evento "XP_PENALTY" con pointsEarned -10
