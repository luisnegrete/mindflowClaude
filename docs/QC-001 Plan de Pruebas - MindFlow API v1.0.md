# QC-001 — Plan de Pruebas  
## MindFlow API v1.0

**Proyecto:** MindFlow — Sistema de Soporte Cognitivo  
**Documento:** QC-001 Plan de Pruebas  
**Versión:** 1.0  
**Autor:** José Luis Negrete  
**Fecha:** Abril 2026  
**Estado:** Activo

---

## Tabla de Contenidos

1. [Introducción](#1-introducción)
2. [Objetivos](#2-objetivos)
3. [Alcance](#3-alcance)
4. [Estrategia de Pruebas](#4-estrategia-de-pruebas)
5. [Módulos y Cobertura](#5-módulos-y-cobertura)
6. [Ambientes de Prueba](#6-ambientes-de-prueba)
7. [Herramientas](#7-herramientas)
8. [Criterios de Entrada y Salida](#8-criterios-de-entrada-y-salida)
9. [Gestión de Defectos](#9-gestión-de-defectos)
10. [Riesgos y Mitigaciones](#10-riesgos-y-mitigaciones)
11. [Entregables de QC](#11-entregables-de-qc)
12. [Roles y Responsabilidades](#12-roles-y-responsabilidades)

---

## 1. Introducción

### 1.1 Propósito

Este documento establece la estrategia, alcance y metodología de pruebas para la API REST de MindFlow v1.0. Define los criterios de calidad que debe cumplir el backend antes de proceder con el desarrollo del frontend (Fase 3, S9–S14) y el despliegue a producción (Fase 4, S15–S17).

### 1.2 Contexto del sistema

MindFlow es un sistema de soporte cognitivo compuesto por los siguientes módulos de backend:

| Módulo | Sprints | Endpoints |
|--------|---------|-----------|
| Auth | S3 | 3 |
| Task Service | S4 | 7 |
| Planning Service | S5 | 3 |
| Focus Timer | S6 | 5 + WebSocket |
| Gamification Service | S7 | 1 |
| Analytics Service | S8 | 3 |
| Health | S1 | 1 |

**Total endpoints REST:** 23  
**Total WebSocket:** 1 canal bidireccional (`/ws`)

### 1.3 Referencias

| Documento | Versión |
|-----------|---------|
| Product Requirements Document PRD - MindFlow v1.2.pdf | 1.2 |
| Propuesta Roadmap v1.0.pdf | 1.0 |
| Documentacion Tecnica Backend - MindFlow v1.0.md | 1.0 |
| Schema v1.3 (`init/01_schema.sql`) | 1.3 |

---

## 2. Objetivos

### 2.1 Objetivos de calidad

1. **Verificar correctitud funcional** — cada endpoint responde con el status HTTP correcto y la estructura de datos esperada según el contrato de la API.

2. **Validar reglas de negocio** — las restricciones del dominio se cumplen: máquina de estados de tareas, límite de 3 No Negociables, planificación semanal inmutable, cálculo correcto de XP.

3. **Garantizar seguridad de acceso** — todos los endpoints protegidos rechazan requests sin token o con token inválido/expirado; el ownership enforcement impide acceder a recursos de otros usuarios.

4. **Verificar integridad de datos** — las operaciones de escritura persisten correctamente en PostgreSQL y Redis; los datos calculados (duration_seconds, XP, streak) son consistentes.

5. **Confirmar trazabilidad con el PRD** — cada historia de usuario crítica (US-01, US-06, US-09, US-10, US-13) tiene al menos un caso de prueba asociado.

### 2.2 Métricas de éxito

| Métrica | Objetivo |
|---------|----------|
| Cobertura de endpoints | 100% (23/23 endpoints probados) |
| Casos de prueba PASS | ≥ 95% |
| Casos de reglas de negocio PASS | 100% |
| Casos de seguridad PASS | 100% |
| Defectos críticos abiertos | 0 al cierre |

---

## 3. Alcance

### 3.1 Dentro del alcance

- Todos los endpoints REST de la API v1 (`/api/v1/**`)
- Canal WebSocket STOMP (`/ws`) — conexión, autenticación y heartbeat
- Validaciones de entrada (Bean Validation)
- Reglas de negocio implementadas en servicios
- Restricciones de BD (triggers, constraints)
- Flujos de autenticación y autorización JWT
- Persistencia en PostgreSQL (verificación via BD)
- Persistencia en Redis (estado del Focus Timer)
- Respuestas de error (4xx, 5xx) con formato Problem Detail

### 3.2 Fuera del alcance

- Pruebas de carga y rendimiento (fuera del sprint actual)
- Pruebas del frontend (S9–S14)
- Pruebas de infraestructura Docker/Railway (S15)
- Pruebas de integración con servicios externos
- Pruebas de Smart-Nudge automático (requiere esperar 10 min — se verifica mediante inspección del código y logs)

---

## 4. Estrategia de Pruebas

### 4.1 Tipos de prueba

#### Pruebas Funcionales (Happy Path)
Verifican que cada endpoint devuelve la respuesta correcta con datos válidos.  
**Herramienta:** Bruno — ejecución manual y automatizada.

#### Pruebas de Reglas de Negocio
Verifican que el sistema aplica correctamente las restricciones del dominio.  
**Ejemplos:** límite de NN, máquina de estados, planning_week inmutable, fórmula de XP.

#### Pruebas de Error (Unhappy Path)
Verifican que el sistema responde apropiadamente ante datos inválidos o estados incorrectos.  
**Criterio:** HTTP 400 (validación), 401 (auth), 404 (not found / ownership), 409 (conflict).

#### Pruebas de Seguridad
Verifican que los endpoints protegidos no son accesibles sin autenticación válida.  
**Criterio:** HTTP 401 en todos los endpoints protegidos sin token.

#### Pruebas de Flujo End-to-End
Verifican secuencias completas de operaciones que cruzan múltiples módulos.  
**Ejemplo:** Quick-In → Planificar → Focus Timer → Completar → Verificar XP.

### 4.2 Niveles de prioridad

| Prioridad | Criterio | Acción si falla |
|-----------|----------|-----------------|
| **P1 — Crítico** | Bloquea flujo principal del usuario | No se aprueba la build |
| **P2 — Alto** | Afecta regla de negocio o seguridad | Requiere corrección antes del merge |
| **P3 — Medio** | Comportamiento incorrecto no bloqueante | Se crea ticket, corrección en siguiente sprint |
| **P4 — Bajo** | Detalle cosmético o mejora | Backlog |

### 4.3 Niveles de prioridad por módulo

| Módulo | Prioridad | Justificación |
|--------|-----------|---------------|
| Auth | P1 | Sin auth no funciona nada |
| Tasks (Happy Path) | P1 | Flujo principal del producto |
| Tasks (Reglas de Negocio) | P1 | Máquina de estados es core |
| Seguridad transversal | P1 | Requisito RNF-05 |
| Planning | P2 | Funcionalidad diferenciadora |
| Focus Timer | P2 | Requisito US-09, US-10 |
| Gamification | P2 | Engagement del usuario |
| Analytics | P3 | Informativo, no bloquea operación |

---

## 5. Módulos y Cobertura

### 5.1 Módulo AUTH — 8 casos de prueba

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-AUTH-001 | Registro exitoso con datos válidos | P1 | Funcional |
| TC-AUTH-002 | Registro con email duplicado → 409 | P1 | Error |
| TC-AUTH-003 | Registro con username duplicado → 409 | P1 | Error |
| TC-AUTH-004 | Registro con email invalido → 400 | P1 | Validación |
| TC-AUTH-005 | Registro con password < 8 chars → 400 | P1 | Validación |
| TC-AUTH-006 | Login con credenciales correctas | P1 | Funcional |
| TC-AUTH-007 | Login con password incorrecto → 401 | P1 | Seguridad |
| TC-AUTH-008 | Login con email inexistente → 401 | P1 | Seguridad |
| TC-AUTH-009 | Refresh con refreshToken válido | P1 | Funcional |
| TC-AUTH-010 | Token JWT expirado → 401 | P1 | Funcional |
| TC-AUTH-011 | Request sin token → 401 | P1 | Funcional |

### 5.2 Módulo TASKS — 17 casos de prueba

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-TASK-001 | Quick-In con solo título | P1 | Funcional |
| TC-TASK-002 | Quick-In con rawData | P1 | Funcional |
| TC-TASK-003 | Quick-In sin título → 400 | P1 | Validación |
| TC-TASK-004 | Crear tarea completa (todos los campos) | P1 | Funcional |
| TC-TASK-005 | Listar tareas del usuario autenticado | P1 | Funcional |
| TC-TASK-006 | Obtener tarea por ID | P1 | Funcional |
| TC-TASK-007 | Obtener tarea de otro usuario → 404 | P1 | Seguridad |
| TC-TASK-008 | Actualizar tarea existente | P2 | Funcional |
| TC-TASK-009 | Transición válida: RAW → PENDING | P1 | Regla negocio |
| TC-TASK-010 | Transición válida: PENDING → IN_PROGRESS | P1 | Regla negocio |
| TC-TASK-011 | Transición válida: IN_PROGRESS → COMPLETED | P1 | Regla negocio |
| TC-TASK-012 | Transición inválida: COMPLETED → IN_PROGRESS → 409 | P1 | Regla negocio |
| TC-TASK-013 | Cuarto No Negociable en el mismo día → 409 | P1 | Regla negocio |
| TC-TASK-014 | Eliminar tarea existente | P2 | Funcional |
| TC-TASK-015 | Actualizar tarea COMPLETED → 409 | P2 | Regla negocio |
| TC-TASK-016 | Transición inválida: PENDING → COMPLETED → 409 | P1 | Regla negocio |
| TC-TASK-017 | Obtener tarea inexistente → 404 | P1 | Funcional |

### 5.3 Módulo PLANNING — 7 casos de prueba

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-PLAN-001 | Asignar tarea a semana (primera vez) | P2 | Funcional |
| TC-PLAN-002 | Segunda asignación no sobreescribe planning_week | P2 | Regla negocio |
| TC-PLAN-003 | RAW promovida a PENDING al asignar semana | P2 | Regla negocio |
| TC-PLAN-004 | targetDate fuera de la semana → 400 | P2 | Validación |
| TC-PLAN-005 | Contenedor semanal con tareas planificadas | P2 | Funcional |
| TC-PLAN-006 | Contenedor semanal vacío (semana sin tareas) | P3 | Funcional |
| TC-PLAN-007 | Smart Pick respeta capacidad diaria | P2 | Funcional |

### 5.4 Módulo FOCUS TIMER — 10 casos de prueba

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FOCUS-001 | Iniciar sesión en tarea PENDING | P2 | Funcional |
| TC-FOCUS-002 | Iniciar en tarea COMPLETED → 409 | P2 | Regla negocio |
| TC-FOCUS-003 | Segunda sesión simultánea → 409 | P2 | Regla negocio |
| TC-FOCUS-004 | Pausar sesión activa | P2 | Funcional |
| TC-FOCUS-005 | Pausar sesión ya pausada → 409 | P2 | Regla negocio |
| TC-FOCUS-006 | Reanudar sesión pausada | P2 | Funcional |
| TC-FOCUS-007 | Stop con esfuerzo válido — verifica task_log en BD | P2 | Funcional |
| TC-FOCUS-008 | Stop con cognitiveLoad fuera de rango → 400 | P2 | Validación |
| TC-FOCUS-009 | Tarea pasa a IN_PROGRESS tras stop | P2 | Regla negocio |
| TC-FOCUS-010 | Consultar sesión sin sesión activa → 404 | P2 | Error |

### 5.5 Módulo GAMIFICATION — 6 casos de prueba

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-GAMIF-001 | Summary con usuario nuevo (nivel 1, XP 0, streak 0) | P2 | Funcional |
| TC-GAMIF-002 | XP correcto tras completar tarea normal (+10) | P2 | Regla negocio |
| TC-GAMIF-003 | XP con multiplicador No Negociable (+20) | P2 | Regla negocio |
| TC-GAMIF-004 | Streak incrementa al completar tarea | P2 | Regla negocio |
| TC-GAMIF-005 | Evento TASK_COMPLETED en gamification_events | P2 | Integridad BD |
| TC-GAMIF-006 | Level Up al superar umbral de XP | P3 | Regla negocio |

### 5.6 Módulo ANALYTICS — 4 casos de prueba

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-ANLT-001 | Summary de productividad con datos | P3 | Funcional |
| TC-ANLT-002 | Summary sin datos (usuario nuevo) | P3 | Funcional |
| TC-ANLT-003 | Weekly Intention con tareas planificadas | P3 | Funcional |
| TC-ANLT-004 | Flow Index con task_logs existentes | P3 | Funcional |

### 5.7 Seguridad transversal — 4 casos de prueba

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-SEC-001 | Request a endpoint protegido sin token → 401 | P1 | Seguridad |
| TC-SEC-002 | Request con token malformado → 401 | P1 | Seguridad |
| TC-SEC-003 | Acceso a recurso de otro usuario → 404 | P1 | Seguridad |
| TC-SEC-004 | Health check accesible sin token → 200 | P1 | Seguridad |

### 5.8 Flujos End-to-End — 2 flujos

| TC ID | Flujo | Módulos involucrados |
|-------|-------|---------------------|
| TC-E2E-001 | Quick-In → Planificar → Completar → Verificar XP | Tasks + Planning + Gamification |
| TC-E2E-002 | Crear tarea → Focus Timer → Stop → Verificar task_log + XP | Tasks + Focus + Gamification |

**Total de casos de prueba: 55**

---

## 6. Ambientes de Prueba

### 6.1 Ambiente Local

| Componente | Configuración |
|------------|--------------|
| **API** | `http://localhost:8080` |
| **PostgreSQL** | `localhost:5432` (Docker) |
| **Redis** | `localhost:6379` (Docker) |
| **Requisito** | Docker Desktop corriendo + `docker-compose up` |

**Preparación del ambiente:**
```bash
# Desde la raíz del proyecto
docker-compose up -d

# Verificar que la API responde
curl http://localhost:8080/api/v1/health
```

### 6.2 Ambiente Staging (S15)

| Componente | Configuración |
|------------|--------------|
| **API** | URL de Railway (se define en S15) |
| **PostgreSQL** | Railway PostgreSQL addon |
| **Redis** | Railway Redis addon |

### 6.3 Datos de prueba

Los tests son **autocontenidos** — cada sesión de prueba comienza registrando un usuario de prueba via `TC-AUTH-001` y usa el token obtenido para todos los tests siguientes. Las variables se propagan automáticamente entre requests en Bruno.

**Usuario de prueba estándar:**
```json
{
  "username": "qc_tester",
  "email": "qc@mindflow.dev",
  "password": "QcMindflow123!"
}
```

> **Nota:** Antes de ejecutar la suite completa, limpiar la BD o usar un email único por sesión para evitar conflictos con `TC-AUTH-002` (email duplicado).

---

## 7. Herramientas

### 7.1 Bruno — herramienta principal de pruebas

| Aspecto | Detalle |
|---------|---------|
| **Versión** | Última estable (usebruno.com) |
| **Colección** | `bruno/` en la raíz del repositorio |
| **Ambientes** | `bruno/environments/local.bru` / `staging.bru` |
| **CLI** | `@usebruno/cli` para ejecución en CI/CD |
| **Repositorio** | Archivos `.bru` versionados junto con el código |

### 7.2 Herramientas complementarias

| Herramienta | Uso |
|-------------|-----|
| **DBeaver / psql** | Verificar integridad de datos en PostgreSQL post-test |
| **Redis Insight / redis-cli** | Verificar estado de sesiones en Redis |
| **Swagger UI** (`/swagger-ui.html`) | Exploración de la API y pruebas manuales rápidas |
| **Docker Desktop** | Gestión de contenedores de BD y Redis |

---

## 8. Criterios de Entrada y Salida

### 8.1 Criterios de entrada (para iniciar un ciclo de pruebas)

- [ ] El servidor Spring Boot arranca sin errores (`INFO Started MindflowApiApplication`)
- [ ] Docker Compose está corriendo (PostgreSQL + Redis con healthcheck OK)
- [ ] `GET /api/v1/health` responde `200 OK`
- [ ] Flyway ejecutó las migraciones sin errores (verificar en logs)
- [ ] La colección Bruno está actualizada con la última versión del código
- [ ] El ambiente Bruno está configurado con `baseUrl` correcto

### 8.2 Criterios de salida (para aprobar un ciclo de pruebas)

- [ ] 100% de casos P1 en estado PASS
- [ ] ≥ 95% de casos P2 en estado PASS
- [ ] 0 defectos de severidad Crítica o Alta abiertos
- [ ] Todos los flujos E2E ejecutados exitosamente
- [ ] Reporte de ejecución (QC-004) generado y firmado

### 8.3 Criterios de suspensión

Se suspende la ejecución y se notifica al equipo de desarrollo si:
- El servidor no arranca o se cae durante la ejecución
- Más del 30% de los casos P1 fallan
- Se detecta corrupción de datos en la BD

---

## 9. Gestión de Defectos

### 9.1 Clasificación de severidad

| Severidad | Descripción | Ejemplo |
|-----------|-------------|---------|
| **Crítica** | El sistema no funciona / pérdida de datos | Login no funciona, BD corrupta |
| **Alta** | Regla de negocio incorrecta / brecha de seguridad | XP calculado mal, endpoint sin auth |
| **Media** | Comportamiento incorrecto no bloqueante | Status HTTP incorrecto pero respuesta correcta |
| **Baja** | Detalle menor / mejora | Mensaje de error poco descriptivo |

### 9.2 Ciclo de vida del defecto

```
Detectado → Reportado (GitHub Issue) → Asignado → En corrección
    → Verificado por QC → Cerrado
```

### 9.3 Información requerida en cada defecto

- **TC ID** que lo detectó
- **Ambiente** donde se reproduce
- **Pasos para reproducir** (request exacto desde Bruno)
- **Resultado esperado** vs **resultado obtenido**
- **Severidad** y **prioridad**
- **Evidencia** (screenshot del response en Bruno)

---

## 10. Riesgos y Mitigaciones

| Riesgo | Probabilidad | Impacto | Mitigación |
|--------|-------------|---------|------------|
| Dependencia de orden entre tests (token del login requerido para todos) | Alta | Alto | Bruno propaga variables automáticamente; ejecutar siempre desde TC-AUTH-005 |
| Tests de gamificación dependen de completar tareas (TC-TASK-011) | Alta | Medio | La colección Bruno ejecuta los módulos en orden secuencial |
| Estado de Redis no limpio entre ejecuciones (sesión Focus activa) | Media | Medio | Agregar TC de cleanup al inicio: `POST /focus/stop` si hay sesión activa |
| Trigger de BD para NN limit puede fallar si los datos no coinciden | Baja | Alto | Crear usuario nuevo por sesión para evitar contaminación de datos |
| Smart-Nudge (10 min) no puede probarse en tiempo real | Alta | Bajo | Fuera del alcance — verificación por inspección de código y logs |

---

## 11. Entregables de QC

| Documento | ID | Estado |
|-----------|-----|--------|
| Plan de Pruebas | QC-001 | ✅ Este documento |
| Casos de Prueba detallados | QC-002 | Pendiente |
| Matriz de Trazabilidad | QC-003 | Pendiente |
| Colección Bruno | `bruno/` | Pendiente |
| Plantilla de Reporte de Ejecución | QC-004 | Pendiente |

---

## 12. Roles y Responsabilidades

| Rol | Responsabilidad |
|-----|----------------|
| **QC Lead** | Mantener este plan, aprobar criterios de salida, firmar reportes |
| **QC Analyst** | Ejecutar la suite, reportar defectos, actualizar casos de prueba |
| **Dev Lead** | Corregir defectos P1/P2, verificar correcciones |
| **Dev (feature owner)** | Proporcionar contexto técnico para defectos complejos |

---

## Historial de Revisiones

| Versión | Fecha | Autor | Cambios |
|---------|-------|-------|---------|
| 1.0 | Abril 2026 | José Luis Negrete | Versión inicial — cubre S3–S8 (API REST completa) |

---

*QC-001 Plan de Pruebas — MindFlow API v1.0*  
*Próximo documento: QC-002 Especificación de Casos de Prueba*