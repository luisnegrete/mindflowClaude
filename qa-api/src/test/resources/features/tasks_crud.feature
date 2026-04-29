@tasks @logged
Feature: Gestión de tareas - CRUD y validaciones

  Background:
    Given el usuario está autenticado

  @TC-TASK-001
  Scenario: TC-TASK-001 - Quick-In con solo título
    When crea una tarea rápida con título "Mi tarea de prueba"
    Then la respuesta es 201
    And la tarea tiene status "RAW"

  @TC-TASK-003
  Scenario: TC-TASK-003 - Quick-In sin título → 400
    When intenta crear una tarea rápida sin título
    Then la respuesta es 400

  @TC-TASK-004
  Scenario: TC-TASK-004 - Crear tarea completa (todos los campos)
    When crea una tarea completa con todos los campos
    Then la respuesta es 201
    And la tarea tiene los datos correctos

  @TC-TASK-005
  Scenario: TC-TASK-005 - Listar tareas del usuario autenticado
    Given existe al menos una tarea creada
    When lista sus tareas
    Then la respuesta es 200
    And la lista no está vacía

  @TC-TASK-006
  Scenario: TC-TASK-006 - Obtener tarea por ID
    Given una tarea creada en el sistema
    When solicita la tarea por su ID
    Then la respuesta es 200
    And la tarea corresponde a la creada

  @TC-TASK-008
  Scenario: TC-TASK-008 - Actualizar tarea existente
    Given una tarea creada en el sistema
    When actualiza el título a "Título actualizado" y el estimado a 90 minutos
    Then la respuesta es 200
    And la tarea tiene título "Título actualizado"

  @TC-TASK-013
  Scenario: TC-TASK-013 - Eliminar tarea existente
    Given una tarea creada en el sistema
    When elimina la tarea
    Then la respuesta es 204
    And la tarea ya no existe

  @TC-TASK-016
  Scenario: TC-TASK-016 - Obtener tarea inexistente → 404
    When solicita la tarea con id 999999
    Then la respuesta es 404

  @TC-TASK-002
  Scenario: TC-TASK-002 — Quick-In con rawData adicional
    When crea una tarea rápida con título "Llamar al cliente" y rawData
    Then la respuesta es 201
    And la tarea tiene status "RAW"

  @TC-TASK-014
  Scenario: TC-TASK-014 — Actualizar tarea COMPLETADA → 409
    Given una tarea en status "COMPLETED"
    When actualiza el título a "Título actualizado" y el estimado a 90 minutos
    Then la respuesta es 409

  @TC-TASK-017
  Scenario: TC-TASK-017 — Listar tasks?status=RAW no incluye DEFERRED
    Given una tarea rezagada diferida en el sistema
    When lista sus tareas con status "RAW"
    Then la respuesta es 200
    And la lista no contiene tareas con status "DEFERRED"
