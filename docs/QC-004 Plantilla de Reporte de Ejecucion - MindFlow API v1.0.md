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
| Total TCs planificados   | [COMPLETAR]  |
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
| AUTH          | 8    |       |      |      |      |        |
| TASKS         | 14   |       |      |      |      |        |
| PLANNING      | 7    |       |      |      |      |        |
| FOCUS         | 10   |       |      |      |      |        |
| GAMIFICATION  | 6    |       |      |      |      |        |
| ANALYTICS     | 4    |       |      |      |      |        |
| SECURITY      | 4    |       |      |      |      |        |
| E2E           | 2    |       |      |      |      |        |
| **TOTAL**     | **55** |     |      |      |      |        |

### 2.3 Resultado por prioridad

| Prioridad | Plan | PASS | FAIL | SKIP | Éxito% |
|-----------|------|------|------|------|--------|
| P1        | 28   |      |      |      |        |
| P2        | 18   |      |      |      |        |
| P3        | 7    |      |      |      |        |
| P4        | 2    |      |      |      |        |

### 2.4 Veredicto del ciclo

```
[ ] APROBADO     — Todos los P1 en PASS; FAILs P2–P4 documentados con workaround
[ ] CONDICIONAL  — ≤ 2 FAILs P1 con plan de corrección comprometido
[ ] RECHAZADO    — ≥ 3 FAILs P1 o cualquier fallo en TC-E2E-001
```

**Justificación**: [COMPLETAR si aplica]

---

## 3. Detalle de ejecución

### 3.1 Módulo AUTH

| TC ID       | Título resumido                    | Resultado | Tiempo (ms) | Observaciones |
|-------------|-----------------------------------|-----------|-------------|---------------|
| TC-AUTH-001 | Registro exitoso                  |           |             |               |
| TC-AUTH-002 | Email duplicado (409)             |           |             |               |
| TC-AUTH-003 | Email inválido (400)              |           |             |               |
| TC-AUTH-004 | Login exitoso                     |           |             |               |
| TC-AUTH-005 | Login contraseña incorrecta (401) |           |             |               |
| TC-AUTH-006 | Login usuario inexistente (401)   |           |             |               |
| TC-AUTH-007 | Token JWT expirado (401)          |           |             |               |
| TC-AUTH-008 | Request sin token (401)           |           |             |               |

### 3.2 Módulo TASKS

| TC ID         | Título resumido                         | Resultado | Tiempo (ms) | Observaciones |
|---------------|-----------------------------------------|-----------|-------------|---------------|
| TC-TASKS-001  | Quick-In solo título                    |           |             |               |
| TC-TASKS-002  | Quick-In sin título (400)               |           |             |               |
| TC-TASKS-003  | Crear tarea completa                    |           |             |               |
| TC-TASKS-004  | Listar tareas usuario                   |           |             |               |
| TC-TASKS-005  | Obtener tarea por ID                    |           |             |               |
| TC-TASKS-006  | Acceso cruzado entre usuarios (404)     |           |             |               |
| TC-TASKS-007  | Actualizar tarea (PUT)                  |           |             |               |
| TC-TASKS-008  | Actualizar tarea COMPLETED (409)        |           |             |               |
| TC-TASKS-009  | PENDING → IN_PROGRESS                   |           |             |               |
| TC-TASKS-010  | IN_PROGRESS → COMPLETED                 |           |             |               |
| TC-TASKS-011  | Transición inválida PENDING → COMPLETED |           |             |               |
| TC-TASKS-012  | Transición inválida desde COMPLETED     |           |             |               |
| TC-TASKS-013  | Eliminar tarea                          |           |             |               |
| TC-TASKS-014  | Obtener tarea inexistente (404)         |           |             |               |

### 3.3 Módulo PLANNING

| TC ID       | Título resumido                          | Resultado | Tiempo (ms) | Observaciones |
|-------------|------------------------------------------|-----------|-------------|---------------|
| TC-PLAN-001 | Asignar tarea a semana                   |           |             |               |
| TC-PLAN-002 | Inmutabilidad planningWeek (409)         |           |             |               |
| TC-PLAN-003 | Listar tareas de la semana               |           |             |               |
| TC-PLAN-004 | Smart Pick — tarea NN sugerida           |           |             |               |
| TC-PLAN-005 | Smart Pick — capacidad excedida          |           |             |               |
| TC-PLAN-006 | Smart Pick — sin candidatos (204)        |           |             |               |
| TC-PLAN-007 | Asignar tarea de otro usuario (404)      |           |             |               |

### 3.4 Módulo FOCUS

| TC ID        | Título resumido                     | Resultado | Tiempo (ms) | Observaciones |
|--------------|-------------------------------------|-----------|-------------|---------------|
| TC-FOCUS-001 | Iniciar sesión de enfoque            |           |             |               |
| TC-FOCUS-002 | Sesión duplicada (409)               |           |             |               |
| TC-FOCUS-003 | Pausar sesión                        |           |             |               |
| TC-FOCUS-004 | Reanudar sesión                      |           |             |               |
| TC-FOCUS-005 | Stop + log TaskLog                   |           |             |               |
| TC-FOCUS-006 | happinessScore inválido (400)        |           |             |               |
| TC-FOCUS-007 | Estado de sesión activa              |           |             |               |
| TC-FOCUS-008 | Sin sesión activa (204)              |           |             |               |
| TC-FOCUS-009 | Smart-Nudge 10 min (WebSocket)       |           |             |               |
| TC-FOCUS-010 | Auto-pausa 12 min                    |           |             |               |

### 3.5 Módulo GAMIFICATION

| TC ID         | Título resumido                  | Resultado | Tiempo (ms) | Observaciones |
|---------------|----------------------------------|-----------|-------------|---------------|
| TC-GAMIF-001  | XP tarea normal (+10)            |           |             |               |
| TC-GAMIF-002  | XP multiplicador NN (x2.0)       |           |             |               |
| TC-GAMIF-003  | XP multiplicador happiness (x1.2)|           |             |               |
| TC-GAMIF-004  | Progresión de nivel              |           |             |               |
| TC-GAMIF-005  | Incremento racha diaria          |           |             |               |
| TC-GAMIF-006  | Reset racha por inactividad      |           |             |               |

### 3.6 Módulo ANALYTICS

| TC ID         | Título resumido                     | Resultado | Tiempo (ms) | Observaciones |
|---------------|-------------------------------------|-----------|-------------|---------------|
| TC-ANALY-001  | Flow Index con datos                |           |             |               |
| TC-ANALY-002  | Flow Index sin datos (0.0)          |           |             |               |
| TC-ANALY-003  | Resumen semanal con datos           |           |             |               |
| TC-ANALY-004  | Resumen semanal sin planificación   |           |             |               |

### 3.7 Módulo SECURITY

| TC ID       | Título resumido                        | Resultado | Tiempo (ms) | Observaciones |
|-------------|----------------------------------------|-----------|-------------|---------------|
| TC-SEC-001  | Endpoint sin token (401)               |           |             |               |
| TC-SEC-002  | Token con firma alterada (401)         |           |             |               |
| TC-SEC-003  | Aislamiento de datos entre usuarios    |           |             |               |
| TC-SEC-004  | Headers de seguridad HTTP              |           |             |               |

### 3.8 Módulo E2E

| TC ID       | Título resumido                        | Resultado | Tiempo (ms) | Observaciones |
|-------------|----------------------------------------|-----------|-------------|---------------|
| TC-E2E-001  | Flujo completo de productividad diaria |           |             |               |
| TC-E2E-002  | Planificación semanal completa         |           |             |               |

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
Prioridad:     P1 / P2 / P3 / P4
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

| Endpoint                    | p50 (ms) | p95 (ms) | p99 (ms) | Límite RNF | Cumple |
|-----------------------------|----------|----------|----------|------------|--------|
| POST /api/v1/tasks/quick    |          |          |          | < 150 ms   |        |
| POST /api/v1/auth/login     |          |          |          | < 300 ms   |        |
| GET  /api/v1/tasks          |          |          |          | < 300 ms   |        |
| GET  /api/v1/planning/smart-pick |     |          |          | < 300 ms   |        |
| GET  /api/v1/analytics/flow-index |    |          |          | < 500 ms   |        |

> **Cómo obtener estos valores con Bruno**: En cada request `.bru` agregar en `tests`:
> ```js
> test("response time < 150ms", () => {
>   expect(res.responseTime).to.be.below(150);
> });
> ```

---

## 6. Cobertura de requisitos en este ciclo

| Req.   | TCs ejecutados | PASS | FAIL | Cubierto |
|--------|---------------|------|------|----------|
| RF-001 |               |      |      |          |
| RF-002 |               |      |      |          |
| RF-003 |               |      |      |          |
| RF-004 |               |      |      |          |
| RF-005 |               |      |      |          |
| RF-006 |               |      |      |          |
| RF-007 |               |      |      |          |
| RF-008 |               |      |      |          |
| RF-009 |               |      |      |          |
| RF-010 |               |      |      |          |
| RF-011 |               |      |      |          |
| RF-012 |               |      |      |          |
| RF-013 |               |      |      |          |
| RF-014 |               |      |      |          |
| RF-015 |               |      |      |          |
| RF-016 |               |      |      |          |
| RF-017 |               |      |      |          |
| RF-018 |               |      |      |          |
| RNF-01 |               |      |      |          |
| RNF-04 |               |      |      |          |
| RNF-05 |               |      |      |          |
| RNF-06 |               |      |      |          |

---

## 7. Criterios de salida — evaluación

> Basado en los criterios definidos en QC-001 §7.2.

| Criterio                                               | Cumple |
|--------------------------------------------------------|--------|
| 100% de TCs P1 ejecutados                              | ☐ Sí / ☐ No |
| Tasa de éxito P1 >= 95%                                | ☐ Sí / ☐ No |
| Tasa de éxito total >= 85%                             | ☐ Sí / ☐ No |
| TC-E2E-001 en PASS                                     | ☐ Sí / ☐ No |
| Cero defectos P1 abiertos sin plan de corrección       | ☐ Sí / ☐ No |
| Todos los endpoints P1 de seguridad en PASS (TC-SEC-*) | ☐ Sí / ☐ No |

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

*Plantilla mantenida en `feature/qc-suite`. Referencia: QC-001, QC-002, QC-003.*