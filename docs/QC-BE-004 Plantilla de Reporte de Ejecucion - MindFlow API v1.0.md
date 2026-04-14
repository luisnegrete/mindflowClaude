# QC-004 — Plantilla de Reporte de Ejecución de Pruebas
## MindFlow API v1.0

> **Instrucciones de uso**: Copiar este archivo por cada ciclo de ejecución.
> Renombrar como `QC-004-RUN-{N}-{fecha}.md` (ej. `QC-004-RUN-001-2026-04-07.md`).
> Completar todos los campos marcados con `[COMPLETAR]`.

---

## 1. Encabezado del ciclo

| Campo               | Valor                  |
|--------------------|------------------------|
| **Reporte ID**     | QC-004-RUN-[COMPLETAR] |
| **Ciclo #**        | [COMPLETAR]            |
| **Fecha inicio**   | [COMPLETAR]            |
| **Fecha fin**      | [COMPLETAR]            |
| **Ejecutado por**  | [COMPLETAR]            |
| **Entorno**        | Local / Staging        |
| **Versión API**    | v1.0                   |
| **Rama Git**       | [COMPLETAR]            |
| **Commit SHA**     | [COMPLETAR]            |
| **Build resultado**| ✅ SUCCESS / ❌ FAILURE |

---

## 2. Resumen ejecutivo

### 2.1 Resultado global

| Métrica                  | Valor        |
|--------------------------|--------------|
| Total TCs planificados   | 91           |
| Total TCs ejecutados     | [COMPLETAR]  |
| PASS                     | [COMPLETAR]  |
| FAIL                     | [COMPLETAR]  |
| SKIP                     | [COMPLETAR]  |
| BLOCKED                  | [COMPLETAR]  |
| **Tasa de éxito (%)**    | [COMPLETAR]  |
| **Tasa de fallo (%)**    | [COMPLETAR]  |

> Fórmula tasa de éxito: `(PASS / TCs ejecutados) × 100`

### 2.2 Resultado por módulo

| Módulo        | Plan | Ejec. | PASS | FAIL | SKIP | Éxito% |
|---------------|------|-------|------|------|------|--------|
| AUTH          | 11   |       |      |      |      |        |
| TASKS         | 20   |       |      |      |      |        |
| PLANNING      | 24   |       |      |      |      |        |
| FOCUS         | 13   |       |      |      |      |        |
| GAMIFICATION  | 10   |       |      |      |      |        |
| ANALYTICS     | 6    |       |      |      |      |        |
| SECURITY      | 4    |       |      |      |      |        |
| E2E           | 3    |       |      |      |      |        |
| **TOTAL**     | **91** |     |      |      |      |        |

### 2.3 Resultado por prioridad

| Prioridad | Plan | PASS | FAIL | SKIP | Éxito% |
|-----------|------|------|------|------|--------|
| P1        | 32   |      |      |      |        |
| P2        | 49   |      |      |      |        |
| P3        | 10   |      |      |      |        |
| P4        | 0    |      |      |      |        |

### 2.4 Veredicto del ciclo

```
[ ] APROBADO     — Todos los P1 en PASS; FAILs P2–P3 documentados con workaround
[ ] CONDICIONAL  — ≤ 2 FAILs P1 con plan de corrección comprometido
[ ] RECHAZADO    — ≥ 3 FAILs P1 o cualquier fallo en TC-E2E-001
```

**Justificación**: [COMPLETAR si aplica]

---

## 3. Detalle de ejecución

### 3.1 Módulo AUTH

| TC ID        | Título resumido                       | P  | Resultado | Tiempo (ms) | Observaciones |
|--------------|---------------------------------------|----|-----------|-------------|---------------|
| TC-AUTH-001  | Registro exitoso                      | P1 |           |             |               |
| TC-AUTH-002  | Email duplicado (409)                 | P1 |           |             |               |
| TC-AUTH-003  | Username duplicado (409)              | P1 |           |             |               |
| TC-AUTH-004  | Email inválido (400)                  | P1 |           |             |               |
| TC-AUTH-005  | Password corto < 8 chars (400)        | P1 |           |             |               |
| TC-AUTH-006  | Login exitoso                         | P1 |           |             |               |
| TC-AUTH-007  | Login contraseña incorrecta (401)     | P1 |           |             |               |
| TC-AUTH-008  | Login email inexistente (401)         | P1 |           |             |               |
| TC-AUTH-009  | Refresh con refreshToken válido       | P1 |           |             |               |
| TC-AUTH-010  | Token JWT expirado (401)              | P1 |           |             |               |
| TC-AUTH-011  | Request sin token (401)               | P1 |           |             |               |

### 3.2 Módulo TASKS

| TC ID        | Título resumido                              | P  | Resultado | Tiempo (ms) | Observaciones |
|--------------|----------------------------------------------|----|-----------|-------------|---------------|
| TC-TASK-001  | Quick-In solo título                         | P1 |           |             |               |
| TC-TASK-002  | Quick-In con rawData                         | P1 |           |             |               |
| TC-TASK-003  | Quick-In sin título (400)                    | P1 |           |             |               |
| TC-TASK-004  | Crear tarea completa                         | P1 |           |             |               |
| TC-TASK-005  | Listar tareas usuario                        | P1 |           |             |               |
| TC-TASK-006  | Obtener tarea por ID                         | P1 |           |             |               |
| TC-TASK-007  | Acceso cruzado entre usuarios (404)          | P1 |           |             |               |
| TC-TASK-008  | Actualizar tarea (PUT)                       | P2 |           |             |               |
| TC-TASK-009  | Transición válida: RAW → PENDING             | P1 |           |             |               |
| TC-TASK-010  | Transición válida: PENDING → IN_PROGRESS     | P1 |           |             |               |
| TC-TASK-011  | Transición válida: IN_PROGRESS → COMPLETED   | P1 |           |             |               |
| TC-TASK-012  | Transición inválida: COMPLETED → IN_PROGRESS (409) | P1 |      |             |               |
| TC-TASK-013  | Cuarto No Negociable en el día (409)         | P1 |           |             |               |
| TC-TASK-014  | Eliminar tarea                               | P2 |           |             |               |
| TC-TASK-015  | Actualizar tarea COMPLETED (409)             | P2 |           |             |               |
| TC-TASK-016  | Transición inválida: PENDING → COMPLETED (409) | P1 |        |             |               |
| TC-TASK-017  | Obtener tarea inexistente (404)              | P1 |           |             |               |

### 3.3 Módulo PLANNING

| TC ID        | Título resumido                              | P  | Resultado | Tiempo (ms) | Observaciones |
|--------------|----------------------------------------------|----|-----------|-------------|---------------|
| TC-PLAN-001  | Asignar tarea a semana (primera vez)         | P2 |           |             |               |
| TC-PLAN-002  | Inmutabilidad planningWeek (409)             | P2 |           |             |               |
| TC-PLAN-003  | RAW promovida a PENDING al asignar semana    | P2 |           |             |               |
| TC-PLAN-004  | targetDate fuera de semana (400)             | P2 |           |             |               |
| TC-PLAN-005  | Contenedor semanal con tareas planificadas   | P2 |           |             |               |
| TC-PLAN-006  | Contenedor semanal vacío                     | P3 |           |             |               |
| TC-PLAN-007  | Smart Pick respeta capacidad diaria          | P2 |           |             |               |

### 3.4 Módulo FOCUS

| TC ID         | Título resumido                              | P  | Resultado | Tiempo (ms) | Observaciones |
|---------------|----------------------------------------------|----|-----------|-------------|---------------|
| TC-FOCUS-001  | Iniciar sesión en tarea PENDING              | P2 |           |             |               |
| TC-FOCUS-002  | Iniciar en tarea COMPLETED (409)             | P2 |           |             |               |
| TC-FOCUS-003  | Segunda sesión simultánea (409)              | P2 |           |             |               |
| TC-FOCUS-004  | Pausar sesión activa                         | P2 |           |             |               |
| TC-FOCUS-005  | Pausar sesión ya pausada (409)               | P2 |           |             |               |
| TC-FOCUS-006  | Reanudar sesión pausada                      | P2 |           |             |               |
| TC-FOCUS-007  | Stop válido — verifica task_log en BD        | P2 |           |             |               |
| TC-FOCUS-008  | cognitiveLoad fuera de rango (400)           | P2 |           |             |               |
| TC-FOCUS-009  | Tarea pasa a IN_PROGRESS tras stop           | P2 |           |             |               |
| TC-FOCUS-010  | Consultar sesión sin sesión activa (404)     | P2 |           |             |               |

### 3.5 Módulo GAMIFICATION

| TC ID          | Título resumido                              | P  | Resultado | Tiempo (ms) | Observaciones |
|----------------|----------------------------------------------|----|-----------|-------------|---------------|
| TC-GAMIF-001   | Summary usuario nuevo (nivel 1, XP 0, streak 0) | P2 |        |             |               |
| TC-GAMIF-002   | XP tarea normal (+10)                        | P2 |           |             |               |
| TC-GAMIF-003   | XP multiplicador NN (+20)                    | P2 |           |             |               |
| TC-GAMIF-004   | Streak incrementa al completar tarea         | P2 |           |             |               |
| TC-GAMIF-005   | Evento TASK_COMPLETED en gamification_events | P2 |           |             |               |
| TC-GAMIF-006   | Level Up al superar umbral de XP             | P3 |           |             |               |
| TC-GAMIF-007   | Streak reset dispara XP_PENALTY (−10 XP)     | P2 |           |             |               |
| TC-GAMIF-008   | Tarea NN incompleta 23:55 → XP_PENALTY (−20 XP) | P2 |        |             |               |
| TC-GAMIF-009   | Bajada de nivel cuando XP cae bajo umbral    | P2 |           |             |               |
| TC-GAMIF-010   | XP nunca baja de 0 (floor protection)        | P2 |           |             |               |

### 3.6 Módulo ANALYTICS

| TC ID          | Título resumido                              | P  | Resultado | Tiempo (ms) | Observaciones |
|----------------|----------------------------------------------|----|-----------|-------------|---------------|
| TC-ANLT-001    | Summary de productividad con datos           | P3 |           |             |               |
| TC-ANLT-002    | Summary sin datos (usuario nuevo)            | P3 |           |             |               |
| TC-ANLT-003    | Weekly Intention con tareas planificadas     | P3 |           |             |               |
| TC-ANLT-004    | Flow Index con task_logs existentes          | P3 |           |             |               |
| TC-ANLT-005    | GET /analytics/categories — null categoryId  | P3 |           |             |               |
| TC-ANLT-006    | GET /analytics/sessions — últimas 30 sesiones| P3 |           |             |               |

### 3.7 Módulo SECURITY

| TC ID        | Título resumido                          | P  | Resultado | Tiempo (ms) | Observaciones |
|--------------|------------------------------------------|----|-----------|-------------|---------------|
| TC-SEC-001   | Endpoint protegido sin token (401)       | P1 |           |             |               |
| TC-SEC-002   | Token con firma alterada (401)           | P1 |           |             |               |
| TC-SEC-003   | Aislamiento de datos entre usuarios (404)| P1 |           |             |               |
| TC-SEC-004   | Health check accesible sin token (200)   | P1 |           |             |               |

### 3.8 Módulo E2E

| TC ID        | Título resumido                          | P  | Resultado | Tiempo (ms) | Observaciones |
|--------------|------------------------------------------|----|-----------|-------------|---------------|
| TC-E2E-001   | Flujo completo de productividad diaria   | P1 |           |             |               |
| TC-E2E-002   | Flujo Focus Timer completo               | P2 |           |             |               |

---

## 4. Registro de defectos

> Completar una fila por cada TC con resultado FAIL.

| DEF ID   | TC Origen    | Módulo  | Prioridad | Descripción del fallo              | HTTP real | HTTP esperado | Cuerpo respuesta (resumen) | Estado     |
|----------|-------------|---------|-----------|-------------------------------------|-----------|---------------|---------------------------|------------|
| DEF-001  | [COMPLETAR] |         |           |                                     |           |               |                           | ABIERTO    |
| DEF-002  | [COMPLETAR] |         |           |                                     |           |               |                           | ABIERTO    |

### 4.1 Plantilla de defecto individual

```
ID:            DEF-XXX
TC origen:     TC-MODULO-NNN
Módulo:        [Auth / Tasks / Planning / Focus / Gamification / Analytics / Security / E2E]
Prioridad:     P1 / P2 / P3
Fecha:         YYYY-MM-DD
Ejecutado por: [nombre]

Descripción:
  [Qué falló y cómo se manifiesta]

Pasos para reproducir:
  1. ...
  2. ...

Resultado actual:
  HTTP [código]
  Body: { ... }

Resultado esperado:
  HTTP [código]
  Body: { ... }

Logs relevantes:
  [stack trace o extracto de log del servidor si aplica]

Estado:        ABIERTO / EN CORRECCIÓN / RESUELTO / CERRADO
Resolución:    [descripción del fix cuando se cierre]
Commit fix:    [SHA del commit que resuelve el defecto]
```

---

## 5. Métricas de rendimiento (RNF-01)

> Registrar tiempos de respuesta de los endpoints críticos de rendimiento.

| Endpoint                         | p50 (ms) | p95 (ms) | p99 (ms) | Límite RNF | Cumple |
|----------------------------------|----------|----------|----------|------------|--------|
| POST /api/v1/tasks/quick         |          |          |          | < 150 ms   |        |
| POST /api/v1/auth/login          |          |          |          | < 300 ms   |        |
| POST /api/v1/auth/refresh        |          |          |          | < 300 ms   |        |
| GET  /api/v1/tasks               |          |          |          | < 300 ms   |        |
| GET  /api/v1/planning/smart-pick |          |          |          | < 300 ms   |        |
| GET  /api/v1/analytics/summary   |          |          |          | < 500 ms   |        |
| GET  /api/v1/analytics/flow-index|          |          |          | < 500 ms   |        |

> **Cómo obtener estos valores con Bruno**: En cada request `.bru` agregar en `tests`:
> ```js
> test("response time < 150ms", () => {
>   expect(res.responseTime).to.be.below(150);
> });
> ```

---

## 6. Cobertura de requisitos en este ciclo

| Req.   | TCs asociados (QC-003)                                                    | Ejec. | PASS | FAIL | Cubierto |
|--------|---------------------------------------------------------------------------|-------|------|------|----------|
| RF-001 | TC-AUTH-001, 002, 003, 004, 005                                           |       |      |      |          |
| RF-002 | TC-AUTH-006, 007, 008, 009, 010, 011, TC-SEC-001, TC-SEC-002              |       |      |      |          |
| RF-003 | TC-TASK-001, 002, 003, TC-E2E-001                                         |       |      |      |          |
| RF-004 | TC-TASK-004, 013, TC-E2E-002                                              |       |      |      |          |
| RF-005 | TC-TASK-005, 006, 007, 017                                                |       |      |      |          |
| RF-006 | TC-TASK-008, 015                                                          |       |      |      |          |
| RF-007 | TC-TASK-009, 010, 011, 012, 016, TC-E2E-001                               |       |      |      |          |
| RF-008 | TC-TASK-014                                                               |       |      |      |          |
| RF-009 | TC-PLAN-001, 002, 003, 004, 005, 006, TC-E2E-001                          |       |      |      |          |
| RF-010 | TC-PLAN-007, TC-E2E-001                                                   |       |      |      |          |
| RF-011 | TC-FOCUS-001, 002, 003, 004, 005, 006, 007, 009, 010, TC-E2E-002          |       |      |      |          |
| RF-012 | TC-FOCUS-007, 008, TC-E2E-002                                             |       |      |      |          |
| RF-013 | _(fuera de alcance Bruno — WebSocket)_                                    | —     | —    | —    | N/A      |
| RF-014 | TC-GAMIF-001, 002, 003, 005, TC-E2E-001, TC-E2E-002                       |       |      |      |          |
| RF-015 | TC-GAMIF-006                                                              |       |      |      |          |
| RF-016 | TC-GAMIF-004, TC-E2E-001                                                  |       |      |      |          |
| RF-017 | TC-ANLT-001, 002, 004, TC-E2E-002                                         |       |      |      |          |
| RF-018 | TC-ANLT-003, TC-E2E-001                                                   |       |      |      |          |
| RF-019-EXT | TC-ANLT-001, TC-ANLT-002 _(campos currentLevel/experiencePoints)_     |       |      |      |          |
| RF-019-AN | TC-ANLT-004 _(FlowIndexResponse completo)_                             |       |      |      |          |
| RF-020-AN | TC-ANLT-005                                                            |       |      |      |          |
| RF-021-AN | TC-ANLT-006                                                            |       |      |      |          |
| RF-022-AN | TC-ANLT-003 _(WeeklyIntentionResponse extendido)_                      |       |      |      |          |
| RF-023-GM | TC-GAMIF-007, TC-GAMIF-008, TC-GAMIF-009, TC-GAMIF-010                |       |      |      |          |
| RF-024-GM | TC-GAMIF-007                                                           |       |      |      |          |
| RF-025-GM | TC-GAMIF-008                                                           |       |      |      |          |
| RF-026-GM | TC-GAMIF-009                                                           |       |      |      |          |
| RF-027-GM | TC-GAMIF-010                                                           |       |      |      |          |
| RF-028-GM | TC-GAMIF-007, TC-GAMIF-008, TC-GAMIF-009                               |       |      |      |          |
| RNF-01 | TC-TASK-001 _(responseTime < 150 ms)_                                     |       |      |      |          |
| RNF-04 | TC-AUTH-004, 005, TC-TASK-003, 013, TC-FOCUS-008, TC-PLAN-004             |       |      |      |          |
| RNF-05 | TC-TASK-007, TC-SEC-001, 002, 003                                         |       |      |      |          |
| RNF-06 | TC-SEC-004                                                                |       |      |      |          |

---

## 7. Criterios de salida — evaluación

> Basado en los criterios definidos en QC-001 §8.

| Criterio                                                   | Cumple        |
|------------------------------------------------------------|---------------|
| 100% de TCs P1 ejecutados (32 TCs)                         | ☐ Sí / ☐ No  |
| Tasa de éxito P1 ≥ 95%                                     | ☐ Sí / ☐ No  |
| Tasa de éxito total ≥ 85%                                  | ☐ Sí / ☐ No  |
| TC-E2E-001 en PASS                                         | ☐ Sí / ☐ No  |
| Cero defectos P1 abiertos sin plan de corrección           | ☐ Sí / ☐ No  |
| Todos los TCs de seguridad P1 en PASS (TC-SEC-001 a 004)   | ☐ Sí / ☐ No  |
| RNF-01 cumple: POST /tasks/quick p95 < 150 ms              | ☐ Sí / ☐ No  |

**Decisión de liberación**: `[ ] GO` / `[ ] NO-GO`

**Firmado por**: _________________________ **Fecha**: ___________

---

## 8. Observaciones y notas del ciclo

```
[COMPLETAR: aspectos del entorno, configuraciones especiales usadas,
 comportamientos inesperados no clasificados como defecto,
 sugerencias para el siguiente ciclo]
```

---

## 9. Historial de ciclos de ejecución

> Esta sección se mantiene en el archivo plantilla como registro histórico.
> Cada entrada apunta al reporte generado en ese ciclo.

| Ciclo | Fecha      | Entorno  | PASS | FAIL | Éxito% | Veredicto   | Reporte                          |
|-------|-----------|----------|------|------|--------|-------------|----------------------------------|
| 001   |           |          |      |      |        |             | QC-004-RUN-001-YYYY-MM-DD.md    |
| 002   |           |          |      |      |        |             | QC-004-RUN-002-YYYY-MM-DD.md    |

---

*Plantilla v1.2 — Actualizada para reflejar QC-BE-003 v1.4 (91 TCs totales; S14: +TC-ANLT-005/006 analytics categories/sessions; S15: +TC-GAMIF-007/008/009/010 penalizaciones XP y level-down; módulos TASKS→20, PLANNING→24, FOCUS→13, GAMIFICATION→10, ANALYTICS→6, E2E→3; P1→32, P2→49, P3→10). Referencia: QC-BE-001, QC-BE-002, QC-BE-003.*