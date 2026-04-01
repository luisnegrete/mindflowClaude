# QC-003 — Matriz de Trazabilidad
## MindFlow API v1.0

| Campo        | Valor                                        |
|-------------|----------------------------------------------|
| Documento   | QC-003                                       |
| Versión     | 1.0                                          |
| Fecha       | 2026-04-01                                   |
| Autor       | José Luis Negrete                            |
| Proyecto    | MindFlow API — Backend Sprint S1–S8          |
| Referencia  | QC-001 Plan de Pruebas v1.0                  |
|             | QC-002 Especificación de Casos de Prueba v1.0 |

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

Este documento establece la trazabilidad bidireccional entre los requisitos del PRD de MindFlow v1.2 y los casos de prueba definidos en QC-002. Permite:

- Verificar que **cada requisito tiene al menos un caso de prueba** que lo valide.
- Identificar **requisitos sin cobertura** (gaps) antes de iniciar la ejecución.
- Analizar el **impacto de un defecto**: dado un TC fallido, saber qué requisitos están en riesgo.
- Demostrar al stakeholder la **completitud del plan de pruebas**.

**Alcance**: Sprints S1–S8 del backend. No incluye frontend (S9).

---

## 2. Catálogo de requisitos

### 2.1 Requisitos Funcionales (RF)

| ID     | Descripción resumida                                          | Sprint | Módulo         |
|--------|---------------------------------------------------------------|--------|----------------|
| RF-001 | Registro de usuario con email y contraseña                   | S1     | Auth           |
| RF-002 | Login con JWT; token expira en 24 h                          | S1     | Auth           |
| RF-003 | Quick-In: captura de tarea con solo título en < 150 ms       | S4     | Tasks          |
| RF-004 | Crear tarea completa (título, descripción, prioridad, fecha) | S4     | Tasks          |
| RF-005 | Listar y obtener tareas propias                              | S4     | Tasks          |
| RF-006 | Actualizar tarea; tarea COMPLETED es inmutable               | S4     | Tasks          |
| RF-007 | Máquina de estados de tarea (RAW→PENDING→IN_PROGRESS→…)     | S4     | Tasks          |
| RF-008 | Eliminar tarea                                               | S4     | Tasks          |
| RF-009 | Planificación semanal: asignar tarea a semana; `planningWeek` inmutable | S5 | Planning |
| RF-010 | Smart Pick: sugerir siguiente tarea respetando capacidad 480 min/día | S5 | Planning |
| RF-011 | Temporizador de enfoque: start / pause / resume / stop       | S6     | Focus          |
| RF-012 | Registro de `TaskLog` al detener sesión con `happinessScore` | S6     | Focus          |
| RF-013 | Smart-Nudge a los 10 min y auto-pausa a los 12 min (WebSocket) | S6   | Focus          |
| RF-014 | XP al completar tarea: base × multiplicador NN × multiplicador happiness | S7 | Gamification |
| RF-015 | Progresión de nivel basada en XP acumulado                   | S7     | Gamification   |
| RF-016 | Racha diaria: incrementa si hubo actividad ayer; reset si > 1 día sin actividad | S7 | Gamification |
| RF-017 | Flow Index: AVG(durationMin × happinessScore) últimos 30 días | S8    | Analytics      |
| RF-018 | Resumen semanal: tareas planificadas vs completadas (Intention vs Reality) | S8 | Analytics |

### 2.2 Requisitos No Funcionales (RNF)

| ID     | Descripción resumida                                          | Sprint | Categoría   |
|--------|---------------------------------------------------------------|--------|-------------|
| RNF-01 | Quick-In responde en < 150 ms (p95)                          | S4     | Rendimiento |
| RNF-02 | API REST con versionado `/api/v1/`                           | S1     | Arquitectura|
| RNF-03 | Documentación OpenAPI 3 disponible en `/swagger-ui.html`     | S8     | Documentación|
| RNF-04 | Validaciones Bean Validation en todos los endpoints          | S1–S8  | Calidad     |
| RNF-05 | Aislamiento de datos por usuario; no se accede a datos ajenos | S1    | Seguridad   |
| RNF-06 | Headers de seguridad HTTP (X-Content-Type-Options, etc.)     | S1     | Seguridad   |

---

## 3. Matriz RF → Casos de prueba

> Lectura: cada fila muestra los TCs que validan ese requisito.
> **Cobertura mínima aceptable**: al menos 1 TC P1 por RF crítico.

| Req.   | Descripción (resumen)                        | TCs asociados                                                  | P1 | Total TCs |
|--------|----------------------------------------------|----------------------------------------------------------------|----|-----------|
| RF-001 | Registro de usuario                          | TC-AUTH-001, TC-AUTH-002, TC-AUTH-003                          | 2  | 3         |
| RF-002 | Login con JWT                                | TC-AUTH-004, TC-AUTH-005, TC-AUTH-006, TC-AUTH-007, TC-AUTH-008 | 4 | 5         |
| RF-003 | Quick-In < 150 ms                            | TC-TASKS-001, TC-TASKS-002, TC-E2E-001                         | 2  | 3         |
| RF-004 | Crear tarea completa                         | TC-TASKS-003, TC-E2E-001                                       | 1  | 2         |
| RF-005 | Listar y obtener tareas                      | TC-TASKS-004, TC-TASKS-005, TC-TASKS-014                       | 2  | 3         |
| RF-006 | Actualizar tarea; inmutabilidad COMPLETED    | TC-TASKS-007, TC-TASKS-008                                     | 1  | 2         |
| RF-007 | Máquina de estados                           | TC-TASKS-009, TC-TASKS-010, TC-TASKS-011, TC-TASKS-012, TC-E2E-001 | 3 | 5     |
| RF-008 | Eliminar tarea                               | TC-TASKS-013                                                   | 0  | 1         |
| RF-009 | Planificación semanal / `planningWeek` inmutable | TC-PLAN-001, TC-PLAN-002, TC-PLAN-003, TC-PLAN-007, TC-E2E-002 | 3 | 5     |
| RF-010 | Smart Pick                                   | TC-PLAN-004, TC-PLAN-005, TC-PLAN-006, TC-E2E-001, TC-E2E-002 | 1  | 5         |
| RF-011 | Temporizador: start/pause/resume/stop        | TC-FOCUS-001, TC-FOCUS-002, TC-FOCUS-003, TC-FOCUS-004, TC-FOCUS-007, TC-FOCUS-008, TC-E2E-001 | 3 | 7 |
| RF-012 | TaskLog con happinessScore                   | TC-FOCUS-005, TC-FOCUS-006, TC-E2E-001                         | 1  | 3         |
| RF-013 | Smart-Nudge y auto-pausa (WebSocket)         | TC-FOCUS-009, TC-FOCUS-010                                     | 0  | 2         |
| RF-014 | XP al completar tarea                        | TC-GAMIF-001, TC-GAMIF-002, TC-GAMIF-003, TC-E2E-001           | 2  | 4         |
| RF-015 | Progresión de nivel                          | TC-GAMIF-004                                                   | 0  | 1         |
| RF-016 | Racha diaria                                 | TC-GAMIF-005, TC-GAMIF-006, TC-E2E-001                         | 0  | 3         |
| RF-017 | Flow Index                                   | TC-ANALY-001, TC-ANALY-002, TC-E2E-001                         | 2  | 3         |
| RF-018 | Resumen semanal                              | TC-ANALY-003, TC-ANALY-004, TC-E2E-002                         | 1  | 3         |

---

## 4. Matriz RNF → Casos de prueba

| Req.   | Descripción (resumen)                    | TCs asociados                                         | P1 | Total TCs |
|--------|------------------------------------------|-------------------------------------------------------|----|-----------|
| RNF-01 | Quick-In < 150 ms                        | TC-TASKS-001 _(validar `responseTime < 150` en Bruno)_ | 1 | 1         |
| RNF-02 | Versionado `/api/v1/`                    | Implícito en todos los TCs (URL base usa `/api/v1/`)   | —  | 55 (todos)|
| RNF-03 | Swagger UI disponible                    | _(smoke test manual: `GET /swagger-ui.html` → 200)_    | —  | 1 manual  |
| RNF-04 | Bean Validation en todos los endpoints   | TC-AUTH-003, TC-TASKS-002, TC-FOCUS-006, y todos los TCs de validación 400 | 2 | 6 |
| RNF-05 | Aislamiento de datos por usuario         | TC-TASKS-006, TC-PLAN-007, TC-SEC-001, TC-SEC-002, TC-SEC-003 | 4 | 5 |
| RNF-06 | Headers de seguridad HTTP                | TC-SEC-004                                            | 0  | 1         |

---

## 5. Matriz TC → Requisitos (inversa)

> Lectura: dado un TC, qué requisitos valida.
> Útil para analizar impacto cuando un TC falla.

### Módulo AUTH

| TC ID        | Título (resumen)                    | Requisitos validados    |
|--------------|-------------------------------------|-------------------------|
| TC-AUTH-001  | Registro exitoso                    | RF-001                  |
| TC-AUTH-002  | Email duplicado                     | RF-001                  |
| TC-AUTH-003  | Email inválido (400)                | RF-001, RNF-04          |
| TC-AUTH-004  | Login exitoso                       | RF-002                  |
| TC-AUTH-005  | Login contraseña incorrecta         | RF-002                  |
| TC-AUTH-006  | Login usuario inexistente           | RF-002                  |
| TC-AUTH-007  | Token JWT expirado                  | RF-002, RNF-05          |
| TC-AUTH-008  | Request sin token                   | RF-002, RNF-05          |

### Módulo TASKS

| TC ID          | Título (resumen)                          | Requisitos validados        |
|----------------|-------------------------------------------|-----------------------------|
| TC-TASKS-001   | Quick-In solo título                      | RF-003, RNF-01              |
| TC-TASKS-002   | Quick-In sin título (400)                 | RF-003, RNF-04              |
| TC-TASKS-003   | Crear tarea completa                      | RF-004                      |
| TC-TASKS-004   | Listar tareas usuario                     | RF-005                      |
| TC-TASKS-005   | Obtener tarea por ID                      | RF-005                      |
| TC-TASKS-006   | Acceso cruzado entre usuarios (404)       | RF-005, RNF-05              |
| TC-TASKS-007   | Actualizar tarea (PUT)                    | RF-006                      |
| TC-TASKS-008   | Actualizar tarea COMPLETED (409)          | RF-006                      |
| TC-TASKS-009   | PENDING → IN_PROGRESS                     | RF-007                      |
| TC-TASKS-010   | IN_PROGRESS → COMPLETED                   | RF-007, RF-014              |
| TC-TASKS-011   | Transición inválida PENDING→COMPLETED     | RF-007                      |
| TC-TASKS-012   | Transición inválida desde COMPLETED       | RF-007                      |
| TC-TASKS-013   | Eliminar tarea                            | RF-008                      |
| TC-TASKS-014   | Obtener tarea inexistente (404)           | RF-005                      |

### Módulo PLANNING

| TC ID        | Título (resumen)                          | Requisitos validados    |
|--------------|-------------------------------------------|-------------------------|
| TC-PLAN-001  | Asignar tarea a semana                    | RF-009                  |
| TC-PLAN-002  | Inmutabilidad planningWeek (409)          | RF-009                  |
| TC-PLAN-003  | Listar tareas de la semana                | RF-009                  |
| TC-PLAN-004  | Smart Pick — tarea NN sugerida            | RF-010                  |
| TC-PLAN-005  | Smart Pick — capacidad excedida           | RF-010                  |
| TC-PLAN-006  | Smart Pick — sin candidatos               | RF-010                  |
| TC-PLAN-007  | Asignar tarea de otro usuario (404)       | RF-009, RNF-05          |

### Módulo FOCUS

| TC ID          | Título (resumen)                        | Requisitos validados    |
|----------------|-----------------------------------------|-------------------------|
| TC-FOCUS-001   | Iniciar sesión de enfoque               | RF-011                  |
| TC-FOCUS-002   | Sesión duplicada (409)                  | RF-011                  |
| TC-FOCUS-003   | Pausar sesión                           | RF-011                  |
| TC-FOCUS-004   | Reanudar sesión                         | RF-011                  |
| TC-FOCUS-005   | Stop + log TaskLog                      | RF-011, RF-012          |
| TC-FOCUS-006   | happinessScore inválido (400)           | RF-012, RNF-04          |
| TC-FOCUS-007   | Estado de sesión activa                 | RF-011                  |
| TC-FOCUS-008   | Sin sesión activa (204)                 | RF-011                  |
| TC-FOCUS-009   | Smart-Nudge a 10 min (WebSocket)        | RF-013                  |
| TC-FOCUS-010   | Auto-pausa a 12 min                     | RF-013                  |

### Módulo GAMIFICATION

| TC ID          | Título (resumen)                        | Requisitos validados    |
|----------------|-----------------------------------------|-------------------------|
| TC-GAMIF-001   | XP tarea normal (+10)                   | RF-014                  |
| TC-GAMIF-002   | XP multiplicador NN (×2.0)              | RF-014                  |
| TC-GAMIF-003   | XP multiplicador happiness (×1.2)       | RF-014                  |
| TC-GAMIF-004   | Progresión de nivel                     | RF-015                  |
| TC-GAMIF-005   | Incremento racha diaria                 | RF-016                  |
| TC-GAMIF-006   | Reset racha por inactividad             | RF-016                  |

### Módulo ANALYTICS

| TC ID          | Título (resumen)                        | Requisitos validados    |
|----------------|-----------------------------------------|-------------------------|
| TC-ANALY-001   | Flow Index con datos                    | RF-017                  |
| TC-ANALY-002   | Flow Index sin datos (0.0)              | RF-017                  |
| TC-ANALY-003   | Resumen semanal con datos               | RF-018                  |
| TC-ANALY-004   | Resumen semanal sin planificación       | RF-018                  |

### Módulo SECURITY

| TC ID        | Título (resumen)                          | Requisitos validados    |
|--------------|-------------------------------------------|-------------------------|
| TC-SEC-001   | Endpoint sin token (401)                  | RF-002, RNF-05          |
| TC-SEC-002   | Token con firma alterada (401)            | RF-002, RNF-05          |
| TC-SEC-003   | Aislamiento de datos entre usuarios       | RNF-05                  |
| TC-SEC-004   | Headers de seguridad HTTP                 | RNF-06                  |

### Módulo E2E

| TC ID        | Título (resumen)                          | Requisitos validados                                   |
|--------------|-------------------------------------------|--------------------------------------------------------|
| TC-E2E-001   | Flujo completo de productividad diaria    | RF-003, RF-007, RF-011, RF-014, RF-016, RF-017, RF-010 |
| TC-E2E-002   | Planificación semanal completa            | RF-009, RF-010, RF-018                                 |

---

## 6. Análisis de cobertura

### 6.1 Cobertura por requisito funcional

| Req.   | TCs totales | TCs P1 | Estado de cobertura |
|--------|-------------|--------|---------------------|
| RF-001 | 3           | 2      | ✅ Cubierto         |
| RF-002 | 5           | 4      | ✅ Cubierto         |
| RF-003 | 3           | 2      | ✅ Cubierto         |
| RF-004 | 2           | 1      | ✅ Cubierto         |
| RF-005 | 3           | 2      | ✅ Cubierto         |
| RF-006 | 2           | 1      | ✅ Cubierto         |
| RF-007 | 5           | 3      | ✅ Cubierto         |
| RF-008 | 1           | 0      | ⚠️ Sin TC P1        |
| RF-009 | 5           | 3      | ✅ Cubierto         |
| RF-010 | 5           | 1      | ✅ Cubierto         |
| RF-011 | 7           | 3      | ✅ Cubierto         |
| RF-012 | 3           | 1      | ✅ Cubierto         |
| RF-013 | 2           | 0      | ⚠️ Sin TC P1        |
| RF-014 | 4           | 2      | ✅ Cubierto         |
| RF-015 | 1           | 0      | ⚠️ Sin TC P1        |
| RF-016 | 3           | 0      | ⚠️ Sin TC P1        |
| RF-017 | 3           | 2      | ✅ Cubierto         |
| RF-018 | 3           | 1      | ✅ Cubierto         |

**Resumen RF**: 14 de 18 requisitos tienen cobertura P1. 4 requisitos solo tienen TCs P2/P3.

### 6.2 Cobertura por requisito no funcional

| Req.   | TCs totales | Estado de cobertura                         |
|--------|-------------|---------------------------------------------|
| RNF-01 | 1           | ✅ Cubierto (validación `responseTime` Bruno) |
| RNF-02 | 55 (todos)  | ✅ Implícito en toda la suite               |
| RNF-03 | 1 manual    | ⚠️ Smoke test manual (sin .bru automatizado) |
| RNF-04 | 6           | ✅ Cubierto                                 |
| RNF-05 | 5           | ✅ Cubierto                                 |
| RNF-06 | 1           | ⚠️ Cobertura mínima (P4)                    |

### 6.3 Resumen global de cobertura

```
Total requisitos RF:        18
  Con cobertura P1:         14  (78%)
  Solo P2–P4:                4  (22%)
  Sin cobertura:             0   (0%)

Total requisitos RNF:        6
  Con cobertura explícita:   5  (83%)
  Implícita en todos:        1  (17%)
  Sin cobertura:             0   (0%)

Total casos de prueba:      55
  Prioridad P1:             28  (51%)
  Prioridad P2:             18  (33%)
  Prioridad P3:              7  (13%)
  Prioridad P4:              2   (4%)
```

---

## 7. Requisitos sin cobertura / gaps identificados

### GAP-001 — RF-008 (Eliminar tarea) sin TC P1

| Campo         | Detalle |
|---------------|---------|
| **Requisito** | RF-008 — Eliminar tarea |
| **Gap**       | TC-TASKS-013 es P2; ningún TC P1 cubre la eliminación |
| **Riesgo**    | Bajo — la eliminación es una operación simple sin efectos secundarios |
| **Acción**    | Elevar TC-TASKS-013 a P1 si el stakeholder considera la función crítica |

---

### GAP-002 — RF-013 (Smart-Nudge WebSocket) sin TC P1

| Campo         | Detalle |
|---------------|---------|
| **Requisito** | RF-013 — Smart-Nudge a 10 min y auto-pausa a 12 min |
| **Gap**       | TC-FOCUS-009 y TC-FOCUS-010 son P2; la naturaleza asíncrona/temporal hace difícil elevarlos a P1 sin infraestructura de pruebas WebSocket |
| **Riesgo**    | Medio — es una característica diferenciadora del producto |
| **Acción**    | Implementar test de integración de WebSocket con `MockitoMockWebServer` o prueba manual documentada; considerar usar `TestContainers` para Redis en este escenario |

---

### GAP-003 — RF-015 (Progresión de nivel) sin TC P1

| Campo         | Detalle |
|---------------|---------|
| **Requisito** | RF-015 — Level-up basado en XP |
| **Gap**       | TC-GAMIF-004 es P2; requiere acumular XP artificialmente |
| **Riesgo**    | Bajo — la lógica es determinista y simple |
| **Acción**    | En Bruno: usar endpoint de setup para insertar XP directamente en BD (si existe) o completar tareas en loop hasta alcanzar el umbral |

---

### GAP-004 — RF-016 (Racha diaria) sin TC P1

| Campo         | Detalle |
|---------------|---------|
| **Requisito** | RF-016 — Racha diaria |
| **Gap**       | TC-GAMIF-005 y TC-GAMIF-006 son P2; requieren manipular `lastActivityDate` |
| **Riesgo**    | Bajo-Medio — es un feature de engagement que afecta la motivación del usuario |
| **Acción**    | Crear un endpoint de administración `PATCH /dev/gamification/{userId}/streak` solo activo en perfil `dev`, para poder resetear fechas durante pruebas |

---

### GAP-005 — RNF-03 (Swagger UI) sin automatización Bruno

| Campo         | Detalle |
|---------------|---------|
| **Requisito** | RNF-03 — OpenAPI disponible en `/swagger-ui.html` |
| **Gap**       | Solo hay un smoke test manual definido |
| **Riesgo**    | Bajo |
| **Acción**    | Añadir `TC-SWAGGER-001` en colección Bruno: `GET /swagger-ui.html` → 200 y `GET /v3/api-docs` → 200 con `content-type: application/json` |

---

## 8. Trazabilidad Sprint → Requisito → TC

Esta vista permite verificar qué TCs deben ejecutarse al entregar cada sprint.

### Sprint S1 — Autenticación JWT

| Requisito | TCs de regresión                                              |
|-----------|---------------------------------------------------------------|
| RF-001    | TC-AUTH-001, TC-AUTH-002, TC-AUTH-003                        |
| RF-002    | TC-AUTH-004, TC-AUTH-005, TC-AUTH-006, TC-AUTH-007, TC-AUTH-008 |
| RNF-05    | TC-SEC-001, TC-SEC-002, TC-SEC-003                           |
| RNF-06    | TC-SEC-004                                                    |

**TCs obligatorios S1**: 12

---

### Sprint S4 — Gestión de Tareas

| Requisito | TCs de regresión                                              |
|-----------|---------------------------------------------------------------|
| RF-003    | TC-TASKS-001, TC-TASKS-002                                   |
| RF-004    | TC-TASKS-003                                                  |
| RF-005    | TC-TASKS-004, TC-TASKS-005, TC-TASKS-006, TC-TASKS-014       |
| RF-006    | TC-TASKS-007, TC-TASKS-008                                   |
| RF-007    | TC-TASKS-009, TC-TASKS-010, TC-TASKS-011, TC-TASKS-012       |
| RF-008    | TC-TASKS-013                                                  |
| RNF-01    | TC-TASKS-001 _(verificar `responseTime`)_                    |
| RNF-04    | TC-TASKS-002                                                  |

**TCs obligatorios S4**: 14 + regresión S1 (12) = 26

---

### Sprint S5 — Planificación Semanal

| Requisito | TCs de regresión                                              |
|-----------|---------------------------------------------------------------|
| RF-009    | TC-PLAN-001, TC-PLAN-002, TC-PLAN-003, TC-PLAN-007           |
| RF-010    | TC-PLAN-004, TC-PLAN-005, TC-PLAN-006                        |

**TCs obligatorios S5**: 7 + regresión S4 (14) = 21

---

### Sprint S6 — Temporizador de Enfoque

| Requisito | TCs de regresión                                              |
|-----------|---------------------------------------------------------------|
| RF-011    | TC-FOCUS-001, TC-FOCUS-002, TC-FOCUS-003, TC-FOCUS-004, TC-FOCUS-007, TC-FOCUS-008 |
| RF-012    | TC-FOCUS-005, TC-FOCUS-006                                   |
| RF-013    | TC-FOCUS-009, TC-FOCUS-010                                   |

**TCs obligatorios S6**: 10 + regresión S5 (7) = 17

---

### Sprint S7 — Gamificación

| Requisito | TCs de regresión                                              |
|-----------|---------------------------------------------------------------|
| RF-014    | TC-GAMIF-001, TC-GAMIF-002, TC-GAMIF-003                     |
| RF-015    | TC-GAMIF-004                                                  |
| RF-016    | TC-GAMIF-005, TC-GAMIF-006                                   |

**TCs obligatorios S7**: 6 + regresión S6 (10) = 16

---

### Sprint S8 — Analytics y OpenAPI

| Requisito | TCs de regresión                                              |
|-----------|---------------------------------------------------------------|
| RF-017    | TC-ANALY-001, TC-ANALY-002                                   |
| RF-018    | TC-ANALY-003, TC-ANALY-004                                   |
| RNF-03    | Smoke test manual Swagger UI                                  |
| E2E       | TC-E2E-001, TC-E2E-002                                       |

**TCs obligatorios S8**: 6 + regresión S7 (6) = 12 + E2E (2) = 14

---

### Resumen de esfuerzo de pruebas por sprint

| Sprint | TCs nuevos | TCs regresión | Total ejecución |
|--------|-----------|---------------|-----------------|
| S1     | 12        | 0             | 12              |
| S4     | 14        | 12            | 26              |
| S5     | 7         | 14            | 21              |
| S6     | 10        | 7             | 17              |
| S7     | 6         | 10            | 16              |
| S8     | 6         | 6             | 14              |

> **Nota**: La regresión se limita a los TCs del sprint inmediatamente anterior. En entrega final (S8) se recomienda ejecutar la suite completa de 55 TCs.

---

*Documento generado en el contexto del proyecto MindFlow v1.2. Ver QC-001 para el plan de pruebas y QC-002 para los pasos detallados de cada caso.*