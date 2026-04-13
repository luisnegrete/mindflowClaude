# MindFlow — Propuesta de Proyecto
## Versión 1.3

**Proyecto:** MindFlow — Sistema de Soporte Cognitivo  
**Documento:** Propuesta de Proyecto  
**Versión:** 1.4  
**Autor:** José Luis Negrete  
**Fecha:** Abril 2026  
**Estado:** Activo

---

## Índice de Contenido

1. [Visión General](#1-visión-general)
2. [Alcance Funcional (MVP - Capa 1)](#2-alcance-funcional-mvp---capa-1)
3. [Propuesta de Valor: El Diferenciador Estratégico](#3-propuesta-de-valor-el-diferenciador-estratégico)
4. [Arquitectura Técnica y Stack Tecnológico](#4-arquitectura-técnica-y-stack-tecnológico)
5. [Reglas de Negocio Clave](#5-reglas-de-negocio-clave)
6. [Roadmap de Evolución (Post-MVP)](#6-roadmap-de-evolución-post-mvp)
7. [Conclusión de la Propuesta](#conclusión-de-la-propuesta)

---

## 1. Visión General

### 1.1 Introducción

**MindFlow** nace como una respuesta tecnológica a la creciente fragmentación de la atención en el entorno digital moderno. No se define simplemente como un gestor de tareas (*To-Do List*), sino como un **Sistema de Soporte Cognitivo** y un **Cerebro Externo Adaptativo**. El proyecto está diseñado para cerrar la brecha entre la **intención** (lo que planeamos hacer) y la **ejecución** (lo que realmente logramos), atacando directamente problemas como la procrastinación, la parálisis por decisión y la dispersión mental.

### 1.2 Filosofía del Producto: "Fricción Cero"

La arquitectura de MindFlow se basa en el principio de que **la organización no debe ser un trabajo en sí mismo**. La mayoría de las herramientas de Project Management fallan para el usuario disperso porque exigen demasiados datos de entrada (fechas rígidas, etiquetas, sub-proyectos) antes de permitir la creación de una tarea.

MindFlow invierte este proceso:

1. **Captura Primero:** Descarga de la memoria de trabajo de forma inmediata.
2. **Estructura Después:** Organización asistida cuando el usuario tiene la energía mental para hacerlo.
3. **Retoma sin Culpa:** Las tareas no concluidas no desaparecen ni penalizan — se preservan como historia y se pueden retomar con un solo clic.

### 1.3 El Problema que Resolvemos

En los sectores de alta demanda intelectual (TI, Creativos, Gestión), el agotamiento no suele venir de la cantidad de trabajo, sino de la **gestión de la carga cognitiva**. Los sistemas actuales tratan todas las horas por igual, pero para una persona dispersa, una hora de "trabajo administrativo" no consume la misma energía que una hora de "arquitectura técnica". MindFlow introduce la variable de **Esfuerzo Percibido** para equilibrar la semana de forma realista.

Adicionalmente, ninguna herramienta existente resuelve con elegancia el problema de las **tareas no terminadas al cierre de semana**: o se pierden, o el usuario tiene que crearlas de nuevo desde cero, añadiendo fricción y culpa. MindFlow introduce el mecanismo de **Diferimiento con Trazabilidad** para conservar el historial y permitir retomarlas sin esfuerzo.

### 1.4 Propuesta de Valor Única

A diferencia de las soluciones de mercado, MindFlow ofrece:

- **Flexibilidad Arquitectónica:** Una infraestructura en **Spring Boot** preparada para evolucionar de un simple CRUD a un motor de recomendaciones inteligente.
- **Autonomía vs. Rigidez:** El usuario es el dueño de su tiempo, pero el sistema actúa como un "observador silencioso" que detecta patrones de abandono y sugiere reenganches.
- **Enfoque en el Resultado Semanal:** El éxito no se mide por cumplir un horario estricto, sino por la limpieza total del contenedor de tareas semanal, respetando los ritmos biológicos del usuario.
- **Continuidad sin Culpa:** Las tareas no completadas no generan deuda oculta — se diferencian, se preservan para analytics y se retoman cuando el usuario está listo.

---

## 2. Alcance Funcional (MVP - Capa 1)

El alcance de este MVP se fundamenta en la **'Fricción Cero'** para la captura de información, permitiendo que cualquier entrada sea persistida instantáneamente bajo el estado **'RAW'** sin requerir metadatos obligatorios. A diferencia de soluciones tradicionales, el ecosistema integra de forma nativa el **Motor de Gamificación** (XP, niveles y recompensas por 'No Negociables') y el sistema de recuperación de enfoque **'Smart-Nudge'** configurado a los **10 minutos** de inactividad. Esta combinación garantiza no solo el registro de tareas, sino una retención del usuario superior al transformar la productividad en un proceso lúdico y cognitivamente ligero.

### 2.1 Módulo de Gestión de Actividades (Cerebro Externo)

- **Captura Rápida (Quick-In):** Interfaz simplificada para ingresar tareas con solo un campo de texto. El sistema permite guardar la tarea sin asignar fecha, categoría o prioridad de inmediato.
- **Enriquecimiento Diferido:** Panel de "Tareas Pendientes de Clasificar" (Inbox) donde el usuario, en un momento de mayor enfoque, asigna metadatos a las capturas rápidas.
- **Estados de Tarea Adaptativos:** Máquina de estados que refleja el ciclo de vida completo de una tarea:

| Estado | Descripción |
|--------|-------------|
| `RAW` | Captura rápida sin estructura — recién ingresada al sistema |
| `PENDING` | Enriquecida y planificada para una semana específica |
| `IN_PROGRESS` | En ejecución activa dentro del Focus Timer |
| `PAUSED` | Pausada durante el Modo Enfoque |
| `COMPLETED` | Finalizada — estado inmutable |
| `DEFERRED` | No concluida al cierre de semana — preservada para analytics; el usuario retoma mediante un clon |

### 2.2 Planificación Semanal y Priorización

- **Contenedor Semanal:** Visualización de 7 columnas (lun–dom) con las tareas comprometidas para la semana en curso. Cada columna muestra el contador de No Negociables del día.
- **Los "3 No Negociables":** Funcionalidad para marcar un máximo de tres tareas diarias como críticas. El sistema resalta estas tareas sobre las demás para evitar la parálisis por exceso de opciones.
- **Regla de días pasados:** No es posible asignar tareas a días anteriores al día actual, ni mediante drag & drop ni desde el selector de día — garantizando integridad en la planificación.
- **Navegación temporal:** El usuario puede navegar entre semanas pasadas y futuras. Un botón "Hoy" aparece automáticamente al alejarse de la semana actual para regresar con un clic.
- **Categorización Simple:** Agrupación de tareas por etiquetas de contexto (ej. Trabajo, Hogar, Salud, Creativo).

### 2.3 Ejecución y Enfoque (Anti-dispersión)

- **Smart Pick ("¿Qué hacer ahora?"):** Panel de sugerencias inteligentes que propone las tareas candidatas para el día basadas en la capacidad disponible. Incluye tareas `PENDING`, `IN_PROGRESS` y `PAUSED` — las dos últimas siempre aparecen independientemente de su fecha objetivo, permitiendo retomar trabajo en curso con un solo clic. Muestra la barra de capacidad diaria (minutos planeados vs. disponibles).

- **Focus Timer:** Cronómetro integrado con persistencia de sesión. Al activar el Modo Enfoque desde Smart Pick:
  - La tarea pasa automáticamente a `IN_PROGRESS`.
  - El cronómetro arranca desde el tiempo ya acumulado en sesiones anteriores (campo `focus_elapsed_seconds` en BD), no desde cero.
  - El timer corre en un **Web Worker** independiente del hilo principal — no se ve afectado por el throttling del navegador cuando la pestaña queda en background.
  - El **título de la pestaña** muestra `⏱ MM:SS — MindFlow` mientras el cronómetro corre, y `⏸ Pausado — MindFlow` cuando está pausado.
  - Al cerrar la pestaña o el navegador con una sesión activa, se envía una solicitud de pausa automática con `fetch keepalive` para garantizar la persistencia aunque la página se esté descargando.

- **Persistencia del tiempo acumulado:** Cada vez que se pausa (manual o automáticamente), el tiempo transcurrido se persiste en la columna `focus_elapsed_seconds` de la tarea. Al reabrir el Modo Enfoque sobre la misma tarea, el cronómetro retoma desde ese punto.

- **Registro de Carga Cognitiva:** Al finalizar una tarea, el sistema solicita valoraciones rápidas (1–5) de carga cognitiva y satisfacción, más una nota opcional de interrupciones. Estos datos se registran en `task_logs` para analytics.

- **Detector de Inactividad (Smart-Nudge):** Monitoreo continuo de actividad del usuario (movimiento de ratón, teclado, clics y touch). Si el timer está activo y no se detecta interacción durante **10 minutos**:
  1. Se envía un **nudge** vía WebSocket STOMP (`/user/queue/focus`) — banner naranja visible en el Modo Enfoque con el mensaje "¿Sigues ahí?".
  2. Si transcurren **2 minutos adicionales** sin respuesta, la sesión se **pausa automáticamente** (auto-pause) — el backend actualiza el estado de la tarea a `PAUSED` y persiste el tiempo acumulado.
  3. En paralelo, si el navegador está en background y el mensaje STOMP no llega, un **polling de respaldo** consulta `GET /focus/session` cada 30 segundos para detectar el cambio de estado.
  4. Adicionalmente, se muestra una **notificación nativa del sistema operativo** (Web Notifications API) cuando el permiso ha sido concedido.

- **Ciclo de vida abandon vs. stop:**
  - `abandon`: Cierra la sesión sin registrar `task_log`; la tarea queda en `PAUSED` con el tiempo acumulado preservado. Se usa cuando el usuario cierra el panel sin finalizar la tarea.
  - `stop`: Registra el `task_log` completo con tiempos, carga cognitiva y satisfacción; resetea `focus_elapsed_seconds` a 0; la tarea pasa a `COMPLETED` mediante un PATCH posterior.

### 2.4 Reportes y Visualización (Insights)

- **Dashboard de Cumplimiento:** Gráfico de progreso semanal que muestra el porcentaje de tareas completadas frente al total planeado.
- **Distribución por Categoría:** Gráfico de pastel que desglosa en qué áreas el usuario invierte más tiempo.
- **Métrica de Esfuerzo:** Comparativa visual entre el tiempo cronológico invertido y la carga cognitiva experimentada.
- **Tasa de Diferimiento:** Indicador que muestra cuántas tareas fueron diferidas por semana y cuántas veces fue diferida una misma tarea antes de completarse, educando al usuario para planificar con mayor realismo.

### 2.5 Gestión de Tareas Rezagadas (Diferimiento con Trazabilidad)

Las tareas que no se completan al finalizar una semana no desaparecen ni se pierden. MindFlow implementa un mecanismo de **diferimiento con clon** que preserva el historial para analytics y permite al usuario retomar el trabajo con mínimo esfuerzo.

**Flujo de diferimiento:**

```
Semana pasada                         Semana actual
─────────────────────────────         ──────────────────────────────
Tarea original                        Clon (aparece en Inbox)
  status:        DEFERRED    ──┐        status:       RAW
  planning_week: 2026-03-31   │        planning_week: null (sin asignar)
  title:         "Tarea X"    │        title:         "Tarea X"
  taskId:        42           │        parentTaskId:  42  ←──┘
  (histórico intacto)         └──────► (lista para re-planificar)
```

**Comportamiento en la UI:**
- Al iniciar sesión, si existen tareas rezagadas de semanas anteriores, aparece una sección destacada **"Rezagadas de semanas anteriores"** encima del Inbox.
- Cada tarea rezagada muestra su estado original y la semana en que fue planificada.
- El botón **"Retomar"** crea el clon en `RAW` con todos los metadatos originales (título, prioridad, estimado, categoría) y marca el original como `DEFERRED`.
- El clon aparece inmediatamente en el Inbox listo para ser planificado hacia cualquier semana futura.

**Valor para analytics:**
- El registro `DEFERRED` conserva `planning_week` y `target_date` originales — permite medir la brecha intención vs. realidad semana a semana.
- El campo `parent_task_id` enlaza el clon con su origen — permite trazar cuántas veces fue diferida una tarea y calcular el tiempo real desde captura hasta completar.

### 2.6 Exclusiones del MVP (Fuera de Alcance Inicial)

Para garantizar una salida a producción ágil, los siguientes puntos **no** forman parte del MVP:

- Integraciones con calendarios externos (Google Calendar/Outlook).
- Sistema de colaboración entre múltiples usuarios o equipos.
- Algoritmos de recomendación basados en Machine Learning (Inteligencia de Capa 3).
- Aplicación móvil nativa (se utilizará un diseño *Responsive Web*).
- Reasignación de tareas entre semanas distintas (cubierto por el mecanismo de diferimiento).

---

## 3. Propuesta de Valor: El Diferenciador Estratégico

La propuesta de valor de **MindFlow** se aleja de la productividad tradicional basada en el "hacer más" para centrarse en el **"hacer con intención"**. A continuación, se detallan los pilares que hacen de esta aplicación una solución única en el mercado de software de gestión personal.

### 3.1 Reducción Drástica de la Fricción de Entrada

El mayor enemigo de la persona dispersa es el proceso de organización en sí mismo. MindFlow elimina la "parálisis por captura" mediante una arquitectura de **Cerebro Externo**.

- **Valor:** El usuario puede vaciar su mente en segundos sin preocuparse por etiquetas, fechas o prioridades en el momento del registro. Esto reduce la fatiga de decisión inicial y asegura que ninguna idea se pierda.

### 3.2 Gestión Basada en la Energía, no solo en el Tiempo

A diferencia de un calendario rígido, MindFlow introduce la variable de **Carga Cognitiva (Esfuerzo Percibido)**.

- **Valor:** Permite al usuario entender que 1 hora de "Análisis Técnico" agota más que 1 hora de "Responder Correos". El sistema ayuda a balancear la semana para evitar el *burnout* y optimizar los momentos de alta energía.

### 3.3 El Sistema de "No Negociables" (Foco Extremo)

La dispersión suele venir de ver una lista de 20 tareas pendientes al mismo tiempo.

- **Valor:** Al obligar al usuario a elegir un máximo de **3 "No Negociables"** al día, el software actúa como un filtro mental que protege la atención y garantiza que, aunque no se haga todo, se haga lo que realmente importa.

### 3.4 Arquitectura de Acompañamiento (Anti-Abandono)

MindFlow no es un observador pasivo. Gracias a su motor de eventos en **Spring Boot**, el sistema detecta patrones de inactividad cuando un cronómetro está corriendo.

- **Valor:** Actúa como un 'compañero de trabajo' que ofrece un empujón suave a los **10 minutos** de inactividad, convirtiendo el software en una herramienta de entrenamiento conductual.

### 3.5 Transparencia de Intención vs. Realidad

A través de sus Dashboards, la aplicación revela la brecha entre lo que el usuario *cree* que puede hacer y lo que *realmente* hace.

- **Valor:** Genera una retroalimentación honesta (data-driven) que educa al usuario para planificar semanas futuras de forma más realista, reduciendo el sentimiento de culpa por tareas no terminadas.

### 3.6 Continuidad sin Culpa (Diferimiento con Trazabilidad)

La mayoría de las herramientas de productividad tratan las tareas no completadas como un fracaso silencioso — simplemente desaparecen o se acumulan como deuda sin contexto.

- **Valor:** MindFlow preserva el historial de cada tarea diferida mediante un clon enlazado (`parent_task_id`), permitiendo al usuario retomar el trabajo con un solo clic y al sistema medir de forma objetiva los patrones de incumplimiento para ofrecer una planificación futura más realista. No hay penalización, hay aprendizaje.

### Resumen de Beneficios Clave

| Problema Común | Solución MindFlow | Resultado para el Usuario |
|----------------|-------------------|--------------------------|
| Olvido de ideas por no anotarlas | Captura en < 3 segundos | Mente despejada y tranquila |
| Agobio por listas interminables | Foco en 3 "No Negociables" | Sensación de logro diario |
| Subestimación del esfuerzo | Métrica de Carga Cognitiva | Planificación realista y sostenible |
| Desvío de la atención | Modo Enfoque y Alertas | Mayor tiempo en estado de "Flow" |
| Tareas no concluidas que se pierden | Diferimiento con clon + "Retomar" | Continuidad sin esfuerzo ni culpa |
| Sobreplanificación repetida semana a semana | Tasa de diferimiento en analytics | Autoconocimiento y mejora progresiva |

---

## 4. Arquitectura Técnica y Stack Tecnológico

La arquitectura de **MindFlow** se basa en un ecosistema de alto rendimiento, diseñado para ser *Cloud Native* y altamente reactivo. El stack seleccionado permite un desarrollo ágil y una separación clara entre la lógica de negocio y la capa de presentación.

### 4.1 Backend: El Motor de Ejecución (Java 17 & Spring Boot 3)

Se utilizará **Java 17** como lenguaje base por su estabilidad de largo plazo (LTS) y mejoras en el rendimiento de la JVM. El núcleo se construye sobre **Spring Boot 3.x**.

- **Spring Boot Starters:** Uso de *Spring Web* para APIs RESTful y *Spring Data JPA* para la persistencia.
- **Seguridad Robustecida:** Implementación de **Spring Security** con **JWT** — access token (1h) + refresh token — para sesiones seguras y cómodas.
- **Programación Asíncrona:** Uso de **WebSockets (STOMP)** para manejar el cronómetro de tareas y las notificaciones de inactividad sin bloquear el hilo principal.
- **Validación de Datos:** Uso de *Hibernate Validator* para asegurar que las tareas capturadas cumplan con los requisitos mínimos antes de persistirse.
- **Spring Events:** Motor de eventos desacoplado para el módulo de Gamificación (`TaskCompletedEvent`) — garantiza tolerancia a fallos: si el sistema de puntos falla, la tarea se marca como completada de todos modos.

### 4.2 Frontend: Interfaz de Usuario (React & Next.js 14+)

Para la capa de cliente, se ha seleccionado **Next.js 14**, el framework líder de **React**, para ofrecer una aplicación web con velocidad de respuesta instantánea.

- **App Router:** Estructura de navegación moderna con soporte para Server y Client Components.
- **Zustand + persist:** Gestión del estado de autenticación con persistencia en `localStorage` — sobrevive recargas de página y cierre de pestaña.
- **TanStack Query:** Manejo del estado del servidor con caché, re-fetch automático y **Optimistic UI** en todas las operaciones de escritura (crear, eliminar, planificar, diferir).
- **axios con interceptor JWT:** Renovación automática del access token ante respuestas 401, con exclusión de los endpoints de autenticación.
- **Tailwind CSS:** Diseño minimalista con soporte nativo para **Modo Oscuro** (`class` strategy).
- **dnd-kit:** Drag & drop accesible para mover tareas del Inbox al Contenedor Semanal (PointerSensor + TouchSensor para soporte móvil).
- **@stomp/stompjs + sockjs-client:** Cliente WebSocket STOMP para la recepción en tiempo real de nudges y auto-pauses desde el servidor.
- **Web Worker (inline Blob):** El cronómetro del Focus Timer corre en un worker independiente del hilo principal — garantiza precisión del conteo aunque el navegador throttlee los timers de la pestaña en background.

### 4.3 Persistencia y Mensajería

- **PostgreSQL:** Motor relacional robusto para el almacenamiento de Usuarios, Tareas y Logs de Esfuerzo. Se aprovecha el tipo de dato **JSONB** para la flexibilidad de la "Captura Rápida". Las migraciones se gestionan con **Flyway** (versionadas como `V1__`, `V2__`, `V3__`, `V4__`).
  - `V4`: Añade la columna `focus_elapsed_seconds INTEGER NOT NULL DEFAULT 0` a la tabla `tasks` — permite persistir el tiempo acumulado de enfoque entre sesiones.
- **Redis:** Almacenamiento en memoria para sesiones activas del Focus Timer (`FocusSession`). Cada sesión almacena: `userId`, `taskId`, `status`, `startTime`, `pausedAt`, `totalPausedSeconds`, `accumulatedSeconds`, `lastHeartbeat` y `nudgeSentAt`. TTL de 24 horas. El campo `accumulatedSeconds` permite reanudar el cronómetro desde el tiempo total acumulado en sesiones anteriores.

### 4.4 Infraestructura y Despliegue

- **Docker & Docker Compose:** Contenerización de los servicios para un despliegue "Plug & Play".
- **Vercel:** Para el despliegue optimizado del frontend (Next.js).
- **Railway:** Para el alojamiento del backend Spring Boot con PostgreSQL gestionado.
- **GitHub Actions:** Pipeline CI/CD — build → test → deploy automático en push a `main`.

### 4.5 Diagrama Lógico de la Solución

```
┌─────────────────────────────────────────┐
│       [ CAPA DE CLIENTE / FRONTEND ]    │
│   React + Next.js 14 (App Router)       │
│   Zustand · TanStack Query · dnd-kit    │
└──────────────────┬──────────────────────┘
                   │ HTTPS / WSS
┌──────────────────▼──────────────────────┐
│      [ CAPA DE SEGURIDAD Y RUTA ]       │
│   Spring Security · JWT Filter          │
│   Auth Service (register/login/refresh) │
└──────┬──────────┬──────────┬────────────┘
       │          │          │          │
┌──────▼──┐ ┌────▼────┐ ┌───▼─────┐ ┌──▼──────────┐
│  TASK   │ │  FOCUS  │ │ANALYTICS│ │  PLANNING   │
│ SERVICE │ │  TIMER  │ │ SERVICE │ │   SERVICE   │
│  CRUD   │ │  (WS)   │ │Insights │ │NN · Semanal │
│ States  │ │Heartbeat│ │Flow Idx │ │Diferimiento │
└─────────┘ └─────────┘ └─────────┘ └─────────────┘
       │                                    │
┌──────▼────────────────────────────────────▼─────┐
│            [ CAPA DE PERSISTENCIA ]              │
│   PostgreSQL (tasks · task_logs · users)         │
│   Redis (timer state · active sessions)          │
└──────────────────────────────────────────────────┘
```

**Flujos clave:**

1. **Quick-In:** Cliente → `POST /tasks/quick` → tarea persiste en `RAW` en <150ms → Optimistic UI muestra la tarea antes de confirmar el servidor.
2. **Planificación:** Drag & drop → `PUT /planning/tasks/{id}/week` → tarea pasa de `RAW` a `PENDING` con `planning_week` asignado (inmutable desde ese momento).
3. **Focus Timer:** Smart Pick → `GET /focus/session` (verifica sesión previa) → `POST /focus/start` (carga `accumulatedSeconds` desde `focus_elapsed_seconds` de la tarea) → WebSocket STOMP abierto → heartbeat cada 30s (solo si `document.hasFocus() && idleMs < 60s`) → polling fallback cada 30s en background → `POST /focus/stop` registra `task_log` con `duration_seconds` + `cognitive_load` + `happiness_score` → `PATCH /tasks/{id}/status COMPLETED`.
4. **Gamificación:** `TaskCompletedEvent` → `GamificationService` calcula XP (base × multiplicador NN × bono humor) → actualiza nivel y streak.
5. **Diferimiento:** `POST /planning/tasks/{id}/defer` → original pasa a `DEFERRED` → clon creado en `RAW` con `parent_task_id` → clon aparece en Inbox.

---

## 5. Reglas de Negocio Clave

Esta sección documenta las restricciones del dominio que el sistema aplica de forma automática.

| Regla | Descripción | Impacto |
|-------|-------------|---------|
| **Máx. 3 No Negociables/día** | `is_non_negotiable = true` está limitado a 3 por `user_id` + `target_date` | Protege el foco diario del usuario |
| **`planning_week` inmutable** | Una vez asignada, la semana de planificación no puede modificarse | Preserva el análisis de intención vs. realidad para analytics |
| **No asignar a días pasados** | Drop y selector de día bloquean fechas anteriores al día actual | Integridad de la planificación |
| **Máquina de estados estricta** | Transiciones permitidas: `RAW→PENDING`, `PENDING→IN_PROGRESS`, `PENDING→RAW`, `IN_PROGRESS→PAUSED`, `IN_PROGRESS→COMPLETED`, `PAUSED→IN_PROGRESS`, `PAUSED→COMPLETED`, `*→DEFERRED` | Consistencia del flujo de trabajo |
| **COMPLETED es inmutable** | Una tarea completada no puede cambiar de estado ni ser modificada | Integridad del historial |
| **PAUSED → COMPLETED permitida** | Una tarea pausada (incluso por auto-pause) puede ser finalizada directamente sin necesidad de reanudarla primero | Evita bloqueos al finalizar tras un auto-pause |
| **Diferimiento solo de semanas pasadas** | Solo se pueden diferir tareas con `planning_week < lunes actual` | Evita diferir tareas de la semana en curso |
| **Clon hereda metadatos, no planificación** | El clon copia título, prioridad, estimado y categoría — pero comienza sin `planning_week` ni `target_date` | Permite re-planificar desde cero con el contenido original |
| **Smart Pick incluye IN_PROGRESS y PAUSED** | Las tareas `IN_PROGRESS` y `PAUSED` siempre son candidatas en Smart Pick, independientemente de su fecha objetivo | Garantiza que el trabajo en curso siempre sea accesible |
| **Persistencia de tiempo de enfoque** | `focus_elapsed_seconds` se actualiza en BD al pausar (manual o auto); se carga en Redis al iniciar sesión; se resetea a 0 al finalizar (`stop`) | El cronómetro retoma desde el tiempo real acumulado |
| **Heartbeat condicional** | El frontend solo envía heartbeat STOMP si `document.hasFocus() && idleMs < 60s` — trabajar en otra app no bloquea el heartbeat | El inactivity tracker mide inactividad real en MindFlow, no ausencia del escritorio |
| **Auto-pause persiste en BD** | Al auto-pausar por inactividad, el backend actualiza `task.status = PAUSED` y `task.focus_elapsed_seconds` en la misma transacción | Consistencia entre Redis y PostgreSQL |

---

## 6. Roadmap de Evolución (Post-MVP)

Una vez consolidada la estabilidad del core técnico en **Java 17** y la interfaz en **Next.js**, el proyecto **MindFlow** evolucionará a través de fases incrementales. Esta hoja de ruta asegura que el producto pase de ser una herramienta de registro a un **Asistente Proactivo de Productividad**.

### Fase 1: Inteligencia de Datos y Patrones, Ecosistema de Gamificación y Engagement (Meses 4-6)

- **Algoritmo de Predicción de Enfoque:** Implementación de un microservicio analítico que identifique en qué ventanas horarias el usuario completa tareas de "Alta Carga Cognitiva" con mayor velocidad.
- **Redistribución Sugerida:** El sistema detectará si el usuario ha sobreplanificado un día específico y sugerirá mover tareas de baja prioridad a días con menor carga proyectada.
- **Análisis de Diferimiento:** Identificar automáticamente qué categorías o tipos de tarea el usuario tiende a diferir más, sugiriendo ajustes en su planificación semanal.
- **Integración de Notificaciones Inteligentes:** Alertas no intrusivas basadas en el contexto (ej. *"Has estado en tareas administrativas 2 horas, ¿quieres pasar a un 'No Negociable' creativo?"*).
- **Sistema de "Rachas de Flow":** Recompensas visuales por completar los "3 No Negociables" de forma consecutiva durante la semana.
- **Logros por Consistencia:** Desbloqueo de temas visuales y reportes avanzados de productividad histórica al mantener niveles de cumplimiento superiores al 80%.
- **Modo Zen Avanzado:** Integración con APIs de música ambiental o bloqueadores de sitios web (vía extensión de navegador) sincronizados con el **Focus-Timer**.

### Fase 2: Integración de Biofeedback y Salud Mental (Meses 7-9)

- **Correlación de Bienestar:** Opción de conectar wearables (Apple Health, Garmin) para cruzar datos de frecuencia cardíaca o calidad de sueño con la eficiencia en las tareas.
- **Detección de Fatiga Digital:** Si los tiempos de resolución de tareas simples comienzan a aumentar drásticamente, el sistema sugerirá un "Break Obligatorio" para prevenir el *burnout*.
- **MindFlow para Equipos (B2B):** Adaptación de la arquitectura para permitir "Dashboards de Salud de Equipo", donde los líderes de proyecto puedan ver la carga cognitiva agregada del grupo sin invadir la privacidad individual.

---

## Conclusión de la Propuesta

**MindFlow** representa la intersección entre la **Arquitectura de Software robusta** y la **Psicología del Comportamiento**. Al utilizar un stack moderno y escalable, garantizamos un producto que no solo ayuda a organizar tareas, sino que educa al usuario para recuperar su capacidad de enfoque en un mundo hiper-distraído.

La incorporación del mecanismo de **diferimiento con trazabilidad** en v1.3 y el **Modo Enfoque completo** en v1.4 cierran el ciclo completo de vida de una tarea: desde la captura sin fricción, pasando por la planificación semanal y la ejecución con enfoque asistido, hasta la gestión honesta de lo no concluido — sin penalización, con aprendizaje. El **Smart Pick** y el **Smart-Nudge** convierten a MindFlow en un acompañante activo que no solo registra, sino que guía al usuario hacia el trabajo más relevante y lo rescata de la distracción de forma no intrusiva.

---

## Historial de Revisiones

| Versión | Fecha | Autor | Cambios |
|---------|-------|-------|---------|
| 1.0 | Marzo 2026 | José Luis Negrete | Versión inicial — visión, alcance MVP, arquitectura y roadmap post-MVP |
| 1.2 | Marzo 2026 | José Luis Negrete | Conversión a formato Markdown desde PDF original |
| 1.3 | Abril 2026 | José Luis Negrete | Agregado estado `DEFERRED` y mecanismo de tareas rezagadas (§2.1, §2.5, §3.6); nueva sección §5 Reglas de Negocio; actualización stack frontend (Zustand, TanStack Query, dnd-kit); regla de días pasados y botón "Hoy" en §2.2; diagrama arquitectura actualizado con flujos clave |
| 1.4 | Abril 2026 | José Luis Negrete | S13 — Modo Enfoque + Focus Timer + Smart Pick (US-07): Smart Pick con barra de capacidad (§2.3); Focus Timer con Web Worker, persistencia `focus_elapsed_seconds`, auto-pause, Smart-Nudge, notificaciones OS, título de pestaña, abandon vs. stop (§2.3); Flyway V4, Redis FocusSession con `accumulatedSeconds` (§4.3); stack frontend @stomp/stompjs + sockjs-client + Web Worker (§4.2); flujo Focus Timer actualizado (§4.5); reglas de negocio nuevas: PAUSED→COMPLETED, Smart Pick candidatos, heartbeat condicional, auto-pause transaccional (§5); conclusión actualizada |

---

*MindFlow — Propuesta de Proyecto v1.3*  
*Autor: José Luis Negrete · Abril 2026*