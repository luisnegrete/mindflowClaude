@analytics @logged
Feature: Analytics — Métricas de productividad

  Background:
    Given el usuario está autenticado

  @TC-ANLT-001
  Scenario: TC-ANLT-001 — Summary de productividad con datos
    Given existe al menos una tarea creada
    And existe al menos un task_log reciente
    When consulta el resumen de productividad
    Then la respuesta es 200
    And el resumen de productividad contiene todos los campos requeridos

  @TC-ANLT-002
  Scenario: TC-ANLT-002 — Summary sin datos usuario nuevo
    When consulta el resumen de productividad
    Then la respuesta es 200
    And el resumen de productividad tiene ceros con currentLevel 1

  @TC-ANLT-003
  Scenario: TC-ANLT-003 — Weekly Intention con tareas planificadas en semana 2026-03-30
    Given existen tareas planificadas en la semana "2026-03-30"
    When consulta el weekly con fecha "2026-03-30"
    Then la respuesta es 200
    And el weekly contiene los campos de estructura requeridos

  @TC-ANLT-004
  Scenario: TC-ANLT-004 — Flow Index con task_logs existentes
    Given existe al menos un task_log reciente
    When consulta el flow index
    Then la respuesta es 200
    And el flow index contiene los campos requeridos

  @TC-ANALYTICS-001
  Scenario: TC-ANALYTICS-001 — GET /analytics/summary devuelve todos los campos requeridos
    Given existe al menos una tarea creada
    When consulta el resumen de productividad
    Then la respuesta es 200
    And el resumen de productividad contiene todos los campos requeridos

  @TC-ANALYTICS-002
  Scenario: TC-ANALYTICS-002 — GET /analytics/weekly devuelve estructura correcta
    Given existen tareas planificadas en la semana "2026-04-14"
    When consulta el weekly con fecha "2026-04-14"
    Then la respuesta es 200
    And el weekly contiene los campos de estructura requeridos

  @TC-ANALYTICS-003
  Scenario: TC-ANALYTICS-003 — GET /analytics/flow-index devuelve estructura correcta
    Given existe al menos un task_log reciente
    When consulta el flow index
    Then la respuesta es 200
    And el flow index contiene los campos requeridos

  @TC-ANALYTICS-004
  Scenario: TC-ANALYTICS-004 — GET /analytics/categories incluye bucket Sin categoría
    Given una tarea en status "COMPLETED"
    When consulta las categorías de analytics
    Then la respuesta es 200
    And el listado de categorías incluye el bucket "Sin categoría"

  @TC-ANALYTICS-005
  Scenario: TC-ANALYTICS-005 — GET /analytics/sessions devuelve lista de sesiones de enfoque
    Given existe al menos un task_log reciente
    When consulta las sesiones de analytics
    Then la respuesta es 200
    And el listado de sesiones contiene los campos requeridos
