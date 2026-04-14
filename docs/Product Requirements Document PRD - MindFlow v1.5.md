# Product Requirements Document — PRD
## MindFlow v1.5

**Proyecto:** MindFlow — Sistema de Soporte Cognitivo  
**Documento:** Product Requirements Document  
**Versión:** 1.5  
**Autor:** José Luis Negrete  
**Fecha:** Abril 2026  
**Estado:** Activo

> **Cambios en esta versión:** S14 Analytics Dashboard (5 endpoints REST, Recharts, cuadrante Flow 2×2, distribución de categorías); S15 Gamificación UI completa (XpBar Framer Motion, LevelDownModal, penalizaciones −10/−20 XP, DailyPenaltyScheduler 23:55, checkLevelDown, Flyway V5); fixes Smart Pick (orden de grupos, asignación automática), DayColumn (Math.round), Inbox refresh tras Focus Timer.

---

## Índice de Contenido

1. [Épicas y Casos de Uso](#1-épicas-y-casos-de-uso)
2. [Historias de Usuario](#2-historias-de-usuario)
3. [Requerimientos No Funcionales (RNF)](#3-requerimientos-no-funcionales-rnf)
4. [Propuesta de Valor Expandida (Cierre Técnico)](#4-propuesta-de-valor-expandida-cierre-técnico)

---

## 1. Épicas y Casos de Uso

En MindFlow, las épicas están diseñadas para seguir el flujo cognitivo del usuario: desde que tiene una idea hasta que la analiza para mejorar su comportamiento.

### 1.1 Épica 1: Captura y Descarga Mental (Cerebro Externo)

**Objetivo:** Eliminar la fricción para capturar tareas mediante un input rápido y flexible. El sistema debe ser el repositorio inmediato de cualquier pensamiento para liberar la memoria de trabajo del usuario.

- **Caso de Uso 01: Captura Ultra-Rápida**
  - **Actor:** Usuario.
  - **Flujo:** El usuario abre la app y, en un único campo de texto, escribe la tarea y presiona 'Enter'. El sistema guarda la tarea automáticamente con el estado `RAW`, permitiendo la persistencia inmediata sin requerir categoría, prioridad o fechas en esta etapa inicial.

- **Caso de Uso 02: Enriquecimiento de Tarea**
  - **Actor:** Usuario.
  - **Flujo:** El usuario accede a su bandeja de entrada, selecciona una tarea capturada y le asigna categoría, prioridad y nivel de esfuerzo estimado.

**Máquina de estados de tarea:**

| Estado | Descripción | Transiciones permitidas |
|--------|-------------|------------------------|
| `RAW` | Captura rápida recién ingresada, sin metadatos | → `PENDING` |
| `PENDING` | Planificada para una semana específica | → `IN_PROGRESS` |
| `IN_PROGRESS` | En ejecución activa en el Focus Timer | → `PAUSED`, → `COMPLETED` |
| `PAUSED` | Pausada durante el Modo Enfoque (manual o auto-pause) | → `IN_PROGRESS`, → `COMPLETED` |
| `COMPLETED` | Finalizada — **estado inmutable** | — |
| `DEFERRED` | No concluida al cierre de semana — preservada para analytics | — (el clon vuelve a `RAW`) |

### 1.2 Épica 2: Planificación Flexible y Priorización Dinámica

**Objetivo:** Dar estructura a la semana sin imponer la rigidez de una agenda por horas, permitiendo la adaptación constante.

- **Caso de Uso 03: Definición de "No Negociables"**
  - **Actor:** Usuario.
  - **Flujo:** De la lista de tareas de la semana, el usuario selecciona hasta 3 tareas para el día actual. El sistema las resalta y bloquea visualmente el resto para evitar distracciones.

- **Caso de Uso 04: Asignación de Tarea a Semana**
  - **Actor:** Usuario.
  - **Flujo:** El usuario arrastra una tarea del Inbox a una columna de día en el Contenedor Semanal. El sistema asigna `planning_week` y `target_date` a la tarea, promoviendo su estado de `RAW` a `PENDING`. **`planning_week` es inmutable desde este momento** — no puede reasignarse a otra semana. Para continuar la tarea en una semana posterior, se utiliza el mecanismo de Diferimiento (Épica 6).

- **Caso de Uso 05: Navegación Temporal**
  - **Actor:** Usuario.
  - **Flujo:** El usuario navega entre semanas usando flechas de avance y retroceso. Al alejarse de la semana actual, aparece automáticamente un botón "Hoy" que permite regresar a la semana en curso con un solo clic. Los días anteriores al día actual están bloqueados — no aceptan drop ni aparecen en el selector de día.

### 1.3 Épica 3: Ejecución y Enfoque (Anti-dispersión)

**Objetivo:** Asegurar que el usuario no solo planee, sino que ejecute, proporcionando herramientas que protejan su atención.

- **Caso de Uso 06: Smart Pick + Activación de Modo Enfoque**
  - **Actor:** Usuario.
  - **Flujo:** El usuario abre Smart Pick ("¿Qué hacer ahora?"). El sistema construye la lista de candidatas en cuatro grupos ordenados:
    - **Grupo 1:** Tareas PENDING con `target_date` = hoy (prioridad Alta y NN al frente).
    - **Grupo 2:** Tareas IN_PROGRESS o PAUSED (sin restricción de fecha, siempre visibles).
    - **Grupo 3:** Tareas PENDING sin `target_date` asignada.
    - **Grupo 4:** Resto de tareas PENDING con fecha pasada u otras condiciones.
  - Se muestra barra de capacidad diaria (minutos estimados vs. disponibles). Al seleccionar una tarea, el sistema verifica si hay sesión previa en Redis, la abandona si es distinta, e inicia la nueva sesión cargando el `accumulatedSeconds` desde `focus_elapsed_seconds`. Si la tarea seleccionada estaba en estado RAW o era PENDING sin `targetDate`, el sistema asigna automáticamente `targetDate = hoy` y calcula `planningWeek` antes de iniciar la sesión. La interfaz entra en Modo Enfoque mostrando solo título, cronómetro y controles. La tarea pasa a `IN_PROGRESS` automáticamente.

- **Caso de Uso 07: Detección de Abandono (Smart-Nudge)**
  - **Actor:** Sistema.
  - **Flujo:** El sistema detecta que el timer está activo pero no llega heartbeat desde el frontend en **10 minutos** (600 s). Dispara un nudge vía WebSocket STOMP al usuario ("¿Sigues ahí?"). Si transcurren **2 minutos adicionales** sin heartbeat (12 min totales, 720 s), el sistema ejecuta el auto-pause: cambia `session.status = PAUSED` en Redis, persiste `task.status = PAUSED` y `task.focus_elapsed_seconds` en PostgreSQL en la misma transacción `@Transactional`. Además de la notificación STOMP, el frontend tiene un **polling de respaldo** activo cada 30 s cuando la pestaña está en background para detectar el auto-pause aunque el mensaje STOMP se haya perdido. Si el permiso de notificaciones del sistema está concedido, se muestra también una notificación nativa del OS.

### 1.4 Épica 4: Trazabilidad Inteligente y Analytics

**Objetivo:** Medir el rendimiento real frente a la intención inicial para generar conciencia de productividad.

- **Caso de Uso 08: Cierre de Sesión con Carga Cognitiva**
  - **Actor:** Usuario.
  - **Flujo:** Al detener el timer, el usuario selecciona en una escala del 1 al 5 qué tan "pesada" mentalmente fue la tarea (con etiquetas "Fácil" en el extremo 1 y "Difícil" en el extremo 5). El sistema registra tiempo + esfuerzo + humor.

- **Caso de Uso 09: Dashboard de Analytics con 5 Endpoints**
  - **Actor:** Usuario.
  - **Flujo:** El usuario accede a la página `/analytics`. El sistema consume los siguientes endpoints y renderiza las secciones correspondientes:
    - `GET /api/v1/analytics/summary` → `ProductivitySummaryResponse` {totalTasksCreated, totalTasksCompleted, completionRate, totalFocusMinutes, currentStreak, currentLevel, experiencePoints} — alimenta las KPI Cards (SummaryCards).
    - `GET /api/v1/analytics/weekly?date=YYYY-MM-DD` → `WeeklyIntentionResponse` {weekStart, planned, completed, totalPlannedMinutes, totalFocusMinutes} — alimenta el WeeklyChart (BarChart Recharts, intención vs. realidad en tareas y en minutos, últimas 4 semanas).
    - `GET /api/v1/analytics/flow-index` → `FlowIndexResponse` {flowIndex, avgFocusMinutes, avgHappinessScore, totalSessionsAnalyzed} — alimenta el cuadrante Flow 2×2.
    - `GET /api/v1/analytics/categories` → `List<CategoryAnalyticsResponse>` — alimenta el donut de Categorías (incluye tareas sin categoría bajo la etiqueta "Sin categoría", color gris #94a3b8, `categoryId = null`).
    - `GET /api/v1/analytics/sessions` → `List<SessionDataPoint>` {focusMinutes, cognitiveLoad, happinessScore} — alimenta el cuadrante Flow 2×2.

- **Caso de Uso 10: Cuadrante Flow 2×2 y Distribución por Categoría**
  - **Actor:** Usuario.
  - **Flujo:** La sección "Flow" muestra un cuadrante 2×2 puro HTML/Tailwind (sin librería de scatter externo) con umbral = 3 en carga cognitiva y bienestar:
    - ⚡ **Flujo** (Alta carga / Alto bienestar)
    - 😌 **Fácil** (Baja carga / Alto bienestar)
    - 😓 **Agotado** (Alta carga / Bajo bienestar)
    - 😶 **Desconectado** (Baja carga / Bajo bienestar)
  - La sección "Categorías" muestra un donut Recharts con el total de tareas como label central + tiempo acumulado, seguido de una lista de categorías con barras proporcionales. Las tareas sin categoría asignada aparecen agrupadas como "Sin categoría".

### 1.5 Épica 5: Gamificación y Motivación (Engagement)

**Objetivo:** Transformar el cumplimiento de tareas en una experiencia gratificante y lúdica. El sistema debe incentivar la consistencia mediante recompensas visuales y mecánicas de juego que refuercen los hábitos positivos sin añadir presión innecesaria.

- **Caso de Uso 11: Cálculo y Asignación de Recompensas**
  - **Actor:** Sistema.
  - **Flujo:** Al marcar una tarea como "Completada", el sistema calcula los puntos con la fórmula: `XP = xpBase × multiplicadorNN × bonoHumor`. El multiplicador NN es ×2 si la tarea es No Negociable (×1 si no lo es). El bono de humor aplica +20% si `happinessScore ≥ 4`. Notifica al frontend para disparar la animación correspondiente.

- **Caso de Uso 12: Gestión de Rachas Diarias (Streaks)**
  - **Actor:** Sistema.
  - **Flujo:** El streak se evalúa diariamente. Al completar la primera tarea del día (o al alcanzar el umbral de completitud diaria), el sistema incrementa el contador de racha. Si el usuario no completa ninguna tarea en un día, la racha se reinicia a 0. El Dashboard muestra el ícono de "fuego" con el número de días consecutivos activos.

- **Caso de Uso 13: Desbloqueo de Hitos (Achievements)**
  - **Actor:** Sistema / Usuario.
  - **Flujo:** El sistema monitorea eventos (primera tarea, variedad de categorías). Al cumplirse una condición, registra el logro en el perfil del usuario y muestra un "Badge" conmemorativo.

- **Caso de Uso 16: Penalización por Racha Rota**
  - **Actor:** Sistema.
  - **Flujo:** Al invocar `GamificationService.updateStreak()`, si la racha anterior era > 1 y se rompe (se pasa a 0 o 1), el sistema registra un evento `STREAK_RESET` y aplica −10 XP al usuario. La penalización es atómica (`REQUIRES_NEW`) para no contaminar la transacción principal. El nivel mínimo es 1 — nunca puede bajar de 0 XP en el nivel base.

- **Caso de Uso 17: Penalización por Tarea NN Incumplida**
  - **Actor:** Sistema (scheduler).
  - **Flujo:** El `DailyPenaltyScheduler` corre cada día a las 23:55 (`@Scheduled` con cron `55 23 * * *`). Obtiene mediante `TaskRepository.findUsersWithIncompleteNonNegotiableTasks` todos los usuarios con tareas No Negociables del día en estado distinto a `COMPLETED`. Por cada tarea NN incumplida aplica −20 XP (`applyPenaltyAndSave`), registrando el evento `XP_PENALTY`. La penalización es atómica y respeta el nivel mínimo 1.

- **Caso de Uso 18: Bajada de Nivel**
  - **Actor:** Sistema.
  - **Flujo:** Tras cada operación que descuenta XP, el sistema invoca `checkLevelDown`. Si los puntos actuales caen por debajo del umbral del nivel actual, el nivel desciende en 1 (nunca por debajo del nivel 1). Se registra el evento `LEVEL_DOWN`. El frontend detecta que `level < prevLevel` y muestra el `LevelDownModal` (modal naranja con ícono 📉).

### 1.6 Épica 6: Gestión de Tareas Rezagadas (Diferimiento con Trazabilidad)

**Objetivo:** Garantizar que ninguna tarea no concluida al cierre de semana se pierda ni genere deuda invisible. El sistema debe ofrecer un mecanismo que preserve el historial para analytics y permita al usuario retomar el trabajo con mínimo esfuerzo, sin sentimiento de culpa ni necesidad de recapturar información.

- **Caso de Uso 14: Visualización de Tareas Rezagadas**
  - **Actor:** Sistema / Usuario.
  - **Flujo:** Al cargar el dashboard, el sistema detecta tareas con `status IN (PENDING, IN_PROGRESS, PAUSED)` cuya `planning_week` es anterior a la semana actual. Si existen, las muestra en una sección destacada **"Rezagadas de semanas anteriores"** (por encima del Inbox), con su estado original y la semana en que fueron planificadas.

- **Caso de Uso 15: Diferimiento con Clon ("Retomar")**
  - **Actor:** Usuario.
  - **Flujo:** El usuario hace clic en "Retomar" sobre una tarea rezagada. El sistema ejecuta de forma atómica:
    1. Marca la tarea original como `DEFERRED` (preserva `planning_week`, `target_date`, y todos sus metadatos).
    2. Crea un clon con `status = RAW`, mismos metadatos (título, prioridad, estimado, categoría), `parentTaskId` apuntando a la original, sin `planning_week` ni `target_date`.
    3. El clon aparece inmediatamente en el Inbox listo para re-planificar.
  - **Post-condición:** La tarea rezagada desaparece de la sección "Rezagadas". La tarea original queda en el historial con `status = DEFERRED` para análisis.

---

## 2. Historias de Usuario

### 2.1 Épica 1 — Captura y Descarga Mental

El foco de estas historias es la velocidad. Si el usuario tiene que pensar más de 3 segundos en cómo llenar un formulario, la épica ha fallado.

| ID | Historia de Usuario | Criterios de Aceptación | Prioridad |
|----|--------------------|-----------------------|-----------|
| US-01 | Captura de Texto Libre (Quick-In) | 1. El cursor debe estar en el input al cargar la app. 2. Al presionar "Enter", la tarea se guarda sin campos obligatorios. 3. Feedback visual instantáneo de "Tarea guardada". | Crítica |
| US-02 | Bandeja de Entrada (Inbox) | 1. Vista dedicada para tareas en estado `RAW`. 2. Indicador numérico de tareas pendientes de procesar. 3. Opción de borrado rápido (Swipe en mobile o hover-delete en desktop) con confirmación. | Alta |
| US-03 | Enriquecimiento de Tarea | 1. Poder asignar Categoría y Esfuerzo desde la lista. 2. Cambio de prioridad (Baja, Media, Alta) con un clic. 3. Guardado automático (Autosave) al editar. | Alta |
| US-04 | Conversión de Nota a Tarea | 1. Permitir pegar párrafos largos. 2. El backend (Java) debe extraer la primera línea como título automáticamente. 3. El resto del texto se guarda como "Descripción". | Media |

#### 2.1.1 Especificaciones Técnicas para el Equipo de Desarrollo

Para cumplir con la US-01, el equipo debe considerar los siguientes puntos de diseño:

**A. Backend (Spring Boot 3 + Java 17)**
- **Endpoint:** `POST /api/v1/tasks/quick`
- **Lógica:** El endpoint debe aceptar un JSON minimalista `{ "title": "..." }`.
- **Base de Datos:** Las columnas `category_id`, `target_date` y `priority` en PostgreSQL deben permitir valores `NULL`. El registro debe crearse con `status = 'RAW'` por defecto.
- **Respuesta:** El servidor debe responder con un `201 Created` en menos de 100ms.

**B. Frontend (Next.js + TanStack Query)**
- **Componente de Input:** Input controlado con autofocus para que el teclado se despliegue automáticamente en móviles.
- **Optimistic UI (TanStack Query):** El frontend muestra la tarea en el Inbox antes de recibir la confirmación del servidor. Si el servidor falla, se revierte automáticamente con un mensaje de error.

#### 2.1.2 Caso de Prueba: Captura Bajo Presión

**Escenario:** El usuario está en una reunión y recuerda que debe "Comprar boletos de avión".

1. **Acción:** Abre la app y escribe "Comprar boletos".
2. **Resultado Esperado:** La tarea aparece en el "Inbox" en menos de 1 segundo.
3. **Post-condición:** Al terminar la reunión, el usuario entra al Inbox, asigna la categoría "Viajes" y prioridad "Alta".

---

### 2.2 Épica 2 — Planificación Flexible

El objetivo es permitir que el usuario organice su semana basándose en su capacidad real, con reglas de negocio que protegen la integridad de la planificación.

| ID | Historia de Usuario | Criterios de Aceptación | Prioridad |
|----|--------------------|-----------------------|-----------|
| US-05 | Contenedor Semanal con 7 Columnas | 1. Visualizar las 7 columnas (lun–dom) con las tareas de la semana en curso. 2. Permitir arrastrar tareas del Inbox a una columna de día (Inbox → Semana). 3. Días anteriores al día actual están visualmente atenuados y no aceptan drop. 4. Botón "Hoy" visible al navegar a semanas distintas a la actual. | Alta |
| US-06 | Los "3 No Negociables" | 1. Limitar `is_non_negotiable = true` a 3 tareas por `user_id` + `target_date`. 2. Mostrar contador visual por columna de día (ej. "2 NN"). 3. Alerta suave si el usuario intenta agregar una cuarta tarea. | Crítica |
| US-07 | Sugerencia de Tarea (Smart Pick) | 1. Botón "Sugerirme qué hacer ahora". 2. Algoritmo muestra candidatas en orden: **Grupo 1** PENDING con `target_date` = hoy; **Grupo 2** IN_PROGRESS/PAUSED (siempre visibles, sin restricción de fecha); **Grupo 3** PENDING sin `target_date`; **Grupo 4** resto. 3. Barra de capacidad diaria visual (minutos estimados vs. disponibles). 4. Prioridad Alta y No Negociables aparecen primero dentro de cada grupo. 5. Si ya hay una sesión activa en Redis para otra tarea, se abandona automáticamente al iniciar la nueva. 6. Al tomar una tarea sin `targetDate`, el sistema asigna `targetDate = hoy` y calcula `planningWeek` automáticamente antes de iniciar la sesión. | Media |
| US-08 | Re-planificación en Lote | 1. Seleccionar múltiples tareas para cambiarles la categoría. 2. Botón para "Limpiar día" (usa mecanismo de diferimiento para las no completadas). 3. Historial de cambios para deshacer (Undo). | Baja |

#### 2.2.1 Especificaciones Técnicas (Planning Engine)

**A. Backend (Java 17 / Spring Boot)**
- **Inmutabilidad de `planning_week`:** El `PlanningService` solo asigna `planning_week` la primera vez. Cualquier intento posterior de reasignación lanza `IllegalStateException`. Para reasignar una tarea a otra semana se usa el endpoint de diferimiento.
- **Lógica de "No Negociables":** El `TaskService` valida en cada `UPDATE` que no existan más de 3 tareas con `is_non_negotiable = true` para el mismo `user_id` + `target_date`.
- **Asignación automática desde Smart Pick:** `TaskService.updateStatus()` detecta cuando la tarea no tiene `targetDate` al completarse/iniciarse; en ese caso asigna `targetDate = today` y llama a `PlanningService.smartPick()` para calcular `planningWeek`.
- **Endpoints de planificación:**
  - `PUT /api/v1/planning/tasks/{id}/week` — asigna semana (solo si `planning_week` es null)
  - `POST /api/v1/planning/tasks/{id}/defer` — diferimiento con clon
  - `GET /api/v1/planning/overdue` — lista tareas rezagadas del usuario

**B. Frontend (React + Next.js + dnd-kit)**
- **Librería de Arrastre:** `dnd-kit` con `PointerSensor` (desktop) y `TouchSensor` (mobile). El drag handle está separado del área de swipe para no interferir con swipe-to-delete.
- **Días bloqueados:** Columnas con fecha anterior al día actual tienen `useDroppable({ disabled: true })` y estilo atenuado.
- **Persistencia Optimista (TanStack Query):** Al soltar una tarea en una columna, la UI se actualiza antes de la confirmación del servidor con rollback automático en caso de error.

#### 2.2.2 Caso de Uso: La Re-planificación del Lunes

**Escenario:** El usuario inicia su semana con 15 tareas en el Inbox.

1. **Acción:** Arrastra 5 tareas al "Lunes" y 5 al "Martes".
2. **Acción 2:** Marca 3 tareas del Lunes como "No Negociables".
3. **Resultado Esperado:** Las 3 tareas críticas quedan resaltadas con indicador NN en la columna.
4. **Validación:** Si intenta marcar una 4ta tarea, el sistema bloquea la acción indicando que el cupo de enfoque está lleno.

---

### 2.3 Épica 3 — Ejecución y Enfoque (Anti-dispersión)

El objetivo es reducir el ruido visual y proteger el "Estado de Flow" del usuario, detectando proactivamente cuándo la atención se ha desviado.

| ID | Historia de Usuario | Criterios de Aceptación | Prioridad |
|----|--------------------|-----------------------|-----------|
| US-09 | Activación de Modo Enfoque | 1. Al dar "Play", la UI entra en Modo Enfoque (modal de pantalla completa). 2. Mostrar solo: Título, Timer gigante y controles (pausar / finalizar). 3. El título de la pestaña del navegador muestra `⏱ MM:SS — MindFlow` mientras la sesión está activa, y `⏸ Pausado — MindFlow` cuando está pausada. 4. El cronómetro corre en un **Web Worker** independiente para mantener precisión cuando la pestaña está en background. 5. Al cerrar la pestaña o navegar fuera (`beforeunload`), el sistema pausa automáticamente la sesión vía `fetch` con `keepalive: true`. | Crítica |
| US-10 | Detección de Inactividad (Smart-Nudge) | 1. Si el timer está activo pero no llega heartbeat en **10 min (600 s)**, el backend envía nudge vía **WebSocket STOMP** con mensaje "¿Sigues ahí?". 2. El frontend también tiene un **polling de respaldo** cada 30 s cuando la pestaña está en background para detectar el auto-pause aunque el mensaje STOMP se haya perdido. 3. Si transcurren **2 min adicionales** sin heartbeat (12 min totales, 720 s), el backend ejecuta auto-pause: persiste `task.status = PAUSED` y `task.focus_elapsed_seconds` en PostgreSQL en la misma transacción `@Transactional`. 4. Si el permiso de notificaciones del OS está concedido, se muestra además una **notificación nativa del sistema operativo**. | Alta |
| US-11 | Gestión de Interrupciones Rápidas | 1. Botón "Fui interrumpido" que pausa el timer y pide una etiqueta breve (ej. "Llamada", "Urgencia"). 2. Al reanudar, mostrar el tiempo total de interrupción. | Media |
| US-12 | Cierre de Tarea con Feedback de Carga | 1. Al marcar "Completada", abrir modal de "Carga Cognitiva" (1-5) con etiqueta **"Fácil"** en el extremo 1 y **"Difícil"** en el extremo 5. 2. El registro es opcional — el usuario puede omitirlo. 3. Mostrar mensaje de felicitación breve. | Alta |

#### 2.3.1 Especificaciones Técnicas (Focus-Engine)

**A. Backend (Java 17 + WebSockets + Redis)**
- **Endpoints REST:**
  - `POST /api/v1/focus/start` — inicia sesión (carga `accumulatedSeconds` desde `task.focus_elapsed_seconds`)
  - `POST /api/v1/focus/pause` — pausa activa; persiste `focus_elapsed_seconds` en PostgreSQL
  - `POST /api/v1/focus/resume` — reanuda; restaura tarea a `IN_PROGRESS`
  - `POST /api/v1/focus/stop` — detiene y crea `task_log` con `cognitive_load` y `happiness_score`
  - `POST /api/v1/focus/abandon` — descarta la sesión actual sin crear `task_log` (usado por Smart Pick al cambiar de tarea)
  - `POST /api/v1/focus/heartbeat` — actualiza `lastHeartbeat` en Redis; resetea `nudgeSentAt`
  - `GET /api/v1/focus/session` — devuelve `200 + FocusSessionResponse` si hay sesión activa; `204 No Content` si no hay ninguna (sin lanzar 404)
- **Estado en Redis (`FocusSession`):** `userId`, `taskId`, `status (ACTIVE|PAUSED|COMPLETED)`, `startTime`, `lastHeartbeat`, `accumulatedSeconds`, `totalPausedSeconds`, `pausedAt`, `nudgeSentAt`
- **Smart-Nudge Scheduler (`@Scheduled`, `@Transactional`):** Corre cada 60 s. Si `now − lastHeartbeat ≥ 600 s` y `nudgeSentAt == null`, envía nudge STOMP. Si `now − lastHeartbeat ≥ 720 s`, ejecuta auto-pause: actualiza Redis + persiste `task.status = PAUSED` + `task.focus_elapsed_seconds` en PostgreSQL en la misma transacción.
- **Condición de heartbeat:** El frontend envía heartbeat solo si `document.hasFocus() && idleMs < 60_000` — evita mantener sesiones vivas en pestañas olvidadas.

**B. Frontend (Next.js + Web Workers)**
- **Precision Timer (Web Worker):** El cronómetro corre en un **Web Worker** creado inline via `Blob + URL.createObjectURL`. No le afecta el throttling de `setTimeout` en pestañas en background.
- **Polling de respaldo:** Cuando la pestaña pierde foco (`window.blur`), el hook `useFocusTimer` activa un `setInterval` de 30 s que llama a `GET /focus/session` para detectar auto-pauses iniciados por el backend aunque el mensaje STOMP no haya llegado.
- **Auto-pause en cierre de pestaña:** Listener `beforeunload` envía `POST /focus/pause` con `fetch(..., { keepalive: true })` para garantizar que la petición se complete aunque la página esté descargando.
- **Recuperación de sesión:** Al montar `FocusTimerView`, el hook verifica primero si hay sesión activa via `GET /focus/session (200|204)`. Si la sesión es de la misma tarea, la adopta; si es de otra, llama `POST /focus/abandon` antes de crear la nueva. Un `useRef` (`startLockRef`) previene invocaciones concurrentes causadas por React StrictMode.
- **Invalidación de Inbox:** Al completar o cerrar una sesión de foco, `FocusTimerView` invalida `INBOX_QUERY_KEY` para reflejar el nuevo estado de la tarea en el Inbox sin recargar la página.

#### 2.3.2 Caso de Uso: La Trampa de la Distracción

**Escenario:** El usuario inicia una tarea de "Redacción de Reporte".

1. **Acción:** Activa el Modo Enfoque. La pantalla se limpia de distracciones.
2. **Acción 2:** A los 15 minutos, el usuario abre otra pestaña para ver redes sociales y olvida la app.
3. **Resultado Esperado (10 min después):** El sistema detecta la falta de interacción y dispara: *"¿Sigues en 'Redacción de Reporte' o necesitas un descanso?"*.
4. **Validación:** El usuario regresa, hace clic en "Sigo aquí" y el sistema registra el tiempo de inactividad como "posible desvío" en analytics.

---

### 2.4 Épica 4 — Trazabilidad e Índice de Bienestar

El objetivo de esta épica es proporcionar un espejo de datos al usuario, permitiéndole ver no solo cuánto trabajó, sino cómo se sintió, e identificar patrones de diferimiento para una planificación más realista.

| ID | Historia de Usuario | Criterios de Aceptación | Prioridad |
|----|--------------------|-----------------------|-----------|
| US-13 | Registro de Esfuerzo y Felicidad | 1. Tras completar una tarea, mostrar selector de carga (1-5) y selector de humor (emojis). 2. Ambos selectores son opcionales para ahorrar tiempo. 3. Guardado atómico en la tabla `task_logs`. | Crítica |
| US-14 | Dashboard de Intención vs. Realidad | 1. WeeklyChart con **dos gráficos Recharts BarChart** separados: comparativa de tareas (planned vs. completed) y comparativa de minutos (totalPlannedMinutes vs. totalFocusMinutes), ambos sobre las últimas 4 semanas. 2. Desglose visual de los "3 No Negociables" cumplidos en la semana. 3. Indicador de tareas diferidas esa semana. | Alta |
| US-15 | Matriz de Correlación (Flow Zone) | 1. Cuadrante Flow **2×2 puro HTML/Tailwind** con umbral = 3: ⚡ Flujo (Alta/Alto), 😌 Fácil (Baja/Alto), 😓 Agotado (Alta/Bajo), 😶 Desconectado (Baja/Bajo). 2. Cada sesión registrada se clasifica en su cuadrante con conteo visual. 3. Los datos provienen del endpoint `GET /api/v1/analytics/sessions`. | Alta |
| US-16 | Mapa de Calor de Energía Semanal | 1. Visualización de bloques horarios con mayor reporte de "Felicidad". 2. Cruce de datos con la métrica de interrupciones (Smart-Nudge). | Media |
| US-17 | Reporte de "Victorias Emocionales" | 1. Resumen semanal: "Tu felicidad promedio fue de 4.2/5". 2. Destacar la categoría que más satisfacción generó al usuario. | Baja |
| US-18 | Análisis de Diferimiento | 1. Tasa de diferimiento por semana (% de tareas diferidas vs completadas). 2. Top 3 categorías con mayor tasa de diferimiento. 3. Tiempo promedio desde captura hasta completar (incluyendo diferimientos). | Media |
| US-19 | Analytics con 5 Endpoints Operativos | 1. Los 5 endpoints (`/summary`, `/weekly`, `/flow-index`, `/categories`, `/sessions`) responden con datos reales del usuario autenticado. 2. `/categories` incluye siempre una entrada "Sin categoría" (color #94a3b8, `categoryId = null`) si existen tareas sin categoría asignada. 3. Los minutos de focus usan `ROUND()` en la agregación SQL para consistencia con el frontend (`Math.round`). 4. Las 5 secciones del dashboard se cargan en paralelo mediante hooks independientes (`useAnalyticsSummary`, `useLast4Weeks`, `useFlowIndex`, `useCategoryAnalytics`, `useFocusSessions`). | Alta |

#### 2.4.1 Especificaciones Técnicas (Wellness & Analytics Service)

**A. Backend (Java 17 / Spring Boot)**
- **Endpoints implementados:**
  - `GET /api/v1/analytics/summary` → `ProductivitySummaryResponse`
  - `GET /api/v1/analytics/weekly?date=YYYY-MM-DD` → `WeeklyIntentionResponse`
  - `GET /api/v1/analytics/flow-index` → `FlowIndexResponse`
  - `GET /api/v1/analytics/categories` → `List<CategoryAnalyticsResponse>` (maneja `categoryId = null`)
  - `GET /api/v1/analytics/sessions` → `List<SessionDataPoint>`
- **Categorías sin asignar:** `AnalyticsService.getCategoryAnalytics()` detecta tareas con `category_id = null` y las agrupa bajo la etiqueta "Sin categoría" con color #94a3b8.
- **Precisión numérica:** La query de minutos usa `ROUND()` en lugar de división entera para que los valores sean coherentes con `Math.round` del frontend (`DayColumn`).

**B. Frontend (Next.js + Recharts + TanStack Query)**
- **Hooks:** `useAnalyticsSummary`, `useLast4Weeks`, `useFlowIndex`, `useCategoryAnalytics`, `useFocusSessions` — cada uno con su propia clave de query para carga paralela y cacheo independiente.
- **WeeklyChart:** Dos `BarChart` Recharts lado a lado — uno para tareas (planned/completed) y otro para minutos (planned/focus). `cursor={false}` en tooltips para evitar resaltado extraño al hover.
- **CategoryChart:** Donut Recharts con label central mostrando total de tareas y tiempo acumulado, seguido de lista de categorías con barras proporcionales. Incluye "Sin categoría".
- **globals.css:** `outline: none` en elementos SVG de Recharts para eliminar el rectángulo de foco azul al hacer clic en los gráficos.

#### 2.4.2 Caso de Uso: Identificando el "Burnout" Temprano

**Escenario:** El usuario nota que su barra de progreso semanal está al 90%, pero se siente agotado.

1. **Acción:** Revisa el Dashboard de Analytics.
2. **Resultado Esperado:** El cuadrante Flow muestra la mayoría de sesiones en el cuadrante "Agotado" (Alta carga / Bajo bienestar) durante los últimos días.
3. **Insight Generado:** El usuario identifica visualmente el patrón y puede ajustar su planificación hacia tareas de menor carga.
4. **Validación:** La sección de Categorías muestra qué tipo de tareas concentran más tiempo de enfoque, ayudando a redistribuir la carga.

---

### 2.5 Épica 5 — Gamificación y Engagement

El objetivo es transformar la gestión de tareas en una experiencia de "progresión de personaje", donde el usuario visualiza su crecimiento personal a través de puntos, niveles y trofeos.

| ID | Historia de Usuario | Criterios de Aceptación | Prioridad |
|----|--------------------|-----------------------|-----------|
| US-20 | Cálculo de Puntos por Tarea | 1. Fórmula: `XP = xpBase × multiplicadorNN × bonoHumor`. 2. `multiplicadorNN` = ×2 si la tarea es No Negociable, ×1 si no. 3. `bonoHumor` = +20% (×1.2) si `happinessScore ≥ 4`, ×1.0 si no. 4. Los 10 niveles siguen la fórmula `ROUND(100 × nivel^1.5)`: Nivel 1=Principiante (0 XP), 2=Aprendiz (200), 3=Constante (520), 4=Enfocado (980), 5=Concentrado (1581), 6=Disciplinado (2255), 7=Persistente (3055), 8=Avanzado (3988), 9=Experto (5055), 10=Maestro (6708). | Alta |
| US-21 | Racha de Enfoque Diaria (Streak) | 1. El contador aumenta diariamente al completar la primera tarea del día o alcanzar el umbral de completitud diaria. 2. Si el usuario no completa ninguna tarea en un día, la racha se reinicia. 3. Mostrar ícono de "Fuego" en el Header con el número de días consecutivos. 4. La XpBar muestra el nivel actual, barra de progreso animada (Framer Motion) y la racha. Al nivel 10, la barra se muestra al 100% fijo. | Alta |
| US-22 | Desbloqueo de Logros (Badges) | 1. Registrar hitos (ej: "Primer No Negociable", "Semana Perfecta", "Maestro del Lunes"). 2. Galería de trofeos visual en el perfil del usuario. 3. Pop-up de celebración al momento de ganar el logro. | Media |
| US-23 | Celebraciones de Fin de Ciclo | 1. Animación de confetti a pantalla completa al cerrar el 100% de la semana (LevelUpModal con confetti). 2. Sonido de éxito (opcional/configurable). 3. `LevelDownModal` naranja con ícono 📉 al detectar bajada de nivel (`level < prevLevel`). 4. Banner naranja en dashboard si `streak === 1` y `prevStreak > 1` (racha rota). | Baja |
| US-27 | Penalización por Tarea NN Incumplida | 1. El `DailyPenaltyScheduler` corre a las 23:55 cada día. 2. Por cada tarea No Negociable del día que no esté `COMPLETED`, se descuentan −20 XP. 3. El evento `XP_PENALTY` queda registrado en `gamification_events`. 4. El nivel mínimo es 1 — nunca se baja de 0 XP en nivel base. 5. La penalización es atómica (`@Transactional(REQUIRES_NEW)`). | Alta |
| US-28 | Penalización por Racha Rota | 1. Al romper una racha activa (racha anterior > 1), se descuentan −10 XP. 2. El evento `STREAK_RESET` queda registrado en `gamification_events`. 3. La penalización es atómica y no contamina la transacción de completar tarea. | Alta |
| US-29 | Bajada de Nivel | 1. Tras cada penalización XP, el sistema evalúa si los puntos caen por debajo del umbral del nivel actual. 2. Si es así, el nivel baja en 1 (mínimo nivel 1). 3. El evento `LEVEL_DOWN` queda registrado en `gamification_events`. 4. Flyway V5 amplía el CHECK constraint de `gamification_events` para incluir `LEVEL_DOWN` y `XP_PENALTY`. 5. El frontend detecta `level < prevLevel` y muestra el `LevelDownModal`. | Alta |

#### 2.5.1 Especificaciones Técnicas (Gamification Engine)

**A. Backend (Java 17 / Spring Boot)**
- **GamificationService:** Servicio desacoplado que escucha `TaskCompletedEvent`. Si el sistema de puntos falla, la tarea se marca como completada de todos modos (tolerancia a fallos).
- **Nuevos métodos:** `applyPenalty(userId, amount)`, `applyPenaltyAndSave(userId, amount, eventType)`, `checkLevelDown(userProfile)` — todos con protección de nivel mínimo 1.
- **Nuevos tipos de evento:** `GamificationEventType.LEVEL_DOWN` y `GamificationEventType.XP_PENALTY` añadidos al enum y al CHECK constraint de BD (Flyway V5).
- **DailyPenaltyScheduler:** `@Scheduled(cron = "0 55 23 * * *")`, consulta `TaskRepository.findUsersWithIncompleteNonNegotiableTasks(today)` y aplica −20 XP por tarea NN incumplida.
- **Lógica de Niveles (10 niveles):** `ROUND(100 × nivel^1.5)` — umbrales: 0, 200, 520, 980, 1581, 2255, 3055, 3988, 5055, 6708 XP.

**B. Frontend (Next.js + Framer Motion + Canvas Confetti)**
- **XpBar:** Barra de progreso animada con Framer Motion, muestra nivel + nombre de nivel + racha. Al nivel 10 muestra 100% fijo.
- **LevelUpModal:** `canvas-confetti` para celebraciones de alta fidelidad.
- **LevelDownModal:** Nuevo componente, fondo naranja, ícono 📉, se activa cuando el dashboard detecta `level < prevLevel`.
- **Dashboard:** Compara nivel y racha actuales con valores previos en cada poll; si detecta bajada de nivel muestra `LevelDownModal`; si detecta `streak === 1 && prevStreak > 1` muestra banner naranja de "racha rota".
- **StopFocusModal:** Etiquetas "Fácil" y "Difícil" en los extremos de la escala de carga cognitiva.

#### 2.5.2 Caso de Uso: El Impulso de la Tarde

**Escenario:** Es jueves, el usuario se siente desmotivado y tiene una tarea de "Alta Carga" pendiente.

1. **Situación:** El sistema muestra una racha de 4 días y faltan solo 50 puntos para el "Nivel 5".
2. **Acción:** El usuario completa su tarea "No Negociable".
3. **Resultado Esperado:** Aparece "+100 Puntos (Multiplicador x2)" animado. Se dispara "¡Subiste de Nivel!".
4. **Efecto:** El usuario recibe retroalimentación positiva que refuerza la conexión entre "Esfuerzo" y "Recompensa".

---

### 2.6 Épica 6 — Gestión de Tareas Rezagadas

El objetivo es garantizar que ninguna tarea no concluida al cierre de semana se pierda ni genere deuda invisible, ofreciendo continuidad con trazabilidad histórica completa.

| ID | Historia de Usuario | Criterios de Aceptación | Prioridad |
|----|--------------------|-----------------------|-----------|
| US-24 | Visualización de Tareas Rezagadas | 1. Al cargar el dashboard, mostrar sección "Rezagadas de semanas anteriores" si existen tareas PENDING, IN_PROGRESS o PAUSED de semanas pasadas. 2. La sección aparece encima del Inbox con estilo visual diferenciado (ámbar). 3. Mostrar estado original y semana en que fue planificada cada tarea. 4. Si no hay rezagadas, la sección no se renderiza. | Crítica |
| US-25 | Retomar Tarea Rezagada | 1. Botón "Retomar" por cada tarea rezagada. 2. Al pulsar, la tarea original pasa a `DEFERRED` y se crea un clon en `RAW` con los mismos metadatos. 3. El clon aparece en el Inbox inmediatamente (Optimistic UI). 4. La tarea desaparece de la sección "Rezagadas". 5. Si la operación falla, se revierte con mensaje de error. | Crítica |
| US-26 | Trazabilidad de Diferimientos en Analytics | 1. En el dashboard de analytics, mostrar tasa de diferimiento semanal. 2. Indicar cuántas veces fue diferida cada tarea antes de completarse. 3. Mostrar las 3 categorías con mayor índice de diferimiento. | Media |

#### 2.6.1 Especificaciones Técnicas (Defer Engine)

**A. Backend (Java 17 / Spring Boot)**
- **Endpoint:** `POST /api/v1/planning/tasks/{id}/defer`
- **Validaciones:**
  - La tarea debe pertenecer al usuario autenticado.
  - `planning_week` debe ser anterior al lunes de la semana actual.
  - `status` no puede ser `COMPLETED` ni `DEFERRED`.
- **Operación atómica (`@Transactional`):**
  1. `original.status = DEFERRED`
  2. Crear clon: mismos campos (title, description, priority, isNonNegotiable, estimatedMinutes, categoryId, rawData), `status = RAW`, `parentTaskId = original.taskId`, sin `planningWeek` ni `targetDate`.
  3. Guardar ambos en la misma transacción — si falla cualquier paso, todo se revierte.
- **Endpoint de consulta:** `GET /api/v1/planning/overdue` — devuelve tareas PENDING/IN_PROGRESS/PAUSED con `planning_week < lunes actual`, ordenadas por semana ASC, No Negociables primero.
- **Schema:** Campo `parent_task_id INTEGER REFERENCES tasks(task_id) ON DELETE SET NULL` en tabla `tasks`.

**B. Frontend (Next.js + TanStack Query)**
- **`useOverdueTasks`:** Query a `GET /planning/overdue`, se muestra solo si `data.length > 0`.
- **`useDeferTask`:** Mutation con Optimistic UI — quita la tarea de la lista de rezagadas inmediatamente, invalida el query de Inbox al asentarse.
- **Componente `OverdueTasks`:** Se renderiza condicionalmente encima del Inbox en el dashboard. Cada tarjeta muestra título, estado original, semana planificada y botón "Retomar".

#### 2.6.2 Caso de Uso: El Regreso del Lunes

**Escenario:** El usuario regresa tras un fin de semana en que no completó 3 tareas planificadas.

1. **Situación:** Al abrir el dashboard, aparece la sección ámbar "Rezagadas de semanas anteriores" con 3 tareas: "Revisar contrato" (PENDING), "Refactorizar módulo Auth" (IN_PROGRESS) y "Llamar al banco" (PENDING).
2. **Acción:** El usuario pulsa "Retomar" en "Refactorizar módulo Auth".
3. **Resultado Esperado:** La tarea desaparece de "Rezagadas" y aparece en el Inbox como nueva tarea RAW con el mismo título. La original queda en el historial como `DEFERRED`.
4. **Acción 2:** El usuario arrastra la tarea clonada al martes de la semana actual.
5. **Validación en Analytics:** El dashboard muestra que esa tarea fue diferida 1 vez antes de completarse, y el tiempo total desde captura hasta completar incluye ambas semanas.

---

## 3. Requerimientos No Funcionales (RNF)

Esta sección define los atributos de calidad del sistema. En un entorno de "Cerebro Externo", la confianza del usuario en la disponibilidad y velocidad de sus datos es el pilar de la retención.

### 3.1 Rendimiento y Eficiencia (Performance)

| ID | Requerimiento | Métrica |
|----|--------------|---------|
| RNF-01 | Tiempo de Respuesta de Captura | El endpoint de "Captura Rápida" debe procesar y confirmar en menos de **150ms**. |
| RNF-02 | Carga de Interfaz (LCP) | La pintura del contenido principal del Dashboard debe ocurrir en menos de **1.2 segundos**. |
| RNF-03 | Sincronización en Tiempo Real | Las actualizaciones del Focus-Timer vía WebSockets deben tener latencia menor a **50ms**. |
| RNF-12 | Tiempo de Respuesta de Diferimiento | El endpoint `POST /defer` debe completar la operación (marcar original + crear clon) en menos de **200ms**. |

### 3.2 Seguridad y Privacidad (Security)

| ID | Requerimiento | Detalle |
|----|--------------|---------|
| RNF-04 | Encriptación de Datos | Datos en reposo encriptados en PostgreSQL. Comunicaciones sobre **TLS 1.3**. |
| RNF-05 | Gestión de Identidad | Spring Security con **JWT** (access token 1h + refresh token). Logout sincronizado entre pestañas via evento `storage`. |
| RNF-06 | Aislamiento de Datos | Un usuario nunca puede acceder a tareas de otro. El ownership se valida en cada operación (incluyendo diferimiento). |

### 3.3 Disponibilidad y Fiabilidad (Reliability)

| ID | Requerimiento | Detalle |
|----|--------------|---------|
| RNF-07 | Uptime del Sistema | Disponibilidad del **99.9%** (SLA empresarial). |
| RNF-08 | Tolerancia a Fallos del Cronómetro | Si el frontend se cierra, el backend mantiene el estado del timer basándose en el último heartbeat. El frontend envía heartbeat solo si `document.hasFocus() && idleMs < 60_000` para evitar sesiones fantasma. |
| RNF-09 | Respaldos Automáticos | Copias de seguridad incrementales cada **6 horas** en zona distinta a producción. |
| RNF-13 | Atomicidad del Diferimiento | La operación de diferir debe ejecutarse en una sola transacción — si falla la creación del clon, el original no se marca como `DEFERRED`. No puede haber un `DEFERRED` sin su clon correspondiente. |
| RNF-15 | Consistencia del Auto-Pause | Cuando el scheduler dispara un auto-pause por inactividad, debe persistir `task.status = PAUSED` y `task.focus_elapsed_seconds` en PostgreSQL **en la misma transacción `@Transactional`** que actualiza Redis. No se acepta un estado PAUSED en Redis con la tarea aún en `IN_PROGRESS` en la base de datos. |
| RNF-16 | Respuesta de Sesión Vacía | `GET /api/v1/focus/session` retorna `204 No Content` cuando no existe sesión activa — nunca `404`. Esto evita ruido de errores en la consola del browser y simplifica el manejo en el cliente. |
| RNF-17 | Penalización XP Atómica | Las operaciones de descuento de XP (`applyPenaltyAndSave`) deben ejecutarse con `@Transactional(propagation = REQUIRES_NEW)` para garantizar que la penalización se persiste de forma independiente, sin contaminar ni revertirse con la transacción padre. |
| RNF-18 | Scheduler de Penalizaciones Diario | El `DailyPenaltyScheduler` debe ejecutarse cada día a las **23:55** (`cron = "0 55 23 * * *"`). Si el proceso tarda más de 5 minutos o lanza excepción, se registra en logs de nivel ERROR sin detener el ciclo nocturno completo. |
| RNF-19 | Tasa de Éxito del Dashboard de Analytics | Los 5 endpoints de analytics (`/summary`, `/weekly`, `/flow-index`, `/categories`, `/sessions`) deben responder con datos reales del usuario autenticado con una tasa de éxito ≥ **95%** bajo carga normal. Las agregaciones SQL deben usar `ROUND()` para garantizar coherencia numérica con el frontend. |

### 3.4 Escalabilidad y Mantenibilidad

| ID | Requerimiento | Detalle |
|----|--------------|---------|
| RNF-10 | Arquitectura Desacoplada | El módulo de Gamificación debe escalar horizontalmente de forma independiente. |
| RNF-11 | Documentación de API | Toda la lógica de Spring Boot documentada mediante **Swagger/OpenAPI**. |
| RNF-14 | Integridad de Trazabilidad | El campo `parent_task_id` debe preservarse indefinidamente para garantizar la cadena completa de diferimientos, incluso si el clon vuelve a diferirse (diferimiento en cadena). `ON DELETE SET NULL` solo aplica si la tarea padre es eliminada explícitamente por el usuario. |

---

## 4. Propuesta de Valor Expandida (Cierre Técnico)

Para concluir el documento, resumimos por qué MindFlow es la inversión correcta:

1. **Tecnología de Vanguardia:** El uso de Java 17, Spring Boot 3 y Next.js 14 busca la máxima estabilidad y la menor fricción posible para el usuario final.

2. **Productividad Humana:** A diferencia de Jira o Trello, MindFlow entiende la psicología del usuario disperso, priorizando la **Carga Cognitiva** y la **Felicidad** sobre la métrica fría de horas trabajadas.

3. **Ejecución Inteligente (Smart Pick):** El motor de sugerencia activa no solo muestra qué tareas están pendientes — detecta las IN_PROGRESS y PAUSED y las prioriza automáticamente en Grupo 2. Cambiar de tarea nunca deja sesiones huérfanas: el sistema abandona la anterior antes de arrancar la nueva, con recuperación completa del tiempo acumulado. Las tareas sin fecha de destino reciben `targetDate = hoy` automáticamente al ser tomadas.

4. **Dashboard de Analytics Real:** Los 5 endpoints de analytics (summary, weekly, flow-index, categories, sessions) entregan datos reales del usuario en cada sesión. El cuadrante Flow 2×2 y el donut de categorías — incluyendo "Sin categoría" — ofrecen un espejo preciso de cómo se distribuye el esfuerzo cognitivo, permitiendo ajustes de planificación basados en evidencia.

5. **Sistema Motivacional con Consecuencias:** La gamificación integrada convierte la disciplina en un juego, pero con mecánicas de riesgo real: las rachas rotas y las tareas NN incumplidas descuentan XP, y el nivel puede bajar. Esto transforma el sistema de recompensas en un motor de hábitos de alta fidelidad — no solo celebra el éxito, también hace visible el coste de la inconsistencia.

6. **Continuidad sin Culpa:** El mecanismo de diferimiento con trazabilidad cierra el ciclo de vida completo de una tarea. Las semanas imperfectas no generan deuda oculta — generan datos. El usuario aprende de sus patrones, no los ignora ni los borra.

---

## Historial de Revisiones

| Versión | Fecha | Autor | Cambios |
|---------|-------|-------|---------|
| 1.2 | Marzo 2026 | José Luis Negrete | Versión inicial — Épicas 1–5, US-01 a US-23, RNF-01 a RNF-11 |
| 1.3 | Abril 2026 | José Luis Negrete | Épica 6 nueva (Gestión de Tareas Rezagadas) con CU-14, CU-15, US-24, US-25, US-26; estado `DEFERRED` en máquina de estados (§1.1); US-05 actualizada con días bloqueados y botón "Hoy"; US-14 actualizada con métrica de diferimiento; US-18 nueva (Análisis de Diferimiento); especificaciones técnicas del Planning Engine actualizadas (inmutabilidad `planning_week`, endpoints `/defer` y `/overdue`); RNF-12 (tiempo respuesta defer), RNF-13 (atomicidad), RNF-14 (integridad trazabilidad); §4 punto 4 agregado |
| 1.4 | Abril 2026 | José Luis Negrete | S13 Focus Timer — máquina de estados actualizada (PAUSED → COMPLETED); CU-06 reescrito con flujo completo de Smart Pick + recuperación de sesión Redis; CU-07 reescrito con umbrales exactos 600 s (nudge) / 720 s (auto-pause), STOMP + polling de respaldo + notificaciones nativas del OS; US-07 expandido (Smart Pick: IN_PROGRESS/PAUSED siempre visibles, barra de capacidad, abandono automático de sesión previa); US-09 expandido (título de pestaña ⏱/⏸, Web Worker, beforeunload keepalive); US-10 expandido (STOMP + polling fallback, umbrales exactos, notificación OS, `@Transactional` en auto-pause); §2.3.1 reescrita con todos los endpoints REST del Focus-Engine, estructura Redis, condición de heartbeat, Web Worker, polling de respaldo, recuperación de sesión y startLockRef; RNF-08 actualizado (condición heartbeat); RNF-15 nuevo (consistencia auto-pause Redis↔PostgreSQL); RNF-16 nuevo (GET /session → 204 en lugar de 404); §4 punto 3 nuevo (Smart Pick como pilar de valor) |
| 1.5 | Abril 2026 | José Luis Negrete | S14 Analytics Dashboard — CU-09 reescrito con 5 endpoints reales (summary, weekly, flow-index, categories, sessions) y sus DTOs; CU-10 reescrito con cuadrante Flow 2×2 y distribución por categorías incluyendo "Sin categoría"; US-14 actualizado (WeeklyChart 2 gráficos: tareas + minutos); US-15 actualizado (cuadrante 2×2 HTML/Tailwind); US-19 nueva (Analytics 5 endpoints operativos); §2.4.1 reescrita con 5 endpoints, manejo `categoryId=null`, `ROUND()` en SQL, hooks independientes, `cursor={false}`, `outline:none` en SVG Recharts. S15 Gamificación UI + Penalizaciones — CU-11 actualizado con fórmula real XP (base × multiplicadorNN × bonoHumor); CU-12 actualizado con comportamiento diario de streak; CU-16 nuevo (penalización −10 XP racha rota); CU-17 nuevo (DailyPenaltyScheduler 23:55, −20 XP por tarea NN); CU-18 nuevo (checkLevelDown, LevelDownModal); US-07 actualizado (4 grupos Smart Pick, asignación automática `targetDate`); US-12 actualizado (etiquetas "Fácil"/"Difícil"); US-20 actualizado (fórmula real + 10 niveles con umbrales XP); US-21 actualizado (streak diario, XpBar Framer Motion, nivel 10 = 100% fijo); US-23 actualizado (LevelDownModal naranja, banner racha rota); US-27 nueva (penalización NN incumplida); US-28 nueva (penalización racha rota); US-29 nueva (bajada de nivel + Flyway V5); §2.3.1 actualizada (invalidación INBOX_QUERY_KEY en FocusTimerView); §2.5.1 actualizada (applyPenalty/applyPenaltyAndSave/checkLevelDown, DailyPenaltyScheduler, XpBar, LevelDownModal, StopFocusModal); RNF-17 nuevo (penalización XP REQUIRES_NEW); RNF-18 nuevo (scheduler 23:55); RNF-19 nuevo (tasa éxito analytics ≥ 95%); §4 puntos 3, 4 y 5 actualizados |

---

*Product Requirements Document — MindFlow v1.5*  
*Autor: José Luis Negrete · Abril 2026*
