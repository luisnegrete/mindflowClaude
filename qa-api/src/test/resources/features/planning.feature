@planning @logged
Feature: Planeación de tareas

@TC-PLAN-001
Scenario: TC-PLAN-001 — Asignar tarea a semana de planificación (primera vez)
Given una tarea creada en el sistema
When se asigna la tarea a la semana de planificación actual
Then la respuesta es 200
And la tarea tiene status "PENDING"

@TC-PLAN-002
Scenario: TC-PLAN-002 — Segunda asignación no sobreescribe planning_week → 409
Given una tarea creada en el sistema
When se asigna la tarea a la semana de planificación actual
Then la respuesta es 200
When se asigna nuevamente la tarea a la semana siguiente
Then la respuesta es 409

@TC-PLAN-003
Scenario: TC-PLAN-003 — RAW promovida a PENDING al asignar semana
Given una tarea en status "RAW"
When se asigna la tarea a la semana de planificación actual
Then la respuesta es 200
And la tarea tiene status "PENDING"

@TC-PLAN-004
Scenario: TC-PLAN-004 — targetDate fuera de la semana → 400
Given una tarea creada en el sistema
When se asigna la tarea a la semana actual pero con targetDate de la semana siguiente
Then la respuesta es 400

@TC-PLAN-005
Scenario: TC-PLAN-005 — Contenedor semanal con tareas planificadas
  Given existe al menos una tarea asignada a la semana de planificación actual
  When se consulta el contenedor semanal de la semana de planificación actual
  Then la respuesta es 200
  And el contenedor semanal tiene el weekStart y weekEnd de la semana de planificación actual

@TC-PLAN-006
Scenario: TC-PLAN-006 — Contenedor semanal vacío (semana sin tareas)
  When se consulta el contenedor semanal de una semana sin tareas
  Then la respuesta es 200
  And el contenedor semanal está vacío

@TC-PLAN-007
Scenario: TC-PLAN-007 — Smart Pick respeta capacidad diaria
  Given una tarea en status "PENDING"
  When se consulta el smart pick
  Then la respuesta es 200
  And el smart pick devuelve sugerencias

@TC-PLAN-008
Scenario: TC-PLAN-008 — GET /planning/overdue con tareas rezagadas
  Given una tarea rezagada en status "PENDING"
  When se consulta el listado overdue
  Then la respuesta es 200
  And el listado overdue no está vacío

@TC-PLAN-009
Scenario: TC-PLAN-009 — GET /planning/overdue sin tareas rezagadas
  When se consulta el listado overdue
  Then la respuesta es 200
  And el listado overdue está vacío

@TC-PLAN-010
Scenario: TC-PLAN-010 — GET /planning/overdue solo devuelve tareas del usuario autenticado
  Given dos usuarios con tareas rezagadas
  When se consulta el listado overdue
  Then la respuesta es 200
  And el listado overdue no contiene tareas de otros usuarios

@TC-PLAN-011
Scenario: TC-PLAN-011 — POST defer — tarea PENDING rezagada
  Given una tarea rezagada en status "PENDING"
  When se difiere la tarea
  Then la respuesta es 200
  And se creó un clon con status "RAW" y parentTaskId correcto

@TC-PLAN-012
Scenario: TC-PLAN-012 — POST defer — tarea IN_PROGRESS rezagada
  Given una tarea rezagada en status "IN_PROGRESS"
  When se difiere la tarea
  Then la respuesta es 200
  And se creó un clon con status "RAW" y parentTaskId correcto

@TC-PLAN-013
Scenario: TC-PLAN-013 — POST defer — tarea PAUSED rezagada
  Given una tarea rezagada en status "PAUSED"
  When se difiere la tarea
  Then la respuesta es 200
  And se creó un clon con status "RAW" y parentTaskId correcto

@TC-PLAN-014
Scenario: TC-PLAN-014 — POST defer — tarea con targetDate no vencida → 409
  Given una tarea creada en el sistema
  When se difiere la tarea
  Then la respuesta es 409

@TC-PLAN-015
Scenario: TC-PLAN-015 — POST defer — tarea COMPLETED → 409
  Given una tarea en status "COMPLETED"
  When se difiere la tarea
  Then la respuesta es 409

@TC-PLAN-016
Scenario: TC-PLAN-016 — POST defer — tarea de otro usuario → 404
  Given dos usuarios autenticados con una tarea rezagada del segundo usuario
  When se difiere la tarea del segundo usuario
  Then la respuesta es 404

@TC-PLAN-017
Scenario: TC-PLAN-017 — Tarea original queda en DEFERRED tras defer
  Given una tarea rezagada diferida en el sistema
  When solicita la tarea por su ID
  Then la respuesta es 200
  And la tarea tiene status "DEFERRED"

@TC-PLAN-018
Scenario: TC-PLAN-018 — Clon creado con status RAW tras defer
  Given una tarea rezagada diferida en el sistema
  When se solicita el clon de la tarea diferida
  Then la respuesta es 200
  And la tarea tiene status "RAW"

@TC-PLAN-019
Scenario: TC-PLAN-019 — parentTaskId del clon apunta al original
  Given una tarea rezagada diferida en el sistema
  When se solicita el clon de la tarea diferida
  Then la respuesta es 200
  And el parentTaskId del clon apunta a la tarea original

@TC-PLAN-020
Scenario: TC-PLAN-020 — Atomicidad del defer
  Given una tarea rezagada diferida en el sistema
  Then la tarea original está en DEFERRED y el clon en RAW

@TC-PLAN-021
Scenario: TC-PLAN-021 — Clon aparece en GET /tasks?status=RAW
  Given una tarea rezagada diferida en el sistema
  When lista sus tareas con status "RAW"
  Then la respuesta es 200
  And el clon aparece en el listado de tareas

@TC-PLAN-022
Scenario: TC-PLAN-022 — Tarea original ya no aparece en /planning/overdue
  Given una tarea rezagada diferida en el sistema
  When se consulta el listado overdue
  Then la respuesta es 200
  And la tarea original no aparece en el listado overdue

@TC-PLAN-023
Scenario: TC-PLAN-023 — Diferir un clon (segundo nivel de diferimiento)
  Given una tarea rezagada diferida en el sistema
  And el clon se asigna a una semana anterior
  When se difiere el clon
  Then la respuesta es 200
  And se creó un clon con status "RAW" y parentTaskId correcto

@TC-PLAN-024
Scenario: TC-PLAN-024 — Smart Pick incluye tareas PAUSED e IN_PROGRESS
  Given existen tareas con status IN_PROGRESS y PAUSED
  When se consulta el smart pick
  Then la respuesta es 200
  And el smart pick incluye tareas IN_PROGRESS y PAUSED

@TC-PLAN-025
Scenario: TC-PLAN-025 — Smart Pick devuelve tareas en orden de prioridad correcto
  Given existen tareas en distintos estados para Smart Pick
  When se consulta el smart pick
  Then la respuesta es 200
  And el smart pick devuelve sugerencias en orden correcto de prioridad

@TC-PLAN-026
Scenario: TC-PLAN-026 — Cuarto No Negociable en el mismo día → 409
  Given existen 3 tareas no negociables para hoy
  When crea una tarea no negociable para hoy
  Then la respuesta es 409
