@tasks @security
Feature: Seguridad de acceso a tareas entre usuarios

  @TC-TASK-007 @logged
  Scenario: TC-TASK-007 — Obtener tarea de otro usuario (acceso cruzado) → 404
    Given dos usuarios autenticados con una tarea del primer usuario
    When el segundo usuario solicita la tarea del primero
    Then la respuesta es 404

  @logged
  Scenario: Actualizar tarea de otro usuario → 404
    Given dos usuarios autenticados con una tarea del primer usuario
    When el segundo usuario actualiza la tarea del primero
    Then la respuesta es 404

  @TC-SEC-001
  Scenario: TC-SEC-001 — Listar tareas sin autenticación → 401
    When se solicita GET /tasks sin token
    Then la respuesta es 401

  @TC-SEC-002 @logged
  Scenario: TC-SEC-002 — Token JWT con firma alterada → 401
    When envía una petición con token JWT alterado a GET /tasks
    Then la respuesta es 401

  @TC-SEC-003 @logged
  Scenario: TC-SEC-003 — Eliminar tarea de otro usuario → 404
    Given dos usuarios autenticados con una tarea del primer usuario
    When el segundo usuario elimina la tarea del primero
    Then la respuesta es 404

  @TC-SEC-004
  Scenario: TC-SEC-004 — Health check accesible sin token → 200
    When consulta el health check sin token
    Then la respuesta es 200
    And la respuesta contiene el campo "status" con valor "UP"
