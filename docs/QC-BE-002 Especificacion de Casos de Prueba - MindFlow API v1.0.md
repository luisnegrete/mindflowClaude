# QC-002 — Especificación de Casos de Prueba
## MindFlow API v1.0

| Campo        | Valor                                  |
|-------------|----------------------------------------|
| Documento   | QC-002                                 |
| Versión     | 1.1                                    |
| Fecha       | 2026-04-06                             |
| Autor       | José Luis Negrete                      |
| Proyecto    | MindFlow API — Backend Sprint S1–S8    |
| Referencia  | QC-001 Plan de Pruebas v1.0            |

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

| Variable       | Valor                        |
|----------------|------------------------------|
| `baseUrl`      | `http://localhost:8080`      |
| `accessToken`  | _(se auto-rellena en login)_ |
| `refreshToken` | _(se auto-rellena en login)_ |
| `taskId`       | _(se propaga entre pasos)_   |

**Nota:** Las sesiones de Focus son user-scoped (una por usuario). No existe `sessionId` — el token JWT identifica la sesión activa en Redis.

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

**Endpoint** — `POST /api/v1/tasks/quick`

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

### TC-TASK-013 — Cuarto No Negociable en el mismo día

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-004 |
| **Pre-cond.** | Ya existen 3 tareas `isNonNegotiable=true` con `targetDate=hoy` |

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
  "detail": "No se pueden tener más de 3 tareas No Negociables por día."
}
```

---

### TC-TASK-014 — Eliminar tarea existente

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

### TC-TASK-015 — Actualizar tarea COMPLETADA (inmutabilidad)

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

### TC-TASK-016 — Transición de estado inválida: PENDING → COMPLETED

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

### TC-TASK-017 — Obtener tarea inexistente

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

### TC-TASK-018 — Listar tareas filtradas por estado RAW

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-003, RNF-01 |
| **Pre-cond.** | Usuario autenticado con al menos una tarea en estado RAW |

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
    ...
  }
]
```
Todos los elementos del array tienen `status = "RAW"`. Si no hay tareas RAW, devuelve `[]`.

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

**Endpoint** — `PUT /api/v1/planning/tasks/{taskId}/week`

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

La tarea que estaba en RAW debe aparecer con `"status": "PENDING"` tras la asignación.

---

### TC-PLAN-004 — targetDate fuera de la semana asignada → 400

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-009 |
| **Pre-cond.** | Tarea sin `planningWeek`; `targetDate` cae fuera de la semana indicada |

**Endpoint** — `PUT /api/v1/planning/tasks/{taskId}/week`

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
    },
    ...
  ]
}
```

Orden del arreglo `tasks`: `isNonNegotiable DESC, priority ASC`.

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
    },
    ...
  ]
}
```

**Regla** — Si existe al menos una tarea `isNonNegotiable=true` y PENDING, debe aparecer primera en `suggestions`. Si `minutesAvailable <= 0`, el arreglo `suggestions` estará vacío.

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

**Nota** — La sesión es user-scoped; no existe `sessionId` en la respuesta. Se identifica por el JWT.

---

### TC-FOCUS-002 — Iniciar sesión en tarea COMPLETED → 409

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-011 |
| **Pre-cond.** | Tarea en estado COMPLETED; ninguna sesión activa |

**Datos de entrada**
```json
{
  "taskId": <taskId_completada>
}
```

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

**Datos de entrada**
```json
{
  "taskId": <otro_taskId>
}
```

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
  "startTime": "<ISO-8601>",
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

**Endpoint** — `POST /api/v1/focus/pause`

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
  "startTime": "<ISO-8601>",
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
  "startTime": "<ISO-8601>",
  "elapsedSeconds": <number>,
  "totalPausedSeconds": <number>
}
```

**Verificación adicional** — Consultar `GET /api/v1/analytics/flow-index` y confirmar que el nuevo `task_log` contribuye al cálculo.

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

### TC-FOCUS-009 — Tarea pasa a IN_PROGRESS tras stop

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

La sesión de focus transiciona automáticamente la tarea de PENDING → IN_PROGRESS al iniciar. Tras el stop, la tarea permanece en IN_PROGRESS hasta que se complete explícitamente con `PATCH /tasks/{id}/status`.

---

### TC-FOCUS-010 — Consultar sesión sin sesión activa → 404

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-011 |
| **Pre-cond.** | No existe sesión activa en Redis para el usuario autenticado |

**Endpoint** — `GET /api/v1/focus/session`

**Resultado esperado**
```
HTTP 404 Not Found
{
  "status": 404,
  "detail": "No hay sesión de enfoque activa."
}
```

---

## 6. Módulo GAMIFICATION

### TC-GAMIF-001 — Summary con usuario nuevo (nivel 1, XP 0, streak 0)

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
1. Anotar `experiencePoints` actual: `GET /api/v1/gamification/summary`
2. Completar tarea: `PATCH /api/v1/tasks/{taskId}/status` con `{"status": "COMPLETED"}`
3. Consultar: `GET /api/v1/gamification/summary`

**Resultado esperado**
```
HTTP 200 OK
{
  "experiencePoints": <XP_inicial + 10>,
  "recentEvents": [
    { "eventType": "TASK_COMPLETED", "pointsEarned": 10, "createdAt": "<ISO-8601>" }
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

**Pasos**
1. Anotar `experiencePoints` actual
2. Completar tarea NN: `PATCH /api/v1/tasks/{taskId}/status` con `{"status": "COMPLETED"}`
3. `GET /api/v1/gamification/summary`

**Resultado esperado**
```
HTTP 200 OK
{
  "experiencePoints": <XP_inicial + 20>,
  "recentEvents": [
    { "eventType": "TASK_COMPLETED", "pointsEarned": 20, "createdAt": "<ISO-8601>" }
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

**Pasos**
1. Completar al menos una tarea hoy
2. `GET /api/v1/gamification/summary`

**Resultado esperado**
```
HTTP 200 OK
{
  "streakCount": <streak_ayer + 1>
}
```

---

### TC-GAMIF-005 — Evento TASK_COMPLETED registrado en gamification_events

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-014 |
| **Pre-cond.** | Al menos una tarea completada |

**Pasos**
1. Completar tarea: `PATCH /api/v1/tasks/{taskId}/status` con `{"status": "COMPLETED"}`
2. `GET /api/v1/gamification/summary`

**Resultado esperado**
```
HTTP 200 OK
{
  "recentEvents": [
    {
      "eventType": "TASK_COMPLETED",
      "pointsEarned": <number>,
      "createdAt": "<ISO-8601>"
    }
  ]
}
```

**Verificación adicional** — Consultar directamente la tabla `gamification_events` en BD y confirmar que existe la fila correspondiente.

---

### TC-GAMIF-006 — Level Up al superar umbral de XP

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-015 |
| **Pre-cond.** | `experiencePoints` está justo por debajo del umbral del siguiente nivel |

**Pasos**
1. Llevar XP al umbral del siguiente nivel completando tareas
2. Completar una tarea más
3. `GET /api/v1/gamification/summary`

**Resultado esperado**
```
HTTP 200 OK
{
  "level": <nivel_anterior + 1>,
  "levelLabel": "<nuevo label>",
  "xpProgress": <XP_restante_en_nuevo_nivel>
}
```

---

## 7. Módulo ANALYTICS

### TC-ANLT-001 — Summary de productividad con datos

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-017 |
| **Pre-cond.** | Al menos una tarea creada y una completada; al menos un `task_log` |

**Endpoint** — `GET /api/v1/analytics/summary`

**Resultado esperado**
```
HTTP 200 OK
{
  "totalTasksCreated": <number>,
  "totalTasksCompleted": <number>,
  "completionRate": <0.0 - 100.0>,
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

**Endpoint** — `GET /api/v1/analytics/summary`

**Resultado esperado**
```
HTTP 200 OK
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
| **Pre-cond.** | Semana `2026-03-30` con tareas planificadas y al menos algunas completadas |

**Endpoint** — `GET /api/v1/analytics/weekly?date=2026-03-30`

**Resultado esperado**
```
HTTP 200 OK
{
  "weekStart": "2026-03-30",
  "weekEnd": "2026-04-05",
  "planned": <count_planificadas>,
  "completed": <count_completadas>,
  "fulfillmentRate": <0.0 - 100.0>,
  "totalPlannedMinutes": <suma_estimatedMinutes>,
  "totalFocusMinutes": <suma_real_task_logs>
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
```
HTTP 200 OK
{
  "flowIndex": <decimal entre 0 y 5>,
  "avgFocusMinutes": <number>,
  "avgHappinessScore": <decimal entre 1 y 5>,
  "totalSessionsAnalyzed": <number>
}
```

**Fórmula** — `AVG(duration_minutes × happiness_score)` normalizado a escala 0–5.

---

## 8. Módulo SECURITY

### TC-SEC-001 — Acceso a endpoint protegido sin token → 401

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RNF-05 |
| **Pre-cond.** | Ninguna |

**Pasos** — Llamar a cualquier endpoint de negocio sin header `Authorization`.

**Resultado esperado** — `HTTP 401 Unauthorized` en todos los casos.

**Cobertura** — Verificar mínimo: `GET /tasks`, `POST /focus/start`, `GET /gamification/summary`, `GET /analytics/flow-index`.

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
3. Enviar request con el token alterado a `GET /api/v1/tasks`

**Resultado esperado**
```
HTTP 401 Unauthorized
```

---

### TC-SEC-003 — Aislamiento de datos entre usuarios → 404

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RNF-05 |
| **Pre-cond.** | Dos usuarios registrados: User-A y User-B con sus propias tareas |

**Pasos**
1. Autenticarse como User-A
2. Intentar `GET /api/v1/tasks/{taskId_UserB}`
3. Intentar `DELETE /api/v1/tasks/{taskId_UserB}`
4. Intentar `GET /api/v1/gamification/summary` (debe devolver datos de User-A)

**Resultado esperado**
- Pasos 2 y 3: `HTTP 404 Not Found`
- Paso 4: datos correctos de User-A

---

### TC-SEC-004 — Health check accesible sin token → 200

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RNF-06 |
| **Pre-cond.** | Ninguna |

**Pasos**
1. `GET /api/v1/health` **sin** header `Authorization`

**Resultado esperado**
```
HTTP 200 OK
{
  "status": "UP"
}
```

**Propósito** — Verificar que el endpoint de salud es público y no requiere autenticación (usado por infraestructura de monitoreo).

---

## 9. Módulo E2E

### TC-E2E-001 — Flujo completo de productividad diaria

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-003, RF-009, RF-011, RF-014, RF-016 |
| **Pre-cond.** | Usuario registrado y autenticado (`accessToken` válido) |

**Pasos**

| # | Acción | Endpoint | Esperado |
|---|--------|----------|----------|
| 1 | Captura rápida de tarea NN | `POST /tasks/quick` | 201, status RAW |
| 2 | Asignar tarea a semana | `PUT /planning/tasks/{id}/week` `{"weekDate":"2026-03-30"}` | 200, status PENDING, planningWeek asignado |
| 3 | Transición a IN_PROGRESS | `PATCH /tasks/{id}/status` `{"status":"IN_PROGRESS"}` | 200, IN_PROGRESS |
| 4 | Completar tarea | `PATCH /tasks/{id}/status` `{"status":"COMPLETED"}` | 200, COMPLETED |
| 5 | Verificar XP y streak | `GET /gamification/summary` | 200, experiencePoints > 0, streakCount >= 1 |

---

### TC-E2E-002 — Flujo Focus Timer completo

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-004, RF-011, RF-012, RF-014 |
| **Pre-cond.** | Usuario autenticado; ninguna sesión de focus activa |

**Pasos**

| # | Acción | Endpoint | Esperado |
|---|--------|----------|----------|
| 1 | Crear tarea completa | `POST /tasks` | 201, status PENDING |
| 2 | Iniciar sesión de enfoque | `POST /focus/start` `{"taskId": <id>}` | 200, status ACTIVE |
| 3 | Detener sesión con métricas | `POST /focus/stop` `{"cognitiveLoad":3,"happinessScore":4}` | 200, status COMPLETED |
| 4 | Verificar tarea en IN_PROGRESS | `GET /tasks/{id}` | 200, status IN_PROGRESS |
| 5 | Verificar XP ganado | `GET /gamification/summary` | 200, recentEvents incluye TASK_COMPLETED |

---

## Apéndice A — Mapa de casos de prueba por módulo

| Módulo         | Total TC | P1 | P2 | P3 | P4 |
|----------------|----------|----|----|----|----|
| AUTH           | 11       | 11 | 0  | 0  | 0  |
| TASKS          | 18       | 15 | 3  | 0  | 0  |
| PLANNING       | 7        | 0  | 6  | 1  | 0  |
| FOCUS          | 10       | 0  | 10 | 0  | 0  |
| GAMIFICATION   | 6        | 0  | 5  | 1  | 0  |
| ANALYTICS      | 4        | 0  | 0  | 4  | 0  |
| SECURITY       | 4        | 4  | 0  | 0  | 0  |
| E2E            | 2        | 1  | 1  | 0  | 0  |
| **TOTAL**      | **62**   | **31** | **25** | **6** | **0** |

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
TC-AUTH-010 (token expirado) — independiente
TC-AUTH-011 (sin token)      — independiente
TC-SEC-004  (health check)   — independiente
```

---

*Documento v1.1 — Actualizado para alinear con QC-001 Plan de Pruebas v1.0 y la implementación real de MindFlow API v1.0. Para trazabilidad de requisitos ver QC-003.*