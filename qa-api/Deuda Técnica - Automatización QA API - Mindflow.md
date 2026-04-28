# Deuda Técnica — Automatización QA API · MindFlow

**Fecha:** Abril 2026
**Autor:** José Luis Negrete
**Rama base:** `fix/qa-api-adjustments`
**Referencia:** QC-BE-002 Especificación de Casos de Prueba - MindFlow API v1.3
**Cobertura actual:** 41 escenarios / 98 TCs (~38 %)

---

## 1. Resumen ejecutivo

La migración BDD (Sprint QA-1) produjo 6 archivos `.feature` con 41 escenarios que cubren AUTH (11/11, 100 %), TASKS (15/20, 75 %), FOCUS (9/13, 69 %), CATEGORIES (2/2, 100 %) y SECURITY transversal (2/4, 50 %). Los módulos PLANNING (26 TCs), GAMIFICATION (6 TCs), GAMIFICATION-PENALTIES (6 TCs), ANALYTICS (9 TCs) y E2E (3 TCs) no tienen ninguna cobertura automatizada.

Adicionalmente, tres escenarios de `tasks_status.feature` y uno de `tasks_crud.feature` no llevan etiqueta `@TC`, y un escenario en `tasks_crud.feature` usa el tag obsoleto `@TC-TASKS-017` que debe actualizarse a `@TC-TASK-016` conforme a la renumeración de QC-BE-002 v1.3.

---

## 2. Inventario de gaps por módulo

### 2.1 Módulos sin cobertura

| Módulo | TCs en spec | TCs cubiertos | % | Feature file |
|--------|------------|---------------|---|--------------|
| PLANNING | 26 | 0 | 0 % | No existe |
| GAMIFICATION | 6 | 0 | 0 % | No existe |
| GAMIFICATION-PENALTIES | 6 | 0 | 0 % | No existe |
| ANALYTICS | 9 | 0 | 0 % | No existe |
| E2E | 3 | 0 | 0 % | No existe |

### 2.2 Módulos con cobertura completa

#### AUTH (`auth.feature` — 11/11 TCs ✅ Completo)

TC-AUTH-003 (username duplicado) y TC-AUTH-010 (token JWT expirado) fueron implementados en Sprint QA-1. El módulo no requiere escenarios nuevos.

| Gap de profundidad | Campo sin verificar |
|--------------------|---------------------|
| TC-AUTH-001 Registro exitoso | `userId`, `email`, `username` en body |
| TC-AUTH-006 Login exitoso | `expiresIn`, tipo de token |

#### CATEGORIES (`categories.feature` — 2/2 escenarios ✅ Completo)

Los 2 escenarios (listar con y sin token) están implementados y cubren el único endpoint del módulo (`GET /api/v1/categories`).

#### TASKS SECURITY (`tasks_security.feature` — 4/4 escenarios ✅ Completo)

Cobertura completa: leer/actualizar/eliminar tarea ajena → 404 y listar sin token → 401.

### 2.3 Módulos con cobertura parcial

#### TASKS CRUD (`tasks_crud.feature` — 9/12 TCs)

| TC | Descripción | Estado | Gap |
|----|-------------|--------|-----|
| TC-TASK-001 | Quick-In con solo título | ✅ | No valida `isNonNegotiable`, `createdAt` |
| TC-TASK-002 | Quick-In con rawData | ❌ | Sin escenario |
| TC-TASK-003 | Quick-In sin título → 400 | ✅ | Solo HTTP 400 |
| TC-TASK-004 | Crear tarea completa → status inicial PENDING | ✅ | No verifica `status=PENDING` explícitamente |
| TC-TASK-005 | Listar tareas del usuario autenticado | ✅ | Solo comprueba lista no vacía |
| TC-TASK-006 | Obtener tarea por ID | ✅ | Solo comprueba `taskId` |
| TC-TASK-007 | Obtener tarea de otro usuario → 404 | ✅ | En `tasks_security.feature` |
| TC-TASK-008 | Actualizar tarea existente | ✅ | — |
| TC-TASK-013 | Eliminar tarea existente | ✅ | Sin etiqueta `@TC` en feature |
| TC-TASK-014 | Actualizar tarea COMPLETED → 409 | ❌ | Sin escenario (requiere `PUT /tasks/{id}` sobre tarea COMPLETED) |
| TC-TASK-016 | Obtener tarea inexistente → 404 | ✅ | Etiquetado como `@TC-TASKS-017` — tag obsoleto |
| TC-TASK-017 | Listar tareas filtrando por `status=RAW` | ❌ | Sin escenario |

#### TASKS STATUS (`tasks_status.feature` — 6/9 TCs)

| TC | Descripción | Estado | Gap |
|----|-------------|--------|-----|
| TC-TASK-009 | RAW → PENDING | ✅ | — |
| TC-TASK-010 | PENDING → IN_PROGRESS | ✅ | — |
| TC-TASK-011 | IN_PROGRESS → COMPLETED | ✅ | — |
| TC-TASK-012 | COMPLETED → IN_PROGRESS → 409 | ✅ | — |
| TC-TASK-015 | PENDING → COMPLETED directo → 409 | ✅ | Sin etiqueta `@TC` en feature |
| TC-TASK-018 | Transición manual a DEFERRED → 409 | ✅ | Sin etiqueta `@TC` en feature |
| TC-TASK-014 | Actualizar tarea COMPLETED → 409 (PUT) | ❌ | Pertenece a CRUD; requiere `PUT /tasks/{id}` |
| TC-TASK-019 | PAUSED → COMPLETED | ❌ | Requiere flujo focus previo (`POST /focus/pause`) |
| TC-TASK-020 | Completar sin `targetDate` → `targetDate=today` | ❌ | Requiere verificación en BD |

#### FOCUS (`focus.feature` — 9/13 TCs)

| TC | Descripción | Estado | Gap |
|----|-------------|--------|-----|
| TC-FOCUS-001 | Iniciar sesión en tarea PENDING | ✅ | No verifica `taskId`, `startedAt`, `elapsedSeconds` en body |
| TC-FOCUS-002 | Iniciar en tarea COMPLETED → 409 | ❌ | Sin escenario |
| TC-FOCUS-003 | Segunda sesión simultánea → 409 | ✅ | — |
| TC-FOCUS-004 | Pausar sesión activa | ✅ | No verifica `elapsedSeconds` en body |
| TC-FOCUS-005 | Pausar sesión ya pausada → 409 | ❌ | Sin escenario |
| TC-FOCUS-006 | Reanudar sesión pausada | ✅ | No verifica `status: ACTIVE` en body |
| TC-FOCUS-007 | Stop con esfuerzo válido | ✅ | No verifica `task_log` creado en BD |
| TC-FOCUS-008 | Stop con cognitiveLoad fuera de rango → 400 | ✅ | — |
| TC-FOCUS-009 | Tarea queda IN_PROGRESS tras stop | ✅ | Combinado con TC-FOCUS-007 en el mismo escenario |
| TC-FOCUS-010 | Consultar sesión sin sesión activa → 204 | ✅ | — |
| TC-FOCUS-011 | Abandon → 204, sin TaskLog | ✅ | No verifica que tarea queda en PAUSED |
| TC-FOCUS-012 | Pause persiste `focus_elapsed_seconds` en BD | ❌ | Requiere verificación SQL |
| TC-FOCUS-013 | Start carga accumulated seconds de sesión anterior | ❌ | Requiere verificar `elapsedSeconds > 0` en body |

> **Extra implementado:** `focus.feature` incluye escenarios de heartbeat (`POST /focus/heartbeat`) y consultar sesión activa (`GET /focus/session → 200`) que no corresponden a TCs de QC-BE-002 pero son útiles como regresión. No cuentan para la cobertura formal.

#### SECURITY Transversal (`tasks_security.feature` — 2/4 TCs)

| TC | Descripción | Estado | Gap |
|----|-------------|--------|-----|
| TC-SEC-001 | Sin token → 401 | ✅ | Cubierto implícitamente en múltiples features |
| TC-SEC-002 | Token con firma alterada → 401 | ❌ | Sin escenario específico |
| TC-SEC-003 | Acceso cruzado a recurso de otro usuario → 404 | ✅ | En `tasks_security.feature` |
| TC-SEC-004 | Health check sin token → 200 | ❌ | Sin escenario |

---

## 3. Gaps de profundidad de aserción (escenarios existentes)

Los siguientes escenarios pasan la validación HTTP pero no verifican el cuerpo de respuesta con suficiente granularidad:

| Feature | Escenario | Campo sin verificar |
|---------|-----------|---------------------|
| `auth.feature` | Registro exitoso | `userId`, `email`, `username` en body |
| `auth.feature` | Login exitoso | `expiresIn`, tipo de token |
| `tasks_crud.feature` | Crear tarea completa | `status=PENDING` no verificado explícitamente |
| `tasks_crud.feature` | Listar tareas | Estructura de cada elemento del array |
| `tasks_crud.feature` | Obtener tarea por ID | `title`, `status`, `createdAt` |
| `tasks_status.feature` | IN_PROGRESS → COMPLETED | `completedAt` en body |
| `focus.feature` | Iniciar sesión | `taskId`, `startedAt`, `elapsedSeconds`, `status` |
| `focus.feature` | Pausar / Reanudar | `elapsedSeconds`, `status` en body |
| `focus.feature` | Consultar sesión activa | `taskId`, `status`, `elapsedSeconds` |
| `focus.feature` | Abandon | Verificar `GET /tasks/{id}` → `status=PAUSED` |

**Deuda de etiquetas @TC:** Los escenarios `TC-TASK-013` (Eliminar), `TC-TASK-015` (PENDING→COMPLETED) y `TC-TASK-018` (DEFERRED) en los features no tienen etiqueta `@TC`. El escenario `@TC-TASKS-017` en `tasks_crud.feature` usa el ID obsoleto — debe corregirse a `@TC-TASK-016`.

---

## 4. Backlog priorizado

### ✅ Completado en Sprint QA-1

| ID | Acción | Estado |
|----|--------|--------|
| ~~DT-QA-003~~ | TC-AUTH-003 (username duplicado) en `auth.feature` | ✅ Implementado |
| ~~DT-QA-004~~ | TC-AUTH-010 (token JWT expirado → 401) en `auth.feature` | ✅ Implementado |

### Prioridad 1 — Cobertura crítica (Sprint QA-2)

| ID | Acción | Esfuerzo |
|----|--------|----------|
| DT-QA-001 | Crear `planning.feature` (TC-PLAN-001…026: asignación semanal, contenedor semanal, overdue, defer PENDING/IN_PROGRESS/PAUSED, Smart Pick orden, límite NN) + `PlanningSteps.java` | 5–6 h |
| DT-QA-002 | Corregir etiquetas `@TC` obsoletas: `@TC-TASKS-017` → `@TC-TASK-016`; añadir `@TC-TASK-013`, `@TC-TASK-015`, `@TC-TASK-018` a escenarios sin tag | 30 min |
| DT-QA-005 | Añadir escenario TC-FOCUS-002 (iniciar sesión en tarea COMPLETED → 409) | 20 min |
| DT-QA-006 | Añadir escenario TC-FOCUS-005 (pausar sesión ya pausada → 409) | 20 min |
| DT-QA-007 | Añadir escenario TC-TASK-019 (PAUSED → COMPLETED; requiere `POST /focus/pause` para dejar tarea PAUSED) | 30 min |
| DT-QA-008 | Añadir escenario TC-TASK-014 (PUT a tarea COMPLETED → 409, inmutabilidad) en `tasks_crud.feature` | 20 min |

### Prioridad 2 — Cobertura funcional (Sprint QA-3)

| ID | Acción | Esfuerzo |
|----|--------|----------|
| DT-QA-009 | Crear `gamification.feature` (TC-GAMIF-001…006: summary, XP, multiplicador NN, streak, LEVEL_UP) + `GamificationSteps.java` | 3–4 h |
| DT-QA-010 | Crear `gamification_penalties.feature` (TC-GAMIF-007…012: streak penalty -10 XP, floor XP=0, LEVEL_DOWN, nivel mínimo=1, recentEvents) + steps | 2 h |
| DT-QA-011 | Crear `analytics.feature` (TC-ANLT-001…004 + TC-ANALYTICS-001…005: summary, weekly, flow-index, categories bucket null, sessions) + `AnalyticsSteps.java` | 2–3 h |
| DT-QA-012 | Añadir escenario TC-TASK-017 (`GET /tasks?status=RAW` no incluye DEFERRED) | 30 min |
| DT-QA-013 | Añadir escenario TC-TASK-002 (Quick-In con rawData) | 20 min |
| DT-QA-014 | Añadir escenario TC-FOCUS-013 (Start reanuda tarea con `focus_elapsed_seconds > 0`; verificar `elapsedSeconds > 0` en body) | 30 min |
| DT-QA-015 | Añadir escenarios TC-SEC-002 (token firma alterada → 401) y TC-SEC-004 (health check sin token → 200) | 30 min |

### Prioridad 3 — Calidad de aserciones (Sprint QA-4)

| ID | Acción | Esfuerzo |
|----|--------|----------|
| DT-QA-016 | Enriquecer `auth.feature`: verificar `userId`, `email`, `username` en registro exitoso | 1 h |
| DT-QA-017 | Enriquecer `focus.feature`: verificar `taskId`, `status`, `startedAt`, `elapsedSeconds` en inicio; `status` en pause/resume; tarea PAUSED tras abandon | 1 h |
| DT-QA-018 | Enriquecer `tasks_crud.feature`: verificar `status=PENDING` en crear completa; `title`, `status`, `createdAt` en obtener por ID | 1 h |
| DT-QA-019 | Enriquecer `tasks_status.feature`: verificar `completedAt` en transición a COMPLETED | 30 min |
| DT-QA-020 | Añadir `Scenario Outline` en `auth.feature` para variantes de email/contraseña inválidos | 1 h |

### Prioridad 4 — Cobertura E2E y regresión (Sprint QA-5)

| ID | Acción | Esfuerzo |
|----|--------|----------|
| DT-QA-021 | Crear `e2e.feature` (TC-E2E-001…003: ciclo productividad diaria, focus timer completo, diferimiento de tarea rezagada) | 3 h |
| DT-QA-022 | Añadir escenario TC-TASK-020 (completar sin `targetDate` → `targetDate=today`; requiere verificación BD con `ScenarioContext`) | 1 h |
| DT-QA-023 | Añadir escenario TC-FOCUS-012 (pause persiste `focus_elapsed_seconds` en BD; requiere helper JDBC o SQL assertion) | 1 h |
| DT-QA-024 | Integración CI: ejecutar `mvn test` en pipeline GitHub Actions con perfil `qa-local` | 2 h |

---

## 5. Criterio de salida (Definition of Done para deuda QA)

- [ ] Cobertura global ≥ 80 % de los TCs del QC-BE-002 v1.3 (≥ 79 / 98 TCs)
- [ ] Todos los módulos con al menos un feature file (`planning`, `gamification`, `gamification_penalties`, `analytics`, `e2e`)
- [ ] Cada escenario valida al menos: código HTTP + campo discriminante del body
- [ ] Tags `@TC-XXXX-NNN` en todos los escenarios coinciden exactamente con IDs de QC-BE-002 v1.3
- [ ] Suite ejecuta en < 3 min en entorno local con DB de test aislada
- [ ] Sin escenarios en estado `@pending` o `@wip` en la rama `main`

---

## 6. Deuda técnica transversal (no funcional)

| ID | Descripción | Impacto |
|----|-------------|---------|
| DT-QA-T01 | No hay separación de datos de test: todos los escenarios usan la misma BD de desarrollo | Escenarios se contaminan entre ejecuciones; datos residuales de una sesión afectan la siguiente |
| DT-QA-T02 | `TaskHelper` y `AuthHelper` viven en `src/main/java` (workaround por classpath); debería resolverse con perfil Maven `test` | Ensucia el artefacto de producción con código de prueba |
| DT-QA-T03 | Sin ejecución paralela configurada (Cucumber `--threads`) | Aumentará tiempo de ejecución conforme crezca la suite |
| DT-QA-T04 | Sin reports Allure integrados en CI (solo local) | No hay trazabilidad de histórico de ejecuciones en pipeline |
| DT-QA-T05 | `.env.qa` existe en el repo pero no hay perfil `staging` activo en `Environment.java` | Imposible ejecutar la suite contra staging sin modificar código |
| DT-QA-T06 | TCs que requieren verificación de BD (TC-FOCUS-012, TC-TASK-020) no tienen helper JDBC en el framework actual | Fuerza validación manual o SQL externo; rompe la autocontención de la suite |

---

*Actualizado a partir del análisis de cobertura entre `qa-api/src/test/resources/features/` y QC-BE-002 v1.3 — Abril 2026.*
