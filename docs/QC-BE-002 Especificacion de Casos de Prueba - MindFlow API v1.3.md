# QC-002 — Especificación de Casos de Prueba
## MindFlow API v1.3

| Campo        | Valor                                          |
|-------------|------------------------------------------------|
| Documento   | QC-002                                         |
| Versión     | 1.3                                            |
| Fecha       | 2026-04-14                                     |
| Autor       | José Luis Negrete                              |
| Proyecto    | MindFlow API — Backend S1–S15                  |
| Referencia  | QC-001 Plan de Pruebas v1.5                    |

> **Cambios respecto a v1.2 (S14+S15 — Analytics completo + Gamificación Penalizaciones):** 5 nuevos TCs de Analytics (TC-ANALYTICS-001 a 005: summary, weekly, flow-index, categories con bucket null "Sin categoría", sessions); §10 Módulo GAMIFICATION-PENALTIES con 6 TCs (TC-GAMIF-007 a 012: streak penalty -10 XP, sin penalización primer día, XP floor=0, LEVEL_DOWN, nivel mínimo=1, recentEvents XP_PENALTY); TC-PLAN-025 corregido (orden real: PAUSED primero); TC-PLAN-026 (límite NN, movido de Tasks); TC-TASK-020 (targetDate=today en COMPLETED); renumeración Tasks (TC-TASK-014→013, …, TC-TASK-021→020); correcciones TC-PLAN-014/015 (mensajes reales del backend). Total: 98 casos (+13 vs v1.2).

> **Cambios respecto a v1.1 (S13 — Focus Timer completo):** TC-FOCUS-010 corregido (204 No Content, no 404), TC-FOCUS-011 abandon sin TaskLog, TC-FOCUS-012 persistencia elapsed en BD, TC-FOCUS-013 accumulated seconds en inicio; TC-TASK-019 (PAUSED→COMPLETED válida); TC-PLAN-024 (Smart Pick incluye PAUSED/IN_PROGRESS sin restricción de fecha). Total: 89 casos (+6 vs v1.1).

> **Cambios respecto a v1.0:** Agrega TC-TASK-017/018 (DEFERRED en filtros y bloqueo de transición manual), TC-PLAN-008 a TC-PLAN-023 (tareas rezagadas completo), TC-E2E-003 (flujo de diferimiento). Total: 83 casos (+21 vs v1.0).

---

## Índice

1. [Convenciones](#1-convenciones)
2. [Módulo AUTH — Autenticación JWT](#2-módulo-auth)
3. [Módulo TASKS — Gestión de Tareas](#3-módulo-tasks)
4. [Módulo PLANNING — Planificación Semanal](#4-módulo-planning)
5. [Módulo FOCUS — Temporizador de Enfoque](#5-módulo-focus)
6. [Módulo GAMIFICATION — XP y Streaks](#6-módulo-gamification)
7. [Módulo ANALYTICS — Métricas de Productividad](#7-módulo-analytics)
8. [Módulo SECURITY — Controles de Acceso](#8-módulo-security)
9. [Módulo E2E — Flujos Extremo a Extremo](#9-módulo-e2e)
10. [Módulo GAMIFICATION-PENALTIES — Penalizaciones XP (S15)](#10-módulo-gamification-penalties)
11. [Apéndice A — Mapa de casos por módulo](#apéndice-a--mapa-de-casos-de-prueba-por-módulo)
12. [Apéndice B — Dependencias entre casos](#apéndice-b--dependencias-entre-casos-de-prueba)
13. [Apéndice C — SQL de preparación de datos (Rezagadas)](#apéndice-c--sql-de-preparación-de-datos-rezagadas)

---

## 1. Convenciones

### 1.1 Estructura de cada caso de prueba

```
ID        Identificador único (e.g., TC-AUTH-001)
Título    Descripción corta del caso
Prioridad P1 Crítico | P2 Alto | P3 Medio | P4 Bajo
Req.      Requisito funcional/no funcional del PRD asociado
Pre-cond. Estado previo del sistema necesario
Pasos     Secuencia numerada de acciones
Datos     Payload / query params / headers usados
Esperado  Respuesta HTTP esperada (status + body)
Bruno     Nombre del archivo .bru correspondiente
```

### 1.2 Variables de entorno Bruno (local)

| Variable         | Valor                           |
|------------------|---------------------------------|
| `baseUrl`        | `http://localhost:8080`         |
| `accessToken`    | _(se auto-rellena en login)_    |
| `refreshToken`   | _(se auto-rellena en login)_    |
| `taskId`         | _(se propaga entre pasos)_      |
| `overdueTaskId`  | _(se propaga en TCs de rezagadas)_ |
| `clonedTaskId`   | _(ID del clon creado por defer)_ |

### 1.3 Clasificación de resultados

- **PASS** — Comportamiento igual al esperado.
- **FAIL** — Diferencia en status code, cuerpo o cabeceras.
- **SKIP** — No ejecutado (bloqueante externo).
- **BLOCKED** — Dependencia no resuelta.

---

## 2. Módulo AUTH

### TC-AUTH-001 — Registro exitoso de nuevo usuario

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-001 |
| **Pre-cond.** | Base de datos limpia / email y username no existen |

**Pasos**
1. Enviar `POST /api/v1/auth/register` con los datos de abajo
2. Verificar respuesta

**Datos de entrada**
```json
{
  "username": "testuser",
  "email": "test@mindflow.dev",
  "password": "SecurePass123!"
}
```

**Resultado esperado**
```
HTTP 201 Created
{
  "accessToken": "<JWT>",
  "refreshToken": "<JWT>",
  "tokenType": "Bearer",
  "username": "testuser",
  "email": "test@mindflow.dev",
  "level": 1,
  "experiencePoints": 0
}
```

**Post-condición Bruno**
```js
bru.setEnvVar("accessToken", res.body.accessToken);
bru.setEnvVar("refreshToken", res.body.refreshToken);
```

---

### TC-AUTH-002 — Registro con email duplicado

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-001 |
| **Pre-cond.** | TC-AUTH-001 ejecutado; `test@mindflow.dev` ya existe |

**Datos de entrada**
```json
{
  "username": "anotheruser",
  "email": "test@mindflow.dev",
  "password": "OtherPass456!"
}
```

**Resultado esperado**
```
HTTP 409 Conflict
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "El email ya está registrado"
}
```

---

### TC-AUTH-003 — Registro con username duplicado

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-001 |
| **Pre-cond.** | TC-AUTH-001 ejecutado; username `testuser` ya existe |

**Datos de entrada**
```json
{
  "username": "testuser",
  "email": "other@mindflow.dev",
  "password": "OtherPass456!"
}
```

**Resultado esperado**
```
HTTP 409 Conflict
{
  "status": 409,
  "detail": "El username ya está registrado"
}
```

---

### TC-AUTH-004 — Registro con email inválido

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-001, RNF-04 |
| **Pre-cond.** | Ninguna |

**Datos de entrada**
```json
{
  "username": "baduser",
  "email": "not-an-email",
  "password": "SecurePass123!"
}
```

**Resultado esperado**
```
HTTP 400 Bad Request
{
  "status": 400,
  "detail": "email: El formato del email no es válido"
}
```

---

### TC-AUTH-005 — Registro con password corto (< 8 caracteres)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-001, RNF-04 |
| **Pre-cond.** | Ninguna |

**Datos de entrada**
```json
{
  "username": "shortpass",
  "email": "short@mindflow.dev",
  "password": "abc"
}
```

**Resultado esperado**
```
HTTP 400 Bad Request
{
  "status": 400,
  "detail": "password: La contraseña debe tener al menos 8 caracteres"
}
```

---

### TC-AUTH-006 — Login exitoso

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-002 |
| **Pre-cond.** | TC-AUTH-001 ejecutado |

**Datos de entrada**
```json
{
  "email": "test@mindflow.dev",
  "password": "SecurePass123!"
}
```

**Resultado esperado**
```
HTTP 200 OK
{
  "accessToken": "<JWT válido>",
  "refreshToken": "<JWT>",
  "tokenType": "Bearer",
  "username": "testuser",
  "email": "test@mindflow.dev",
  "level": <number>,
  "experiencePoints": <number>
}
```

**Post-condición Bruno**
```js
bru.setEnvVar("accessToken", res.body.accessToken);
bru.setEnvVar("refreshToken", res.body.refreshToken);
```

---

### TC-AUTH-007 — Login con contraseña incorrecta

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-002 |
| **Pre-cond.** | TC-AUTH-001 ejecutado |

**Datos de entrada**
```json
{
  "email": "test@mindflow.dev",
  "password": "WrongPassword!"
}
```

**Resultado esperado**
```
HTTP 401 Unauthorized
{
  "status": 401,
  "detail": "Credenciales inválidas"
}
```

---

### TC-AUTH-008 — Login con email inexistente

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-002 |
| **Pre-cond.** | Ninguna |

**Datos de entrada**
```json
{
  "email": "ghost@mindflow.dev",
  "password": "AnyPass123!"
}
```

**Resultado esperado**
```
HTTP 401 Unauthorized
{
  "status": 401,
  "detail": "Credenciales inválidas"
}
```

---

### TC-AUTH-009 — Refresh con refreshToken válido

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-002 |
| **Pre-cond.** | TC-AUTH-006 ejecutado; `refreshToken` disponible en entorno |

**Endpoint** — `POST /api/v1/auth/refresh`

**Datos de entrada**
```json
{
  "refreshToken": "{{refreshToken}}"
}
```

**Resultado esperado**
```
HTTP 200 OK
{
  "accessToken": "<nuevo JWT>",
  "tokenType": "Bearer"
}
```

---

### TC-AUTH-010 — Token JWT expirado

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-002, RNF-05 |
| **Pre-cond.** | Token generado con expiración manipulada o expirado naturalmente |

**Pasos**
1. Usar token caducado en `Authorization: Bearer <token_expirado>`
2. Llamar a `GET /api/v1/tasks`

**Resultado esperado**
```
HTTP 401 Unauthorized
{
  "status": 401,
  "detail": "JWT token expirado o inválido"
}
```

---

### TC-AUTH-011 — Request sin token JWT

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-002, RNF-05 |
| **Pre-cond.** | Ninguna |

**Pasos**
1. Llamar a `GET /api/v1/tasks` sin header `Authorization`

**Resultado esperado**
```
HTTP 401 Unauthorized
```

---

## 3. Módulo TASKS

### TC-TASK-001 — Quick-In: captura rápida solo con título

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-003, RNF-01 |
| **Pre-cond.** | Usuario autenticado (`accessToken` válido) |

**Endpoint** — `POST /api/v1/tasks/quick`

**Datos de entrada**
```json
{
  "title": "Revisar correos de la mañana"
}
```

**Resultado esperado**
```
HTTP 201 Created
{
  "taskId": <number>,
  "title": "Revisar correos de la mañana",
  "status": "RAW",
  "createdAt": "<ISO-8601>",
  "isNonNegotiable": false,
  "estimatedMinutes": 0
}
```

**Validación RNF-01** — el tiempo de respuesta debe ser < 150 ms (medir con Bruno `response.responseTime`).

**Post-condición Bruno**
```js
bru.setEnvVar("taskId", String(res.body.taskId));
```

---

### TC-TASK-002 — Quick-In con rawData adicional

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-003 |
| **Pre-cond.** | Usuario autenticado |

**Datos de entrada**
```json
{
  "title": "Llamar al cliente sobre propuesta",
  "rawData": {
    "source": "voice",
    "note": "urgente antes de las 10am"
  }
}
```

**Resultado esperado**
```
HTTP 201 Created
{
  "taskId": <number>,
  "title": "Llamar al cliente sobre propuesta",
  "status": "RAW",
  "createdAt": "<ISO-8601>"
}
```

---

### TC-TASK-003 — Quick-In sin título (campo requerido)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-003 |
| **Pre-cond.** | Usuario autenticado |

**Datos de entrada**
```json
{}
```

**Resultado esperado**
```
HTTP 400 Bad Request
{
  "status": 400,
  "detail": "title: El título no puede estar vacío"
}
```

---

### TC-TASK-004 — Crear tarea completa con todos los campos

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-004 |
| **Pre-cond.** | Usuario autenticado |

**Endpoint** — `POST /api/v1/tasks`

**Datos de entrada**
```json
{
  "title": "Preparar presentación de Q2",
  "description": "Incluir métricas de crecimiento y hoja de ruta",
  "priority": "HIGH",
  "isNonNegotiable": true,
  "estimatedMinutes": 90,
  "targetDate": "2026-04-07",
  "categoryId": 1
}
```

**Resultado esperado**
```
HTTP 201 Created
{
  "taskId": <number>,
  "title": "Preparar presentación de Q2",
  "status": "PENDING",
  "priority": "HIGH",
  "isNonNegotiable": true,
  "estimatedMinutes": 90,
  "targetDate": "2026-04-07"
}
```

**Post-condición Bruno**
```js
bru.setEnvVar("taskId", String(res.body.taskId));
```

---

### TC-TASK-005 — Listar tareas del usuario autenticado

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-005 |
| **Pre-cond.** | Al menos una tarea creada |

**Endpoint** — `GET /api/v1/tasks`

**Resultado esperado**
```
HTTP 200 OK
[ { "taskId": ..., "title": ..., "status": "PENDING" }, ... ]
```

Orden: `createdAt DESC` (la tarea más reciente primero).

---

### TC-TASK-006 — Obtener tarea por ID (propia)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-005 |
| **Pre-cond.** | `taskId` de TC-TASK-004 disponible |

**Endpoint** — `GET /api/v1/tasks/{taskId}`

**Resultado esperado**
```
HTTP 200 OK
{ "taskId": <taskId>, "title": "Preparar presentación de Q2", ... }
```

---

### TC-TASK-007 — Obtener tarea de otro usuario (acceso cruzado)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RNF-05 |
| **Pre-cond.** | Dos usuarios registrados; `taskId` pertenece al usuario B; autenticado como usuario A |

**Resultado esperado**
```
HTTP 404 Not Found
{
  "status": 404,
  "detail": "Tarea <id> no encontrada o no pertenece al usuario."
}
```

---

### TC-TASK-008 — Actualizar tarea existente (PUT)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-006 |
| **Pre-cond.** | Tarea en estado PENDING |

**Endpoint** — `PUT /api/v1/tasks/{taskId}`

**Datos de entrada**
```json
{
  "title": "Preparar presentación de Q2 — revisado",
  "description": "Versión final con feedback del equipo",
  "priority": "MEDIUM",
  "isNonNegotiable": false,
  "estimatedMinutes": 60,
  "targetDate": "2026-04-08"
}
```

**Resultado esperado**
```
HTTP 200 OK
{
  "title": "Preparar presentación de Q2 — revisado",
  "estimatedMinutes": 60,
  "priority": "MEDIUM"
}
```

---

### TC-TASK-009 — Transición de estado válida: RAW → PENDING

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-007 |
| **Pre-cond.** | Tarea en estado RAW (creada con Quick-In) |

**Endpoint** — `PATCH /api/v1/tasks/{taskId}/status`

**Datos de entrada**
```json
{ "status": "PENDING" }
```

**Resultado esperado**
```
HTTP 200 OK
{ "taskId": <taskId>, "status": "PENDING" }
```

---

### TC-TASK-010 — Transición de estado válida: PENDING → IN_PROGRESS

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-007 |
| **Pre-cond.** | Tarea en estado PENDING |

**Datos de entrada**
```json
{ "status": "IN_PROGRESS" }
```

**Resultado esperado**
```
HTTP 200 OK
{ "taskId": <taskId>, "status": "IN_PROGRESS" }
```

---

### TC-TASK-011 — Transición de estado válida: IN_PROGRESS → COMPLETED

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-007 |
| **Pre-cond.** | Tarea en estado IN_PROGRESS |

**Datos de entrada**
```json
{ "status": "COMPLETED" }
```

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <taskId>,
  "status": "COMPLETED",
  "completedAt": "<ISO-8601>"
}
```

**Efecto secundario** — Se dispara `TaskCompletedEvent`; verificar en logs que `GamificationService.onTaskCompleted()` se ejecuta.

---

### TC-TASK-012 — Transición de estado inválida: COMPLETED → IN_PROGRESS

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-007 |
| **Pre-cond.** | Tarea en estado COMPLETED |

**Datos de entrada**
```json
{ "status": "IN_PROGRESS" }
```

**Resultado esperado**
```
HTTP 409 Conflict
{
  "status": 409,
  "detail": "Transición inválida: COMPLETED → IN_PROGRESS"
}
```

---

### TC-TASK-013 — Eliminar tarea existente

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-008 |
| **Pre-cond.** | Tarea existente, cualquier estado |

**Pasos**
1. `DELETE /api/v1/tasks/{taskId}`
2. Verificar `GET /api/v1/tasks/{taskId}` → 404

**Resultado esperado**
```
HTTP 204 No Content  (DELETE)
HTTP 404 Not Found   (GET de verificación)
```

---

### TC-TASK-014 — Actualizar tarea COMPLETADA (inmutabilidad)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-006 |
| **Pre-cond.** | Tarea en estado COMPLETED |

**Resultado esperado**
```
HTTP 409 Conflict
{
  "status": 409,
  "detail": "No se puede modificar una tarea completada."
}
```

---

### TC-TASK-015 — Transición de estado inválida: PENDING → COMPLETED

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-007 |
| **Pre-cond.** | Tarea en estado PENDING |

**Datos de entrada**
```json
{ "status": "COMPLETED" }
```

**Resultado esperado**
```
HTTP 409 Conflict
{
  "status": 409,
  "detail": "Transición inválida: PENDING → COMPLETED"
}
```

---

### TC-TASK-016 — Obtener tarea inexistente

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-005 |
| **Pre-cond.** | ID no existe en la base de datos |

**Resultado esperado**
```
HTTP 404 Not Found
{
  "status": 404,
  "detail": "Tarea 99999 no encontrada o no pertenece al usuario."
}
```

---

### TC-TASK-017 — Listar tareas filtradas por estado RAW — no incluye DEFERRED

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-003, RF-013 |
| **Pre-cond.** | Existen tareas RAW y al menos una tarea DEFERRED (resultado de un diferimiento previo) |

**Endpoint**
```
GET /api/v1/tasks?status=RAW
Authorization: Bearer <accessToken>
```

**Resultado esperado**
```
HTTP 200 OK
[
  {
    "taskId": <number>,
    "title": "<string>",
    "status": "RAW",
    "parentTaskId": <number|null>
  },
  ...
]
```

**Verificaciones:**
1. Todos los elementos del array tienen `status = "RAW"`.
2. Ningún elemento tiene `status = "DEFERRED"`.
3. Si hay tareas RAW que son clones de diferimientos, su `parentTaskId` es un número (no null).

---

### TC-TASK-018 — Transición manual a DEFERRED bloqueada *(v1.1)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-007, RF-013 |
| **Pre-cond.** | Tarea en estado PENDING |

**Motivo** — `DEFERRED` no forma parte de `VALID_TRANSITIONS` en `TaskService`. Solo `PlanningService.deferTask()` puede establecer este estado. Un cliente malicioso no debe poder marcarlo manualmente.

**Endpoint** — `PATCH /api/v1/tasks/{taskId}/status`

**Datos de entrada**
```json
{ "status": "DEFERRED" }
```

**Resultado esperado**
```
HTTP 409 Conflict
{
  "status": 409,
  "detail": "Transición inválida: PENDING → DEFERRED"
}
```

---

### TC-TASK-019 — Transición válida: PAUSED → COMPLETED *(v1.2)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-023 |
| **Pre-cond.** | Tarea en estado PAUSED (p.ej. resultado de auto-pause o `POST /focus/pause`) |

**Motivo** — Habilitado en S13 para permitir completar una tarea después de un auto-pause sin necesidad de reanudar el timer. Antes de S13 esta transición devolvía 409.

**Endpoint** — `PATCH /api/v1/tasks/{taskId}/status`

**Datos de entrada**
```json
{ "status": "COMPLETED" }
```

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <taskId>,
  "status": "COMPLETED"
}
```

**Verificación adicional** — `GET /api/v1/tasks/{taskId}` → `status: "COMPLETED"`.

---

### TC-TASK-020 — Completar tarea sin targetDate asigna targetDate=today automáticamente *(v1.3)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-023, RF-009 |
| **Pre-cond.** | Tarea en estado IN_PROGRESS o PAUSED **sin** `targetDate` asignado |

**Motivo** — En S15, al completar una tarea sin `targetDate`, `TaskService.updateStatus()` asigna automáticamente `targetDate = today` para que la tarea quede correctamente ubicada temporalmente y el `planningWeek` pueda calcularse si es necesario.

**Endpoint** — `PATCH /api/v1/tasks/{taskId}/status`

**Datos de entrada**
```json
{ "status": "COMPLETED" }
```

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <taskId>,
  "status": "COMPLETED",
  "targetDate": "<fecha_actual_YYYY-MM-DD>"
}
```

**Verificación en BD:**
```sql
SELECT status, target_date, planning_week
FROM tasks
WHERE task_id = :taskId;
-- Esperado: status='COMPLETED', target_date = CURRENT_DATE, planning_week calculado correctamente
```

---

## 4. Módulo PLANNING

### TC-PLAN-001 — Asignar tarea a semana de planificación (primera vez)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-009 |
| **Pre-cond.** | Tarea en estado PENDING sin `planningWeek` asignada |

**Endpoint** — `PUT /api/v1/planning/tasks/{taskId}/week`

**Datos de entrada**
```json
{
  "weekDate": "2026-03-30"
}
```

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <taskId>,
  "planningWeek": "2026-03-30",
  "status": "PENDING"
}
```

**Nota** — `weekDate` puede ser cualquier día de la semana destino; el servicio normaliza al lunes correspondiente.

**Post-condición Bruno**
```js
bru.setEnvVar("taskId", String(res.body.taskId));
```

---

### TC-PLAN-002 — Inmutabilidad de planningWeek (reasignación rechazada)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-009 |
| **Pre-cond.** | TC-PLAN-001 ejecutado; `planningWeek` ya asignada |

**Datos de entrada**
```json
{
  "weekDate": "2026-04-06"
}
```

**Resultado esperado**
```
HTTP 409 Conflict
{
  "status": 409,
  "detail": "La tarea ya fue asignada a la semana del 2026-03-30 y no puede reasignarse."
}
```

---

### TC-PLAN-003 — Tarea RAW promovida a PENDING al asignar semana

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-009 |
| **Pre-cond.** | Tarea en estado RAW (creada con Quick-In) sin `planningWeek` |

**Datos de entrada**
```json
{
  "weekDate": "2026-03-30"
}
```

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <taskId>,
  "planningWeek": "2026-03-30",
  "status": "PENDING"
}
```

La tarea que estaba en RAW debe aparecer con `"status": "PENDING"` tras la asignación.

---

### TC-PLAN-004 — targetDate fuera de la semana asignada → 400

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-009 |
| **Pre-cond.** | Tarea sin `planningWeek`; `targetDate` cae fuera de la semana indicada |

**Datos de entrada**
```json
{
  "weekDate": "2026-03-30",
  "targetDate": "2026-04-10"
}
```

**Resultado esperado**
```
HTTP 400 Bad Request
{
  "status": 400,
  "detail": "El targetDate 2026-04-10 cae fuera de la semana 2026-03-30 – 2026-04-05."
}
```

---

### TC-PLAN-005 — Contenedor semanal con tareas planificadas

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-009 |
| **Pre-cond.** | Al menos una tarea asignada a la semana `2026-03-30` |

**Endpoint** — `GET /api/v1/planning/week?date=2026-03-30`

**Resultado esperado**
```
HTTP 200 OK
{
  "weekStart": "2026-03-30",
  "weekEnd": "2026-04-05",
  "totalTasks": <number>,
  "totalEstimatedMinutes": <number>,
  "nonNegotiableCount": <number>,
  "tasks": [
    {
      "taskId": <number>,
      "title": "...",
      "isNonNegotiable": true,
      "priority": "HIGH",
      "planningWeek": "2026-03-30"
    }
  ]
}
```

---

### TC-PLAN-006 — Contenedor semanal vacío (semana sin tareas)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-009 |
| **Pre-cond.** | No hay tareas asignadas a la semana consultada |

**Endpoint** — `GET /api/v1/planning/week?date=2026-01-06`

**Resultado esperado**
```
HTTP 200 OK
{
  "weekStart": "2026-01-05",
  "weekEnd": "2026-01-11",
  "totalTasks": 0,
  "totalEstimatedMinutes": 0,
  "nonNegotiableCount": 0,
  "tasks": []
}
```

---

### TC-PLAN-007 — Smart Pick respeta capacidad diaria

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-010 |
| **Pre-cond.** | Al menos una tarea PENDING disponible |

**Endpoint** — `GET /api/v1/planning/smart-pick`

**Resultado esperado**
```
HTTP 200 OK
{
  "date": "<hoy>",
  "dailyCapacityMinutes": 480,
  "minutesAlreadyPlanned": <number>,
  "minutesAvailable": <number>,
  "suggestions": [
    {
      "taskId": <number>,
      "title": "...",
      "isNonNegotiable": true,
      "estimatedMinutes": <number>,
      "priority": "HIGH"
    }
  ]
}
```

**Regla** — Si existe al menos una tarea `isNonNegotiable=true` y PENDING, debe aparecer primera en `suggestions`. Si `minutesAvailable <= 0`, el arreglo `suggestions` estará vacío.

---

### TC-PLAN-008 — GET /planning/overdue con tareas rezagadas *(v1.1)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013, US-24 |
| **Pre-cond.** | Existen tareas con `status IN (PENDING, IN_PROGRESS, PAUSED)` y `planning_week < lunes actual`. Ver Apéndice C para inserción de datos. |

**Endpoint** — `GET /api/v1/planning/overdue`

**Resultado esperado**
```
HTTP 200 OK
[
  {
    "taskId": <number>,
    "title": "Tarea rezagada de prueba",
    "status": "PENDING",
    "planningWeek": "<lunes de semana pasada>",
    "isNonNegotiable": <boolean>,
    "parentTaskId": null
  },
  ...
]
```

**Verificaciones:**
1. Todas las tareas tienen `status` en `{PENDING, IN_PROGRESS, PAUSED}`.
2. Todas tienen `planningWeek` anterior al lunes de la semana actual.
3. Las tareas están ordenadas por `planningWeek ASC`, y dentro de la misma semana los No Negociables aparecen primero.
4. Las tareas COMPLETED y DEFERRED **no** aparecen en el resultado.

**Post-condición Bruno**
```js
bru.setEnvVar("overdueTaskId", String(res.body[0].taskId));
```

---

### TC-PLAN-009 — GET /planning/overdue sin tareas rezagadas *(v1.1)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-013, US-24 |
| **Pre-cond.** | No existen tareas activas con `planning_week < lunes actual` para el usuario |

**Endpoint** — `GET /api/v1/planning/overdue`

**Resultado esperado**
```
HTTP 200 OK
[]
```

---

### TC-PLAN-010 — GET /planning/overdue solo devuelve tareas del usuario autenticado *(v1.1)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013, RNF-05 |
| **Pre-cond.** | User-A y User-B tienen tareas rezagadas; autenticado como User-A |

**Endpoint** — `GET /api/v1/planning/overdue`

**Resultado esperado**
```
HTTP 200 OK
[ ...solo tareas de User-A... ]
```

Ningún elemento del array pertenece a User-B. Se verifica consultando los `taskId` y confirmando ownership en BD.

---

### TC-PLAN-011 — POST /planning/tasks/{id}/defer — tarea PENDING rezagada *(v1.1)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013, US-25, RNF-12 |
| **Pre-cond.** | Tarea con `status=PENDING` y `planning_week < lunes actual`; `overdueTaskId` en entorno Bruno |

**Endpoint** — `POST /api/v1/planning/tasks/{{overdueTaskId}}/defer`

**Body** — Sin cuerpo (POST vacío)

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <nuevo_clon_id>,
  "title": "<mismo título que el original>",
  "status": "RAW",
  "planningWeek": null,
  "targetDate": null,
  "parentTaskId": <overdueTaskId>,
  "createdAt": "<ISO-8601>"
}
```

**Verificaciones:**
- El clon tiene `status = RAW` y `parentTaskId = overdueTaskId`.
- La tarea original tiene ahora `status = DEFERRED` (confirmar en BD o via `GET /tasks/{overdueTaskId}`).

**Validación RNF-12** — El tiempo de respuesta debe ser < 200 ms.

**Post-condición Bruno**
```js
bru.setEnvVar("clonedTaskId", String(res.body.taskId));
```

---

### TC-PLAN-012 — POST defer — tarea IN_PROGRESS rezagada *(v1.1)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013, US-25 |
| **Pre-cond.** | Tarea con `status=IN_PROGRESS` y `planning_week < lunes actual` |

**Endpoint** — `POST /api/v1/planning/tasks/{taskId}/defer`

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <nuevo_id>,
  "status": "RAW",
  "parentTaskId": <id_original>
}
```

La tarea original pasa de `IN_PROGRESS` a `DEFERRED`.

---

### TC-PLAN-013 — POST defer — tarea PAUSED rezagada *(v1.1)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013, US-25 |
| **Pre-cond.** | Tarea con `status=PAUSED` y `planning_week < lunes actual` |

**Endpoint** — `POST /api/v1/planning/tasks/{taskId}/defer`

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <nuevo_id>,
  "status": "RAW",
  "parentTaskId": <id_original>
}
```

La tarea original pasa de `PAUSED` a `DEFERRED`.

---

### TC-PLAN-014 — POST defer — tarea con targetDate no vencida → 409 *(v1.1)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013 |
| **Pre-cond.** | Tarea con `targetDate >= today` (o sin `targetDate`), independientemente del `planningWeek` |

**Motivo** — `PlanningService.deferTask()` valida `targetDate`, no `planningWeek`: solo se puede diferir si `targetDate` es estrictamente anterior a hoy. Una tarea sin `targetDate` también es rechazada.

**Endpoint** — `POST /api/v1/planning/tasks/{taskId}/defer`

**Resultado esperado**
```
HTTP 409 Conflict
{
  "status": 409,
  "detail": "Solo se pueden diferir tareas con fecha objetivo en el pasado."
}
```

---

### TC-PLAN-015 — POST defer — tarea COMPLETED → 409 *(v1.1)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013 |
| **Pre-cond.** | Tarea con `status=COMPLETED` y `planning_week` anterior |

**Endpoint** — `POST /api/v1/planning/tasks/{taskId}/defer`

**Resultado esperado**
```
HTTP 409 Conflict
{
  "status": 409,
  "detail": "La tarea ya está en estado COMPLETED y no puede diferirse."
}
```

---

### TC-PLAN-016 — POST defer — tarea de otro usuario → 404 *(v1.1)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RNF-05 |
| **Pre-cond.** | User-B tiene una tarea rezagada; autenticado como User-A |

**Endpoint** — `POST /api/v1/planning/tasks/{taskId_UserB}/defer`

**Resultado esperado**
```
HTTP 404 Not Found
{
  "status": 404,
  "detail": "Tarea <id> no encontrada o no pertenece al usuario."
}
```

---

### TC-PLAN-017 — Verificar tarea original queda en DEFERRED tras defer *(v1.1)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013, RNF-14 |
| **Pre-cond.** | TC-PLAN-011 ejecutado; `overdueTaskId` disponible |

**Pasos**
1. `GET /api/v1/tasks/{{overdueTaskId}}`

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <overdueTaskId>,
  "status": "DEFERRED",
  "parentTaskId": null
}
```

**Verificación adicional BD**
```sql
SELECT status, parent_task_id
FROM tasks
WHERE task_id = <overdueTaskId>;
-- Esperado: status='DEFERRED', parent_task_id=NULL
```

---

### TC-PLAN-018 — Verificar clon creado con status RAW tras defer *(v1.1)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013, RNF-14 |
| **Pre-cond.** | TC-PLAN-011 ejecutado; `clonedTaskId` disponible |

**Pasos**
1. `GET /api/v1/tasks/{{clonedTaskId}}`

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <clonedTaskId>,
  "status": "RAW",
  "planningWeek": null,
  "targetDate": null,
  "parentTaskId": <overdueTaskId>
}
```

---

### TC-PLAN-019 — Verificar parentTaskId del clon apunta al original *(v1.1)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013, RNF-14 |
| **Pre-cond.** | TC-PLAN-011 ejecutado |

**Verificación BD**
```sql
SELECT task_id, status, parent_task_id
FROM tasks
WHERE task_id IN (<overdueTaskId>, <clonedTaskId>)
ORDER BY task_id;
```

**Resultado esperado**

| task_id | status | parent_task_id |
|---------|--------|----------------|
| `<overdueTaskId>` | DEFERRED | NULL |
| `<clonedTaskId>` | RAW | `<overdueTaskId>` |

---

### TC-PLAN-020 — Atomicidad del defer (RNF-13) *(v1.1)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RNF-13 |
| **Pre-cond.** | Acceso al código o posibilidad de forzar un fallo parcial |

**Propósito** — Verificar que si la operación falla a mitad (ej. al guardar el clon), la tarea original **no queda en estado DEFERRED**. La transacción debe ser todo-o-nada.

**Método de verificación (indirecto):**
1. Ejecutar TC-PLAN-011 exitosamente.
2. Confirmar en BD que **ambos** registros tienen el estado correcto (TC-PLAN-019).
3. Si alguno está mal, la transacción no es atómica — defecto de severidad **Crítica**.

**Método de verificación (directo, requiere acceso al código):**
- Introducir un fallo deliberado en `PlanningService.deferTask()` después de `save(original)` y antes de `save(clon)`.
- Confirmar que la tarea original no queda en DEFERRED.
- Revertir el cambio.

---

### TC-PLAN-021 — Clon aparece en GET /tasks?status=RAW *(v1.1)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013 |
| **Pre-cond.** | TC-PLAN-011 ejecutado; `clonedTaskId` disponible |

**Endpoint** — `GET /api/v1/tasks?status=RAW`

**Verificación** — El array de respuesta contiene un elemento con `taskId = clonedTaskId` y `status = RAW`.

---

### TC-PLAN-022 — Tarea original ya no aparece en /planning/overdue *(v1.1)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013 |
| **Pre-cond.** | TC-PLAN-011 ejecutado; `overdueTaskId` disponible |

**Endpoint** — `GET /api/v1/planning/overdue`

**Verificación** — El array de respuesta **no** contiene ningún elemento con `taskId = overdueTaskId`.

---

### TC-PLAN-023 — Diferir un clon (segundo nivel de diferimiento) *(v1.1)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-013 |
| **Pre-cond.** | Existe un clon (`clonedTaskId`) que fue planificado en una semana anterior y no completado |

**Pasos**
1. Asignar `clonedTaskId` a una semana anterior: `PUT /planning/tasks/{clonedTaskId}/week` con semana pasada
2. Diferir: `POST /planning/tasks/{clonedTaskId}/defer`

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <nieto_id>,
  "status": "RAW",
  "parentTaskId": <clonedTaskId>
}
```

**Verificación BD (cadena de linaje)**
```sql
WITH RECURSIVE lineage AS (
  SELECT task_id, title, status, parent_task_id, 1 AS nivel
  FROM tasks WHERE task_id = <raiz_id>
  UNION ALL
  SELECT t.task_id, t.title, t.status, t.parent_task_id, l.nivel + 1
  FROM tasks t JOIN lineage l ON t.parent_task_id = l.task_id
)
SELECT * FROM lineage ORDER BY nivel;
```

Resultado esperado: 3 filas (raíz→clon→nieto), con estados DEFERRED, DEFERRED, RAW respectivamente.

---

### TC-PLAN-024 — Smart Pick incluye tareas PAUSED e IN_PROGRESS sin restricción de fecha *(v1.2)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-024 |
| **Pre-cond.** | Existen tareas con status IN_PROGRESS y PAUSED cuyo `targetDate` es anterior a hoy o está en una semana pasada |

**Motivo** — En S13, `findCandidatesForSmartPick` fue actualizado para incluir tareas IN_PROGRESS y PAUSED **siempre**, independientemente de `targetDate`. Solo las tareas PENDING respetan la restricción `targetDate ≤ hoy`.

**Endpoint** — `GET /api/v1/planning/smart-pick`

**Resultado esperado**
```
HTTP 200 OK
[
  { "taskId": <id_in_progress>, "status": "IN_PROGRESS", ... },
  { "taskId": <id_paused>,      "status": "PAUSED",      ... },
  ...
]
```

El array **debe contener** las tareas IN_PROGRESS y PAUSED independientemente de su `targetDate`.

**Preparación de datos (si se requieren tareas con fecha pasada):**
```sql
-- Tarea IN_PROGRESS con targetDate antigua
INSERT INTO tasks (user_id, title, status, target_date, planning_week, created_at)
VALUES (
  (SELECT user_id FROM users WHERE email = 'test@mindflow.dev'),
  'Tarea IN_PROGRESS fecha pasada [SMART-PICK]',
  'IN_PROGRESS',
  (CURRENT_DATE - INTERVAL '14 days')::DATE,
  (DATE_TRUNC('week', CURRENT_DATE) - INTERVAL '14 days')::DATE,
  NOW()
);
```

---

### TC-PLAN-025 — Smart Pick devuelve tareas en orden de prioridad correcto *(v1.3)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-010, RF-024 |
| **Pre-cond.** | Existen tareas: (a) PAUSED, (b) PENDING con `targetDate = today`, (c) IN_PROGRESS, (d) PENDING sin `targetDate` |

**Motivo** — `PlanningService.smartPick()` ordena los candidatos por grupo de prioridad asignado en el Comparator: 1) PAUSED (priority 1), 2) PENDING con `targetDate = today` (priority 2), 3) IN_PROGRESS (priority 3), 4) sin `targetDate` / inbox (priority 4), 5) rezagadas con `targetDate < hoy` (priority 5). Dentro de cada grupo: No Negociables primero, luego HIGH → MEDIUM → LOW, luego `createdAt`.

**Endpoint** — `GET /api/v1/planning/smart-pick`

**Resultado esperado**
```
HTTP 200 OK
{
  "suggestions": [
    { "taskId": <id_paused>,      "status": "PAUSED",      ... },
    { "taskId": <id_hoy>,         "status": "PENDING",     "targetDate": "<hoy>" },
    { "taskId": <id_in_progress>, "status": "IN_PROGRESS", ... },
    { "taskId": <id_sin_fecha>,   "status": "PENDING",     "targetDate": null },
    ...
  ]
}
```

Las tareas PAUSED aparecen primero; las IN_PROGRESS después de las de hoy; las tareas sin fecha al final (antes de rezagadas).

---

### TC-PLAN-026 — Cuarto No Negociable en el mismo día → 409 *(v1.3)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-004 |
| **Pre-cond.** | Ya existen 3 tareas `isNonNegotiable=true` con `targetDate=hoy` para el usuario autenticado |

**Motivo** — El límite de 3 No Negociables por día es una restricción de planificación. La validación ocurre en `TaskService.create()` con `countNonNegotiableForDate()` comparando contra `targetDate` (o `today` si no se especifica).

**Endpoint** — `POST /api/v1/tasks`

**Datos de entrada**
```json
{
  "title": "Cuarta tarea NN",
  "isNonNegotiable": true,
  "targetDate": "<hoy>"
}
```

**Resultado esperado**
```
HTTP 409 Conflict
{
  "status": 409,
  "detail": "Límite de 3 No Negociables alcanzado para el día <YYYY-MM-DD>"
}
```

---

## 5. Módulo FOCUS

### TC-FOCUS-001 — Iniciar sesión de enfoque en tarea PENDING

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-011 |
| **Pre-cond.** | Tarea en estado PENDING; ninguna sesión activa para el usuario |

**Endpoint** — `POST /api/v1/focus/start`

**Datos de entrada**
```json
{
  "taskId": <taskId>
}
```

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <taskId>,
  "status": "ACTIVE",
  "startTime": "<ISO-8601>",
  "elapsedSeconds": 0,
  "totalPausedSeconds": 0
}
```

---

### TC-FOCUS-002 — Iniciar sesión en tarea COMPLETED → 409

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-011 |
| **Pre-cond.** | Tarea en estado COMPLETED; ninguna sesión activa |

**Resultado esperado**
```
HTTP 409 Conflict
{
  "status": 409,
  "detail": "No se puede iniciar una sesión de enfoque en una tarea completada."
}
```

---

### TC-FOCUS-003 — Segunda sesión simultánea → 409

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-011 |
| **Pre-cond.** | TC-FOCUS-001 ejecutado; sesión ACTIVE en Redis |

**Resultado esperado**
```
HTTP 409 Conflict
{
  "status": 409,
  "detail": "Ya existe una sesión de enfoque activa."
}
```

---

### TC-FOCUS-004 — Pausar sesión activa

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-011 |
| **Pre-cond.** | Sesión en estado ACTIVE |

**Endpoint** — `POST /api/v1/focus/pause`

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <taskId>,
  "status": "PAUSED",
  "elapsedSeconds": <number>,
  "totalPausedSeconds": <number>
}
```

---

### TC-FOCUS-005 — Pausar sesión ya pausada → 409

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-011 |
| **Pre-cond.** | Sesión en estado PAUSED |

**Resultado esperado**
```
HTTP 409 Conflict
{
  "status": 409,
  "detail": "La sesión ya está pausada."
}
```

---

### TC-FOCUS-006 — Reanudar sesión pausada

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-011 |
| **Pre-cond.** | Sesión en estado PAUSED |

**Endpoint** — `POST /api/v1/focus/resume`

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <taskId>,
  "status": "ACTIVE",
  "elapsedSeconds": <number>,
  "totalPausedSeconds": <number>
}
```

---

### TC-FOCUS-007 — Stop con esfuerzo válido — verifica task_log en BD

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-011, RF-012 |
| **Pre-cond.** | Sesión ACTIVE o PAUSED |

**Endpoint** — `POST /api/v1/focus/stop`

**Datos de entrada**
```json
{
  "cognitiveLoad": 3,
  "happinessScore": 4,
  "interruptionNote": "Llamada inesperada a los 20 minutos"
}
```

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <taskId>,
  "status": "COMPLETED",
  "elapsedSeconds": <number>,
  "totalPausedSeconds": <number>
}
```

**Verificación adicional** — Confirmar en `GET /api/v1/analytics/flow-index` que el nuevo `task_log` contribuye al cálculo.

---

### TC-FOCUS-008 — Stop con cognitiveLoad fuera de rango → 400

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-012 |
| **Pre-cond.** | Sesión ACTIVE |

**Datos de entrada**
```json
{
  "cognitiveLoad": 10,
  "happinessScore": 3
}
```

**Resultado esperado**
```
HTTP 400 Bad Request
{
  "status": 400,
  "detail": "cognitiveLoad: must be less than or equal to 5"
}
```

---

### TC-FOCUS-009 — Tarea permanece en IN_PROGRESS tras stop

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-011 |
| **Pre-cond.** | TC-FOCUS-007 ejecutado |

**Pasos**
1. `GET /api/v1/tasks/{taskId}` con el `taskId` de la sesión detenida

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <taskId>,
  "status": "IN_PROGRESS"
}
```

La sesión transiciona la tarea a IN_PROGRESS al iniciar. Tras el stop, permanece en IN_PROGRESS hasta completarse con `PATCH /tasks/{id}/status`.

---

### TC-FOCUS-010 — Consultar sesión sin sesión activa → 204 No Content *(corregido v1.2)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-011, RNF-09 |
| **Pre-cond.** | No existe sesión activa en Redis para el usuario |

**Endpoint** — `GET /api/v1/focus/session`

**Resultado esperado**
```
HTTP 204 No Content
(sin cuerpo)
```

**Nota** — Corregido en S13: el endpoint devuelve 204 (no 404) cuando no hay sesión activa. Esto permite al frontend distinguir "sin sesión" de "error" sin manejar excepciones.

---

### TC-FOCUS-011 — Abandon abandona sesión sin crear TaskLog *(v1.2)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-021 |
| **Pre-cond.** | Sesión activa o pausada en Redis para el usuario; tarea en estado IN_PROGRESS o PAUSED |

**Endpoint** — `POST /api/v1/focus/abandon`

**Resultado esperado**
```
HTTP 204 No Content
(sin cuerpo)
```

**Verificaciones post-ejecución**
1. `GET /api/v1/focus/session` → 204 (sesión eliminada de Redis)
2. `GET /api/v1/tasks/{taskId}` → `status: "PAUSED"` (tarea queda en PAUSED, no COMPLETED)
3. BD — `SELECT COUNT(*) FROM task_logs WHERE task_id = :taskId` → misma cantidad que antes del abandon (no se creó registro)

---

### TC-FOCUS-012 — Pause persiste focus_elapsed_seconds y PAUSED en PostgreSQL *(v1.2)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-022, RNF-08 |
| **Pre-cond.** | Sesión activa (TC-FOCUS-001 ejecutado); al menos 5 segundos transcurridos |

**Endpoint** — `POST /api/v1/focus/pause`

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <taskId>,
  "status": "PAUSED",
  ...
}
```

**Verificación en BD (integridad):**
```sql
SELECT status, focus_elapsed_seconds
FROM tasks
WHERE task_id = :taskId;
```

Resultado esperado:
- `status = 'PAUSED'`
- `focus_elapsed_seconds > 0` (tiempo de la sesión persistido)

**Nota** — Verifica que `checkInactivity()` y `pause()` son `@Transactional`: la tarea en PostgreSQL debe reflejar PAUSED + elapsed aunque Redis se limpie.

---

### TC-FOCUS-013 — Start carga accumulated seconds de sesión anterior *(v1.2)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-022 |
| **Pre-cond.** | Tarea con `focus_elapsed_seconds > 0` en BD (resultado de TC-FOCUS-012 o auto-pause anterior) |

**Endpoint** — `POST /api/v1/focus/start`

**Datos de entrada**
```json
{
  "taskId": <taskId>
}
```

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <taskId>,
  "status": "ACTIVE",
  "elapsedSeconds": <valor_mayor_que_cero>,
  "totalPausedSeconds": 0
}
```

`elapsedSeconds` en la respuesta debe ser ≥ al `focus_elapsed_seconds` guardado en BD, reflejando el tiempo acumulado de sesiones anteriores cargado en `FocusSession.accumulatedSeconds`.

---

## 6. Módulo GAMIFICATION

### TC-GAMIF-001 — Summary con usuario nuevo

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-014 |
| **Pre-cond.** | Usuario recién registrado sin tareas completadas |

**Endpoint** — `GET /api/v1/gamification/summary`

**Resultado esperado**
```
HTTP 200 OK
{
  "level": 1,
  "levelLabel": "Novato",
  "experiencePoints": 0,
  "xpForNextLevel": <threshold_nivel_2>,
  "xpProgress": 0,
  "streakCount": 0,
  "recentEvents": []
}
```

---

### TC-GAMIF-002 — XP correcto tras completar tarea normal (+10)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-014 |
| **Pre-cond.** | Tarea NORMAL completada (no NN); XP inicial conocido |

**Pasos**
1. Anotar `experiencePoints` actual
2. `PATCH /api/v1/tasks/{taskId}/status` con `{"status": "COMPLETED"}`
3. `GET /api/v1/gamification/summary`

**Resultado esperado**
```json
{
  "experiencePoints": "<XP_inicial + 10>",
  "recentEvents": [
    { "eventType": "TASK_COMPLETED", "pointsEarned": 10 }
  ]
}
```

---

### TC-GAMIF-003 — XP con multiplicador No Negociable (+20)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-014 |
| **Pre-cond.** | Tarea con `isNonNegotiable=true` en IN_PROGRESS |

**Resultado esperado**
```json
{
  "experiencePoints": "<XP_inicial + 20>",
  "recentEvents": [
    { "eventType": "TASK_COMPLETED", "pointsEarned": 20 }
  ]
}
```

**Fórmula** — `10 puntos base × 2.0 multiplicador NN`.

---

### TC-GAMIF-004 — Streak incrementa al completar tarea

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-016 |
| **Pre-cond.** | `lastActivityDate = fecha de ayer`; al menos una tarea completada ayer |

**Resultado esperado**
```json
{ "streakCount": "<streak_ayer + 1>" }
```

---

### TC-GAMIF-005 — Evento TASK_COMPLETED registrado en gamification_events

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-014 |
| **Pre-cond.** | Al menos una tarea completada |

**Verificación BD**
```sql
SELECT event_type, points_earned, created_at
FROM gamification_events
WHERE user_id = <userId>
ORDER BY created_at DESC
LIMIT 1;
-- Esperado: event_type='TASK_COMPLETED', points_earned > 0
```

---

### TC-GAMIF-006 — Level Up al superar umbral de XP

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-015 |
| **Pre-cond.** | `experiencePoints` está justo por debajo del umbral del siguiente nivel |

**Resultado esperado**
```json
{
  "level": "<nivel_anterior + 1>",
  "levelLabel": "<nuevo label>",
  "xpProgress": "<XP_restante_en_nuevo_nivel>"
}
```

---

## 7. Módulo ANALYTICS

### TC-ANLT-001 — Summary de productividad con datos

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-017 |
| **Pre-cond.** | Al menos una tarea creada, una completada y un `task_log` |

**Endpoint** — `GET /api/v1/analytics/summary`

**Resultado esperado**
```
HTTP 200 OK
{
  "totalTasksCreated": <number>,
  "totalTasksCompleted": <number>,
  "completionRate": <0.0–100.0>,
  "totalFocusMinutes": <number>,
  "currentStreak": <number>,
  "currentLevel": <number>,
  "experiencePoints": <number>
}
```

---

### TC-ANLT-002 — Summary sin datos (usuario nuevo)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-017 |
| **Pre-cond.** | Usuario recién registrado sin tareas ni sesiones |

**Resultado esperado**
```json
{
  "totalTasksCreated": 0,
  "totalTasksCompleted": 0,
  "completionRate": 0.0,
  "totalFocusMinutes": 0,
  "currentStreak": 0,
  "currentLevel": 1,
  "experiencePoints": 0
}
```

---

### TC-ANLT-003 — Weekly Intention con tareas planificadas

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-018 |
| **Pre-cond.** | Semana `2026-03-30` con tareas planificadas y algunas completadas |

**Endpoint** — `GET /api/v1/analytics/weekly?date=2026-03-30`

**Resultado esperado**
```json
{
  "weekStart": "2026-03-30",
  "weekEnd": "2026-04-05",
  "planned": <count>,
  "completed": <count>,
  "fulfillmentRate": <0.0–100.0>,
  "totalPlannedMinutes": <number>,
  "totalFocusMinutes": <number>
}
```

---

### TC-ANLT-004 — Flow Index con task_logs existentes

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-017 |
| **Pre-cond.** | Al menos un `task_log` con `happiness_score` y `duration_seconds > 0` en los últimos 30 días |

**Endpoint** — `GET /api/v1/analytics/flow-index`

**Resultado esperado**
```json
{
  "flowIndex": <0.0–5.0>,
  "avgFocusMinutes": <number>,
  "avgHappinessScore": <1.0–5.0>,
  "totalSessionsAnalyzed": <number>
}
```

**Fórmula** — `AVG(duration_minutes × happiness_score)` de los últimos 30 días.

---

### TC-ANALYTICS-001 — GET /analytics/summary devuelve todos los campos requeridos *(S14)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-017 |
| **Pre-cond.** | Usuario autenticado con al menos una tarea creada |

**Endpoint** — `GET /api/v1/analytics/summary`

**Resultado esperado**
```
HTTP 200 OK
{
  "totalTasksCreated": <number ≥ 0>,
  "totalTasksCompleted": <number ≥ 0>,
  "completionRate": <0.0–100.0>,
  "totalFocusMinutes": <number ≥ 0>,
  "currentStreak": <number ≥ 0>,
  "currentLevel": <number ≥ 1>,
  "experiencePoints": <number ≥ 0>
}
```

**Verificaciones:** todos los campos deben estar presentes; ninguno debe ser `null`.

---

### TC-ANALYTICS-002 — GET /analytics/weekly devuelve estructura correcta *(S14)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-018 |
| **Pre-cond.** | Al menos una tarea planificada en la semana `2026-04-14` |

**Endpoint** — `GET /api/v1/analytics/weekly?date=2026-04-14`

**Resultado esperado**
```
HTTP 200 OK
{
  "weekStart": "2026-04-14",
  "planned": <number ≥ 0>,
  "completed": <number ≥ 0>,
  "totalPlannedMinutes": <number ≥ 0>,
  "totalFocusMinutes": <number ≥ 0>
}
```

---

### TC-ANALYTICS-003 — GET /analytics/flow-index devuelve estructura correcta *(S14)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-017 |
| **Pre-cond.** | Al menos un `task_log` reciente |

**Endpoint** — `GET /api/v1/analytics/flow-index`

**Resultado esperado**
```
HTTP 200 OK
{
  "flowIndex": <number ≥ 0.0>,
  "avgFocusMinutes": <number ≥ 0>,
  "avgHappinessScore": <number ≥ 0.0>,
  "totalSessionsAnalyzed": <number ≥ 0>
}
```

---

### TC-ANALYTICS-004 — GET /analytics/categories incluye bucket "Sin categoría" *(S14)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-017 |
| **Pre-cond.** | Existen tareas completadas **sin** `categoryId` asignado |

**Endpoint** — `GET /api/v1/analytics/categories`

**Resultado esperado**
```
HTTP 200 OK
[
  ...,
  {
    "categoryId": null,
    "name": "Sin categoría",
    "taskCount": <number ≥ 1>,
    "completedCount": <number ≥ 0>
  }
]
```

**Regla de negocio** — Las tareas sin `categoryId` deben agruparse bajo el bucket `categoryId=null` con nombre `"Sin categoría"`. Este bucket no debe omitirse aunque todas las tareas tengan categoría.

---

### TC-ANALYTICS-005 — GET /analytics/sessions devuelve lista de sesiones de enfoque *(S14)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-017, RF-012 |
| **Pre-cond.** | Al menos un `task_log` creado (resultado de `POST /focus/stop`) |

**Endpoint** — `GET /api/v1/analytics/sessions`

**Resultado esperado**
```
HTTP 200 OK
[
  {
    "focusMinutes": <number ≥ 0>,
    "cognitiveLoad": <1–5>,
    "happinessScore": <1–5>
  },
  ...
]
```

**Verificación:** cada elemento debe tener los tres campos; los valores de `cognitiveLoad` y `happinessScore` deben estar en el rango 1–5.

---

## 8. Módulo SECURITY

### TC-SEC-001 — Acceso a endpoint protegido sin token → 401

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RNF-05 |
| **Pre-cond.** | Ninguna |

**Cobertura** — Verificar mínimo: `GET /tasks`, `POST /focus/start`, `GET /gamification/summary`, `GET /analytics/flow-index`, `GET /planning/overdue`, `POST /planning/tasks/1/defer`.

**Resultado esperado** — `HTTP 401 Unauthorized` en todos los casos.

---

### TC-SEC-002 — Token JWT con firma alterada → 401

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RNF-05 |
| **Pre-cond.** | Token JWT válido obtenido |

**Pasos**
1. Tomar un token válido
2. Modificar el payload (parte central del JWT)
3. Enviar con el token alterado a `GET /api/v1/tasks`

**Resultado esperado** — `HTTP 401 Unauthorized`

---

### TC-SEC-003 — Aislamiento de datos entre usuarios → 404

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RNF-05 |
| **Pre-cond.** | User-A y User-B con sus propias tareas; autenticado como User-A |

**Pasos**
1. `GET /api/v1/tasks/{taskId_UserB}` → 404
2. `DELETE /api/v1/tasks/{taskId_UserB}` → 404
3. `POST /api/v1/planning/tasks/{taskId_UserB}/defer` → 404
4. `GET /api/v1/gamification/summary` → datos de User-A

---

### TC-SEC-004 — Health check accesible sin token → 200

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RNF-06 |
| **Pre-cond.** | Ninguna |

**Endpoint** — `GET /api/v1/health` sin `Authorization`

**Resultado esperado**
```json
{ "status": "UP" }
```

---

## 9. Módulo E2E

### TC-E2E-001 — Flujo completo de productividad diaria

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-003, RF-009, RF-011, RF-014, RF-016 |
| **Pre-cond.** | Usuario registrado y autenticado |

| # | Acción | Endpoint | Esperado |
|---|--------|----------|----------|
| 1 | Captura rápida de tarea NN | `POST /tasks/quick` | 201, RAW |
| 2 | Asignar a semana | `PUT /planning/tasks/{id}/week {"weekDate":"2026-03-30"}` | 200, PENDING |
| 3 | → IN_PROGRESS | `PATCH /tasks/{id}/status {"status":"IN_PROGRESS"}` | 200 |
| 4 | → COMPLETED | `PATCH /tasks/{id}/status {"status":"COMPLETED"}` | 200 |
| 5 | Verificar XP y streak | `GET /gamification/summary` | experiencePoints > 0, streakCount >= 1 |

---

### TC-E2E-002 — Flujo Focus Timer completo

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-004, RF-011, RF-012, RF-014 |
| **Pre-cond.** | Usuario autenticado; sin sesión de focus activa |

| # | Acción | Endpoint | Esperado |
|---|--------|----------|----------|
| 1 | Crear tarea completa | `POST /tasks` | 201, PENDING |
| 2 | Iniciar sesión | `POST /focus/start {"taskId":<id>}` | 200, ACTIVE |
| 3 | Detener con métricas | `POST /focus/stop {"cognitiveLoad":3,"happinessScore":4}` | 200; tarea permanece IN_PROGRESS (stop solo persiste focusElapsedSeconds) |
| 4 | Completar tarea | `PATCH /tasks/{id}/status {"status":"COMPLETED"}` | 200; publica TaskCompletedEvent → gamificación |
| 5 | Verificar XP | `GET /gamification/summary` | recentEvents incluye TASK_COMPLETED con pointsEarned 10; streakCount = 1 |

---

### TC-E2E-003 — Flujo completo de diferimiento de tarea rezagada *(v1.1)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013, US-24, US-25, RNF-12, RNF-13, RNF-14 |
| **Pre-cond.** | Existe tarea con `planning_week < lunes actual` y `status=PENDING`. Ver Apéndice C. |

| # | Acción | Endpoint | Esperado |
|---|--------|----------|----------|
| 1 | Consultar rezagadas | `GET /planning/overdue` | Array con tarea rezagada; guardar `overdueTaskId` |
| 2 | Diferir tarea | `POST /planning/tasks/{overdueTaskId}/defer` | 200, clon RAW con parentTaskId; guardar `clonedTaskId` |
| 3 | Verificar original DEFERRED | `GET /tasks/{overdueTaskId}` | status=DEFERRED |
| 4 | Verificar clon en Inbox | `GET /tasks?status=RAW` | contiene clonedTaskId con parentTaskId=overdueTaskId |
| 5 | Rezagada ya no en overdue | `GET /planning/overdue` | overdueTaskId ya NO aparece |
| 6 | Planificar el clon | `PUT /planning/tasks/{clonedTaskId}/week {"weekDate":"<semana_actual>"}` | 200, clon PENDING |
| 7 | Verificar en contenedor | `GET /planning/week?date=<semana_actual>` | clon aparece en tasks |
| 8 | Verificar BD (linaje) | SQL del Apéndice C | original=DEFERRED, clon=PENDING, parentTaskId correcto |

---

## 10. Módulo GAMIFICATION-PENALTIES *(S15)*

### TC-GAMIF-007 — Racha activa rota penaliza -10 XP y registra XP_PENALTY

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-016 |
| **Pre-cond.** | Usuario con `streakCount > 1` y `lastStreakDate = ayer`; el día de hoy NO se completa ninguna tarea (la racha se rompe en la siguiente tarea completada al otro día) |

**Motivo** — En `GamificationService.updateStreak()`, si `lastStreakDate` es anterior a ayer (`last.isBefore(yesterday)`), se evalúa `wasActiveStreak = last != null && streakCount > 1`. Si es `true`, se llama a `applyPenalty(user, XP_STREAK_PENALTY=10, "streak_reset")`.

**Pasos**
1. Preparar usuario con `streakCount ≥ 2` (completar tareas en días consecutivos o insertar via SQL)
2. Dejar pasar un día sin completar tareas
3. Completar una tarea (`PATCH /tasks/{id}/status {"status":"COMPLETED"}`)
4. `GET /api/v1/gamification/summary`

**Resultado esperado**
```json
{
  "streakCount": 1,
  "experiencePoints": "<XP_anterior - 10 + XP_nueva_tarea>"
}
```

**Verificación en BD:**
```sql
SELECT event_type, points_earned FROM gamification_events
WHERE user_id = :userId ORDER BY created_at DESC LIMIT 5;
-- Debe incluir: event_type='XP_PENALTY', points_earned=-10
-- Y event_type='STREAK_RESET'
```

---

### TC-GAMIF-008 — Primer día de racha rota NO genera penalización

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-016 |
| **Pre-cond.** | Usuario con `streakCount = 1` y `lastStreakDate = ayer` (o `lastStreakDate = null`) |

**Motivo** — La condición `wasActiveStreak = last != null && streakCount > 1`. Si `streakCount` era 1, `wasActiveStreak = false` y no se aplica penalización XP.

**Pasos**
1. Preparar usuario con `streakCount = 1`
2. Dejar pasar un día sin completar tareas
3. Completar una tarea
4. `GET /api/v1/gamification/summary`

**Resultado esperado**
```json
{
  "streakCount": 1,
  "experiencePoints": "<XP_anterior + XP_nueva_tarea>"
}
```

**Verificación en BD:** no debe existir evento `XP_PENALTY` en los últimos registros del usuario.

---

### TC-GAMIF-009 — XP nunca baja de 0 (floor = 0)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-016 |
| **Pre-cond.** | Usuario con `experiencePoints < 10` (por ejemplo, XP = 5) y `streakCount > 1` |

**Motivo** — `applyPenalty()` usa `Math.max(0, user.getExperiencePoints() - xpLost)`. Con XP=5 y penalización=10, el resultado es `max(0, 5-10) = 0`, nunca negativo.

**Pasos**
1. Preparar usuario con XP bajo (insertar via SQL o usar usuario nuevo que completó pocas tareas)
2. Forzar rotura de racha activa
3. `GET /api/v1/gamification/summary`

**Resultado esperado**
```json
{ "experiencePoints": 0 }
```

**Verificación en BD:**
```sql
SELECT experience_points FROM user_gamification WHERE user_id = :userId;
-- Esperado: experience_points = 0, NUNCA negativo
```

---

### TC-GAMIF-010 — Pérdida de XP suficiente genera LEVEL_DOWN

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-015 |
| **Pre-cond.** | Usuario en nivel > 1 con XP justo por encima del umbral mínimo del nivel actual; penalización suficiente para caer por debajo |

**Motivo** — `checkLevelDown()` verifica si `experiencePoints < xpRequired` del nivel actual tras la penalización. Si es así, decrece el nivel y registra evento `LEVEL_DOWN`.

**Resultado esperado**
```json
{ "level": "<nivel_anterior - 1>" }
```

**Verificación en BD:**
```sql
SELECT event_type, meta FROM gamification_events
WHERE user_id = :userId AND event_type = 'LEVEL_DOWN'
ORDER BY created_at DESC LIMIT 1;
```

---

### TC-GAMIF-011 — Nivel mínimo = 1: no baja de nivel 1 aunque XP caiga

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-015 |
| **Pre-cond.** | Usuario en nivel 1 con cualquier XP; penalización aplicada |

**Motivo** — `checkLevelDown()` tiene la guardia `if (user.getLevel() <= 1) return;`. El nivel 1 es el mínimo absoluto.

**Resultado esperado**
```json
{ "level": 1 }
```

**Verificación en BD:** no debe existir evento `LEVEL_DOWN` para este usuario en los últimos registros (la guardia previene el decremento).

---

### TC-GAMIF-012 — GET /gamification/summary muestra XP_PENALTY en recentEvents

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-014, RF-016 |
| **Pre-cond.** | TC-GAMIF-007 ejecutado; existe al menos un evento `XP_PENALTY` en BD |

**Endpoint** — `GET /api/v1/gamification/summary`

**Resultado esperado**
```json
{
  "recentEvents": [
    {
      "eventType": "XP_PENALTY",
      "pointsEarned": -10
    },
    ...
  ]
}
```

**Verificaciones:**
1. `recentEvents` contiene al menos una entrada con `eventType = "XP_PENALTY"`.
2. `pointsEarned` es negativo (p.ej. `-10` para penalización de racha).
3. El orden es descendente por `createdAt` (el más reciente primero).

---

## Apéndice A — Mapa de casos de prueba por módulo

| Módulo                  | Total TC | P1 | P2 | P3 | P4 |
|-------------------------|----------|----|----|----|-----|
| AUTH                    | 11       | 11 | 0  | 0  | 0  |
| TASKS                   | 20       | 13 | 7  | 0  | 0  |
| PLANNING                | 26       | 1  | 22 | 3  | 0  |
| FOCUS                   | 13       | 0  | 13 | 0  | 0  |
| GAMIFICATION            | 6        | 0  | 5  | 1  | 0  |
| GAMIFICATION-PENALTIES  | 6        | 0  | 6  | 0  | 0  |
| ANALYTICS               | 9        | 0  | 0  | 9  | 0  |
| SECURITY                | 4        | 4  | 0  | 0  | 0  |
| E2E                     | 3        | 1  | 2  | 0  | 0  |
| **TOTAL**               | **98**   | **30** | **55** | **13** | **0** |

---

## Apéndice B — Dependencias entre casos de prueba

```
TC-AUTH-001
    └── TC-AUTH-002 (email duplicado)
    └── TC-AUTH-003 (username duplicado)
    └── TC-AUTH-006 (login exitoso)
            └── TC-AUTH-009 (refresh token)
            └── TC-TASK-001 (Quick-In)
                    └── TC-TASK-009 (RAW → PENDING)
                    └── TC-PLAN-001 (asignar semana)
                            └── TC-PLAN-002 (inmutabilidad)
                            └── TC-PLAN-003 (RAW→PENDING automático)
                            └── TC-PLAN-005 (contenedor semanal)
                    └── TC-E2E-001 (flujo productividad)
            └── TC-TASK-004 (crear tarea completa)
                    └── TC-TASK-010 (PENDING → IN_PROGRESS)
                            └── TC-TASK-011 (IN_PROGRESS → COMPLETED)
                                    └── TC-GAMIF-002 (XP otorgado)
                                    └── TC-GAMIF-004 (streak)
                                    └── TC-GAMIF-005 (evento BD)
            └── TC-FOCUS-001 (iniciar sesión)
                    └── TC-FOCUS-003 (sesión duplicada)
                    └── TC-FOCUS-004 (pausar)
                            └── TC-FOCUS-005 (pausar ya pausada)
                            └── TC-FOCUS-006 (reanudar)
                    └── TC-FOCUS-007 (stop válido)
                            └── TC-FOCUS-009 (tarea → IN_PROGRESS)
                            └── TC-ANLT-004 (flow index)
                    └── TC-E2E-002 (flujo focus)
            └── [datos SQL] TC-PLAN-008 (overdue list)
                    └── TC-PLAN-009 (overdue vacío)
                    └── TC-PLAN-010 (aislamiento overdue)
                    └── TC-PLAN-011 (defer PENDING)
                            └── TC-PLAN-017 (original DEFERRED)
                            └── TC-PLAN-018 (clon RAW)
                            └── TC-PLAN-019 (parentTaskId)
                            └── TC-PLAN-020 (atomicidad)
                            └── TC-PLAN-021 (clon en inbox)
                            └── TC-PLAN-022 (original fuera de overdue)
                    └── TC-PLAN-012 (defer IN_PROGRESS)
                    └── TC-PLAN-013 (defer PAUSED)
                    └── TC-PLAN-023 (segundo nivel)
                    └── TC-E2E-003 (flujo defer)
TC-AUTH-010 (token expirado)    — independiente
TC-AUTH-011 (sin token)         — independiente
TC-SEC-004  (health check)      — independiente
TC-TASK-018 (defer manual)      — requiere tarea PENDING
TC-TASK-019 (PAUSED→COMPLETED)  — requiere tarea PAUSED (resultado de TC-FOCUS-004 o auto-pause)
TC-PLAN-014 (defer targetDate no vencida) — requiere tarea con targetDate >= today o sin targetDate
TC-PLAN-015 (defer COMPLETED)    — requiere tarea COMPLETED
TC-PLAN-016 (defer otro usuario) — requiere dos usuarios
TC-PLAN-024 (Smart Pick PAUSED/IN_PROGRESS) — requiere tareas con esos estados en BD
TC-PLAN-025 (Smart Pick orden)  — requiere tareas PAUSED, PENDING-hoy, IN_PROGRESS y sin targetDate
TC-PLAN-026 (límite NN)         — requiere 3 tareas NN para el mismo día
TC-FOCUS-011 (abandon)          — requiere sesión activa (TC-FOCUS-001)
TC-FOCUS-012 (elapsed persist)  — requiere sesión activa ≥5s (TC-FOCUS-001)
TC-FOCUS-013 (accumulated sec)  — requiere foco_elapsed_seconds>0 en BD (resultado TC-FOCUS-012)
TC-GAMIF-007 a 012 (penalties)  — requieren preparación de streakCount y XP en BD
```

---

## Apéndice C — SQL de preparación de datos (Rezagadas)

Los casos TC-PLAN-008 a TC-PLAN-023 y TC-E2E-003 requieren tareas con `planning_week` anterior al lunes actual. Como no es posible crear estas tareas por la API en tiempo real (la API asigna semanas libres), se deben insertar directamente en BD.

**Insertar tarea PENDING rezagada:**
```sql
INSERT INTO tasks (
  user_id, title, status, planning_week, target_date, created_at
)
VALUES (
  (SELECT user_id FROM users WHERE email = 'test@mindflow.dev'),
  'Revisar propuesta comercial [REZAGADA]',
  'PENDING',
  -- Lunes de la semana pasada
  (DATE_TRUNC('week', CURRENT_DATE) - INTERVAL '7 days')::DATE,
  -- Viernes de la semana pasada
  (DATE_TRUNC('week', CURRENT_DATE) - INTERVAL '3 days')::DATE,
  NOW()
);
```

**Insertar tarea IN_PROGRESS rezagada:**
```sql
INSERT INTO tasks (user_id, title, status, planning_week, created_at)
VALUES (
  (SELECT user_id FROM users WHERE email = 'test@mindflow.dev'),
  'Implementar módulo de reportes [REZAGADA]',
  'IN_PROGRESS',
  (DATE_TRUNC('week', CURRENT_DATE) - INTERVAL '14 days')::DATE,
  NOW()
);
```

**Verificar rezagadas creadas:**
```sql
SELECT task_id, title, status, planning_week
FROM tasks
WHERE user_id = (SELECT user_id FROM users WHERE email = 'test@mindflow.dev')
  AND status IN ('PENDING', 'IN_PROGRESS', 'PAUSED')
  AND planning_week < DATE_TRUNC('week', CURRENT_DATE)
ORDER BY planning_week;
```

**Verificar estado después de diferir:**
```sql
SELECT task_id, title, status, parent_task_id, planning_week
FROM tasks
WHERE user_id = (SELECT user_id FROM users WHERE email = 'test@mindflow.dev')
  AND (status = 'DEFERRED' OR parent_task_id IS NOT NULL)
ORDER BY created_at;
```

---

*QC-002 Especificación de Casos de Prueba — MindFlow API v1.3*  
*+13 casos respecto a v1.2 (S14+S15): TC-ANALYTICS-001/005, §10 GAMIFICATION-PENALTIES, TC-PLAN-025/026, TC-TASK-020; renumeración Tasks*  
*Documento relacionado: QC-001 Plan de Pruebas v1.5 | QC-003 Especificación de Casos de Prueba — Frontend v1.0*