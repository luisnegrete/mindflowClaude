# QC-002 — Plan de Pruebas  
## MindFlow Frontend v1.3

**Proyecto:** MindFlow — Sistema de Soporte Cognitivo  
**Documento:** QC-002 Plan de Pruebas Frontend  
**Versión:** 1.3  
**Autor:** José Luis Negrete  
**Fecha:** Abril 2026  
**Estado:** Activo  
**Sprints cubiertos:** S9 (setup), S10 (Quick-In + Inbox), S11 (Contenedor Semanal + Tareas Rezagadas), S12 (Enriquecimiento de Tarea), S13 (Modo Enfoque + Smart Pick + Focus Timer), S14 (Analytics Dashboard), S15 (Gamificación UI + Penalizaciones XP)

> **Cambios respecto a v1.2 (S14+S15):** Nuevos módulos Analytics (TC-FE-AN-001/010), Gamification (TC-FE-GAMIF-001/008), UX-Fixes (TC-FE-UX-001/005). §3 actualizado: Analytics y Gamificación pasan de "fuera de alcance" a dentro. Total: ~140 casos (+25 vs v1.2). Referencias actualizadas a PRD v1.5, Backend v1.6, FE v1.3.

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

Este documento establece la estrategia, alcance y metodología de pruebas para el frontend de MindFlow v1.0. Cubre los sprints S9 (setup y autenticación), S10 (Quick-In e Inbox), S11 (Contenedor Semanal, reglas de días pasados y Tareas Rezagadas), S12 (Enriquecimiento de Tarea), S13 (Modo Enfoque: Smart Pick, Focus Timer con Web Worker, STOMP WebSocket y Stop Focus Modal), S14 (Analytics Dashboard: KPI cards, WeeklyChart, cuadrante Flow, CategoryChart) y S15 (Gamificación UI: XpBar, LevelUpModal, LevelDownModal, penalizaciones por racha rota, fixes de UX en SmartPick, StopFocusModal, Inbox y DayColumn).

### 1.2 Contexto del sistema

El frontend de MindFlow es una Single Page Application construida con Next.js 14 App Router. Las pruebas de frontend son **pruebas manuales de interfaz** complementadas con verificación de comportamiento de red (DevTools) y verificación de estado de datos en el backend (psql/DBeaver).

### 1.3 Prerrequisito

El backend debe estar en estado PASS según QC-001 v1.3 antes de ejecutar este plan. El frontend consume la API REST y los resultados dependen directamente de que los endpoints respondan correctamente.

### 1.4 Referencias

| Documento | Versión |
|-----------|---------|
| QC-001 Plan de Pruebas - MindFlow API v1.3.md | 1.6 |
| Documentacion Tecnica Frontend - MindFlow v1.0.md | 1.3 |
| Product Requirements Document PRD - MindFlow v1.3.md | 1.5 |

---

## 2. Objetivos

### 2.1 Objetivos de calidad

1. **Verificar flujos de usuario completos** — el usuario puede completar las tareas principales sin bloqueos: capturar, planificar y retomar tareas.

2. **Validar reglas de negocio en UI** — el frontend bloquea acciones no permitidas por el dominio (arrastrar a días pasados, mostrar solo días futuros en el selector).

3. **Confirmar Optimistic UI** — las acciones se reflejan inmediatamente en la interfaz sin esperar al servidor, y se revierten correctamente si el servidor falla.

4. **Verificar autenticación y protección de rutas** — el usuario no autenticado no puede acceder al dashboard; el logout cierra la sesión en todas las pestañas.

5. **Confirmar responsividad y dark mode** — la interfaz funciona correctamente en mobile y desktop, y el cambio de tema persiste entre sesiones.

6. **Verificar integración con API** — los datos mostrados en la UI corresponden exactamente a los devueltos por el backend.

### 2.2 Métricas de éxito

| Métrica | Objetivo |
|---------|----------|
| Casos de prueba PASS | ≥ 95% |
| Casos de reglas de negocio PASS | 100% |
| Casos de seguridad/autenticación PASS | 100% |
| Flujos E2E completados sin bloqueo | 100% |
| Defectos críticos abiertos | 0 al cierre |

---

## 3. Alcance

### 3.1 Dentro del alcance

- Flujos de autenticación (login, registro, logout, protección de rutas)
- Módulo Quick-In (captura rápida con Optimistic UI)
- Módulo Inbox (listado, drag & drop, swipe, planificación por selector de día flotante, edición flotante, eliminación con confirmación; refresco automático tras Focus Timer)
- Módulo Contenedor Semanal (navegación, botón Hoy, 7 columnas, drag desde Inbox, edición desde card; cálculo de minutos con Math.round)
- Módulo Tareas Rezagadas (visualización, acción Retomar, Optimistic UI)
- Módulo Enriquecimiento de Tarea — S12 (panel flotante: título, descripción, prioridad, categoría, estimados, NN)
- Módulo Smart Pick — S13 (panel de candidatas del día; barra de capacidad; colores por status; inicia Focus Timer; banner de error si asignación falla)
- Módulo Focus Timer — S13 (cronómetro Web Worker preciso en background; título de pestaña ⏱/⏸; estados ACTIVE/PAUSED; controles start/pause/resume/stop/abandon; nudge banner; recuperación de sesión)
- Módulo Stop Focus Modal — S13 (cognitiveLoad, happinessScore, interruptionNote; etiquetas "Fácil"/"Difícil" en extremos de escala; cierre con persistencia via POST /focus/stop)
- Módulo Analytics — S14 (página `/analytics`: KPI cards, WeeklyChart 2 gráficos con tooltips Xh Xm, cuadrante Flow 2×2, CategoryChart donut con "Sin categoría"; sin rectángulo azul en clicks)
- Módulo Gamificación — S15 (XpBar animada en dashboard; LevelUpModal con confetti; LevelDownModal naranja; banner "Racha rota"; streak en header)
- Reglas de negocio visuales (bloqueo de días pasados, límite NN en drag/selector/edición, punto naranja NN, tiempo estimado en DayColumn)
- Dark mode y persistencia de preferencias
- Comportamiento responsive (mobile y desktop)
- Manejo de estados de carga, vacío y error
- Sincronización multi-pestaña (logout)
- beforeunload keepalive: pausa automática al cerrar pestaña con sesión activa

### 3.2 Fuera del alcance

- Pruebas automatizadas E2E con Playwright/Cypress (sprints futuros)
- Pruebas de rendimiento del frontend (Lighthouse, Core Web Vitals)
- Pruebas de Smart-Nudge STOMP en tiempo real (requiere esperar 600s / umbrales reducidos a 180s para pruebas)
- Pruebas de compatibilidad cross-browser exhaustiva (se prueba en Chrome/Safari como representativos)

---

## 4. Estrategia de Pruebas

### 4.1 Tipos de prueba

#### Pruebas de Flujo Manual
El tester ejecuta el flujo como usuario real, verificando que la UI se comporte según los requisitos. Se documenta el resultado en cada caso de prueba.

#### Pruebas de Reglas de Negocio Visual
Verifican que la UI muestra o bloquea correctamente las acciones según las restricciones del dominio. Clave: días pasados bloqueados, botón "Hoy" solo visible fuera de la semana actual.

#### Pruebas de Optimistic UI
Verifican que la UI actualiza inmediatamente sin esperar respuesta del servidor, y que revierte correctamente si el servidor falla.  
**Técnica:** throttling de red (DevTools → Network → Slow 3G / Offline) para observar el comportamiento intermediario.

#### Pruebas de Integración Frontend-Backend
Verifican que los datos mostrados en la UI coinciden con los datos en la BD.  
**Técnica:** acción en UI + consulta SQL para confirmar persistencia.

#### Pruebas de Seguridad
Verifican que las rutas protegidas redirigen a login sin token, y que los datos de un usuario no son visibles para otro.

#### Pruebas de Responsividad
Verifican el layout y usabilidad en viewport mobile (375px–430px) y desktop (1280px+).

### 4.2 Niveles de prioridad

| Prioridad | Criterio | Acción si falla |
|-----------|----------|-----------------|
| **P1 — Crítico** | Bloquea flujo principal del usuario | No se aprueba el sprint |
| **P2 — Alto** | Regla de negocio incorrecta o UX degradada significativamente | Requiere corrección antes del merge |
| **P3 — Medio** | Comportamiento visual incorrecto no bloqueante | Se crea ticket |
| **P4 — Bajo** | Detalle estético o mejora de UX | Backlog |

### 4.3 Niveles de prioridad por módulo

| Módulo | Prioridad | Justificación |
|--------|-----------|---------------|
| Autenticación | P1 | Sin acceso no hay producto |
| Quick-In | P1 | Flujo de captura es el más frecuente |
| Inbox (listado + acciones) | P1 | Flujo principal del usuario |
| Drag & Drop Inbox → Semana | P2 | Funcionalidad diferenciadora |
| Reglas de días pasados | P2 | Regla de negocio crítica |
| Contenedor Semanal (navegación) | P2 | Funcionalidad diferenciadora |
| Tareas Rezagadas | P2 | US-24, US-25 — continuidad sin culpa |
| Enriquecimiento de Tarea (S12) | P1 | US-03 — edición de tarea desde Inbox y vista semanal |
| Límite NN en drag/selector/edición (S12) | P2 | Regla de negocio crítica para planificación sana |
| Smart Pick Panel (S13) | P1 | US-07 — sugerencia de tarea para enfocar |
| Focus Timer View (S13) | P1 | US-09, US-10 — temporizador de enfoque y auto-pause |
| Stop Focus Modal (S13) | P1 | US-10 — registro cognitiveLoad/happinessScore |
| Analytics Dashboard (S14) | P1 | US-14, US-15 — visualización de datos de productividad |
| Gamificación UI (S15) | P1 | US-20, US-22/23 — XP, niveles y celebraciones |
| UX Fixes (S15) | P2 | Correcciones de comportamiento en SmartPick, Inbox, DayColumn |
| Dark Mode | P3 | UX, no bloquea operación |
| Responsive mobile | P3 | Importante pero no bloquea v1 desktop |

---

## 5. Módulos y Cobertura

### 5.1 Módulo AUTH — 12 casos de prueba

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-AUTH-001 | Registro exitoso — redirige a dashboard | P1 | Flujo |
| TC-FE-AUTH-002 | Registro con email duplicado — muestra mensaje de error | P1 | Error UI |
| TC-FE-AUTH-003 | Registro con password < 8 chars — botón deshabilitado o mensaje de error | P2 | Validación UI |
| TC-FE-AUTH-004 | Login con credenciales correctas — redirige a dashboard, muestra username | P1 | Flujo |
| TC-FE-AUTH-005 | Login con credenciales incorrectas — muestra mensaje de error, no redirige | P1 | Error UI |
| TC-FE-AUTH-006 | Acceso directo a /dashboard sin token — redirige a /login | P1 | Seguridad |
| TC-FE-AUTH-007 | Usuario autenticado visita /login — redirige a /dashboard | P2 | Seguridad |
| TC-FE-AUTH-008 | Logout — borra sesión y redirige a /login | P1 | Flujo |
| TC-FE-AUTH-009 | Logout en pestaña A — pestaña B también redirige a /login | P2 | Seguridad |
| TC-FE-AUTH-010 | Token expirado — al hacer acción siguiente se redirige a /login | P2 | Seguridad |
| TC-FE-AUTH-011 | Refresh automático — token expirado se renueva transparentemente | P2 | Integración |
| TC-FE-AUTH-012 | Header muestra username, nivel y XP correctos tras login | P2 | Funcional |

---

### 5.2 Módulo QUICK-IN — 7 casos de prueba

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-QI-001 | Campo Quick-In tiene autofocus al cargar la página | P2 | Funcional |
| TC-FE-QI-002 | Captura con Enter — tarea aparece inmediatamente en Inbox (Optimistic UI) | P1 | Optimistic UI |
| TC-FE-QI-003 | Captura con botón enviar — mismo comportamiento que Enter | P1 | Funcional |
| TC-FE-QI-004 | Campo se limpia inmediatamente tras captura (sin esperar servidor) | P1 | Optimistic UI |
| TC-FE-QI-005 | Input vacío no envía (botón deshabilitado o Enter sin acción) | P1 | Validación UI |
| TC-FE-QI-006 | Error de red — la tarea optimista desaparece y el campo recupera el texto | P2 | Rollback UI |
| TC-FE-QI-007 | La tarea aparece en BD tras la captura (verificar via psql) | P2 | Integración |

---

### 5.3 Módulo INBOX — 18 casos de prueba

#### Listado

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-INBOX-001 | Inbox muestra todas las tareas RAW del usuario | P1 | Funcional |
| TC-FE-INBOX-002 | Inbox vacío muestra mensaje de vacío (no error) | P2 | Estado vacío |
| TC-FE-INBOX-003 | Estado de carga muestra skeleton (no pantalla en blanco) | P2 | Estado carga |

#### Eliminación

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-INBOX-004 | Hover sobre tarjeta muestra botón X (desktop) | P2 | Funcional |
| TC-FE-INBOX-005 | Clic en X — aparece panel de confirmación "¿Eliminar esta tarea?" | P1 | Flujo |
| TC-FE-INBOX-006 | Confirmar eliminación — tarea desaparece inmediatamente (Optimistic UI) | P1 | Optimistic UI |
| TC-FE-INBOX-007 | Cancelar eliminación — tarea permanece, panel desaparece | P1 | Flujo |
| TC-FE-INBOX-008 | Swipe a la izquierda (≥80px) — aparece panel de confirmación | P2 | Táctil |
| TC-FE-INBOX-009 | Swipe < umbral — tarjeta vuelve a posición sin confirmar | P2 | Táctil |

#### Planificación por selector de día

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-INBOX-010 | Botón calendario — despliega selector de días de la semana actual | P2 | Funcional |
| TC-FE-INBOX-011 | Selector solo muestra días desde hoy en adelante (días pasados excluidos) | P2 | Regla negocio |
| TC-FE-INBOX-012 | Seleccionar un día — tarea desaparece de Inbox y aparece en columna correcta del semanal (Optimistic UI) | P1 | Optimistic UI |
| TC-FE-INBOX-013 | Cancelar selector — tarjeta permanece en Inbox | P2 | Funcional |

#### Drag & Drop desde Inbox

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-INBOX-014 | Arrastrar tarjeta desde el handle (6 puntos) a columna de día futuro — tarea se mueve (Optimistic UI) | P2 | Drag & Drop |
| TC-FE-INBOX-015 | Arrastrar a columna de día pasado — drop ignorado (columna no resalta) | P2 | Regla negocio |
| TC-FE-INBOX-016 | Durante el drag — columnas de días pasados no resaltan aunque el cursor las pase | P2 | Visual |
| TC-FE-INBOX-017 | Tarea aparece en BD con planning_week y targetDate correctos tras planificación | P2 | Integración |
| TC-FE-INBOX-018 | Swipe NO activa el drag inadvertidamente en mobile | P2 | Táctil |

---

### 5.4 Módulo CONTENEDOR SEMANAL — 17 casos de prueba

#### Navegación

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-WK-001 | Al cargar dashboard, el contenedor muestra la semana actual (lunes a domingo) | P1 | Funcional |
| TC-FE-WK-002 | Flecha izquierda navega a la semana anterior | P2 | Funcional |
| TC-FE-WK-003 | Flecha derecha navega a la semana siguiente | P2 | Funcional |
| TC-FE-WK-004 | Botón "Hoy" NO es visible cuando se está en la semana actual | P2 | Regla negocio |
| TC-FE-WK-005 | Botón "Hoy" ES visible al navegar a una semana diferente | P2 | Regla negocio |
| TC-FE-WK-006 | Botón "Hoy" lleva de vuelta a la semana actual | P2 | Funcional |

#### Columnas de días

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-WK-007 | La columna de hoy aparece resaltada (texto azul) | P3 | Visual |
| TC-FE-WK-008 | Las columnas de días pasados aparecen atenuadas (texto gris, opacidad reducida) | P2 | Visual |
| TC-FE-WK-009 | Las columnas de días pasados no muestran el texto "Arrastra aquí" | P2 | Visual |
| TC-FE-WK-010 | Contador NN muestra "NN 0/3" en columnas vacías | P3 | Visual |
| TC-FE-WK-011 | Contador NN se vuelve naranja al llegar a 3 No Negociables | P2 | Visual |
| TC-FE-WK-012 | Columna destino resalta en azul al arrastrar una tarea del Inbox sobre ella | P2 | Visual |
| TC-FE-WK-013 | Métricas en cabecera (total tareas, minutos, NN) son correctas | P3 | Funcional |

#### Drop en contenedor semanal

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-WK-014 | Drop de tarea del Inbox en columna futura — tarea aparece en columna con Optimistic UI | P2 | Drag & Drop |
| TC-FE-WK-015 | Drop de tarea del Inbox en columna pasada — acción ignorada | P2 | Regla negocio |
| TC-FE-WK-016 | Drop de tarjeta del semanal en otra columna — acción ignorada (inmutabilidad planning_week) | P2 | Regla negocio |
| TC-FE-WK-017 | Skeleton de 7 columnas visible durante la carga inicial | P3 | Estado carga |

---

### 5.5 Módulo TAREAS REZAGADAS — 10 casos de prueba

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-OVD-001 | Sección "Rezagadas" NO es visible cuando no hay tareas rezagadas | P2 | Estado vacío |
| TC-FE-OVD-002 | Sección "Rezagadas" es visible y muestra tareas cuando existen rezagadas | P2 | Funcional |
| TC-FE-OVD-003 | Cada tarjeta muestra: título, estado en español y semana original | P2 | Funcional |
| TC-FE-OVD-004 | Estado en español: PENDING → "Pendiente", IN_PROGRESS → "En progreso", PAUSED → "Pausada" | P2 | Funcional |
| TC-FE-OVD-005 | Botón "Retomar" — tarea desaparece inmediatamente de la sección (Optimistic UI) | P2 | Optimistic UI |
| TC-FE-OVD-006 | Tras "Retomar" — el clon aparece en el Inbox (tarea RAW) | P1 | Integración |
| TC-FE-OVD-007 | Tras "Retomar" — la tarea original en BD tiene status = DEFERRED | P2 | Integración |
| TC-FE-OVD-008 | Tras "Retomar" — el clon en BD tiene parentTaskId apuntando al original | P2 | Integración |
| TC-FE-OVD-009 | Error de red en defer — la tarea reaparece en la sección (rollback Optimistic UI) | P2 | Rollback UI |
| TC-FE-OVD-010 | Botones "Retomar" se deshabilitan durante la operación (isPending) | P3 | Funcional |

---

### 5.6 Dark Mode — 5 casos de prueba

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-DM-001 | Toggle en Header cambia el tema de claro a oscuro | P3 | Funcional |
| TC-FE-DM-002 | Toggle cambia de oscuro a claro | P3 | Funcional |
| TC-FE-DM-003 | La preferencia de tema persiste al recargar la página | P3 | Persistencia |
| TC-FE-DM-004 | Los colores ámbar de Tareas Rezagadas son legibles en dark mode | P3 | Visual |
| TC-FE-DM-005 | Las columnas de días pasados son distinguibles en dark mode | P3 | Visual |

---

### 5.7 Responsividad — 4 casos de prueba

| TC ID | Caso | Prioridad | Viewport |
|-------|------|-----------|---------|
| TC-FE-RESP-001 | Inbox y Quick-In son usables en mobile (375px) — sin overflow horizontal | P3 | 375px |
| TC-FE-RESP-002 | Contenedor semanal hace scroll horizontal en mobile (7 columnas) | P3 | 375px |
| TC-FE-RESP-003 | Sección de rezagadas es legible y "Retomar" es tocable en mobile | P3 | 375px |
| TC-FE-RESP-004 | Dashboard en desktop (1280px) muestra todas las secciones sin cortes | P3 | 1280px |

---

### 5.8 Flujos End-to-End — 4 flujos

| TC ID | Flujo | Módulos involucrados |
|-------|-------|---------------------|
| TC-FE-E2E-001 | Registro → Quick-In → Planificar por selector → Verificar en semanal | Auth + Quick-In + Inbox + Semanal |
| TC-FE-E2E-002 | Quick-In → Drag & Drop a día futuro → Verificar en semanal → Verificar en BD | Quick-In + Inbox + Semanal |
| TC-FE-E2E-003 | Tener rezagada → "Retomar" → Verificar en Inbox → Planificar el clon → Verificar semanal | Rezagadas + Inbox + Semanal |
| TC-FE-E2E-004 | Smart Pick → iniciar Focus → pausar → reanudar → finalizar con modal → verificar TaskLog en BD | Smart Pick + Focus Timer + Stop Modal + BD |

---

### 5.9 Módulo ENRIQUECIMIENTO DE TAREA (S12) — 12 casos de prueba

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-ENRICH-001 | Clic en título de tarea en Inbox — abre panel flotante de edición | P1 | Funcional |
| TC-FE-ENRICH-002 | Clic en título de tarea en card de día — abre panel flotante centrado en pantalla | P1 | Funcional |
| TC-FE-ENRICH-003 | Panel muestra valores actuales de la tarea al abrirse (título, desc, prioridad, etc.) | P1 | Funcional |
| TC-FE-ENRICH-004 | Editar título — nuevo título se muestra en la tarjeta tras guardar | P1 | Integración |
| TC-FE-ENRICH-005 | Seleccionar prioridad — botón activo muestra fondo sólido de color con texto blanco | P2 | Visual |
| TC-FE-ENRICH-006 | Seleccionar categoría en dropdown — muestra punto de color correcto para la categoría elegida | P2 | Funcional |
| TC-FE-ENRICH-007 | Toggle No Negociable — al activarlo el punto naranja aparece en la tarjeta | P2 | Visual |
| TC-FE-ENRICH-008 | Toggle NN deshabilitado cuando el día ya tiene 3 NN (tarea en vista semanal) — muestra "Límite 3 NN alcanzado" | P2 | Regla negocio |
| TC-FE-ENRICH-009 | Guardar con campos opcionales vacíos — aparece modal de incompletos con lista de campos faltantes | P2 | Validación UI |
| TC-FE-ENRICH-010 | Modal incompletos → "Guardar de todas formas" — guarda la tarea y cierra el panel | P2 | Flujo |
| TC-FE-ENRICH-011 | Modal incompletos → "Regresar" — cierra el modal, vuelve al formulario con datos intactos | P2 | Flujo |
| TC-FE-ENRICH-012 | Guardar tarea planificada — tarea permanece en el mismo día del semanal (targetDate preservado) | P1 | Regla negocio |

---

### 5.10 Módulo NN LIMIT (S12) — 3 casos de prueba adicionales

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-NN-001 | Drag & Drop de tarea NN a día con 3 NN — drop bloqueado, aparece notificación naranja en top-center | P2 | Regla negocio |
| TC-FE-NN-002 | Notificación naranja se cierra automáticamente a los 4 segundos | P3 | Funcional |
| TC-FE-NN-003 | Selector de día (botón planificar) en tarea NN — elegir día con 3 NN muestra error inline en el panel | P2 | Regla negocio |

---

### 5.11 Módulo SMART PICK (S13) — 6 casos de prueba

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-SP-001 | Botón "¿Qué hacer ahora?" en dashboard — abre SmartPickPanel como overlay | P1 | Funcional |
| TC-FE-SP-002 | Panel muestra tareas PENDING con targetDate ≤ hoy de la semana actual | P2 | Funcional |
| TC-FE-SP-003 | Panel muestra SIEMPRE tareas IN_PROGRESS y PAUSED independientemente de su fecha | P2 | Regla negocio |
| TC-FE-SP-004 | Barra de capacidad muestra minutos estimados del día vs 480 min (color según ocupación) | P2 | Funcional |
| TC-FE-SP-005 | Clic en tarea del panel — inicia Focus Timer con esa tarea; SmartPickPanel se cierra | P1 | Flujo |
| TC-FE-SP-006 | Colores de fondo por status: verde = IN_PROGRESS, amarillo = PAUSED, blanco = PENDING | P3 | Visual |

---

### 5.12 Módulo FOCUS TIMER (S13) — 12 casos de prueba

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-FT-001 | Iniciar sesión desde Smart Pick — FocusTimerView aparece; cronómetro arranca en 0 (o en elapsed acumulado si > 0) | P1 | Flujo |
| TC-FE-FT-002 | Cronómetro avanza en tiempo real — continúa corriendo con pestaña en background (Web Worker) | P1 | Funcional |
| TC-FE-FT-003 | Título de pestaña muestra "⏱ MM:SS — MindFlow" mientras la sesión está ACTIVE | P2 | Funcional |
| TC-FE-FT-004 | Pausar sesión — cronómetro se detiene; fondo del modal cambia a amarillo; título muestra "⏸ Pausado — MindFlow" | P1 | Funcional |
| TC-FE-FT-005 | Reanudar sesión pausada — cronómetro retoma; fondo vuelve a verde | P1 | Funcional |
| TC-FE-FT-006 | Abrir timer con sesión preexistente (tarea ya tenía focusElapsedSeconds > 0) — elapsedSeconds cargado desde accumulatedSeconds | P2 | Recuperación |
| TC-FE-FT-007 | Finalizar sesión (botón Finalizar) — abre StopFocusModal | P1 | Flujo |
| TC-FE-FT-008 | Abandon (cambiar tarea) — cierra timer sin abrir modal; tarea queda PAUSED; no se crea TaskLog | P2 | Funcional |
| TC-FE-FT-009 | Banner de nudge aparece en el modal al recibir mensaje STOMP; botón "Ignorar" lo descarta | P2 | Integración |
| TC-FE-FT-010 | Al cerrar FocusTimerView — el título de la pestaña se restaura a "MindFlow" | P3 | Funcional |
| TC-FE-FT-011 | Recargar página con sesión activa en Redis — FocusTimerView reaparece con elapsed acumulado correcto | P2 | Recuperación |
| TC-FE-FT-012 | Cerrar pestaña con sesión ACTIVE — tarea queda en PAUSED en BD (beforeunload + fetch keepalive) | P2 | Integración BD |

---

### 5.13 Módulo STOP FOCUS MODAL (S13) — 4 casos de prueba

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-SFM-001 | Modal muestra sliders cognitiveLoad (1–5) y happinessScore (1–5) con etiquetas descriptivas | P1 | Funcional |
| TC-FE-SFM-002 | Guardar con valores — llama POST /focus/stop + PATCH status COMPLETED; timer se cierra; caché invalidado | P1 | Integración |
| TC-FE-SFM-003 | Campo interruptionNote es opcional — guardar sin rellenarlo no genera error | P2 | Validación UI |
| TC-FE-SFM-004 | Cancelar en modal — vuelve al timer en marcha sin registrar TaskLog ni cambiar estado | P2 | Flujo |

---

**Verificaciones adicionales v1.2 sobre SEMANAL (S13):**

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-WK-018 | DayColumn muestra tiempo estimado total del día junto al contador NN (`NN 2/3  · 1h 30m`) | P3 | Visual |

---

### 5.14 Módulo ANALYTICS (S14) — 10 casos de prueba

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-AN-001 | Navegar a /analytics — KPI cards visibles con datos numéricos (tareas, tiempo, racha, nivel) | P1 | Funcional |
| TC-FE-AN-002 | WeeklyChart muestra 2 gráficos (tareas planif. vs completadas; minutos estimados vs reales) con datos de las últimas 4 semanas | P1 | Funcional |
| TC-FE-AN-003 | Tooltips del WeeklyChart muestran formato "Xh Xm" para los valores de minutos | P2 | Visual |
| TC-FE-AN-004 | Cuadrante Flow muestra 4 cuadrantes con iconos (⚡Flujo, 😌Fácil, 😓Agotado, 😶Desconectado), conteo, porcentaje, barra de progreso y promedio de sesión | P1 | Funcional |
| TC-FE-AN-005 | CategoryChart muestra donut con label central (total tareas + tiempo total) y lista de categorías con barra de progreso proporcional | P1 | Funcional |
| TC-FE-AN-006 | CategoryChart incluye segmento "Sin categoría" (slice gris) si existen tareas sin categoría asignada | P2 | Regla negocio |
| TC-FE-AN-007 | Click en cualquier gráfico NO muestra rectángulo azul de selección (cursor:false + outline:none en SVG) | P2 | Visual |
| TC-FE-AN-008 | Estado vacío: sin sesiones de enfoque registradas → cuadrante Flow muestra mensaje "Completa sesiones de enfoque" | P2 | Estado vacío |
| TC-FE-AN-009 | Estado vacío: sin tareas con categoría → CategoryChart muestra mensaje descriptivo en lugar del donut | P2 | Estado vacío |
| TC-FE-AN-010 | Analytics en modo oscuro — todos los colores de los gráficos son correctos (sin fondos blancos ni textos ilegibles) | P1 | Visual |

---

### 5.15 Módulo GAMIFICATION (S15) — 8 casos de prueba

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-GAMIF-001 | Dashboard muestra XpBar con nivel, etiqueta de nivel, XP actual/siguiente y barra de progreso | P1 | Funcional |
| TC-FE-GAMIF-002 | Completar tarea → XP aumenta → barra de progreso se mueve con animación Framer Motion | P1 | Funcional |
| TC-FE-GAMIF-003 | XP supera umbral del siguiente nivel → LevelUpModal con confetti aparece automáticamente | P1 | Flujo |
| TC-FE-GAMIF-004 | XP cae por debajo del umbral del nivel actual (penalización) → LevelDownModal naranja con icono 📉 aparece | P1 | Flujo |
| TC-FE-GAMIF-005 | Racha activa (>1 día) se rompe al completar tarea tras saltar un día → banner naranja "Racha rota — perdiste 10 XP" aparece; streak baja a 1 | P1 | Regla negocio |
| TC-FE-GAMIF-006 | Banner "Racha rota" tiene botón × que lo descarta (dismissable) | P2 | Funcional |
| TC-FE-GAMIF-007 | Header muestra 🔥 + número de días de racha si streakCount > 0 | P2 | Visual |
| TC-FE-GAMIF-008 | Nivel máximo (10) → XpBar muestra barra al 100% y no aparece indicador de "próximo nivel" | P2 | Regla negocio |

---

### 5.16 Módulo UX-FIXES (S15) — 5 casos de prueba

| TC ID | Caso | Prioridad | Tipo |
|-------|------|-----------|------|
| TC-FE-UX-001 | StopFocusModal → escala cognitiva muestra etiqueta "Fácil" en el extremo izquierdo (1) y "Difícil" en el extremo derecho (5) | P2 | Visual |
| TC-FE-UX-002 | SmartPick → tarea sin targetDate válida: error de asignación → aparece banner rojo de error; Focus Timer NO inicia | P1 | Regla negocio |
| TC-FE-UX-003 | Completar tarea desde Focus Timer (botón Finalizar + Guardar) → Inbox se refresca automáticamente (tarea desaparece si era RAW) | P1 | Integración |
| TC-FE-UX-004 | Cerrar Focus Timer sin finalizar (pausar y cerrar/abandonar) → Inbox se refresca automáticamente | P2 | Integración |
| TC-FE-UX-005 | DayColumn — tiempo disponible mostrado en SmartPick y DayColumn es consistente (misma fórmula Math.round para minutos usados) | P2 | Regla negocio |

---

### 5.17 Resumen de cobertura

| Módulo | Casos de prueba | Cambio vs v1.2 |
|--------|----------------|----------------|
| Auth | 12 | — |
| Quick-In | 7 | — |
| Inbox | 18 | — |
| Contenedor Semanal | 18 | — |
| Tareas Rezagadas | 10 | — |
| Enriquecimiento de Tarea (S12) | 12 | — |
| NN Limit (S12) | 3 | — |
| Smart Pick (S13) | 6 | — |
| Focus Timer (S13) | 12 | — |
| Stop Focus Modal (S13) | 4 | — |
| Dark Mode | 5 | — |
| Responsividad | 4 | — |
| End-to-End | 4 | — |
| Analytics (S14) | 10 | +10 |
| Gamification (S15) | 8 | +8 |
| UX-Fixes (S15) | 5 | +5 |
| **TOTAL** | **~140** | **+25 vs v1.2** |

---

## 6. Ambientes de Prueba

### 6.1 Ambiente Local

| Componente | Configuración |
|------------|--------------|
| **Frontend** | `http://localhost:3000` (`npm run dev`) |
| **Backend** | `http://localhost:8080` (Docker) |
| **PostgreSQL** | `localhost:5432` (Docker) |
| **Navegadores** | Chrome 124+ (primario), Safari 17+ (secundario) |

**Preparación:**
```bash
# Terminal 1 — Backend
docker-compose up -d

# Terminal 2 — Frontend
cd frontend
npm install
npm run dev
```

**Variables de entorno requeridas (`frontend/.env.local`):**
```
NEXT_PUBLIC_API_URL=http://localhost:8080/api/v1
```

### 6.2 Preparación de datos para pruebas de rezagadas

Para TC-FE-OVD-* y TC-FE-E2E-003 se necesita al menos una tarea con `planning_week` anterior al lunes actual:

```sql
-- Insertar tarea rezagada directamente en BD
INSERT INTO tasks (user_id, title, status, planning_week, created_at)
VALUES (
  (SELECT user_id FROM users WHERE email = 'qc@mindflow.dev'),
  'Tarea rezagada para prueba',
  'PENDING',
  (DATE_TRUNC('week', CURRENT_DATE) - INTERVAL '7 days')::DATE,
  NOW()
);
```

### 6.3 DevTools — configuraciones útiles

| Escenario a probar | Configuración |
|-------------------|---------------|
| Optimistic UI visible antes de respuesta | Network → Slow 3G |
| Rollback por error de red | Network → Offline (momentáneamente) |
| Mobile viewport | Toggle Device Toolbar → iPhone 12 Pro (390px) |
| Dark mode | Elements → `<html>` → agregar clase `dark` manualmente |
| Cronómetro Focus Timer en background | Minimizar pestaña 10–15 seg; regresar y verificar que MM:SS avanzó correctamente |
| beforeunload keepalive (TC-FE-FT-012) | Con sesión ACTIVE abrir DevTools → Network, luego cerrar pestaña; verificar request a POST /focus/pause |
| Polling fallback STOMP (TC-FE-FT-009) | Abrir DevTools → WS, cerrar la conexión WebSocket manualmente; esperar 30s; verificar GET /focus/session |
| Rectángulo azul en gráficos (TC-FE-AN-007) | Click en gráfico → inspectar SVG en DevTools → verificar outline:none y ausencia de elemento de selección azul |

---

## 7. Herramientas

### 7.1 Herramientas de prueba manual

| Herramienta | Uso |
|-------------|-----|
| **Navegador (Chrome DevTools)** | Inspección de red, throttling, viewport mobile, consola de errores |
| **DBeaver / psql** | Verificar persistencia en BD tras acciones UI |
| **React Query Devtools** | Observar el estado de los caches de TanStack Query (si está habilitado en dev) |

### 7.2 Checklist de ejecución

Para cada caso de prueba se registra:
- **Estado:** PASS / FAIL / BLOCKED / SKIP
- **Ambiente:** Local / Staging
- **Navegador y versión**
- **Evidencia:** screenshot si FAIL
- **Notas:** comportamiento observado si difiere de lo esperado

---

## 8. Criterios de Entrada y Salida

### 8.1 Criterios de entrada

- [ ] Backend arranca sin errores (ver QC-001 §8.1)
- [ ] Frontend arranca sin errores de compilación (`npm run dev` limpio)
- [ ] `http://localhost:3000` carga la página de login
- [ ] `NEXT_PUBLIC_API_URL` apunta al backend correcto
- [ ] Existe al menos un usuario de prueba registrado
- [ ] Existe al menos una tarea rezagada en BD para las pruebas de OverdueTasks
- [ ] Existen sesiones de enfoque (TaskLog) para las pruebas del cuadrante Flow (TC-FE-AN-004)
- [ ] Usuario tiene al menos una tarea completada para pruebas de XP (TC-FE-GAMIF-002)

### 8.2 Criterios de salida

- [ ] 100% de casos P1 en estado PASS
- [ ] ≥ 95% de casos P2 en estado PASS
- [ ] 0 defectos de severidad Crítica o Alta abiertos
- [ ] Los 4 flujos E2E completados exitosamente (incluido TC-FE-E2E-004)
- [ ] Verificación en BD de TC-FE-OVD-007 y TC-FE-OVD-008 (integridad del defer)
- [ ] TC-FE-AN-007 en PASS (sin rectángulo azul en gráficos)
- [ ] TC-FE-GAMIF-005 en PASS (penalización de racha rota)
- [ ] Total TCs ejecutados: ~140 (115 sprints anteriores + 25 nuevos S14+S15)
- [ ] Reporte de ejecución generado

### 8.3 Criterios de suspensión

Se suspende la ejecución si:
- El frontend no carga (error de compilación o `NEXT_PUBLIC_API_URL` incorrecto)
- El backend no responde (bloquea todos los casos de integración)
- Más del 50% de los casos P1 fallan

---

## 9. Gestión de Defectos

### 9.1 Clasificación de severidad

| Severidad | Descripción | Ejemplo en frontend |
|-----------|-------------|---------------------|
| **Crítica** | Flujo principal bloqueado | Login falla, Inbox no carga, "Retomar" no funciona |
| **Alta** | Regla de negocio incorrecta en UI | Días pasados aceptan drops, el clon no aparece en Inbox |
| **Media** | UX degradada sin bloqueo | Skeleton no aparece durante carga, dark mode inconsistente |
| **Baja** | Detalle visual | Alineación incorrecta, color ligeramente fuera de spec |

### 9.2 Ciclo de vida del defecto

```
Detectado → Reportado (GitHub Issue) → Asignado → En corrección
    → Verificado por QC → Cerrado
```

### 9.3 Información requerida en cada defecto

- **TC ID** que lo detectó
- **Ambiente** (navegador, viewport, OS)
- **Pasos para reproducir** (descripción detallada)
- **Resultado esperado** vs **resultado obtenido**
- **Severidad** y **prioridad**
- **Evidencia** (screenshot / video corto)
- **DevTools Network** si es error de integración (request/response capturado)

---

## 10. Riesgos y Mitigaciones

| Riesgo | Probabilidad | Impacto | Mitigación |
|--------|-------------|---------|------------|
| Pruebas de Optimistic UI difíciles de reproducir en red rápida | Alta | Medio | Usar DevTools → Network → Slow 3G para hacer visible el estado intermedio |
| Pruebas de rezagadas requieren datos históricos no generables via UI normal | Alta | Medio | Insertar datos directamente via SQL (ver §6.2) |
| Rollback de Optimistic UI difícil de forzar | Media | Medio | Usar DevTools → Network → Offline momentáneamente mientras la mutación está en vuelo |
| Pruebas de cross-tab logout requieren dos ventanas del navegador sincronizadas | Baja | Bajo | Abrir pestaña A y B manualmente; logout en A debe impactar B en segundos |
| Tests de Dark Mode afectados por preferencia del sistema operativo | Baja | Bajo | Controlar el tema directamente via DevTools `<html class="dark">` o el toggle |
| Tests de Drag & Drop en mobile difíciles sin dispositivo físico | Media | Bajo | Usar el modo responsive de DevTools con Touch Events habilitado |
| Backend actualiza token en medio de la prueba (refresh) | Baja | Bajo | El interceptor de axios maneja el refresh transparentemente; no debería afectar las pruebas |
| Smart-Nudge STOMP (umbral 600s/10 min) no puede probarse en tiempo real | Alta | Bajo | Umbrales reducidos a 180s/240s en entorno de pruebas; TC-FE-FT-009 verifica el comportamiento del banner al recibir el mensaje |
| beforeunload keepalive difícil de observar sin DevTools Network abierto | Media | Bajo | Mantener DevTools → Network abierto antes de cerrar la pestaña; verificar POST /focus/pause con `keepalive: true` |
| startLockRef previene doble inicio en React StrictMode — difícil de reproducir en prod | Baja | Bajo | Verificar en modo desarrollo de React (`npm run dev`) que no se creen dos sesiones al abrir el timer |
| Pruebas de cuadrante Flow requieren TaskLogs con cognitiveLoad y happinessScore variados | Media | Medio | Crear datos de prueba via SQL con distintas combinaciones de cognitiveLoad/happinessScore antes de ejecutar TC-FE-AN-004 |
| LevelDown requiere forzar penalización de XP — no replicable via UI en condiciones normales | Media | Medio | Simular directamente en BD actualizando xp/level del usuario para cruzar umbral, luego recargar dashboard |

---

## 11. Entregables de QC

| Documento | ID | Estado |
|-----------|-----|--------|
| Plan de Pruebas API | QC-001 | ✅ Disponible (v1.6) |
| Plan de Pruebas Frontend | QC-002 | ✅ Este documento (v1.3) |
| Casos de Prueba detallados | QC-003 | ✅ Disponible (v1.3) |
| Plantilla de Reporte de Ejecución | QC-004 | ✅ Disponible (v1.0) |

---

## 12. Roles y Responsabilidades

| Rol | Responsabilidad |
|-----|----------------|
| **QC Lead** | Mantener este plan, aprobar criterios de salida, firmar reportes |
| **QC Analyst** | Ejecutar la suite, reportar defectos, actualizar casos de prueba |
| **Dev Lead** | Corregir defectos P1/P2 en frontend, verificar correcciones |
| **Dev (feature owner)** | Proporcionar contexto técnico de los hooks y componentes para defectos complejos |

---

## Historial de Revisiones

| Versión | Fecha | Autor | Cambios |
|---------|-------|-------|---------|
| 1.0 | Abril 2026 | José Luis Negrete | Versión inicial — cubre S9–S11 (Auth, Quick-In, Inbox, Semanal, Rezagadas). Total: 76 casos |
| 1.1 | Abril 2026 | José Luis Negrete | S12 Enriquecimiento de Tarea y NN Limit; referencias a QC-001 v1.3. Total: 91 casos |
| 1.2 | Abril 2026 | José Luis Negrete | S13 Modo Enfoque: Smart Pick (6), Focus Timer (12), Stop Focus Modal (4), WK-018, E2E-004. Total: 115 casos |
| 1.3 | Abril 2026 | José Luis Negrete | S14 Analytics Dashboard (10 TCs), S15 Gamificación UI (8 TCs) y UX-Fixes (5 TCs). §3 actualizado: Analytics y Gamificación dentro del alcance. Referencias a PRD v1.5, Backend v1.6, FE v1.3. Total: ~140 casos (+25) |

---

*QC-002 Plan de Pruebas Frontend — MindFlow v1.3*  
*Documento relacionado: QC-001 Plan de Pruebas API v1.6*
