@tasks @security @logged
Feature: Seguridad de acceso a tareas entre usuarios

  Background:
    Given dos usuarios autenticados con una tarea del primer usuario

  @TC-TASK-007
  Scenario: TC-TASK-007 - Obtener tarea de otro usuario (acceso cruzado) → 404
    When el segundo usuario solicita la tarea del primero
    Then la respuesta es 404

  Scenario: Actualizar tarea de otro usuario → 404
    When el segundo usuario actualiza la tarea del primero
    Then la respuesta es 404

  @TC-SEC-003
  Scenario: TC-SEC-003 - Eliminar tarea de otro usuario → 404
    When el segundo usuario elimina la tarea del primero
    Then la respuesta es 404

  @TC-SEC-001
  Scenario: TC-SEC-001 - Listar tareas sin autenticación → 401
    When se solicita GET /tasks sin token
    Then la respuesta es 401
