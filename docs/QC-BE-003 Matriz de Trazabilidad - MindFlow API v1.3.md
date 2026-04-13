# QC-BE-003 — Matriz de Trazabilidad
## MindFlow API v1.3

| Campo        | Valor                                              |
|-------------|----------------------------------------------------|
| Documento   | QC-BE-003                                          |
| Versión     | 1.3                                                |
| Fecha       | 2026-04-11                                         |
| Autor       | José Luis Negrete                                  |
| Proyecto    | MindFlow API — Backend Sprints S1–S13              |
| Referencia  | QC-BE-001 Plan de Pruebas v1.4                     |
|             | QC-BE-002 Especificación de Casos de Prueba v1.2   |

---

## Historial de cambios

| Versión | Fecha      | Cambio                                                                                       |
|---------|------------|----------------------------------------------------------------------------------------------|
| 1.0     | 2026-04-06 | Versión inicial — sprints S1–S8, 61 TCs, 18 RF, 6 RNF                                       |
| 1.1     | 2026-04-06 | Alineación con QC-BE-002 v1.1 (prefijos TC-TASK-, TC-ANLT-); corrección menor de totales     |
| 1.2     | 2026-04-08 | +RF-019 y RF-020 (Tareas Rezagadas, Sprint S11); +TC-TASK-019, TC-PLAN-008→TC-PLAN-023, TC-E2E-003; total 80 TCs |
| 1.3     | 2026-04-11 | S13 Focus Timer: +RF-021/022/023/024 y +RNF-08/09; TC-FOCUS-010 corregido (204); +TC-FOCUS-011/012/013, TC-TASK-020, TC-PLAN-024; GAP-002 parcialmente mitigado; total 85 TCs, 24 RF, 9 RNF |

---

## Índice

1. [Propósito y alcance](#1-propósito-y-alcance)
2. [Catálogo de requisitos](#2-catálogo-de-requisitos)
3. [Matriz RF → Casos de prueba](#3-matriz-rf--casos-de-prueba)
4. [Matriz RNF → Casos de prueba](#4-matriz-rnf--casos-de-prueba)
5. [Matriz TC → Requisitos (inversa)](#5-matriz-tc--requisitos-inversa)
6. [Análisis de cobertura](#6-análisis-de-cobertura)
7. [Requisitos sin cobertura / gaps identificados](#7-requisitos-sin-cobertura--gaps-identificados)
8. [Trazabilidad Sprint → Requisito → TC](#8-trazabilidad-sprint--requisito--tc)

---

## 1. Propósito y alcance

Este documento establece la trazabilidad bidireccional entre los requisitos del PRD de MindFlow v1.2 y los casos de prueba definidos en QC-BE-002. Permite:

- Verificar que **cada requisito tiene al menos un caso de prueba** que lo valide.
- Identificar **requisitos sin cobertura** (gaps) antes de iniciar la ejecución.
- Analizar el **impacto de un defecto**: dado un TC fallido, saber qué requisitos están en riesgo.
- Demostrar al stakeholder la **completitud del plan de pruebas**.

**Alcance**: Sprints S1–S13 del backend. No incluye frontend ni pruebas WebSocket automatizadas completas (requieren infraestructura adicional; ver GAP-002).

---

## 2. Catálogo de requisitos

### 2.1 Requisitos Funcionales (RF)

| ID     | Descripción resumida                                                              | Sprint | Módulo       |
|--------|-----------------------------------------------------------------------------------|--------|--------------|
| RF-001 | Registro de usuario con username, email y contraseña                              | S1     | Auth         |
| RF-002 | Login con JWT; refresh token; token expira en 1 h                                 | S1     | Auth         |
| RF-003 | Quick-In: captura de tarea con solo título en < 150 ms                            | S4     | Tasks        |
| RF-004 | Crear tarea completa (título, descripción, prioridad, fecha, NN); límite 3 NN/día | S4     | Tasks        |
| RF-005 | Listar y obtener tareas propias                                                   | S4     | Tasks        |
| RF-006 | Actualizar tarea; tarea COMPLETED es inmutable                                    | S4     | Tasks        |
| RF-007 | Máquina de estados: RAW→PENDING→IN_PROGRESS→COMPLETED; DEFERRED solo vía PlanningService | S4 | Tasks   |
| RF-008 | Eliminar tarea                                                                    | S4     | Tasks        |
| RF-009 | Planificación semanal: asignar tarea a semana; `planningWeek` inmutable           | S5     | Planning     |
| RF-010 | Smart Pick: sugerir siguiente tarea respetando capacidad 480 min/día              | S5     | Planning     |
| RF-011 | Temporizador de enfoque: start / pause / resume / stop                            | S6     | Focus        |
| RF-012 | Registro de `TaskLog` al detener sesión con `cognitiveLoad` y `happinessScore`    | S6     | Focus        |
| RF-013 | Smart-Nudge a los 10 min y auto-pausa a los 12 min (WebSocket)                   | S6     | Focus        |
| RF-014 | XP al completar tarea: base × multiplicador NN; evento en `gamification_events`  | S7     | Gamification |
| RF-015 | Progresión de nivel basada en XP acumulado                                        | S7     | Gamification |
| RF-016 | Racha diaria: incrementa si hubo actividad ayer; reset si > 1 día sin actividad   | S7     | Gamification |
| RF-017 | Resumen de productividad: `ProductivitySummaryResponse` y `FlowIndexResponse`    | S8     | Analytics    |
| RF-018 | Resumen semanal: tareas planificadas vs completadas (Intention vs Reality)        | S8     | Analytics    |
| RF-019 | Listar tareas rezagadas: tareas PENDING/IN_PROGRESS/PAUSED de semanas anteriores ordenadas por `planningWeek` ASC, `isNonNegotiable` DESC | S11 | Planning |
| RF-020 | Diferir tarea rezagada: clonar como RAW + marcar original como DEFERRED + establecer `parentTaskId`; operación atómica (@Transactional) | S11 | Planning |
| RF-021 | Abandonar sesión de enfoque (`POST /focus/abandon`): elimina sesión de Redis sin crear `TaskLog`; tarea queda en estado PAUSED | S13 | Focus |
| RF-022 | Persistencia de tiempo acumulado de enfoque: `focus_elapsed_seconds` en PostgreSQL persiste entre sesiones; cargado como `accumulatedSeconds` al iniciar nueva sesión; reseteado a 0 tras `stop()` | S13 | Focus |
| RF-023 | Transición PAUSED → COMPLETED habilitada en la máquina de estados de tareas (necesaria para completar tras auto-pause) | S13 | Tasks |
| RF-024 | Smart Pick incluye siempre tareas IN_PROGRESS y PAUSED sin restricción de fecha; solo PENDING respeta `targetDate ≤ hoy` | S13 | Planning |

### 2.2 Requisitos No Funcionales (RNF)

| ID     | Descripción resumida                                          | Sprint | Categoría    |
|--------|---------------------------------------------------------------|--------|--------------|
| RNF-01 | Quick-In responde en < 150 ms (p95)                          | S4     | Rendimiento  |
| RNF-02 | API REST con versionado `/api/v1/`                           | S1     | Arquitectura |
| RNF-03 | Documentación OpenAPI 3 disponible en `/swagger-ui.html`     | S8     | Documentación|
| RNF-04 | Validaciones Bean Validation en todos los endpoints          | S1–S11 | Calidad      |
| RNF-05 | Aislamiento de datos por usuario; no se accede a datos ajenos | S1    | Seguridad    |
| RNF-06 | Endpoint de salud público accesible sin autenticación        | S1     | Operaciones  |
| RNF-07 | Atomicidad en operaciones multi-paso: defer es todo-o-nada   | S11    | Integridad   |
| RNF-08 | Auto-pause por inactividad es `@Transactional`: persiste `PAUSED` + `focus_elapsed_seconds` en PostgreSQL atómicamente (Redis + BD consistentes) | S13 | Integridad |
| RNF-09 | `GET /focus/session` sin sesión activa devuelve 204 No Content (no 404); permite al cliente distinguir "sin sesión" de "error" | S13 | Contratos |

---

## 3. Matriz RF → Casos de prueba

> Lectura: cada fila muestra los TCs que validan ese requisito.
> **Cobertura mínima aceptable**: al menos 1 TC P1 por RF crítico.

| Req.   | Descripción (resumen)                                  | TCs asociados                                                                                        | P1 | Total TCs |
|--------|--------------------------------------------------------|------------------------------------------------------------------------------------------------------|----|-----------|
| RF-001 | Registro de usuario                                    | TC-AUTH-001, TC-AUTH-002, TC-AUTH-003, TC-AUTH-004, TC-AUTH-005                                      | 5  | 5         |
| RF-002 | Login + refresh + JWT                                  | TC-AUTH-006, TC-AUTH-007, TC-AUTH-008, TC-AUTH-009, TC-AUTH-010, TC-AUTH-011, TC-SEC-001, TC-SEC-002 | 8  | 8         |
| RF-003 | Quick-In < 150 ms                                      | TC-TASK-001, TC-TASK-002, TC-TASK-003, TC-E2E-001                                                    | 3  | 4         |
| RF-004 | Crear tarea completa; límite 3 NN/día                  | TC-TASK-004, TC-TASK-013, TC-E2E-002                                                                 | 2  | 3         |
| RF-005 | Listar y obtener tareas propias                        | TC-TASK-005, TC-TASK-006, TC-TASK-007, TC-TASK-017                                                   | 4  | 4         |
| RF-006 | Actualizar tarea; inmutabilidad COMPLETED              | TC-TASK-008, TC-TASK-015                                                                             | 0  | 2         |
| RF-007 | Máquina de estados + DEFERRED restringido              | TC-TASK-009, TC-TASK-010, TC-TASK-011, TC-TASK-012, TC-TASK-016, TC-TASK-019, TC-TASK-020, TC-E2E-001 | 6 | 8        |
| RF-008 | Eliminar tarea                                         | TC-TASK-014                                                                                          | 0  | 1         |
| RF-009 | Planificación semanal / `planningWeek` inmutable       | TC-PLAN-001, TC-PLAN-002, TC-PLAN-003, TC-PLAN-004, TC-PLAN-005, TC-PLAN-006, TC-E2E-001             | 1  | 7         |
| RF-010 | Smart Pick                                             | TC-PLAN-007, TC-PLAN-024, TC-E2E-001                                                                 | 1  | 3         |
| RF-011 | Temporizador: start/pause/resume/stop/abandon          | TC-FOCUS-001, TC-FOCUS-002, TC-FOCUS-003, TC-FOCUS-004, TC-FOCUS-005, TC-FOCUS-006, TC-FOCUS-007, TC-FOCUS-009, TC-FOCUS-010, TC-FOCUS-011, TC-FOCUS-013, TC-E2E-002 | 0 | 12 |
| RF-012 | TaskLog con cognitiveLoad y happinessScore             | TC-FOCUS-007, TC-FOCUS-008, TC-E2E-002                                                              | 0  | 3         |
| RF-013 | Smart-Nudge y auto-pausa (WebSocket)                   | TC-FOCUS-012 _(parcial: verifica auto-pause @Transactional; Smart-Nudge STOMP fuera de alcance Bruno — ver GAP-002)_ | 0 | 1 |
| RF-014 | XP al completar tarea; evento gamification_events      | TC-GAMIF-001, TC-GAMIF-002, TC-GAMIF-003, TC-GAMIF-005, TC-E2E-001, TC-E2E-002                      | 1  | 6         |
| RF-015 | Progresión de nivel                                    | TC-GAMIF-006                                                                                         | 0  | 1         |
| RF-016 | Racha diaria                                           | TC-GAMIF-004, TC-E2E-001                                                                             | 1  | 2         |
| RF-017 | Summary productividad + Flow Index                     | TC-ANLT-001, TC-ANLT-002, TC-ANLT-004, TC-E2E-002                                                   | 0  | 4         |
| RF-018 | Resumen semanal Intention vs Reality                   | TC-ANLT-003, TC-E2E-001                                                                              | 1  | 2         |
| RF-019 | Listar tareas rezagadas                                | TC-PLAN-008, TC-PLAN-009, TC-PLAN-010, TC-PLAN-022, TC-E2E-003                                      | 5  | 5         |
| RF-020 | Diferir tarea rezagada (clonar/DEFERRED/parentTaskId)  | TC-TASK-018, TC-PLAN-011, TC-PLAN-012, TC-PLAN-013, TC-PLAN-014, TC-PLAN-015, TC-PLAN-016, TC-PLAN-017, TC-PLAN-018, TC-PLAN-019, TC-PLAN-020, TC-PLAN-021, TC-PLAN-023, TC-E2E-003 | 10 | 14 |
| RF-021 | Abandon: elimina sesión sin TaskLog; tarea queda PAUSED | TC-FOCUS-011                                                                                        | 0  | 1         |
| RF-022 | Persistencia focus_elapsed_seconds / accumulatedSeconds | TC-FOCUS-012, TC-FOCUS-013                                                                          | 0  | 2         |
| RF-023 | Transición PAUSED → COMPLETED habilitada               | TC-TASK-020                                                                                          | 0  | 1         |
| RF-024 | Smart Pick incluye IN_PROGRESS/PAUSED sin restricción  | TC-PLAN-024                                                                                          | 0  | 1         |

---

## 4. Matriz RNF → Casos de prueba

| Req.   | Descripción (resumen)                        | TCs asociados                                                              | P1 | Total TCs  |
|--------|----------------------------------------------|----------------------------------------------------------------------------|----|------------|
| RNF-01 | Quick-In < 150 ms                            | TC-TASK-001 _(validar `responseTime < 150` en Bruno)_                      | 1  | 1          |
| RNF-02 | Versionado `/api/v1/`                        | Implícito en todos los TCs (URL base usa `/api/v1/`)                       | —  | 85 (todos) |
| RNF-03 | Swagger UI disponible                        | _(smoke test manual: `GET /swagger-ui.html` → 200)_                        | —  | 1 manual   |
| RNF-04 | Bean Validation en endpoints                 | TC-AUTH-004, TC-AUTH-005, TC-TASK-003, TC-TASK-013, TC-FOCUS-008, TC-PLAN-004 | 3 | 6        |
| RNF-05 | Aislamiento de datos por usuario             | TC-TASK-007, TC-PLAN-010, TC-PLAN-016, TC-SEC-001, TC-SEC-002, TC-SEC-003 | 5  | 6          |
| RNF-06 | Endpoint de salud público                    | TC-SEC-004                                                                 | 1  | 1          |
| RNF-07 | Atomicidad defer (todo-o-nada)               | TC-PLAN-020, TC-E2E-003                                                    | 2  | 2          |
| RNF-08 | Auto-pause @Transactional (Redis + BD atómico) | TC-FOCUS-012                                                             | 0  | 1          |
| RNF-09 | GET /session → 204 sin sesión activa         | TC-FOCUS-010                                                               | 0  | 1          |

---

## 5. Matriz TC → Requisitos (inversa)

> Lectura: dado un TC, qué requisitos valida.
> Útil para analizar impacto cuando un TC falla.

### Módulo AUTH

| TC ID        | Título (resumen)                          | Requisitos validados    |
|--------------|-------------------------------------------|-------------------------|
| TC-AUTH-001  | Registro exitoso                          | RF-001                  |
| TC-AUTH-002  | Email duplicado → 409                     | RF-001                  |
| TC-AUTH-003  | Username duplicado → 409                  | RF-001                  |
| TC-AUTH-004  | Email inválido → 400                      | RF-001, RNF-04          |
| TC-AUTH-005  | Password corto → 400                      | RF-001, RNF-04          |
| TC-AUTH-006  | Login exitoso                             | RF-002                  |
| TC-AUTH-007  | Login contraseña incorrecta → 401         | RF-002                  |
| TC-AUTH-008  | Login email inexistente → 401             | RF-002                  |
| TC-AUTH-009  | Refresh con refreshToken válido           | RF-002                  |
| TC-AUTH-010  | Token JWT expirado → 401                  | RF-002, RNF-05          |
| TC-AUTH-011  | Request sin token → 401                   | RF-002, RNF-05          |

### Módulo TASKS

| TC ID        | Título (resumen)                                   | Requisitos validados    |
|--------------|----------------------------------------------------|-------------------------|
| TC-TASK-001  | Quick-In solo título                               | RF-003, RNF-01          |
| TC-TASK-002  | Quick-In con rawData                               | RF-003                  |
| TC-TASK-003  | Quick-In sin título → 400                          | RF-003, RNF-04          |
| TC-TASK-004  | Crear tarea completa                               | RF-004                  |
| TC-TASK-005  | Listar tareas usuario                              | RF-005                  |
| TC-TASK-006  | Obtener tarea por ID                               | RF-005                  |
| TC-TASK-007  | Acceso cruzado entre usuarios → 404                | RF-005, RNF-05          |
| TC-TASK-008  | Actualizar tarea (PUT)                             | RF-006                  |
| TC-TASK-009  | RAW → PENDING                                      | RF-007                  |
| TC-TASK-010  | PENDING → IN_PROGRESS                              | RF-007                  |
| TC-TASK-011  | IN_PROGRESS → COMPLETED                            | RF-007, RF-014          |
| TC-TASK-012  | Transición inválida: COMPLETED → IN_PROGRESS → 409 | RF-007                  |
| TC-TASK-013  | Cuarto No Negociable → 409                         | RF-004, RNF-04          |
| TC-TASK-014  | Eliminar tarea                                     | RF-008                  |
| TC-TASK-015  | Actualizar tarea COMPLETED → 409                   | RF-006                  |
| TC-TASK-016  | Transición inválida: PENDING → COMPLETED → 409     | RF-007                  |
| TC-TASK-017  | Obtener tarea inexistente → 404                    | RF-005                  |
| TC-TASK-018  | GET /tasks?status=RAW — DEFERRED excluido; clones con `parentTaskId` | RF-020, RF-005 |
| TC-TASK-019  | PATCH status DEFERRED directo → 409                | RF-007, RF-020          |
| TC-TASK-020  | Transición PAUSED → COMPLETED → 200 OK *(v1.3)*   | RF-007, RF-023          |

### Módulo PLANNING

| TC ID        | Título (resumen)                                      | Requisitos validados     |
|--------------|-------------------------------------------------------|--------------------------|
| TC-PLAN-001  | Asignar tarea a semana (primera vez)                  | RF-009                   |
| TC-PLAN-002  | Inmutabilidad planningWeek → 409                      | RF-009                   |
| TC-PLAN-003  | RAW promovida a PENDING al asignar semana             | RF-009, RF-007           |
| TC-PLAN-004  | targetDate fuera de semana → 400                      | RF-009, RNF-04           |
| TC-PLAN-005  | Contenedor semanal con tareas planificadas            | RF-009                   |
| TC-PLAN-006  | Contenedor semanal vacío                              | RF-009                   |
| TC-PLAN-007  | Smart Pick respeta capacidad diaria                   | RF-010                   |
| TC-PLAN-008  | GET /planning/overdue con tareas rezagadas            | RF-019                   |
| TC-PLAN-009  | GET /planning/overdue vacío (sin rezagadas)           | RF-019                   |
| TC-PLAN-010  | GET /planning/overdue aislamiento por usuario         | RF-019, RNF-05           |
| TC-PLAN-011  | Diferir tarea PENDING                                 | RF-020                   |
| TC-PLAN-012  | Diferir tarea IN_PROGRESS                             | RF-020                   |
| TC-PLAN-013  | Diferir tarea PAUSED                                  | RF-020                   |
| TC-PLAN-014  | Diferir tarea no rezagada (de semana actual) → 409    | RF-020                   |
| TC-PLAN-015  | Diferir tarea COMPLETED → 409                         | RF-020, RF-007           |
| TC-PLAN-016  | Diferir tarea de otro usuario → 404                   | RF-020, RNF-05           |
| TC-PLAN-017  | Verificar original DEFERRED en BD tras defer          | RF-020                   |
| TC-PLAN-018  | Verificar clon RAW en BD tras defer                   | RF-020                   |
| TC-PLAN-019  | Verificar `parentTaskId` en clon (cadena de diferidos)| RF-020                   |
| TC-PLAN-020  | Atomicidad: si falla clon, original no cambia de estado | RF-020, RNF-07         |
| TC-PLAN-021  | Clon aparece en GET /tasks?status=RAW                 | RF-020, RF-005           |
| TC-PLAN-022  | Original no aparece en GET /planning/overdue          | RF-019, RF-020           |
| TC-PLAN-023  | Diferimiento de segundo nivel (cadena multi-nivel)    | RF-020                   |
| TC-PLAN-024  | Smart Pick incluye IN_PROGRESS/PAUSED sin restricción fecha *(v1.3)* | RF-010, RF-024 |

### Módulo FOCUS

| TC ID          | Título (resumen)                              | Requisitos validados    |
|----------------|-----------------------------------------------|-------------------------|
| TC-FOCUS-001   | Iniciar sesión en tarea PENDING               | RF-011                  |
| TC-FOCUS-002   | Iniciar en tarea COMPLETED → 409              | RF-011                  |
| TC-FOCUS-003   | Segunda sesión simultánea → 409               | RF-011                  |
| TC-FOCUS-004   | Pausar sesión activa                          | RF-011                  |
| TC-FOCUS-005   | Pausar sesión ya pausada → 409                | RF-011                  |
| TC-FOCUS-006   | Reanudar sesión pausada                       | RF-011                  |
| TC-FOCUS-007   | Stop válido — verifica task_log en BD         | RF-011, RF-012          |
| TC-FOCUS-008   | cognitiveLoad fuera de rango → 400            | RF-012, RNF-04          |
| TC-FOCUS-009   | Tarea pasa a IN_PROGRESS tras stop            | RF-011, RF-007          |
| TC-FOCUS-010   | Consultar sesión sin sesión activa → 204 *(corregido v1.3)* | RF-011, RNF-09 |
| TC-FOCUS-011   | Abandon → 204; sin TaskLog; tarea PAUSED *(v1.3)*   | RF-011, RF-021          |
| TC-FOCUS-012   | Pause persiste elapsed + PAUSED en PostgreSQL *(v1.3)* | RF-022, RNF-08       |
| TC-FOCUS-013   | Start carga accumulatedSeconds de sesión anterior *(v1.3)* | RF-011, RF-022    |

### Módulo GAMIFICATION

| TC ID          | Título (resumen)                                | Requisitos validados    |
|----------------|-------------------------------------------------|-------------------------|
| TC-GAMIF-001   | Summary usuario nuevo (nivel 1, XP 0, streak 0) | RF-014, RF-015, RF-016 |
| TC-GAMIF-002   | XP tarea normal (+10)                           | RF-014                  |
| TC-GAMIF-003   | XP multiplicador NN (+20)                       | RF-014                  |
| TC-GAMIF-004   | Streak incrementa al completar tarea            | RF-016                  |
| TC-GAMIF-005   | Evento TASK_COMPLETED en gamification_events    | RF-014                  |
| TC-GAMIF-006   | Level Up al superar umbral de XP                | RF-015                  |

### Módulo ANALYTICS

| TC ID          | Título (resumen)                              | Requisitos validados    |
|----------------|-----------------------------------------------|-------------------------|
| TC-ANLT-001    | Summary de productividad con datos            | RF-017                  |
| TC-ANLT-002    | Summary sin datos (usuario nuevo)             | RF-017                  |
| TC-ANLT-003    | Weekly Intention con tareas planificadas      | RF-018                  |
| TC-ANLT-004    | Flow Index con task_logs existentes           | RF-017                  |

### Módulo SECURITY

| TC ID        | Título (resumen)                              | Requisitos validados    |
|--------------|-----------------------------------------------|-------------------------|
| TC-SEC-001   | Endpoint protegido sin token → 401            | RF-002, RNF-05          |
| TC-SEC-002   | Token con firma alterada → 401                | RF-002, RNF-05          |
| TC-SEC-003   | Aislamiento de datos entre usuarios → 404     | RNF-05                  |
| TC-SEC-004   | Health check accesible sin token → 200        | RNF-06                  |

### Módulo E2E

| TC ID        | Título (resumen)                                    | Requisitos validados                                             |
|--------------|-----------------------------------------------------|------------------------------------------------------------------|
| TC-E2E-001   | Flujo completo de productividad diaria              | RF-003, RF-007, RF-009, RF-010, RF-014, RF-016, RF-018           |
| TC-E2E-002   | Flujo Focus Timer completo                          | RF-004, RF-011, RF-012, RF-014, RF-017                           |
| TC-E2E-003   | Flujo completo defer — lista rezagadas → defer → clon en Inbox | RF-019, RF-020, RF-007, RF-005, RNF-07              |

---

## 6. Análisis de cobertura

### 6.1 Cobertura por requisito funcional

| Req.   | TCs totales | TCs P1 | Estado de cobertura            |
|--------|-------------|--------|--------------------------------|
| RF-001 | 5           | 5      | ✅ Cubierto                    |
| RF-002 | 8           | 8      | ✅ Cubierto                    |
| RF-003 | 4           | 3      | ✅ Cubierto                    |
| RF-004 | 3           | 2      | ✅ Cubierto                    |
| RF-005 | 4           | 4      | ✅ Cubierto                    |
| RF-006 | 2           | 0      | ⚠️ Solo P2 — ver GAP-001       |
| RF-007 | 8           | 6      | ✅ Cubierto                    |
| RF-008 | 1           | 0      | ⚠️ Solo P2 — ver GAP-001       |
| RF-009 | 7           | 1      | ✅ Cubierto (E2E P1)           |
| RF-010 | 3           | 1      | ✅ Cubierto (E2E P1)           |
| RF-011 | 12          | 0      | ⚠️ Solo P2 (por diseño QC-BE-001) |
| RF-012 | 3           | 0      | ⚠️ Solo P2 (por diseño QC-BE-001) |
| RF-013 | 1           | 0      | ⚠️ Parcial — auto-pause verificado (TC-FOCUS-012 P2); Smart-Nudge STOMP fuera alcance — ver GAP-002 |
| RF-014 | 6           | 1      | ✅ Cubierto (E2E P1)           |
| RF-015 | 1           | 0      | ⚠️ Solo P3 — ver GAP-003       |
| RF-016 | 2           | 1      | ✅ Cubierto (E2E P1)           |
| RF-017 | 4           | 0      | ⚠️ Solo P2/P3 — ver GAP-004    |
| RF-018 | 2           | 1      | ✅ Cubierto (E2E P1)           |
| RF-019 | 5           | 5      | ✅ Cubierto                    |
| RF-020 | 14          | 10     | ✅ Cubierto                    |
| RF-021 | 1           | 0      | ⚠️ Solo P2 (S13, por diseño)  |
| RF-022 | 2           | 0      | ⚠️ Solo P2 (S13, por diseño)  |
| RF-023 | 1           | 0      | ⚠️ Solo P2 (S13, por diseño)  |
| RF-024 | 1           | 0      | ⚠️ Solo P2 (S13, por diseño)  |

**Resumen RF**: 13 de 24 requisitos tienen cobertura P1 directa. 10 tienen cobertura solo P2/P3. 1 con cobertura parcial (RF-013: auto-pause @Transactional verificado, Smart-Nudge STOMP pendiente). 0 sin cobertura.

### 6.2 Cobertura por requisito no funcional

| Req.   | TCs totales | Estado de cobertura                               |
|--------|-------------|---------------------------------------------------|
| RNF-01 | 1           | ✅ Cubierto (validación `responseTime` Bruno)     |
| RNF-02 | 85 (todos)  | ✅ Implícito en toda la suite                     |
| RNF-03 | 1 manual    | ⚠️ Smoke test manual (sin .bru automatizado)     |
| RNF-04 | 6           | ✅ Cubierto                                       |
| RNF-05 | 6           | ✅ Cubierto (incluye TCs de overdue isolation)    |
| RNF-06 | 1           | ✅ Cubierto (TC-SEC-004 P1)                       |
| RNF-07 | 2           | ✅ Cubierto (TC-PLAN-020 + TC-E2E-003)            |
| RNF-08 | 1           | ⚠️ Solo P2 — TC-FOCUS-012 (S13)                  |
| RNF-09 | 1           | ⚠️ Solo P2 — TC-FOCUS-010 corregido (S13)        |

### 6.3 Resumen global de cobertura

```
Total requisitos RF:          24
  Con cobertura P1:           13  (54%)
  Solo P2–P3:                 10  (42%)
  Parcial:                     1   (4%)  — RF-013 (auto-pause cubierto; Smart-Nudge STOMP fuera alcance)
  Sin cobertura:               0   (0%)

Total requisitos RNF:          9
  Con cobertura explícita:     8  (89%)
  Implícita en todos los TC:   1  (11%)
  Sin cobertura:               0   (0%)

Total casos de prueba:        85
  Prioridad P1:               32  (38%)
  Prioridad P2:               46  (54%)
  Prioridad P3:                7   (8%)
```

---

## 7. Requisitos sin cobertura / gaps identificados

### GAP-001 — RF-006 y RF-008 sin TC P1

| Campo          | Detalle |
|----------------|---------|
| **Requisitos** | RF-006 (actualizar tarea; inmutabilidad COMPLETED) y RF-008 (eliminar tarea) |
| **Gap**        | TC-TASK-008, TC-TASK-014 y TC-TASK-015 son P2; ningún TC P1 cubre estas operaciones |
| **Riesgo**     | Bajo — son operaciones simples sobre datos propios, sin efectos secundarios en otros módulos |
| **Acción**     | Elevar a P1 si el stakeholder considera crítica la inmutabilidad de COMPLETED (ya verificada como regla de negocio en RF-007) |

---

### GAP-002 — RF-013 (Smart-Nudge WebSocket) — cobertura parcial desde S13

| Campo          | Detalle |
|----------------|---------|
| **Requisito**  | RF-013 — Smart-Nudge a 10 min y auto-pausa a 12 min |
| **Gap original** | 0 TCs en la colección Bruno; la naturaleza asíncrona/temporal y la dependencia de WebSocket STOMP lo excluían del alcance declarado en QC-BE-001 §3.2 |
| **Mitigación parcial (S13)** | TC-FOCUS-012 verifica que `POST /focus/pause` persiste `status=PAUSED` + `focus_elapsed_seconds` en PostgreSQL dentro de una sola transacción (`@Transactional`), validando la atomicidad del auto-pause. Umbrales reducidos a 180s/240s para pruebas manuales. |
| **Gap residual** | El Smart-Nudge STOMP (envío del mensaje al canal `/user/queue/focus` a los 600s) sigue sin cobertura automatizada en Bruno |
| **Riesgo**     | Bajo-Medio — la parte de persistencia está cubierta; queda pendiente la entrega del mensaje WebSocket en sí |
| **Acción**     | Implementar test de integración de WebSocket con `MockitoMockWebServer` o prueba manual documentada; crear TC-FOCUS-WS-001 en suite separada |

---

### GAP-003 — RF-015 (Progresión de nivel) sin TC P1

| Campo          | Detalle |
|----------------|---------|
| **Requisito**  | RF-015 — Level-up basado en XP |
| **Gap**        | TC-GAMIF-006 es P3; requiere acumular XP artificialmente para alcanzar el umbral |
| **Riesgo**     | Bajo — la lógica es determinista y simple |
| **Acción**     | En Bruno: completar tareas en loop hasta alcanzar el umbral, o insertar XP directamente vía endpoint de administración `dev` |

---

### GAP-004 — RF-017 (Analytics Summary + Flow Index) sin TC P1

| Campo          | Detalle |
|----------------|---------|
| **Requisito**  | RF-017 — `ProductivitySummaryResponse` y `FlowIndexResponse` |
| **Gap**        | TC-ANLT-001, TC-ANLT-002 y TC-ANLT-004 son P3 por diseño (módulo informativo, no bloquea operación principal) |
| **Riesgo**     | Bajo — los datos de analytics son derivados de otras operaciones ya cubiertas |
| **Acción**     | Elevar a P2 si el stakeholder considera el dashboard crítico en la demo del producto |

---

### GAP-005 — RNF-03 (Swagger UI) sin automatización Bruno

| Campo          | Detalle |
|----------------|---------|
| **Requisito**  | RNF-03 — OpenAPI disponible en `/swagger-ui.html` |
| **Gap**        | Solo hay un smoke test manual definido |
| **Riesgo**     | Bajo |
| **Acción**     | Añadir `TC-SWAGGER-001`: `GET /swagger-ui.html` → 200 y `GET /v3/api-docs` → 200 con `content-type: application/json` |

---

### GAP-006 — Datos de prueba para rezagadas requieren SQL directo

| Campo          | Detalle |
|----------------|---------|
| **Requisito**  | RF-019, RF-020 |
| **Gap**        | La API no permite crear tareas con `planningWeek` en el pasado. TC-PLAN-008 a TC-PLAN-023 y TC-E2E-003 requieren insertar datos directamente en PostgreSQL (ver Apéndice C de QC-BE-002) |
| **Riesgo**     | Bajo operacionalmente; implica acceso a BD de pruebas |
| **Acción**     | Documentado en QC-BE-002 Apéndice C. Considerar endpoint `POST /dev/tasks/seed-overdue` en perfil Spring `test` para eliminar dependencia de acceso directo a BD |

---

## 8. Trazabilidad Sprint → Requisito → TC

### Sprint S1 — Autenticación JWT

| Requisito | TCs de regresión                                                                  |
|-----------|-----------------------------------------------------------------------------------|
| RF-001    | TC-AUTH-001, TC-AUTH-002, TC-AUTH-003, TC-AUTH-004, TC-AUTH-005                   |
| RF-002    | TC-AUTH-006, TC-AUTH-007, TC-AUTH-008, TC-AUTH-009, TC-AUTH-010, TC-AUTH-011      |
| RNF-05    | TC-SEC-001, TC-SEC-002, TC-SEC-003                                                |
| RNF-06    | TC-SEC-004                                                                        |

**TCs obligatorios S1**: 15

---

### Sprint S4 — Gestión de Tareas

| Requisito | TCs de regresión                                                                  |
|-----------|-----------------------------------------------------------------------------------|
| RF-003    | TC-TASK-001, TC-TASK-002, TC-TASK-003                                             |
| RF-004    | TC-TASK-004, TC-TASK-013                                                          |
| RF-005    | TC-TASK-005, TC-TASK-006, TC-TASK-007, TC-TASK-017                                |
| RF-006    | TC-TASK-008, TC-TASK-015                                                          |
| RF-007    | TC-TASK-009, TC-TASK-010, TC-TASK-011, TC-TASK-012, TC-TASK-016                   |
| RF-008    | TC-TASK-014                                                                       |
| RNF-01    | TC-TASK-001 _(verificar `responseTime < 150`)_                                    |
| RNF-04    | TC-TASK-003, TC-TASK-013                                                          |

**TCs nuevos S4**: 17 | + regresión S1 (15) = **32 en ejecución**

---

### Sprint S5 — Planificación Semanal

| Requisito | TCs de regresión                                                                  |
|-----------|-----------------------------------------------------------------------------------|
| RF-009    | TC-PLAN-001, TC-PLAN-002, TC-PLAN-003, TC-PLAN-004, TC-PLAN-005, TC-PLAN-006      |
| RF-010    | TC-PLAN-007                                                                       |
| RNF-04    | TC-PLAN-004                                                                       |

**TCs nuevos S5**: 7 | + regresión S4 (17) = **24 en ejecución**

---

### Sprint S6 — Temporizador de Enfoque

| Requisito | TCs de regresión                                                                              |
|-----------|-----------------------------------------------------------------------------------------------|
| RF-011    | TC-FOCUS-001, TC-FOCUS-002, TC-FOCUS-003, TC-FOCUS-004, TC-FOCUS-005, TC-FOCUS-006, TC-FOCUS-007, TC-FOCUS-009, TC-FOCUS-010 |
| RF-012    | TC-FOCUS-007, TC-FOCUS-008                                                                    |
| RNF-04    | TC-FOCUS-008                                                                                  |

**TCs nuevos S6**: 10 | + regresión S5 (7) = **17 en ejecución**

---

### Sprint S7 — Gamificación

| Requisito | TCs de regresión                                                                  |
|-----------|-----------------------------------------------------------------------------------|
| RF-014    | TC-GAMIF-001, TC-GAMIF-002, TC-GAMIF-003, TC-GAMIF-005                            |
| RF-015    | TC-GAMIF-006                                                                      |
| RF-016    | TC-GAMIF-004                                                                      |

**TCs nuevos S7**: 6 | + regresión S6 (10) = **16 en ejecución**

---

### Sprint S8 — Analytics y OpenAPI

| Requisito | TCs de regresión                                                                  |
|-----------|-----------------------------------------------------------------------------------|
| RF-017    | TC-ANLT-001, TC-ANLT-002, TC-ANLT-004                                             |
| RF-018    | TC-ANLT-003                                                                       |
| RNF-03    | Smoke test manual Swagger UI (`GET /swagger-ui.html` → 200)                       |
| E2E       | TC-E2E-001, TC-E2E-002                                                            |

**TCs nuevos S8**: 6 | + regresión S7 (6) = **12 en ejecución** + E2E (2) = **14 en ejecución**

---

### Sprint S11 — Tareas Rezagadas (Overdue)

| Requisito | TCs nuevos                                                                                     |
|-----------|------------------------------------------------------------------------------------------------|
| RF-019    | TC-PLAN-008, TC-PLAN-009, TC-PLAN-010                                                          |
| RF-020    | TC-TASK-018, TC-TASK-019, TC-PLAN-011, TC-PLAN-012, TC-PLAN-013, TC-PLAN-014, TC-PLAN-015, TC-PLAN-016, TC-PLAN-017, TC-PLAN-018, TC-PLAN-019, TC-PLAN-020, TC-PLAN-021, TC-PLAN-022, TC-PLAN-023 |
| RF-007    | TC-TASK-019 _(verifica que DEFERRED no está en VALID_TRANSITIONS)_                             |
| RNF-05    | TC-PLAN-010, TC-PLAN-016                                                                       |
| RNF-07    | TC-PLAN-020                                                                                    |
| E2E       | TC-E2E-003                                                                                     |

**TCs nuevos S11**: 19 | + regresión S8 (14) = **33 en ejecución**

> **Nota**: TC-TASK-018 y TC-TASK-019 se incorporaron como extensión del módulo TASKS; deben ejecutarse en regresión de S4 en adelante.

---

### Sprint S13 — Focus Timer completo

| Requisito | TCs nuevos / corregidos                                                                      |
|-----------|----------------------------------------------------------------------------------------------|
| RF-021    | TC-FOCUS-011 (abandon)                                                                       |
| RF-022    | TC-FOCUS-012 (elapsed persistencia), TC-FOCUS-013 (accumulated seconds)                     |
| RF-023    | TC-TASK-020 (PAUSED→COMPLETED)                                                               |
| RF-024    | TC-PLAN-024 (Smart Pick PAUSED/IN_PROGRESS)                                                  |
| RNF-08    | TC-FOCUS-012 _(también cubre RNF-08)_                                                        |
| RNF-09    | TC-FOCUS-010 _(corrección: 204 en lugar de 404)_                                             |

**TCs nuevos S13**: 5 (TC-FOCUS-011/012/013, TC-TASK-020, TC-PLAN-024) + 1 corrección (TC-FOCUS-010) | + regresión S11 (34) = **39 en ejecución**

> **Nota**: TC-TASK-020 debe incluirse en regresión de S4 en adelante (máquina de estados de tareas).

---

### Resumen de esfuerzo de pruebas por sprint

| Sprint | TCs nuevos    | TCs regresión (sprint anterior) | Total ejecución |
|--------|---------------|---------------------------------|-----------------|
| S1     | 15            | 0                               | 15              |
| S4     | 17            | 15                              | 32              |
| S5     | 7             | 17                              | 24              |
| S6     | 10            | 7                               | 17              |
| S7     | 6             | 10                              | 16              |
| S8     | 6 + 2 E2E     | 6                               | 14              |
| S11    | 19 + 1 E2E    | 14                              | 34              |
| S13    | 5             | 34                              | 39              |

> **Nota**: En entrega final (S13) se recomienda ejecutar la suite completa de **85 TCs**.

---

*Documento QC-BE-003 v1.3 — Actualizado para Sprint S13 (Focus Timer completo). Agrega RF-021/022/023/024, RNF-08/09, 5 nuevos TCs (TC-FOCUS-011/012/013, TC-TASK-020, TC-PLAN-024), corrección TC-FOCUS-010 (204). GAP-002 parcialmente mitigado. Total 85 TCs, 24 RF, 9 RNF. Ver QC-BE-001 v1.4 para el plan de pruebas y QC-BE-002 v1.2 para los pasos detallados.*