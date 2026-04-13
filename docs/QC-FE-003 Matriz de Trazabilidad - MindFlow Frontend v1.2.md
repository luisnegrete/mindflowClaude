# QC-FE-003 — Matriz de Trazabilidad
## MindFlow Frontend v1.2

| Campo        | Valor                                              |
|-------------|----------------------------------------------------|
| Documento   | QC-FE-003                                          |
| Versión     | 1.2                                                |
| Fecha       | 2026-04-11                                         |
| Autor       | José Luis Negrete                                  |
| Proyecto    | MindFlow Frontend — Sprints S9–S13                 |
| Referencia  | QC-FE-001 Plan de Pruebas Frontend v1.2            |
|             | QC-FE-002 Especificación de Casos de Prueba Frontend v1.2 |
|             | Documentación Técnica Frontend MindFlow v1.2       |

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

Este documento establece la trazabilidad bidireccional entre los requisitos de la UI de MindFlow v1.2 y los casos de prueba definidos en QC-FE-002. Permite:

- Verificar que **cada requisito tiene al menos un caso de prueba** que lo valide.
- Identificar **requisitos sin cobertura** (gaps) antes de iniciar la ejecución.
- Analizar el **impacto de un defecto**: dado un TC fallido, saber qué requisitos están en riesgo.
- Demostrar al stakeholder la **completitud del plan de pruebas frontend**.

**Alcance**: Sprints S9 (Quick-In + Inbox), S10 (Inbox mejorado + swipe-to-delete), S11 (Contenedor Semanal + Tareas Rezagadas), S12 (Enriquecimiento de Tarea — edición completa + límite No Negociables), S13 (Modo Enfoque — Smart Pick, Focus Timer con Web Worker y STOMP WebSocket, Stop Focus Modal). Incluye autenticación frontend, dark mode y comportamiento responsive. No incluye pruebas de accesibilidad (WCAG) ni pruebas de performance Lighthouse (fuera de alcance v1.2; ver GAP-FE-004).

---

## 2. Catálogo de requisitos

### 2.1 Requisitos Funcionales — Frontend (RF-FE)

| ID        | Descripción resumida                                                                                | Sprint | Módulo      |
|-----------|-----------------------------------------------------------------------------------------------------|--------|-------------|
| RF-FE-001 | Registro UI: formulario con validación en tiempo real; errores inline por campo                     | S9     | Auth        |
| RF-FE-002 | Login UI: formulario; token almacenado en cookie httpOnly; Zustand hidratado tras login             | S9     | Auth        |
| RF-FE-003 | Refresh transparente: interceptor axios renueva access token sin interrumpir al usuario             | S9     | Auth        |
| RF-FE-004 | Logout multi-tab: CrossTabLogoutListener propaga logout a todas las pestañas abiertas               | S9     | Auth        |
| RF-FE-005 | Protección de rutas: middleware Next.js redirige a `/login` si no hay cookie `mindflow_access`      | S9     | Auth        |
| RF-FE-006 | Quick-In: captura de tarea con solo título; Optimistic UI (aparece en Inbox antes de respuesta API) | S9     | Quick-In    |
| RF-FE-007 | Inbox: lista de tareas RAW; swipe-to-delete con confirmación; Optimistic UI en eliminación          | S10    | Inbox       |
| RF-FE-008 | Planificación desde Inbox: selector de día (lunes–viernes de semana actual); días pasados deshabilitados | S10 | Inbox       |
| RF-FE-009 | Drag & Drop desde Inbox a columna de día del contenedor semanal; solo desde handle                  | S11    | Semanal     |
| RF-FE-010 | Contenedor semanal: columnas lunes–domingo; navegación ±semanas; scroll horizontal en móvil        | S11    | Semanal     |
| RF-FE-011 | Botón "Hoy": resalta día actual con anillo visual y hace scroll/focus a la columna del día          | S11    | Semanal     |
| RF-FE-012 | Restricción de días pasados: no se puede soltar drag ni usar selector en días de semanas anteriores | S11    | Semanal     |
| RF-FE-013 | Tareas Rezagadas: lista de tareas PENDING/IN_PROGRESS/PAUSED de semanas pasadas                    | S11    | Rezagadas   |
| RF-FE-014 | Retomar tarea rezagada: acción que devuelve tarea a Inbox (estado RAW); Optimistic UI               | S11    | Rezagadas   |
| RF-FE-015 | Diferir tarea rezagada: `POST /planning/tasks/{id}/defer`; Optimistic UI + rollback en error       | S11    | Rezagadas   |
| RF-FE-016 | Dark Mode: toggle persistente en `localStorage`; aplica clase `dark` al `<html>`                   | S9–S11 | UI Global   |
| RF-FE-017 | Diseño responsive: funcional en 320 px–1440 px sin overflow horizontal                             | S9–S11 | UI Global   |
| RF-FE-018 | Panel de edición de tarea (TaskEditPanel): editar título, descripción, prioridad, tiempo estimado, categoría, toggle NN; overlay flotante en Inbox y cards de día | S12 | Enriquecimiento |
| RF-FE-019 | Límite 3 tareas No Negociables por día: bloqueo en drag&drop, en planificación por botón y toggle NN deshabilitado en edición | S12 | Enriquecimiento |
| RF-FE-020 | Smart Pick Panel: lista de candidatas del día (PENDING con targetDate ≤ hoy + siempre IN_PROGRESS/PAUSED); barra de capacidad; colores por status; clic inicia Focus Timer | S13 | Focus |
| RF-FE-021 | Focus Timer View: cronómetro Web Worker preciso en background; título de pestaña ⏱ MM:SS / ⏸ Pausado; estados ACTIVE (fondo verde) / PAUSED (fondo amarillo); controles start/pause/resume/stop/abandon | S13 | Focus |
| RF-FE-022 | Smart-Nudge banner en FocusTimerView al recibir mensaje STOMP + notificación nativa del OS; botón dismiss | S13 | Focus |
| RF-FE-023 | beforeunload + fetch keepalive: pausa automática de la sesión al cerrar la pestaña con sesión activa | S13 | Focus |
| RF-FE-024 | Recuperación de sesión: al entrar al timer con sesión existente en Redis, carga `accumulatedSeconds` desde `focusElapsedSeconds` de la BD y estado correcto | S13 | Focus |
| RF-FE-025 | Stop Focus Modal: sliders cognitiveLoad y happinessScore (1–5); campo opcional interruptionNote; llama POST /focus/stop + PATCH status COMPLETED al guardar | S13 | Focus |
| RF-FE-026 | DayColumn muestra tiempo estimado total del día junto al contador NN (`NN X/3  · Xh Xm`) usando `formatMinutes()` local | S13 | Semanal |

### 2.2 Requisitos No Funcionales — Frontend (RNF-FE)

| ID         | Descripción resumida                                                                       | Sprint | Categoría       |
|------------|--------------------------------------------------------------------------------------------|--------|-----------------|
| RNF-FE-01  | Optimistic UI: feedback visual en < 300 ms sin esperar respuesta del servidor              | S9–S12 | Rendimiento     |
| RNF-FE-02  | Hidratación Zustand: sin flash de contenido incorrecto antes de completar rehydration      | S9     | UX/Consistencia |
| RNF-FE-03  | Zona horaria local: fechas calculadas con partes locales del `Date` (no `toISOString()`)   | S10–S11| Corrección      |
| RNF-FE-04  | Rollback en error: si la API falla, la UI revierte al estado previo sin recargar página    | S9–S12 | Resiliencia     |
| RNF-FE-05  | Query cache compartido: invalidaciones de TanStack Query actualizan todas las vistas relevantes | S9–S12 | Consistencia    |
| RNF-FE-06  | Categorías cacheadas con `staleTime: Infinity`: `GET /categories` se ejecuta una sola vez por sesión | S12 | Rendimiento     |
| RNF-FE-07  | STOMP WebSocket con heartbeat condicional (solo si `document.hasFocus() && idleMs < 60_000`) + polling fallback GET /focus/session cada 30s cuando la pestaña está en background | S13 | Resiliencia     |
| RNF-FE-08  | `startLockRef` como mutex en `useFocusTimer.start()`: previene doble invocación por React StrictMode | S13 | Corrección      |
| RNF-FE-09  | `FOCUS_SESSION_QUERY_KEY` invalidado antes de `onClose()` para sincronizar caché tras finalizar sesión y evitar UI desactualizada | S13 | Consistencia    |

---

## 3. Matriz RF → Casos de prueba

> Lectura: cada fila muestra los TCs que validan ese requisito.
> **Cobertura mínima aceptable**: al menos 1 TC P1 por RF crítico.

| Req.      | Descripción (resumen)                                   | TCs asociados                                                                                | P1 | Total TCs |
|-----------|---------------------------------------------------------|----------------------------------------------------------------------------------------------|----|-----------|
| RF-FE-001 | Registro UI con validaciones inline                     | TC-FE-AUTH-001, TC-FE-AUTH-002, TC-FE-AUTH-003, TC-FE-AUTH-004, TC-FE-AUTH-005              | 5  | 5         |
| RF-FE-002 | Login UI + cookie + Zustand                             | TC-FE-AUTH-006, TC-FE-AUTH-007, TC-FE-AUTH-008, TC-FE-AUTH-009                              | 4  | 4         |
| RF-FE-003 | Refresh transparente via interceptor                    | TC-FE-AUTH-010                                                                               | 1  | 1         |
| RF-FE-004 | Logout multi-tab (CrossTabLogoutListener)               | TC-FE-AUTH-009, TC-FE-AUTH-011, TC-FE-AUTH-012                                               | 3  | 3         |
| RF-FE-005 | Protección de rutas (middleware)                        | TC-FE-AUTH-008                                                                               | 1  | 1         |
| RF-FE-006 | Quick-In con Optimistic UI                              | TC-FE-QI-001, TC-FE-QI-002, TC-FE-QI-003, TC-FE-QI-004, TC-FE-QI-005, TC-FE-QI-006, TC-FE-QI-007 | 5 | 7 |
| RF-FE-007 | Inbox: lista RAW + swipe-to-delete + Optimistic UI      | TC-FE-INBOX-001, TC-FE-INBOX-002, TC-FE-INBOX-003, TC-FE-INBOX-004, TC-FE-INBOX-005, TC-FE-INBOX-006, TC-FE-INBOX-007, TC-FE-INBOX-008, TC-FE-INBOX-009, TC-FE-INBOX-010 | 6 | 10 |
| RF-FE-008 | Selector de día desde Inbox; días pasados deshabilitados | TC-FE-INBOX-011, TC-FE-INBOX-012, TC-FE-INBOX-013                                           | 3  | 3         |
| RF-FE-009 | Drag & Drop Inbox → columna de día (solo handle)        | TC-FE-INBOX-014, TC-FE-INBOX-015, TC-FE-WK-013, TC-FE-WK-014, TC-FE-WK-015, TC-FE-WK-016  | 4  | 6         |
| RF-FE-010 | Contenedor semanal: columnas + navegación + scroll      | TC-FE-WK-001, TC-FE-WK-002, TC-FE-WK-003, TC-FE-WK-004, TC-FE-WK-005, TC-FE-WK-006, TC-FE-WK-007, TC-FE-WK-008 | 5 | 8 |
| RF-FE-026 | DayColumn tiempo estimado + NN                          | TC-FE-WK-018                                                                                                       | 0 | 1 |
| RF-FE-011 | Botón "Hoy"                                             | TC-FE-WK-009, TC-FE-WK-010                                                                   | 2  | 2         |
| RF-FE-012 | Restricción días pasados (drop + selector)              | TC-FE-INBOX-011, TC-FE-INBOX-015, TC-FE-WK-011, TC-FE-WK-012                                | 4  | 4         |
| RF-FE-013 | Lista tareas rezagadas                                  | TC-FE-OVD-001, TC-FE-OVD-002, TC-FE-OVD-003                                                 | 3  | 3         |
| RF-FE-014 | Retomar tarea rezagada (Optimistic UI)                  | TC-FE-OVD-004, TC-FE-OVD-005, TC-FE-OVD-006                                                 | 2  | 3         |
| RF-FE-015 | Diferir tarea rezagada (Optimistic UI + rollback)       | TC-FE-OVD-007, TC-FE-OVD-008, TC-FE-OVD-009, TC-FE-OVD-010                                 | 3  | 4         |
| RF-FE-016 | Dark Mode toggle persistente                            | TC-FE-DM-001, TC-FE-DM-002, TC-FE-DM-003, TC-FE-DM-004, TC-FE-DM-005                       | 1  | 5         |
| RF-FE-017 | Diseño responsive 320–1440 px                           | TC-FE-RESP-001, TC-FE-RESP-002, TC-FE-RESP-003, TC-FE-RESP-004                               | 0  | 4         |
| RF-FE-018 | Panel de edición de tarea (overlay flotante + campos)   | TC-FE-ENRICH-001, TC-FE-ENRICH-002, TC-FE-ENRICH-003, TC-FE-ENRICH-004, TC-FE-ENRICH-005, TC-FE-ENRICH-006, TC-FE-ENRICH-007, TC-FE-ENRICH-008, TC-FE-ENRICH-009, TC-FE-ENRICH-010, TC-FE-ENRICH-011, TC-FE-ENRICH-012 | 2 | 12 |
| RF-FE-019 | Límite 3 NN por día (drag, planificación, toggle)       | TC-FE-NN-001, TC-FE-NN-002, TC-FE-NN-003                                                     | 1  | 3         |
| RF-FE-020 | Smart Pick Panel (candidatas + barra + inicia timer)    | TC-FE-SP-001, TC-FE-SP-002, TC-FE-SP-003, TC-FE-SP-004, TC-FE-SP-005, TC-FE-SP-006, TC-FE-E2E-004 | 2 | 7      |
| RF-FE-021 | Focus Timer View (Web Worker, título, controles, colores)| TC-FE-FT-001, TC-FE-FT-002, TC-FE-FT-003, TC-FE-FT-004, TC-FE-FT-005, TC-FE-FT-006, TC-FE-FT-007, TC-FE-FT-008, TC-FE-FT-010, TC-FE-SP-005, TC-FE-E2E-004 | 5 | 11 |
| RF-FE-022 | Smart-Nudge banner + OS notification                    | TC-FE-FT-009                                                                                  | 0  | 1         |
| RF-FE-023 | beforeunload + fetch keepalive                          | TC-FE-FT-012                                                                                  | 0  | 1         |
| RF-FE-024 | Recuperación de sesión (accumulatedSeconds)             | TC-FE-FT-006, TC-FE-FT-011                                                                    | 0  | 2         |
| RF-FE-025 | Stop Focus Modal (sliders + registro TaskLog)           | TC-FE-SFM-001, TC-FE-SFM-002, TC-FE-SFM-003, TC-FE-SFM-004, TC-FE-FT-007, TC-FE-E2E-004    | 2  | 6         |

---

## 4. Matriz RNF → Casos de prueba

| Req.       | Descripción (resumen)                           | TCs asociados                                                                        | P1 | Total TCs |
|------------|-------------------------------------------------|--------------------------------------------------------------------------------------|----|-----------|
| RNF-FE-01  | Optimistic UI < 300 ms feedback                 | TC-FE-QI-002, TC-FE-INBOX-004, TC-FE-OVD-005, TC-FE-OVD-008                        | 3  | 4         |
| RNF-FE-02  | Hidratación Zustand sin flash                   | TC-FE-AUTH-006 _(verificar que `_hasHydrated` true antes de renderizar contenido)_  | 1  | 1         |
| RNF-FE-03  | Zona horaria local en fechas                    | TC-FE-INBOX-012, TC-FE-WK-012 _(verificar con UTC-5/UTC-6)_                         | 1  | 2         |
| RNF-FE-04  | Rollback en error de API                        | TC-FE-QI-006, TC-FE-INBOX-009, TC-FE-OVD-006, TC-FE-OVD-009                        | 4  | 4         |
| RNF-FE-05  | Invalidaciones TanStack Query sincronizadas     | TC-FE-OVD-008, TC-FE-OVD-010, TC-FE-INBOX-015 _(clon en Inbox tras defer)_         | 2  | 3         |
| RNF-FE-06  | Categorías cacheadas `staleTime: Infinity`      | TC-FE-ENRICH-011 _(verificar single GET /categories por sesión)_                    | 0  | 1         |
| RNF-FE-07  | STOMP heartbeat condicional + polling fallback  | TC-FE-FT-002 _(background tab)_, TC-FE-FT-009 _(STOMP / polling fallback)_         | 0  | 2         |
| RNF-FE-08  | startLockRef mutex (React StrictMode)           | TC-FE-FT-001 _(verificar no-doble-sesión en dev mode)_                              | 0  | 1         |
| RNF-FE-09  | FOCUS_SESSION_QUERY_KEY invalidado antes de onClose | TC-FE-FT-011 _(caché coherente tras finalizar o recargar)_                      | 0  | 1         |

---

## 5. Matriz TC → Requisitos (inversa)

> Lectura: dado un TC, qué requisitos valida.

### Módulo AUTH

| TC ID             | Título (resumen)                                          | Requisitos validados        |
|-------------------|-----------------------------------------------------------|-----------------------------|
| TC-FE-AUTH-001    | Registro exitoso — campos completos                       | RF-FE-001                   |
| TC-FE-AUTH-002    | Registro email ya registrado → error inline               | RF-FE-001                   |
| TC-FE-AUTH-003    | Registro password < 8 chars → error inline                | RF-FE-001                   |
| TC-FE-AUTH-004    | Registro email formato inválido → error inline            | RF-FE-001                   |
| TC-FE-AUTH-005    | Registro campos vacíos → botón deshabilitado              | RF-FE-001                   |
| TC-FE-AUTH-006    | Login exitoso → redirección a /dashboard                  | RF-FE-002, RNF-FE-02        |
| TC-FE-AUTH-007    | Login credenciales incorrectas → mensaje de error         | RF-FE-002                   |
| TC-FE-AUTH-008    | Acceso directo a /dashboard sin sesión → redirige /login  | RF-FE-002, RF-FE-005        |
| TC-FE-AUTH-009    | Logout limpia cookie y store → redirige /login            | RF-FE-002, RF-FE-004        |
| TC-FE-AUTH-010    | Token expirado en request → refresh transparente          | RF-FE-003, RNF-FE-04        |
| TC-FE-AUTH-011    | Logout en pestaña A → pestaña B redirige a /login         | RF-FE-004                   |
| TC-FE-AUTH-012    | Refresh token expirado → logout automático                | RF-FE-003, RF-FE-004        |

### Módulo QUICK-IN

| TC ID          | Título (resumen)                                          | Requisitos validados        |
|----------------|-----------------------------------------------------------|-----------------------------|
| TC-FE-QI-001   | Captura tarea con solo título → aparece en Inbox          | RF-FE-006                   |
| TC-FE-QI-002   | Optimistic UI: tarea aparece antes de respuesta API       | RF-FE-006, RNF-FE-01        |
| TC-FE-QI-003   | Campo vacío → botón deshabilitado (sin submit)            | RF-FE-006                   |
| TC-FE-QI-004   | Campo se limpia tras submit exitoso                       | RF-FE-006                   |
| TC-FE-QI-005   | Envío con Enter funciona igual que botón                  | RF-FE-006                   |
| TC-FE-QI-006   | Error de red → rollback (tarea desaparece del Inbox)      | RF-FE-006, RNF-FE-04        |
| TC-FE-QI-007   | Tareas Quick-In aparecen al tope del Inbox                | RF-FE-006                   |

### Módulo INBOX

| TC ID              | Título (resumen)                                               | Requisitos validados         |
|--------------------|----------------------------------------------------------------|------------------------------|
| TC-FE-INBOX-001    | Lista tareas RAW del usuario                                   | RF-FE-007                    |
| TC-FE-INBOX-002    | Inbox vacío muestra mensaje "Sin tareas"                       | RF-FE-007                    |
| TC-FE-INBOX-003    | Swipe-to-delete revela botón eliminar                          | RF-FE-007                    |
| TC-FE-INBOX-004    | Eliminar tarea → Optimistic UI (desaparece inmediatamente)     | RF-FE-007, RNF-FE-01         |
| TC-FE-INBOX-005    | Confirmar eliminación en modal                                 | RF-FE-007                    |
| TC-FE-INBOX-006    | Cancelar eliminación en modal — tarea permanece               | RF-FE-007                    |
| TC-FE-INBOX-007    | Tarea eliminada no reaparece tras invalidation                 | RF-FE-007                    |
| TC-FE-INBOX-008    | Pull-to-refresh recarga la lista                               | RF-FE-007                    |
| TC-FE-INBOX-009    | Error de red en eliminación → rollback (tarea reaparece)       | RF-FE-007, RNF-FE-04         |
| TC-FE-INBOX-010    | Múltiples tareas conservan orden tras refresh                  | RF-FE-007                    |
| TC-FE-INBOX-011    | Selector de día muestra lunes–viernes; días pasados gris/disabled | RF-FE-008, RF-FE-012, RNF-FE-03 |
| TC-FE-INBOX-012    | Planificar tarea para día válido → PENDING + planningWeek      | RF-FE-008, RNF-FE-03         |
| TC-FE-INBOX-013    | Planificar para día pasado no disponible en selector           | RF-FE-008, RF-FE-012         |
| TC-FE-INBOX-014    | Drag desde handle → drop en columna futura del semanal         | RF-FE-009                    |
| TC-FE-INBOX-015    | Drop exitoso → tarea aparece en semanal y desaparece del Inbox | RF-FE-009, RF-FE-012, RNF-FE-05 |
| TC-FE-INBOX-016    | Drag sin handle (body de tarjeta) no inicia drag               | RF-FE-009                    |
| TC-FE-INBOX-017    | Ghost de drag muestra título de la tarea                       | RF-FE-009                    |
| TC-FE-INBOX-018    | Cancelar drag (Escape) — tarea permanece en Inbox              | RF-FE-009                    |

### Módulo SEMANAL

| TC ID           | Título (resumen)                                               | Requisitos validados          |
|-----------------|----------------------------------------------------------------|-------------------------------|
| TC-FE-WK-001    | Semana actual visible al entrar a dashboard                    | RF-FE-010                     |
| TC-FE-WK-002    | Columnas lunes–domingo con fecha de cada día                   | RF-FE-010                     |
| TC-FE-WK-003    | Navegación → semana siguiente                                  | RF-FE-010                     |
| TC-FE-WK-004    | Navegación ← semana anterior                                   | RF-FE-010                     |
| TC-FE-WK-005    | Scroll horizontal en pantalla < 768 px                         | RF-FE-010, RF-FE-017          |
| TC-FE-WK-006    | Tareas planificadas aparecen en columna correcta               | RF-FE-010                     |
| TC-FE-WK-007    | Columna de semana pasada muestra tareas pero no permite editar | RF-FE-010, RF-FE-012          |
| TC-FE-WK-008    | Loading skeleton mientras carga datos de la semana             | RF-FE-010                     |
| TC-FE-WK-009    | Botón "Hoy" resalta columna del día actual                     | RF-FE-011                     |
| TC-FE-WK-010    | Botón "Hoy" vuelve a semana actual desde semana futura         | RF-FE-011                     |
| TC-FE-WK-011    | Columna de día pasado no acepta drop (cursor no-drop)          | RF-FE-012, RNF-FE-03          |
| TC-FE-WK-012    | Restricción día pasado respeta zona horaria local (UTC-5/UTC-6)| RF-FE-012, RNF-FE-03          |
| TC-FE-WK-013    | Drop de tarea en columna futura → aparece en columna           | RF-FE-009, RF-FE-010          |
| TC-FE-WK-014    | Drop en mismo día de la semana (re-drop)                       | RF-FE-009                     |
| TC-FE-WK-015    | Drop cancelado a mitad (regresa a Inbox)                       | RF-FE-009                     |
| TC-FE-WK-016    | WeeklyTaskCard no inicia drag (fromInbox=false filtra)         | RF-FE-009                     |
| TC-FE-WK-017    | Indicador de carga en columna mientras se procesa drop         | RF-FE-009, RNF-FE-01          |
| TC-FE-WK-018    | DayColumn: tiempo estimado total del día (`NN X/3 · Xh Xm`) *(v1.2)* | RF-FE-026                |

### Módulo REZAGADAS

| TC ID           | Título (resumen)                                               | Requisitos validados          |
|-----------------|----------------------------------------------------------------|-------------------------------|
| TC-FE-OVD-001   | Lista de tareas rezagadas con datos                            | RF-FE-013                     |
| TC-FE-OVD-002   | Vista vacía cuando no hay rezagadas                            | RF-FE-013                     |
| TC-FE-OVD-003   | Orden: planningWeek ASC, isNonNegotiable DESC                  | RF-FE-013                     |
| TC-FE-OVD-004   | Retomar tarea — tarea pasa a Inbox                             | RF-FE-014                     |
| TC-FE-OVD-005   | Retomar: Optimistic UI (tarea desaparece de rezagadas al instante) | RF-FE-014, RNF-FE-01       |
| TC-FE-OVD-006   | Retomar: rollback si API falla (tarea reaparece en rezagadas)  | RF-FE-014, RNF-FE-04         |
| TC-FE-OVD-007   | Diferir tarea — badge DEFERRED + clon en Inbox                 | RF-FE-015                     |
| TC-FE-OVD-008   | Diferir: Optimistic UI — tarea desaparece de rezagadas y clon aparece en Inbox | RF-FE-015, RNF-FE-01, RNF-FE-05 |
| TC-FE-OVD-009   | Diferir: rollback si `POST /defer` falla (tarea reaparece)     | RF-FE-015, RNF-FE-04         |
| TC-FE-OVD-010   | Tras diferir: OVERDUE_QUERY_KEY e INBOX_QUERY_KEY invalidados  | RF-FE-015, RNF-FE-05         |

### Módulo DARK MODE

| TC ID           | Título (resumen)                                               | Requisitos validados          |
|-----------------|----------------------------------------------------------------|-------------------------------|
| TC-FE-DM-001    | Toggle activa dark mode → clase `dark` en `<html>`             | RF-FE-016                     |
| TC-FE-DM-002    | Toggle desactiva dark mode → clase `dark` removida             | RF-FE-016                     |
| TC-FE-DM-003    | Dark mode persiste tras recarga de página                      | RF-FE-016                     |
| TC-FE-DM-004    | Dark mode persiste entre navegaciones (Inbox ↔ Semanal)        | RF-FE-016                     |
| TC-FE-DM-005    | Todos los colores de la UI respetan paleta dark                | RF-FE-016                     |

### Módulo RESPONSIVE

| TC ID            | Título (resumen)                                               | Requisitos validados          |
|------------------|----------------------------------------------------------------|-------------------------------|
| TC-FE-RESP-001   | Layout correcto en 320 px (móvil pequeño)                      | RF-FE-017                     |
| TC-FE-RESP-002   | Layout correcto en 375 px (iPhone SE)                          | RF-FE-017                     |
| TC-FE-RESP-003   | Layout correcto en 768 px (tablet)                             | RF-FE-017                     |
| TC-FE-RESP-004   | Sin overflow horizontal en ningún breakpoint                   | RF-FE-017                     |

### Módulo E2E

| TC ID            | Título (resumen)                                                                     | Requisitos validados                                          |
|------------------|--------------------------------------------------------------------------------------|---------------------------------------------------------------|
| TC-FE-E2E-001    | Flujo completo: registro → Quick-In → planificar → semana                            | RF-FE-001, RF-FE-002, RF-FE-005, RF-FE-006, RF-FE-007, RF-FE-008, RF-FE-010 |
| TC-FE-E2E-002    | Flujo dark mode + multi-tab logout                                                   | RF-FE-004, RF-FE-016                                          |
| TC-FE-E2E-003    | Flujo completo rezagadas: ver lista → diferir → verificar Inbox + Semanal actualizado | RF-FE-013, RF-FE-014, RF-FE-015, RNF-FE-04, RNF-FE-05       |
| TC-FE-E2E-004    | Smart Pick → Focus → pausar → reanudar → finalizar → verificar BD *(v1.2)* | RF-FE-020, RF-FE-021, RF-FE-025, RNF-FE-09 |

### Módulo ENRIQUECIMIENTO

| TC ID                | Título (resumen)                                                       | Requisitos validados               |
|----------------------|------------------------------------------------------------------------|------------------------------------|
| TC-FE-ENRICH-001     | Abrir panel de edición desde Inbox haciendo clic en el título          | RF-FE-018                          |
| TC-FE-ENRICH-002     | Abrir panel de edición desde card de día haciendo clic en el título    | RF-FE-018                          |
| TC-FE-ENRICH-003     | Guardar tarea con todos los campos completos                           | RF-FE-018, RNF-FE-01               |
| TC-FE-ENRICH-004     | Modal de validación al guardar con campos vacíos                       | RF-FE-018                          |
| TC-FE-ENRICH-005     | Selección y cambio de categoría con dropdown coloreado                 | RF-FE-018, RNF-FE-06               |
| TC-FE-ENRICH-006     | Estado visual claro en selección de prioridad                          | RF-FE-018                          |
| TC-FE-ENRICH-007     | Toggle No Negociable activar y desactivar                              | RF-FE-018, RF-FE-019               |
| TC-FE-ENRICH-008     | Persistencia de valores tras guardar (Inbox)                           | RF-FE-018, RNF-FE-05               |
| TC-FE-ENRICH-009     | Editar tarea planificada sin que desaparezca de la columna             | RF-FE-018                          |
| TC-FE-ENRICH-010     | Cerrar panel con clic en overlay no altera datos                       | RF-FE-018                          |
| TC-FE-ENRICH-011     | Categorías cargadas desde el backend (GET /categories)                 | RF-FE-018, RNF-FE-06               |
| TC-FE-ENRICH-012     | Estimación de tiempo: solo acepta números positivos                    | RF-FE-018                          |

### Módulo NN-LIMIT

| TC ID            | Título (resumen)                                                                | Requisitos validados               |
|------------------|---------------------------------------------------------------------------------|------------------------------------|
| TC-FE-NN-001     | Bloqueo al arrastrar tarea NN a día con 3 NN                                    | RF-FE-019, RNF-FE-01               |
| TC-FE-NN-002     | Bloqueo al planificar tarea NN desde botón de calendario                        | RF-FE-019                          |
| TC-FE-NN-003     | Toggle NN deshabilitado en panel de edición cuando día tiene 3 NN               | RF-FE-019, RF-FE-018               |

### Módulo SMART PICK *(v1.2)*

| TC ID           | Título (resumen)                                               | Requisitos validados               |
|-----------------|----------------------------------------------------------------|------------------------------------|
| TC-FE-SP-001    | Botón "¿Qué hacer ahora?" abre SmartPickPanel                  | RF-FE-020                          |
| TC-FE-SP-002    | Panel muestra tareas PENDING con targetDate ≤ hoy              | RF-FE-020                          |
| TC-FE-SP-003    | Panel muestra siempre IN_PROGRESS y PAUSED sin restricción     | RF-FE-020                          |
| TC-FE-SP-004    | Barra de capacidad del día                                     | RF-FE-020                          |
| TC-FE-SP-005    | Clic en tarea inicia Focus Timer y cierra panel                | RF-FE-020, RF-FE-021               |
| TC-FE-SP-006    | Colores de fondo por status en tarjetas                        | RF-FE-020                          |

### Módulo FOCUS TIMER *(v1.2)*

| TC ID           | Título (resumen)                                               | Requisitos validados               |
|-----------------|----------------------------------------------------------------|------------------------------------|
| TC-FE-FT-001    | Iniciar sesión abre FocusTimerView; cronómetro arranca         | RF-FE-021, RNF-FE-08               |
| TC-FE-FT-002    | Cronómetro avanza en background (Web Worker)                   | RF-FE-021, RNF-FE-07               |
| TC-FE-FT-003    | Título de pestaña ⏱ MM:SS durante sesión ACTIVE               | RF-FE-021                          |
| TC-FE-FT-004    | Pausar: fondo amarillo + cronómetro detenido + título ⏸        | RF-FE-021                          |
| TC-FE-FT-005    | Reanudar: fondo verde + cronómetro retoma                      | RF-FE-021                          |
| TC-FE-FT-006    | Elapsed acumulado cargado en inicio (accumulatedSeconds)       | RF-FE-021, RF-FE-024               |
| TC-FE-FT-007    | Finalizar abre StopFocusModal                                  | RF-FE-021, RF-FE-025               |
| TC-FE-FT-008    | Abandon cierra timer sin modal; tarea PAUSED; sin TaskLog      | RF-FE-021                          |
| TC-FE-FT-009    | Nudge banner STOMP + polling fallback + dismiss                | RF-FE-022, RNF-FE-07               |
| TC-FE-FT-010    | Título de pestaña restaurado al cerrar FocusTimerView          | RF-FE-021                          |
| TC-FE-FT-011    | Recuperación de sesión al recargar página                      | RF-FE-024, RNF-FE-09               |
| TC-FE-FT-012    | beforeunload: cerrar pestaña pausa en BD                       | RF-FE-023                          |

### Módulo STOP FOCUS MODAL *(v1.2)*

| TC ID           | Título (resumen)                                               | Requisitos validados               |
|-----------------|----------------------------------------------------------------|------------------------------------|
| TC-FE-SFM-001   | Modal muestra sliders cognitiveLoad y happinessScore           | RF-FE-025                          |
| TC-FE-SFM-002   | Guardar registra TaskLog y completa la tarea                   | RF-FE-025, RNF-FE-09               |
| TC-FE-SFM-003   | interruptionNote opcional: guardar sin rellenar → sin error    | RF-FE-025                          |
| TC-FE-SFM-004   | Cancelar: regresa al timer sin crear TaskLog                   | RF-FE-025                          |

---

## 6. Análisis de cobertura

### 6.1 Cobertura por requisito funcional

| Req.      | TCs totales | TCs P1 | Estado de cobertura               |
|-----------|-------------|--------|-----------------------------------|
| RF-FE-001 | 5           | 5      | ✅ Cubierto                       |
| RF-FE-002 | 4           | 4      | ✅ Cubierto                       |
| RF-FE-003 | 1           | 1      | ✅ Cubierto                       |
| RF-FE-004 | 3           | 3      | ✅ Cubierto                       |
| RF-FE-005 | 1           | 1      | ✅ Cubierto                       |
| RF-FE-006 | 7           | 5      | ✅ Cubierto                       |
| RF-FE-007 | 10          | 6      | ✅ Cubierto                       |
| RF-FE-008 | 3           | 3      | ✅ Cubierto                       |
| RF-FE-009 | 6           | 4      | ✅ Cubierto                       |
| RF-FE-010 | 8           | 5      | ✅ Cubierto                       |
| RF-FE-011 | 2           | 2      | ✅ Cubierto                       |
| RF-FE-012 | 4           | 4      | ✅ Cubierto                       |
| RF-FE-013 | 3           | 3      | ✅ Cubierto                       |
| RF-FE-014 | 3           | 2      | ✅ Cubierto                       |
| RF-FE-015 | 4           | 3      | ✅ Cubierto                       |
| RF-FE-016 | 5           | 1      | ⚠️ Solo 1 P1 — ver GAP-FE-001    |
| RF-FE-017 | 4           | 0      | ⚠️ Solo P2 — ver GAP-FE-002       |
| RF-FE-018 | 12          | 2      | ✅ Cubierto                       |
| RF-FE-019 | 3           | 1      | ✅ Cubierto                       |
| RF-FE-020 | 7           | 2      | ✅ Cubierto                       |
| RF-FE-021 | 11          | 5      | ✅ Cubierto                       |
| RF-FE-022 | 1           | 0      | ⚠️ Solo P2 — S13, por diseño      |
| RF-FE-023 | 1           | 0      | ⚠️ Solo P2 — S13, por diseño      |
| RF-FE-024 | 2           | 0      | ⚠️ Solo P2 — S13, por diseño      |
| RF-FE-025 | 6           | 2      | ✅ Cubierto                       |
| RF-FE-026 | 1           | 0      | ⚠️ Solo P3 — visual, no bloquea   |

**Resumen RF**: 19 de 26 requisitos tienen cobertura P1 directa. 7 tienen cobertura solo P2/P3 (2 pre-S13 con observaciones; 5 de S13 por diseño). 0 sin cobertura.

### 6.2 Cobertura por requisito no funcional

| Req.       | TCs totales | Estado de cobertura                                           |
|------------|-------------|---------------------------------------------------------------|
| RNF-FE-01  | 4           | ✅ Cubierto (Optimistic UI con Slow 3G en DevTools)           |
| RNF-FE-02  | 1           | ✅ Cubierto (verificar `_hasHydrated` en Zustand)             |
| RNF-FE-03  | 2           | ✅ Cubierto (incluye verificación UTC-5/UTC-6)                |
| RNF-FE-04  | 4           | ✅ Cubierto (rollback en Quick-In, Inbox, Retomar, Diferir)   |
| RNF-FE-05  | 3           | ✅ Cubierto (cache invalidation tras defer verificado)        |
| RNF-FE-06  | 1           | ✅ Cubierto (DevTools Network — single GET /categories)       |
| RNF-FE-07  | 2           | ⚠️ Solo P2 — heartbeat + polling (S13, por diseño)           |
| RNF-FE-08  | 1           | ⚠️ Solo P2 — startLockRef (S13, verificación dev mode)       |
| RNF-FE-09  | 1           | ⚠️ Solo P2 — cache invalidation (S13, por diseño)            |

### 6.3 Resumen global de cobertura

```
Total requisitos RF-FE:       26
  Con cobertura P1:           19  (73%)
  Solo P2/P3:                  7  (27%)
  Sin cobertura:               0   (0%)

Total requisitos RNF-FE:       9
  Con cobertura explícita:     9 (100%)
  Sin cobertura:               0   (0%)

Total casos de prueba:       115
  Prioridad P1:               35  (30%)
  Prioridad P2:               60  (52%)
  Prioridad P3:               20  (17%)
```

---

## 7. Requisitos sin cobertura / gaps identificados

### GAP-FE-001 — RF-FE-016 (Dark Mode) con solo 1 TC P1

| Campo          | Detalle |
|----------------|---------|
| **Requisito**  | RF-FE-016 — Dark Mode toggle persistente |
| **Gap**        | TC-FE-DM-001 es el único P1; TC-FE-DM-002 a DM-005 son P2/P3. La persistencia de preferencia no es bloqueante para el flujo principal |
| **Riesgo**     | Bajo — el módulo es puramente de presentación |
| **Acción**     | Elevar TC-FE-DM-003 a P1 si la persistencia del tema es un requisito contractual del stakeholder |

---

### GAP-FE-002 — RF-FE-017 (Responsive) sin TC P1

| Campo          | Detalle |
|----------------|---------|
| **Requisito**  | RF-FE-017 — Diseño responsive 320–1440 px |
| **Gap**        | TC-FE-RESP-001 a TC-FE-RESP-004 son P2; las pruebas visuales en múltiples breakpoints son costosas y no bloquean el flujo funcional |
| **Riesgo**     | Medio en dispositivos de 320 px — el contenedor semanal con columnas puede desbordarse |
| **Acción**     | Ejecutar TC-FE-RESP-001 en cada merge a `main`; considerar snapshot testing con Storybook para regresión visual |

---

### GAP-FE-003 — Drag & Drop en touch/móvil sin cobertura explícita

| Campo          | Detalle |
|----------------|---------|
| **Requisito**  | RF-FE-009 — Drag & Drop desde Inbox |
| **Gap**        | Los TCs TC-FE-INBOX-014 a TC-FE-WK-017 están definidos para escritorio (mouse). dnd-kit tiene soporte touch pero no hay TCs que lo validen explícitamente en iOS/Android |
| **Riesgo**     | Medio — el drag desde móvil puede comportarse diferente en Safari iOS |
| **Acción**     | Añadir TC-FE-INBOX-019: drag & drop en pantalla touch (iOS Safari, Chrome Android) como P2; verificar que `@dnd-kit/modifiers` no bloquea eventos touch |

---

### GAP-FE-004 — Sin cobertura de accesibilidad (WCAG) ni performance (Lighthouse)

| Campo          | Detalle |
|----------------|---------|
| **Requisito**  | _(No definido en PRD v1.2)_ |
| **Gap**        | No hay TCs de accesibilidad (teclado, lector de pantalla, contraste) ni de performance (Core Web Vitals, Lighthouse score) |
| **Riesgo**     | Bajo para v1.2; puede ser requerido en futuras versiones |
| **Acción**     | Crear QC-FE-004 (Accessibility & Performance) para sprint S12 o posterior, usando `axe-core` y Lighthouse CI |

---

### GAP-FE-005 — Pruebas de internacionalización (i18n) pendientes

| Campo          | Detalle |
|----------------|---------|
| **Requisito**  | _(No definido en PRD v1.2)_ |
| **Gap**        | La aplicación está en español; no hay TCs para verificar fechas/números en locales distintas (en-US, pt-BR) |
| **Riesgo**     | Bajo para v1.2 |
| **Acción**     | Documentar como deuda técnica; si en v1.3 se agrega i18n, crear suite QC-FE-005 |

---

## 8. Trazabilidad Sprint → Requisito → TC

### Sprint S9 — Quick-In, Inbox básico y Auth UI

| Requisito  | TCs nuevos                                                                       |
|------------|---------------------------------------------------------------------------------|
| RF-FE-001  | TC-FE-AUTH-001 a TC-FE-AUTH-005                                                 |
| RF-FE-002  | TC-FE-AUTH-006 a TC-FE-AUTH-009                                                 |
| RF-FE-003  | TC-FE-AUTH-010                                                                  |
| RF-FE-004  | TC-FE-AUTH-011, TC-FE-AUTH-012                                                  |
| RF-FE-005  | TC-FE-AUTH-008 _(ya incluido en RF-FE-002)_                                     |
| RF-FE-006  | TC-FE-QI-001 a TC-FE-QI-007                                                    |
| RF-FE-016  | TC-FE-DM-001 a TC-FE-DM-005                                                    |
| RNF-FE-02  | TC-FE-AUTH-006                                                                  |
| RNF-FE-04  | TC-FE-QI-006                                                                    |

**TCs nuevos S9**: 27

---

### Sprint S10 — Inbox completo + Swipe-to-Delete + Selector de Día

| Requisito  | TCs nuevos                                                                       |
|------------|---------------------------------------------------------------------------------|
| RF-FE-007  | TC-FE-INBOX-001 a TC-FE-INBOX-010                                               |
| RF-FE-008  | TC-FE-INBOX-011 a TC-FE-INBOX-013                                               |
| RF-FE-017  | TC-FE-RESP-001 a TC-FE-RESP-004                                                 |
| RNF-FE-01  | TC-FE-INBOX-004                                                                 |
| RNF-FE-03  | TC-FE-INBOX-012                                                                 |
| RNF-FE-04  | TC-FE-INBOX-009                                                                 |

**TCs nuevos S10**: 18 | + regresión S9 (27) = **45 en ejecución**

---

### Sprint S11 — Contenedor Semanal + Drag & Drop + Tareas Rezagadas

| Requisito  | TCs nuevos                                                                       |
|------------|---------------------------------------------------------------------------------|
| RF-FE-009  | TC-FE-INBOX-014 a TC-FE-INBOX-018, TC-FE-WK-013 a TC-FE-WK-017                 |
| RF-FE-010  | TC-FE-WK-001 a TC-FE-WK-008                                                    |
| RF-FE-011  | TC-FE-WK-009, TC-FE-WK-010                                                     |
| RF-FE-012  | TC-FE-WK-011, TC-FE-WK-012                                                     |
| RF-FE-013  | TC-FE-OVD-001 a TC-FE-OVD-003                                                  |
| RF-FE-014  | TC-FE-OVD-004 a TC-FE-OVD-006                                                  |
| RF-FE-015  | TC-FE-OVD-007 a TC-FE-OVD-010                                                  |
| RNF-FE-01  | TC-FE-OVD-005, TC-FE-OVD-008                                                   |
| RNF-FE-03  | TC-FE-WK-012                                                                    |
| RNF-FE-04  | TC-FE-OVD-006, TC-FE-OVD-009                                                   |
| RNF-FE-05  | TC-FE-OVD-008, TC-FE-OVD-010, TC-FE-INBOX-015                                  |
| E2E        | TC-FE-E2E-001, TC-FE-E2E-002, TC-FE-E2E-003                                    |

**TCs nuevos S11**: 31 | + regresión S10 (18) = **49 en ejecución**

---

### Sprint S12 — Enriquecimiento de Tarea + Límite No Negociables

| Requisito  | TCs nuevos                                                                       |
|------------|---------------------------------------------------------------------------------|
| RF-FE-018  | TC-FE-ENRICH-001 a TC-FE-ENRICH-012                                            |
| RF-FE-019  | TC-FE-NN-001 a TC-FE-NN-003                                                    |
| RNF-FE-06  | TC-FE-ENRICH-011                                                                |

**TCs nuevos S12**: 15 | + regresión S11 (31) = **46 en ejecución**

---

### Sprint S13 — Modo Enfoque (Smart Pick + Focus Timer + Stop Focus Modal)

| Requisito  | TCs nuevos                                                                       |
|------------|---------------------------------------------------------------------------------|
| RF-FE-020  | TC-FE-SP-001 a TC-FE-SP-006                                                     |
| RF-FE-021  | TC-FE-FT-001 a TC-FE-FT-012                                                     |
| RF-FE-022  | TC-FE-FT-009 _(nudge banner + STOMP)_                                           |
| RF-FE-023  | TC-FE-FT-012 _(beforeunload keepalive)_                                         |
| RF-FE-024  | TC-FE-FT-006, TC-FE-FT-011 _(recuperación sesión)_                             |
| RF-FE-025  | TC-FE-SFM-001 a TC-FE-SFM-004                                                  |
| RF-FE-026  | TC-FE-WK-018 _(tiempo estimado DayColumn)_                                      |
| RNF-FE-07  | TC-FE-FT-002, TC-FE-FT-009                                                      |
| RNF-FE-08  | TC-FE-FT-001 _(startLockRef)_                                                   |
| RNF-FE-09  | TC-FE-FT-011, TC-FE-SFM-002                                                    |
| E2E        | TC-FE-E2E-004                                                                   |

**TCs nuevos S13**: 24 | + regresión S12 (15) = **39 en ejecución**

> **Nota**: TC-FE-FT-009 valida tanto RF-FE-022 como RNF-FE-07; TC-FE-FT-012 valida RF-FE-023 (beforeunload).

---

### Resumen de esfuerzo de pruebas por sprint

| Sprint | TCs nuevos | TCs regresión (sprint anterior) | Total ejecución |
|--------|------------|---------------------------------|-----------------|
| S9     | 27         | 0                               | 27              |
| S10    | 18         | 27                              | 45              |
| S11    | 31         | 18                              | 49              |
| S12    | 15         | 31                              | 46              |
| S13    | 24         | 15                              | 39              |

> **Nota**: En entrega final (S13) se recomienda ejecutar la suite completa de **115 TCs**.

---

### Mapa de query keys → TCs que los validan

> Referencia rápida para identificar qué TCs deben ejecutarse si se modifica la lógica de caché.

| Query Key                       | Constante                | TCs que validan su correcto uso                                  |
|---------------------------------|--------------------------|------------------------------------------------------------------|
| `['tasks', 'RAW']`              | `INBOX_QUERY_KEY`        | TC-FE-QI-001, TC-FE-QI-002, TC-FE-INBOX-007, TC-FE-OVD-010     |
| `['planning', 'week', weekDate]`| `weeklyQueryKey(date)`   | TC-FE-WK-006, TC-FE-WK-013, TC-FE-INBOX-015                     |
| `['planning', 'overdue']`       | `OVERDUE_QUERY_KEY`      | TC-FE-OVD-001, TC-FE-OVD-005, TC-FE-OVD-008, TC-FE-OVD-010     |
| `['categories']`                | `CATEGORIES_QUERY_KEY`   | TC-FE-ENRICH-005, TC-FE-ENRICH-011                               |
| `['focus', 'session']`          | `FOCUS_SESSION_QUERY_KEY`| TC-FE-FT-006, TC-FE-FT-011, TC-FE-SFM-002 _(invalidado antes de onClose)_ |
| `['planning', 'smart-pick']`    | `SMART_PICK_QUERY_KEY`   | TC-FE-SP-002, TC-FE-SP-003 _(verifica candidatas devueltas)_     |

---

*Documento QC-FE-003 v1.2 — Trazabilidad completa frontend MindFlow sprints S9–S13. 26 RF-FE, 9 RNF-FE, 115 TCs. Agrega RF-FE-020 a RF-FE-026 y RNF-FE-07 a RNF-FE-09 para Modo Enfoque (S13). Ver QC-FE-001 v1.2 para el plan de pruebas y QC-FE-002 v1.2 para los pasos detallados de cada caso.*