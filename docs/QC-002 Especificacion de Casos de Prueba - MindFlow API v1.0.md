# QC-002 — Especificación de Casos de Prueba
## MindFlow API v1.0

| Campo        | Valor                                  |
|-------------|----------------------------------------|
| Documento   | QC-002                                 |
| Versión     | 1.0                                    |
| Fecha       | 2026-04-01                             |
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

| Variable      | Valor                        |
|---------------|------------------------------|
| `baseUrl`     | `http://localhost:8080`      |
| `accessToken` | _(se auto-rellena en login)_ |
| `userId`      | _(se auto-rellena en login)_ |
| `taskId`      | _(se propaga entre pasos)_   |
| `sessionId`   | _(se propaga entre pasos)_   |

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
| **Pre-cond.** | Base de datos limpia / email no existe |

**Pasos**
1. Abrir colección Bruno → `auth/register.bru`
2. Enviar `POST /api/v1/auth/register` con los datos de abajo
3. Verificar respuesta

**Datos de entrada**
```json
{
  "name": "Test User",
  "email": "test@mindflow.dev",
  "password": "SecurePass123!"
}
```

**Resultado esperado**
```
HTTP 201 Created
{
  "accessToken": "<JWT>",
  "tokenType": "Bearer",
  "userId": <number>,
  "email": "test@mindflow.dev",
  "name": "Test User"
}
```

**Post-condición Bruno**
```js
bru.setEnvVar("accessToken", res.body.accessToken);
bru.setEnvVar("userId", String(res.body.userId));
```

---

### TC-AUTH-002 — Registro con email duplicado

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-001 |
| **Pre-cond.** | TC-AUTH-001 ejecutado; `test@mindflow.dev` ya existe |

**Pasos**
1. Enviar `POST /api/v1/auth/register` con el mismo email

**Datos de entrada**
```json
{
  "name": "Another User",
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

### TC-AUTH-003 — Registro con email inválido

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-001, RNF-04 |
| **Pre-cond.** | Ninguna |

**Datos de entrada**
```json
{
  "name": "Bad Email",
  "email": "not-an-email",
  "password": "SecurePass123!"
}
```

**Resultado esperado**
```
HTTP 400 Bad Request
{
  "status": 400,
  "detail": "email: must be a well-formed email address"
}
```

---

### TC-AUTH-004 — Login exitoso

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
  "tokenType": "Bearer",
  "userId": <number>,
  "email": "test@mindflow.dev"
}
```

**Post-condición Bruno**
```js
bru.setEnvVar("accessToken", res.body.accessToken);
```

---

### TC-AUTH-005 — Login con contraseña incorrecta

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

### TC-AUTH-006 — Login con usuario inexistente

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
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
```

---

### TC-AUTH-007 — Token JWT expirado

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-002, RNF-05 |
| **Pre-cond.** | Token generado con expiración manipulada (o esperar 24h) |

**Pasos**
1. Usar un token caducado en el header `Authorization: Bearer <token_expirado>`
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

### TC-AUTH-008 — Request sin token JWT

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

### TC-TASKS-001 — Quick-In: captura rápida solo con título

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-003, RNF-01 |
| **Pre-cond.** | Usuario autenticado (`accessToken` válido) |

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

### TC-TASKS-002 — Quick-In sin título (campo requerido)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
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
  "detail": "title: must not be blank"
}
```

---

### TC-TASKS-003 — Crear tarea completa con todos los campos

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-004 |
| **Pre-cond.** | Usuario autenticado |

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

---

### TC-TASKS-004 — Listar tareas del usuario autenticado

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-005 |
| **Pre-cond.** | Al menos una tarea creada |

**Pasos**
1. `GET /api/v1/tasks`

**Resultado esperado**
```
HTTP 200 OK
[ { "taskId": ..., "title": ..., "status": "PENDING" }, ... ]
```

Orden: `createdAt DESC` (la tarea más reciente primero).

---

### TC-TASKS-005 — Obtener tarea por ID (propia)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-005 |
| **Pre-cond.** | `taskId` de TC-TASKS-003 disponible |

**Pasos**
1. `GET /api/v1/tasks/{taskId}`

**Resultado esperado**
```
HTTP 200 OK
{ "taskId": <taskId>, "title": "Preparar presentación de Q2", ... }
```

---

### TC-TASKS-006 — Obtener tarea de otro usuario (acceso cruzado)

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

### TC-TASKS-007 — Actualizar tarea completa (PUT)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-006 |
| **Pre-cond.** | Tarea en estado PENDING |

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

### TC-TASKS-008 — Actualizar tarea COMPLETADA (inmutabilidad)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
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

### TC-TASKS-009 — Transición de estado válida: PENDING → IN_PROGRESS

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
{ "status": "IN_PROGRESS" }
```

---

### TC-TASKS-010 — Transición de estado válida: IN_PROGRESS → COMPLETED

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
  "status": "COMPLETED",
  "completedAt": "<ISO-8601>"
}
```

**Efecto secundario** — Se dispara `TaskCompletedEvent`; verificar en logs que `GamificationService.onTaskCompleted()` se ejecuta.

---

### TC-TASKS-011 — Transición de estado inválida: PENDING → COMPLETED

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

### TC-TASKS-012 — Transición de estado inválida: COMPLETED → cualquiera

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-007 |
| **Pre-cond.** | Tarea en estado COMPLETED |

**Datos de entrada**
```json
{ "status": "PENDING" }
```

**Resultado esperado**
```
HTTP 409 Conflict
```

---

### TC-TASKS-013 — Eliminar tarea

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

### TC-TASKS-014 — Obtener tarea inexistente

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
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

## 4. Módulo PLANNING

### TC-PLAN-001 — Asignar tarea a semana de planificación

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-009 |
| **Pre-cond.** | Tarea en estado RAW o PENDING sin `planningWeek` |

**Datos de entrada**
```json
{
  "taskId": <taskId>,
  "planningWeek": "2026-03-30"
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

**Nota** — Si la tarea estaba en RAW, el servicio la promueve automáticamente a PENDING.

---

### TC-PLAN-002 — Inmutabilidad de planningWeek (reasignación rechazada)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-009 |
| **Pre-cond.** | TC-PLAN-001 ejecutado; `planningWeek` ya asignado |

**Datos de entrada**
```json
{
  "taskId": <taskId>,
  "planningWeek": "2026-04-06"
}
```

**Resultado esperado**
```
HTTP 409 Conflict
{
  "status": 409,
  "detail": "La semana de planificación ya fue asignada y no puede modificarse."
}
```

---

### TC-PLAN-003 — Obtener tareas de la semana actual

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-009 |
| **Pre-cond.** | Al menos una tarea asignada a la semana |

**Pasos**
1. `GET /api/v1/planning/week?date=2026-03-30`

**Resultado esperado**
```
HTTP 200 OK
[
  {
    "taskId": <number>,
    "title": "...",
    "isNonNegotiable": true,
    "priority": "HIGH",
    "planningWeek": "2026-03-30"
  },
  ...
]
```

Orden: `isNonNegotiable DESC, priority ASC`.

---

### TC-PLAN-004 — Smart Pick: sugerencia de próxima tarea

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-010 |
| **Pre-cond.** | Al menos 3 tareas PENDING; capacidad diaria disponible (< 480 min usados) |

**Pasos**
1. `GET /api/v1/planning/smart-pick`

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": <number>,
  "title": "...",
  "isNonNegotiable": true,
  "estimatedMinutes": <number>,
  "reason": "Non-negotiable task selected"
}
```

**Regla** — Si existe al menos una tarea `isNonNegotiable=true` y PENDING, debe ser la sugerida.

---

### TC-PLAN-005 — Smart Pick con capacidad diaria excedida

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-010 |
| **Pre-cond.** | Tareas PENDING + `targetDate=hoy` suman > 480 min; no hay tareas NN |

**Resultado esperado**
```
HTTP 200 OK
{
  "taskId": null,
  "reason": "Daily capacity exceeded (480 min)"
}
```
O bien `HTTP 204 No Content` según implementación.

---

### TC-PLAN-006 — Smart Pick sin tareas candidatas

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-010 |
| **Pre-cond.** | No hay tareas PENDING para el usuario |

**Resultado esperado**
```
HTTP 204 No Content
```

---

### TC-PLAN-007 — Asignar tarea de otro usuario a mi semana

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RNF-05 |
| **Pre-cond.** | `taskId` pertenece al usuario B; autenticado como usuario A |

**Resultado esperado**
```
HTTP 404 Not Found
```

---

## 5. Módulo FOCUS

### TC-FOCUS-001 — Iniciar sesión de enfoque

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-011 |
| **Pre-cond.** | Tarea en estado PENDING o IN_PROGRESS |

**Datos de entrada**
```json
{
  "taskId": <taskId>
}
```

**Endpoint** — `POST /api/v1/focus/start`

**Resultado esperado**
```
HTTP 201 Created
{
  "sessionId": "<uuid>",
  "taskId": <taskId>,
  "startedAt": "<ISO-8601>",
  "status": "RUNNING"
}
```

**Post-condición Bruno**
```js
bru.setEnvVar("sessionId", res.body.sessionId);
```

---

### TC-FOCUS-002 — Iniciar sesión duplicada (sesión activa ya existe)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-011 |
| **Pre-cond.** | TC-FOCUS-001 ejecutado; sesión activa en Redis |

**Resultado esperado**
```
HTTP 409 Conflict
{
  "status": 409,
  "detail": "Ya existe una sesión de enfoque activa."
}
```

---

### TC-FOCUS-003 — Pausar sesión de enfoque

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-011 |
| **Pre-cond.** | Sesión en estado RUNNING |

**Endpoint** — `POST /api/v1/focus/{sessionId}/pause`

**Resultado esperado**
```
HTTP 200 OK
{
  "sessionId": "<uuid>",
  "status": "PAUSED",
  "elapsedSeconds": <number>
}
```

---

### TC-FOCUS-004 — Reanudar sesión pausada

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-011 |
| **Pre-cond.** | Sesión en estado PAUSED |

**Endpoint** — `POST /api/v1/focus/{sessionId}/resume`

**Resultado esperado**
```
HTTP 200 OK
{
  "sessionId": "<uuid>",
  "status": "RUNNING"
}
```

---

### TC-FOCUS-005 — Detener sesión y registrar log

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-011, RF-012 |
| **Pre-cond.** | Sesión activa (RUNNING o PAUSED) con > 60 segundos acumulados |

**Datos de entrada**
```json
{
  "happinessScore": 4
}
```

**Endpoint** — `POST /api/v1/focus/{sessionId}/stop`

**Resultado esperado**
```
HTTP 200 OK
{
  "sessionId": "<uuid>",
  "status": "STOPPED",
  "durationSeconds": <number>,
  "happinessScore": 4,
  "taskLogId": <number>
}
```

**Verificación adicional** — Consultar `GET /api/v1/analytics/flow-index` y confirmar que el nuevo log contribuye al cálculo.

---

### TC-FOCUS-006 — Detener sesión con happinessScore inválido

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-012 |
| **Pre-cond.** | Sesión activa |

**Datos de entrada**
```json
{
  "happinessScore": 6
}
```

**Resultado esperado**
```
HTTP 400 Bad Request
{
  "status": 400,
  "detail": "happinessScore: must be between 1 and 5"
}
```

---

### TC-FOCUS-007 — Obtener estado de sesión activa

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-011 |
| **Pre-cond.** | Sesión activa en Redis |

**Endpoint** — `GET /api/v1/focus/active`

**Resultado esperado**
```
HTTP 200 OK
{
  "sessionId": "<uuid>",
  "taskId": <number>,
  "status": "RUNNING",
  "elapsedSeconds": <number>
}
```

---

### TC-FOCUS-008 — Obtener estado sin sesión activa

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-011 |
| **Pre-cond.** | No existe sesión activa en Redis para el usuario |

**Resultado esperado**
```
HTTP 204 No Content
```

---

### TC-FOCUS-009 — Smart-Nudge: notificación a los 10 minutos

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013 |
| **Pre-cond.** | Sesión activa; transcurridos ≥ 10 minutos (600 segundos) |
| **Nota**      | Este caso se verifica mediante WebSocket (STOMP) o revisando logs del servidor |

**Pasos**
1. Conectar cliente WebSocket a `ws://localhost:8080/ws` con `Authorization: Bearer <token>`
2. Suscribirse a `/user/queue/focus-nudge`
3. Iniciar sesión (TC-FOCUS-001)
4. Esperar 10 minutos o manipular `startedAt` en Redis para simular el tiempo
5. Esperar mensaje entrante en WebSocket

**Resultado esperado**
```json
{
  "type": "NUDGE",
  "message": "¿Sigues enfocado? Han pasado 10 minutos.",
  "sessionId": "<uuid>"
}
```

---

### TC-FOCUS-010 — Auto-pausa a los 12 minutos sin respuesta

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013 |
| **Pre-cond.** | NUDGE enviado (TC-FOCUS-009); sin respuesta durante 2 minutos adicionales |

**Resultado esperado**
```json
{
  "type": "AUTO_PAUSE",
  "message": "Sesión pausada automáticamente por inactividad.",
  "sessionId": "<uuid>"
}
```

Y en Redis: `status = PAUSED`.

---

## 6. Módulo GAMIFICATION

### TC-GAMIF-001 — XP otorgado al completar tarea normal

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-014 |
| **Pre-cond.** | Tarea NORMAL completada (no NN, sin happiness boost); usuario con XP conocido |

**Pasos**
1. Anotar XP actual: `GET /api/v1/gamification/profile`
2. Completar tarea: `PATCH /api/v1/tasks/{taskId}/status` con `{"status": "COMPLETED"}`
3. Consultar perfil: `GET /api/v1/gamification/profile`

**Resultado esperado**
```
XP final = XP inicial + 10 (base)
```

---

### TC-GAMIF-002 — XP con multiplicador Non-Negotiable (×2.0)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-014 |
| **Pre-cond.** | Tarea con `isNonNegotiable=true` en IN_PROGRESS |

**Resultado esperado**
```
XP final = XP inicial + 20 (10 × 2.0)
```

---

### TC-GAMIF-003 — XP con multiplicador Happiness Score 5 (×1.2)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-014 |
| **Pre-cond.** | Tarea completada con sesión de enfoque que registró `happinessScore=5` |

**Nota de implementación** — El multiplicador happiness se aplica en `GamificationService` basándose en el `categoryId` de la tarea o en el último `happinessScore` del `TaskLog` asociado. Verificar la lógica actual en `GamificationService.onTaskCompleted()`.

**Resultado esperado**
```
XP final = XP inicial + 12 (10 × 1.2)
```

---

### TC-GAMIF-004 — Progresión de nivel (level-up)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-015 |
| **Pre-cond.** | Usuario con XP = `(threshold_nivel_siguiente - base_points)` |

**Pasos**
1. Llevar XP al umbral de nivel (completando tareas hasta alcanzar el límite)
2. Completar una tarea más
3. `GET /api/v1/gamification/profile`

**Resultado esperado**
```
HTTP 200 OK
{
  "level": <nivel + 1>,
  "xp": <nuevo XP>,
  "xpForNextLevel": <nuevo umbral>
}
```

---

### TC-GAMIF-005 — Incremento de racha diaria

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-016 |
| **Pre-cond.** | Al menos una tarea completada ayer; `lastActivityDate = fecha de ayer` |

**Pasos**
1. Completar al menos una tarea hoy
2. `GET /api/v1/gamification/profile`

**Resultado esperado**
```
{
  "streakDays": <racha_ayer + 1>,
  "lastActivityDate": "<hoy>"
}
```

---

### TC-GAMIF-006 — Reset de racha por inactividad

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-016 |
| **Pre-cond.** | `lastActivityDate` = hace 2+ días (simular con DB update directo) |

**Pasos**
1. Actualizar `last_activity_date` en la BD a `hoy - 2 días`
2. Completar una tarea
3. `GET /api/v1/gamification/profile`

**Resultado esperado**
```
{
  "streakDays": 1,
  "lastActivityDate": "<hoy>"
}
```

---

## 7. Módulo ANALYTICS

### TC-ANALY-001 — Obtener Flow Index

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-017 |
| **Pre-cond.** | Al menos un `TaskLog` con `happinessScore` y `durationSeconds > 0` en los últimos 30 días |

**Endpoint** — `GET /api/v1/analytics/flow-index`

**Resultado esperado**
```
HTTP 200 OK
{
  "flowIndex": <decimal entre 0 y 5>,
  "basedOnLogs": <count>,
  "periodDays": 30
}
```

**Fórmula** — `AVG(durationMinutes × happinessScore)` normalizado.

---

### TC-ANALY-002 — Flow Index sin datos históricos

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-017 |
| **Pre-cond.** | Usuario sin TaskLogs en los últimos 30 días |

**Resultado esperado**
```
HTTP 200 OK
{
  "flowIndex": 0.0,
  "basedOnLogs": 0
}
```

---

### TC-ANALY-003 — Resumen semanal (Intention vs Reality)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-018 |
| **Pre-cond.** | Semana con tareas planificadas y al menos algunas completadas |

**Endpoint** — `GET /api/v1/analytics/weekly-summary?week=2026-03-30`

**Resultado esperado**
```
HTTP 200 OK
{
  "week": "2026-03-30",
  "planned": <count_planificadas>,
  "completed": <count_completadas>,
  "completionRate": <0.0 - 1.0>,
  "plannedMinutes": <total_min_estimados>,
  "completedMinutes": <total_min_reales>
}
```

---

### TC-ANALY-004 — Resumen semanal sin planificación

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-018 |
| **Pre-cond.** | Semana sin tareas asignadas con `planningWeek` |

**Resultado esperado**
```
HTTP 200 OK
{
  "week": "2026-04-06",
  "planned": 0,
  "completed": 0,
  "completionRate": 0.0
}
```

---

## 8. Módulo SECURITY

### TC-SEC-001 — Acceso a endpoint protegido sin token

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RNF-05 |
| **Pre-cond.** | Ninguna |

**Pasos** — Llamar a cualquier endpoint de negocio sin header `Authorization`.

**Resultado esperado** — `HTTP 401 Unauthorized` en todos los casos.

**Cobertura** — Verificar mínimo: `GET /tasks`, `POST /focus/start`, `GET /gamification/profile`, `GET /analytics/flow-index`.

---

### TC-SEC-002 — Token JWT con firma alterada

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RNF-05 |
| **Pre-cond.** | Token JWT válido obtenido |

**Pasos**
1. Tomar un token válido
2. Modificar el payload (parte central del JWT) con un `userId` diferente
3. Enviar request con el token alterado

**Resultado esperado**
```
HTTP 401 Unauthorized
```

---

### TC-SEC-003 — Aislamiento de datos entre usuarios

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RNF-05 |
| **Pre-cond.** | Dos usuarios registrados: User-A y User-B con sus propias tareas |

**Pasos**
1. Autenticarse como User-A
2. Intentar `GET /api/v1/tasks/{taskId_UserB}`
3. Intentar `DELETE /api/v1/tasks/{taskId_UserB}`
4. Intentar `GET /api/v1/gamification/profile` (debe devolver datos de User-A, no User-B)

**Resultado esperado**
- Pasos 2 y 3: `HTTP 404 Not Found`
- Paso 4: datos correctos de User-A

---

### TC-SEC-004 — Rate limiting / headers de seguridad (smoke test)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P4 Bajo |
| **Req.**      | RNF-06 |
| **Pre-cond.** | Ninguna |

**Pasos**
1. Enviar 20 requests consecutivos a `POST /api/v1/auth/login` con credenciales incorrectas
2. Verificar headers de respuesta

**Resultado esperado**
- Respuestas incluyen `X-Content-Type-Options: nosniff`
- `X-Frame-Options: DENY`
- No hay `Server: Apache` ni `X-Powered-By`

---

## 9. Módulo E2E

### TC-E2E-001 — Flujo completo de productividad diaria

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-003, RF-007, RF-011, RF-014, RF-016 |
| **Pre-cond.** | Usuario registrado y autenticado |

**Pasos**

| # | Acción | Endpoint | Esperado |
|---|--------|----------|----------|
| 1 | Registrar usuario | `POST /auth/register` | 201, token |
| 2 | Captura rápida de tarea | `POST /tasks/quick` | 201, RAW |
| 3 | Crear tarea completa NN | `POST /tasks` | 201, PENDING |
| 4 | Smart Pick | `GET /planning/smart-pick` | 200, sugiere tarea NN |
| 5 | Iniciar sesión de enfoque | `POST /focus/start` | 201, RUNNING |
| 6 | Detener sesión (happiness=5) | `POST /focus/{id}/stop` | 200, log creado |
| 7 | Completar tarea NN | `PATCH /tasks/{id}/status` | 200, COMPLETED |
| 8 | Verificar XP ganado | `GET /gamification/profile` | XP += 20 (NN×2) |
| 9 | Verificar racha | `GET /gamification/profile` | streakDays >= 1 |
| 10 | Consultar Flow Index | `GET /analytics/flow-index` | flowIndex > 0 |

---

### TC-E2E-002 — Planificación semanal completa

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-009, RF-010, RF-018 |
| **Pre-cond.** | Usuario autenticado; al menos 5 tareas PENDING |

**Pasos**

| # | Acción | Endpoint | Esperado |
|---|--------|----------|----------|
| 1 | Asignar 5 tareas a semana `2026-03-30` | `POST /planning/assign` ×5 | 200 cada una |
| 2 | Listar tareas de la semana | `GET /planning/week?date=2026-03-30` | 5 tareas, orden NN+priority |
| 3 | Smart Pick en esa semana | `GET /planning/smart-pick` | Tarea NN sugerida |
| 4 | Completar 3 de las 5 tareas | `PATCH /tasks/{id}/status` ×3 | 200, COMPLETED |
| 5 | Resumen semanal | `GET /analytics/weekly-summary?week=2026-03-30` | planned=5, completed=3, rate=0.6 |
| 6 | Intentar reasignar semana | `POST /planning/assign` (mismo taskId, nueva semana) | 409 Conflict |

---

## Apéndice A — Mapa de casos de prueba por módulo

| Módulo         | Total TC | P1 | P2 | P3 | P4 |
|----------------|----------|----|----|----|----|
| AUTH           | 8        | 5  | 2  | 0  | 1  |
| TASKS          | 14       | 8  | 4  | 2  | 0  |
| PLANNING       | 7        | 4  | 2  | 1  | 0  |
| FOCUS          | 10       | 3  | 5  | 2  | 0  |
| GAMIFICATION   | 6        | 2  | 4  | 0  | 0  |
| ANALYTICS      | 4        | 2  | 0  | 2  | 0  |
| SECURITY       | 4        | 3  | 0  | 0  | 1  |
| E2E            | 2        | 1  | 1  | 0  | 0  |
| **TOTAL**      | **55**   | **28** | **18** | **7** | **2** |

---

## Apéndice B — Dependencias entre casos de prueba

```
TC-AUTH-001
    └── TC-AUTH-002 (email duplicado)
    └── TC-AUTH-004 (login exitoso)
            └── TC-TASKS-001 (Quick-In)
                    └── TC-TASKS-009 (PENDING → IN_PROGRESS)
                            └── TC-TASKS-010 (IN_PROGRESS → COMPLETED)
                                    └── TC-GAMIF-001 (XP otorgado)
                                    └── TC-GAMIF-005 (racha)
            └── TC-FOCUS-001 (iniciar sesión)
                    └── TC-FOCUS-002 (sesión duplicada)
                    └── TC-FOCUS-005 (stop + log)
                            └── TC-ANALY-001 (flow index)
TC-PLAN-001
    └── TC-PLAN-002 (inmutabilidad)
    └── TC-PLAN-003 (listar semana)
    └── TC-E2E-002 (planificación completa)
```

---

*Documento generado en el contexto del proyecto MindFlow v1.2. Para trazabilidad de requisitos ver QC-003.*