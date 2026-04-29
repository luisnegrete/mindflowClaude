@tasks @status @logged
Feature: Transiciones de estado de tareas

  Background:
    Given el usuario está autenticado

  @TC-TASK-009
  Scenario: TC-TASK-009 - Transición de estado válida: RAW → PENDING
    Given una tarea en status "RAW"
    When cambia el status a "PENDING"
    Then la respuesta es 200
    And la tarea tiene status "PENDING"

  @TC-TASK-010
  Scenario: TC-TASK-010 - Transición de estado válida: PENDING → IN_PROGRESS
    Given una tarea en status "PENDING"
    When cambia el status a "IN_PROGRESS"
    Then la respuesta es 200
    And la tarea tiene status "IN_PROGRESS"

  @TC-TASK-011
  Scenario: TC-TASK-011 - Transición de estado válida: IN_PROGRESS → COMPLETED
    Given una tarea en status "IN_PROGRESS"
    When cambia el status a "COMPLETED"
    Then la respuesta es 200
    And la tarea tiene status "COMPLETED"

  @TC-TASK-012
  Scenario: TC-TASK-012 - Transición de estado inválida: COMPLETED → IN_PROGRESS
    Given una tarea en status "COMPLETED"
    When cambia el status a "IN_PROGRESS"
    Then la respuesta es 409

  @TC-TASK-015
  Scenario: TC-TASK-015 - Transición de estado inválida: PENDING → COMPLETED
    Given una tarea en status "PENDING"
    When cambia el status a "COMPLETED"
    Then la respuesta es 409

  @TC-TASK-018
  Scenario: TC-TASK-018 - Transición manual a DEFERRED bloqueada
    Given una tarea en status "PENDING"
    When cambia el status a "DEFERRED"
    Then la respuesta es 409

  @TC-TASK-019
  Scenario: TC-TASK-019 — Transición válida: PAUSED → COMPLETED
    Given una tarea en status "PAUSED"
    When cambia el status a "COMPLETED"
    Then la respuesta es 200
    And la tarea tiene status "COMPLETED"

  @TC-TASK-020
  Scenario: TC-TASK-020 — Completar tarea sin targetDate asigna targetDate=today
    Given una tarea en status "IN_PROGRESS"
    When cambia el status a "COMPLETED"
    Then la respuesta es 200
    And la tarea tiene status "COMPLETED"
    And la tarea tiene targetDate de hoy
