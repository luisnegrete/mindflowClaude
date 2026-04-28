@focus @logged
Feature: Ciclo de vida de sesión de enfoque

  Background:
    Given el usuario está autenticado

  @TC-FOCUS-001
  Scenario: TC-FOCUS-001 - Iniciar sesión de enfoque en tarea PENDING
    Given una tarea en status "PENDING"
    When inicia una sesión de enfoque para esa tarea
    Then la respuesta es 200
    And la sesión tiene status "ACTIVE"

  @TC-FOCUS-003
  Scenario: TC-FOCUS-003 - Segunda sesión simultánea → 409
    Given una sesión de enfoque activa
    When intenta iniciar otra sesión de enfoque
    Then la respuesta es 409

  @TC-FOCUS-004
  Scenario: TC-FOCUS-004 - Pausar sesión activa
    Given una sesión de enfoque activa
    When pausa la sesión de enfoque
    Then la respuesta es 200
    And la sesión tiene status "PAUSED"

  @TC-FOCUS-006
  Scenario: TC-FOCUS-006 - Reanudar sesión pausada
    Given una sesión de enfoque pausada
    When reanuda la sesión de enfoque
    Then la respuesta es 200
    And la sesión tiene status "ACTIVE"

  @TC-FOCUS-007
  Scenario: TC-FOCUS-007 - Stop con esfuerzo válido
    Given una sesión de enfoque activa
    When detiene la sesión con cognitiveLoad 3 y happinessScore 4
    Then la respuesta es 200
    And la tarea queda en status "IN_PROGRESS"

  @TC-FOCUS-008
  Scenario: TC-FOCUS-008 - Stop con cognitiveLoad fuera de rango → 400
    Given una sesión de enfoque activa
    When intenta detener la sesión con cognitiveLoad 10 y happinessScore 3
    Then la respuesta es 400

  @TC-FOCUS-011
  Scenario: TC-FOCUS-011 - Abandon abandona sesión sin crear TaskLog
    Given una sesión de enfoque activa
    When abandona la sesión de enfoque
    Then la respuesta es 204
    And ya no hay sesión activa

  Scenario: Heartbeat con sesión activa
    Given una sesión de enfoque activa
    When envía un heartbeat
    Then la respuesta es 204

  @TC-FOCUS-010
  Scenario: TC-FOCUS-010 - Consultar sesión sin sesión activa → 204 No Content
    When consulta la sesión activa
    Then la respuesta es 204

  Scenario: Consultar sesión con sesión activa
    Given una sesión de enfoque activa
    When consulta la sesión activa
    Then la respuesta es 200
    And la sesión tiene status "ACTIVE"
