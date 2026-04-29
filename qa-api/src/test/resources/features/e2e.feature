@e2e @logged
Feature: E2E — Flujos de integración extremo a extremo

  Background:
    Given el usuario está autenticado

  @TC-E2E-001
  Scenario: TC-E2E-001 — Flujo completo de productividad diaria
    When crea una tarea rápida con título "Flujo E2E productividad diaria"
    And se asigna la tarea a la semana de planificación actual
    And cambia el status a "IN_PROGRESS"
    And cambia el status a "COMPLETED"
    And consulta el resumen de gamificación
    Then la respuesta es 200
    And el resumen contiene un evento "TASK_COMPLETED" con pointsEarned 10
    And el resumen tiene streakCount 1

  @TC-E2E-002
  Scenario: TC-E2E-002 — Flujo Focus Timer completo
    Given una tarea en status "PENDING"
    When inicia una sesión de enfoque para esa tarea
    And detiene la sesión con cognitiveLoad 3 y happinessScore 4
    Then la respuesta es 200
    And la tarea queda en status "IN_PROGRESS"
    When cambia el status a "COMPLETED"
    And consulta el resumen de gamificación
    Then la respuesta es 200
    And el resumen contiene un evento "TASK_COMPLETED" con pointsEarned 10
    And el resumen tiene streakCount 1

  @TC-E2E-003
  Scenario: TC-E2E-003 — Flujo completo de diferimiento de tarea rezagada
    Given una tarea rezagada en status "PENDING"
    When se consulta el listado overdue
    Then el listado overdue no está vacío
    When se difiere la tarea
    Then la respuesta es 200
    And se creó un clon con status "RAW" y parentTaskId correcto
    And la tarea original está en DEFERRED y el clon en RAW
    When lista sus tareas con status "RAW"
    Then el clon aparece en el listado de tareas
    When se consulta el listado overdue
    Then la tarea original no aparece en el listado overdue
    When se asigna el clon diferido a la semana de planificación actual
    Then la respuesta es 200
    And se creó un clon con status "PENDING" y parentTaskId correcto
    When se consulta el contenedor semanal de la semana de planificación actual
    Then el clon aparece en el contenedor semanal
