# MindFlow — Propuesta de Proyecto
## Versión 1.5

**Proyecto:** MindFlow — Sistema de Soporte Cognitivo  
**Documento:** Propuesta de Proyecto  
**Versión:** 1.5  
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

El alcance de este MVP se fundamenta en la **'Fricción Cero'** para la captura de información, permitiendo que cualquier entrada sea persistida instantáneamente bajo el estado **'RAW'** sin requerir metadatos obligatorios. El ecosistema integra de forma nativa el **Motor de Gamificación** (XP, niveles, rachas y penalizaciones) y el sistema de recuperación de enfoque **'Smart-Nudge'** configurado a los **10 minutos** de inactividad. Esta combinación garantiza no solo el registro de tareas, sino una retención del usuario superior al transformar la productividad en un proceso lúdico y cognitivamente ligero.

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

- **Contenedor Semanal:** Visualización de 7 columnas (lun–dom) con las tareas comprometidas para la semana en curso. Cada columna muestra el contador de No Negociables del día y la capacidad disponible en horas y minutos (tiempo total del día menos minutos ya planificados, redondeados con `Math.round`).
- **Los "3 No Negociables":** Funcionalidad para marcar un máximo de tres tareas diarias como críticas. El sistema resalta estas tareas sobre las demás para evitar la parálisis por exceso de opciones.
- **Regla de días pasados:** No es posible asignar tareas a días anteriores al día actual, ni mediante drag & drop ni desde el selector de día — garantizando integridad en la planificación.
- **Navegación temporal:** El usuario puede navegar entre semanas pasadas y futuras. Un botón "Hoy" aparece automáticamente al alejarse de la semana actual para regresar con un clic.
- **Categorización Simple:** Agrupación de tareas por etiquetas de contexto con código de color. Las 8 categorías del sistema se cargan desde `GET /api/v1/categories` (seed en BD, sin vínculo a usuario) y se muestran como chips coloreados en el panel de edición de tarea.

### 2.3 Ejecución y Enfoque (Anti-dispersión)

- **Smart Pick ("¿Qué hacer ahora?"):** Panel de sugerencias inteligentes que propone las tareas candidatas para el día basadas en la capacidad disponible. El ordenamiento garantiza: (1) tareas asignadas a hoy en estado `PENDING`, (2) tareas `IN_PROGRESS` o `PAUSED`, (3) tareas sin fecha objetivo del Inbox, (4) resto. Dentro de cada grupo, el orden secundario es: No Negociable → prioridad → fecha de creación. Muestra la barra de capacidad diaria (minutos planificados vs. disponibles).

- **Asignación automática al tomar una tarea del Inbox:** Si el usuario selecciona desde Smart Pick una tarea sin `targetDate`, el sistema la asigna automáticamente al día actual:
  - Tareas en estado `RAW` → `POST /planning/tasks/{id}/week`
  - Tareas en estado `PENDING` sin fecha → `PUT /tasks/{id}` con `targetDate = hoy`
  - Si la asignación falla, Smart Pick muestra un banner de error y no inicia el Focus Timer.

- **Focus Timer:** Cronómetro integrado con persistencia de sesión. Al activar el Modo Enfoque desde Smart Pick:
  - La tarea pasa automáticamente a `IN_PROGRESS`.
  - El cronómetro arranca desde el tiempo ya acumulado en sesiones anteriores (campo `focus_elapsed_seconds` en BD), no desde cero.
  - El timer corre en un **Web Worker** independiente del hilo principal — no se ve afectado por el throttling del navegador cuando la pestaña queda en background.
  - El **título de la pestaña** muestra `⏱ MM:SS — MindFlow` mientras el cronómetro corre, y `⏸ Pausado — MindFlow` cuando está pausado.
  - Al cerrar la pestaña o el navegador con una sesión activa, se envía una solicitud de pausa automática con `fetch keepalive` para garantizar la persistencia aunque la página se esté descargando.

- **Persistencia del tiempo acumulado:** Cada vez que se pausa (manual o automáticamente), el tiempo transcurrido se persiste en la columna `focus_elapsed_seconds` de la tarea. Al reabrir el Modo Enfoque sobre la misma tarea, el cronómetro retoma desde ese punto.

- **Registro de Carga Cognitiva:** Al finalizar una tarea, el sistema solicita valoraciones rápidas (1–5) de carga cognitiva y satisfacción (con etiquetas extremas **Fácil / Difícil** en la escala cognitiva), más una nota opcional de interrupciones. Estos datos se registran en `task_logs` para analytics.

- **Detector de Inactividad (Smart-Nudge):** Monitoreo continuo de actividad del usuario (movimiento de ratón, teclado, clics y touch). Si el timer está activo y no se detecta interacción durante **10 minutos**:
  1. Se envía un **nudge** vía WebSocket STOMP (`/user/queue/focus`) — banner naranja visible en el Modo Enfoque con el mensaje "¿Sigues ahí?".
  2. Si transcurren **2 minutos adicionales** sin respuesta, la sesión se **pausa automáticamente** (auto-pause) — el backend actualiza el estado de la tarea a `PAUSED` y persiste el tiempo acumulado.
  3. En paralelo, si el navegador está en background y el mensaje STOMP no llega, un **polling de respaldo** consulta `GET /focus/session` cada 30 segundos para detectar el cambio de estado.
  4. Adicionalmente, se muestra una **notificación nativa del sistema operativo** (Web Notifications API) cuando el permiso ha sido concedido.

- **Ciclo de vida abandon vs. stop:**
  - `abandon`: Cierra la sesión sin registrar `task_log`; la tarea queda en `PAUSED` con el tiempo acumulado preservado.
  - `stop`: Registra el `task_log` completo con tiempos, carga cognitiva y satisfacción; resetea `focus_elapsed_seconds` a 0; la tarea pasa a `COMPLETED` mediante un PATCH posterior.

- **Sincronización de Inbox tras sesión de enfoque:** Al completar o cerrar una sesión de Focus Timer, el frontend invalida automáticamente la query de Inbox (`/tasks?status=RAW`) para reflejar el cambio de estado de la tarea sin recargar la página.

### 2.4 Reportes y Visualización (Insights)

La sección de **Insights** expone cinco métricas mediante un dashboard analítico en `/analytics`, consumiendo cinco endpoints independientes:

#### KPI Cards — `GET /api/v1/analytics/summary`
Tarjetas de resumen que muestran de un vistazo:

| Campo | Descripción |
|-------|-------------|
| `totalTasksCreated` | Total de tareas creadas por el usuario |
| `totalTasksCompleted` | Total de tareas completadas |
| `completionRate` | Porcentaje: completadas / creadas × 100 |
| `totalFocusMinutes` | Suma de `duration_seconds / 60` de todos los task_logs |
| `currentStreak` | Racha activa en días |
| `currentLevel` | Nivel de gamificación actual |
| `experiencePoints` | XP total acumulado |

#### Intención vs. Realidad — `GET /api/v1/analytics/weekly?date=YYYY-MM-DD`
Gráfico de barras doble (Recharts `BarChart`) con las últimas 4 semanas. Cada semana muestra:
- **Tareas:** Planificadas vs. Completadas
- **Minutos:** Tiempo estimado vs. Tiempo real invertido (con formato `Xh Xm`)

El frontend llama al endpoint en paralelo para las 4 semanas (lunes de cada una) y renderiza ambas series en gráficos separados con tooltips descriptivos personalizados.

#### Calidad de Enfoque — `GET /api/v1/analytics/flow-index` + `GET /api/v1/analytics/sessions`
**Flow Index:** Métrica compuesta que refleja la calidad de las sesiones de enfoque.  
Fórmula: promedio ponderado de `duration_minutes × happiness_score` de las últimas 30 sesiones.

Se presenta como un **cuadrante 2×2** (sin librería de gráficos) que clasifica cada sesión según:
- **Eje X:** Carga cognitiva (umbral = 3: 1–2 = baja, 3–5 = alta)
- **Eje Y:** Bienestar / satisfacción (umbral = 3: 1–2 = bajo, 3–5 = alto)

| Cuadrante | Emoji | Descripción |
|-----------|-------|-------------|
| ⚡ **Flujo** | Alta carga · Alto bienestar | Zona ideal — retador y satisfactorio |
| 😌 **Fácil** | Baja carga · Alto bienestar | Tareas simples y placenteras |
| 😓 **Agotado** | Alta carga · Bajo bienestar | Tareas difíciles con bajo bienestar |
| 😶 **Desconectado** | Baja carga · Bajo bienestar | Sin reto ni motivación |

Cada cuadrante muestra: conteo de sesiones, porcentaje del total, barra de progreso y promedio de minutos por sesión. Sobre el cuadrante se muestran tres KPIs: Flow Index, promedio de sesión y promedio de bienestar.

#### Distribución por Categoría — `GET /api/v1/analytics/categories`
Gráfico de dona (Recharts `PieChart`) con:
- **Label central:** total de tareas + tiempo total de enfoque
- **Lista ordenada** de categorías con barra de progreso proporcional, nombre, porcentaje y tiempo invertido
- **Incluye "Sin categoría"** para tareas completadas sin `categoryId` asignado (slice gris `#94a3b8`)

La query backend agrupa por `category_id` (incluyendo `NULL`) y retorna `name`, `colorCode`, `tasksCompleted` y `totalFocusMinutes`.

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
- El botón **"Retomar"** crea el clon en `RAW` con todos los metadatos originales y marca el original como `DEFERRED`.

**Valor para analytics:**
- El registro `DEFERRED` conserva `planning_week` y `target_date` originales — permite medir la brecha intención vs. realidad semana a semana.
- El campo `parent_task_id` enlaza el clon con su origen — permite trazar cuántas veces fue diferida una tarea.

### 2.6 Motor de Gamificación

El sistema de gamificación convierte la productividad en un proceso lúdico mediante XP, niveles, rachas y penalizaciones. Está implementado como un servicio desacoplado del flujo principal mediante **Spring Application Events** — si el módulo falla, la tarea se marca como completada igualmente.

#### Cálculo de XP al completar una tarea

| Condición | Efecto |
|-----------|--------|
| Completar cualquier tarea | +10 XP base (configurable por categoría en `category_points_config`) |
| Tarea marcada como No Negociable | × 2.0 multiplicador |
| Última sesión con `happiness_score = 5` | × 1.2 multiplicador |

Todos los factores se aplican de forma acumulativa: una tarea No Negociable con satisfacción máxima otorga `10 × 2.0 × 1.2 = 24 XP`.

#### Niveles — 10 en total

Los niveles siguen la fórmula `xp_required = ROUND(100 × nivel^1.5)`:

| Nivel | XP requerido | Etiqueta |
|-------|-------------|----------|
| 1 | 0 | Principiante |
| 2 | 200 | Aprendiz |
| 3 | 520 | Constante |
| 4 | 980 | Enfocado |
| 5 | 1,581 | Concentrado |
| 6 | 2,255 | Disciplinado |
| 7 | 3,055 | Persistente |
| 8 | 3,988 | Avanzado |
| 9 | 5,055 | Experto |
| 10 | 6,708 | Maestro |

Al alcanzar un nuevo nivel, el frontend muestra un **modal de celebración** con animación de confetti (canvas-confetti). Al bajar de nivel, se muestra un **modal de aviso** en tono naranja con mensaje motivacional.

#### Penalizaciones de XP

| Disparador | XP perdido | Condición |
|-----------|------------|-----------|
| Racha rota (`STREAK_RESET`) | −10 XP | Solo si la racha anterior era > 1 día |
| Tarea No Negociable no completada al cierre del día | −20 XP por tarea | Evaluado por el scheduler diario a las 23:55 |

Tras aplicar cualquier penalización, el sistema evalúa si el XP resultante cae por debajo del umbral del nivel actual y, de ser así, ejecuta `checkLevelDown` (mínimo: nivel 1, XP 0).

#### Rachas (Streak)

- Se incrementa (+1 día) al completar cualquier tarea en un día nuevo consecutivo.
- Se reinicia a 1 si el usuario salta al menos un día sin completar ninguna tarea.
- No se incrementa más de una vez por día (tareas múltiples el mismo día no apilan racha).
- El conteo de racha activa es visible en el **header** y en la **XpBar del dashboard**.

#### Resumen de gamificación — `GET /api/v1/gamification/summary`

```
GamificationSummaryResponse {
  level, levelLabel,
  experiencePoints, xpForNextLevel, xpProgress,
  streakCount,
  recentEvents: [{ eventType, pointsEarned, createdAt }]
}
```

La `XpBar` del dashboard muestra nivel, etiqueta, XP actual/siguiente, barra de progreso animada (Framer Motion) y racha activa. Cuando el usuario alcanza el nivel 10 (Maestro), la barra se muestra al 100% fija.

### 2.7 Exclusiones del MVP (Fuera de Alcance Inicial)

Para garantizar una salida a producción ágil, los siguientes puntos **no** forman parte del MVP:

- Integraciones con calendarios externos (Google Calendar/Outlook).
- Sistema de colaboración entre múltiples usuarios o equipos.
- Algoritmos de recomendación basados en Machine Learning (Inteligencia de Capa 3).
- Aplicación móvil nativa (se utilizará un diseño *Responsive Web*).
- Reasignación de tareas entre semanas distintas (cubierto por el mecanismo de diferimiento).
- Logros/badges (estructura en BD preparada, lógica no implementada en MVP).
- Streak freeze (evento `STREAK_FREEZE_USED` reservado para fase posterior).

---

## 3. Propuesta de Valor: El Diferenciador Estratégico

La propuesta de valor de **MindFlow** se aleja de la productividad tradicional basada en el "hacer más" para centrarse en el **"hacer con intención"**. A continuación, se detallan los pilares que hacen de esta aplicación una solución única en el mercado de software de gestión personal.

### 3.1 Reducción Drástica de la Fricción de Entrada

El mayor enemigo de la persona dispersa es el proceso de organización en sí mismo. MindFlow elimina la "parálisis por captura" mediante una arquitectura de **Cerebro Externo**.

- **Valor:** El usuario puede vaciar su mente en segundos sin preocuparse por etiquetas, fechas o prioridades en el momento del registro.

### 3.2 Gestión Basada en la Energía, no solo en el Tiempo

A diferencia de un calendario rígido, MindFlow introduce la variable de **Carga Cognitiva (Esfuerzo Percibido)**.

- **Valor:** Permite al usuario entender que 1 hora de "Análisis Técnico" agota más que 1 hora de "Responder Correos". El sistema ayuda a balancear la semana para evitar el *burnout*.

### 3.3 El Sistema de "No Negociables" (Foco Extremo)

La dispersión suele venir de ver una lista de 20 tareas pendientes al mismo tiempo.

- **Valor:** Al obligar al usuario a elegir un máximo de **3 "No Negociables"** al día, el software actúa como un filtro mental que protege la atención y garantiza que, aunque no se haga todo, se haga lo que realmente importa. El incumplimiento de tareas No Negociables activa una penalización de XP como mecanismo de responsabilidad.

### 3.4 Arquitectura de Acompañamiento (Anti-Abandono)

MindFlow no es un observador pasivo. Gracias a su motor de eventos en **Spring Boot**, el sistema detecta patrones de inactividad cuando un cronómetro está corriendo.

- **Valor:** Actúa como un 'compañero de trabajo' que ofrece un empujón suave a los **10 minutos** de inactividad.

### 3.5 Transparencia de Intención vs. Realidad

A través de sus Dashboards, la aplicación revela la brecha entre lo que el usuario *cree* que puede hacer y lo que *realmente* hace.

- **Valor:** Genera una retroalimentación honesta (data-driven) que educa al usuario para planificar semanas futuras de forma más realista.

### 3.6 Continuidad sin Culpa (Diferimiento con Trazabilidad)

La mayoría de las herramientas de productividad tratan las tareas no completadas como un fracaso silencioso.

- **Valor:** MindFlow preserva el historial de cada tarea diferida mediante un clon enlazado (`parent_task_id`), permitiendo al usuario retomar el trabajo con un solo clic.

### 3.7 Productividad como Juego (Gamificación con Consecuencias)

A diferencia de sistemas de gamificación puramente positivos, MindFlow introduce **penalizaciones controladas** que refuerzan los compromisos del usuario sin generar una experiencia punitiva.

- **Valor:** El usuario no solo gana XP por completar tareas — también pierde XP si rompe su racha o ignora tareas No Negociables al cierre del día. Esto añade significado real a cada compromiso marcado como crítico, transformando la lista de tareas en un contrato personal con consecuencias medibles pero recuperables.

### Resumen de Beneficios Clave

| Problema Común | Solución MindFlow | Resultado para el Usuario |
|----------------|-------------------|--------------------------|
| Olvido de ideas por no anotarlas | Captura en < 3 segundos | Mente despejada y tranquila |
| Agobio por listas interminables | Foco en 3 "No Negociables" | Sensación de logro diario |
| Subestimación del esfuerzo | Métrica de Carga Cognitiva | Planificación realista y sostenible |
| Desvío de la atención | Modo Enfoque y Alertas | Mayor tiempo en estado de "Flow" |
| Tareas no concluidas que se pierden | Diferimiento con clon + "Retomar" | Continuidad sin esfuerzo ni culpa |
| Compromisos incumplidos sin consecuencia | Penalización XP por NN y racha | Responsabilidad real y motivación |
| Desconocimiento del propio rendimiento | Dashboard Analytics + Cuadrante Flow | Autoconocimiento y mejora progresiva |

---

## 4. Arquitectura Técnica y Stack Tecnológico

La arquitectura de **MindFlow** se basa en un ecosistema de alto rendimiento, diseñado para ser *Cloud Native* y altamente reactivo. El stack seleccionado permite un desarrollo ágil y una separación clara entre la lógica de negocio y la capa de presentación.

### 4.1 Backend: El Motor de Ejecución (Java 17 & Spring Boot 3)

Se utilizará **Java 17** como lenguaje base por su estabilidad de largo plazo (LTS). El núcleo se construye sobre **Spring Boot 3.x**.

- **Spring Boot Starters:** *Spring Web* para APIs RESTful y *Spring Data JPA* para la persistencia.
- **Seguridad Robustecida:** **Spring Security** con **JWT** — access token (1h) + refresh token.
- **Programación Asíncrona:** **WebSockets (STOMP)** para el cronómetro y notificaciones de inactividad.
- **Validación de Datos:** *Hibernate Validator* para requisitos mínimos antes de persistencia.
- **Spring Events:** Motor de eventos desacoplado para Gamificación (`TaskCompletedEvent`) vía `@TransactionalEventListener(phase = AFTER_COMMIT)` con `Propagation.REQUIRES_NEW` — garantiza que si la gamificación falla, la tarea queda completada igualmente.
- **`@EnableScheduling`:** Habilitado en la clase principal para el scheduler de penalizaciones diarias (`DailyPenaltyScheduler` — cron `0 55 23 * * *`).

### 4.2 Frontend: Interfaz de Usuario (React & Next.js 14+)

- **App Router:** Estructura de navegación moderna con soporte para Server y Client Components.
- **Zustand + persist:** Estado de autenticación persistido en `localStorage`.
- **TanStack Query:** Caché del servidor, re-fetch automático y **Optimistic UI** en todas las operaciones de escritura. Las mutaciones críticas (asignar tarea desde Smart Pick) usan `mutateAsync` para encadenar operaciones de forma segura con `try/catch`.
- **axios con interceptor JWT:** Renovación automática del access token ante respuestas 401.
- **Tailwind CSS:** Diseño minimalista con soporte nativo para **Modo Oscuro**.
- **dnd-kit:** Drag & drop accesible (PointerSensor + TouchSensor).
- **@stomp/stompjs + sockjs-client:** Cliente WebSocket STOMP para nudges y auto-pauses.
- **Web Worker (inline Blob):** Cronómetro del Focus Timer en worker independiente.
- **Recharts:** Gráficos de Analytics — `BarChart` (Intención vs. Realidad), `PieChart` (Distribución por Categoría). Configurados con `cursor={false}` en todos los tooltips para eliminar el rectángulo de cursor visual.
- **Framer Motion:** Animaciones de la `XpBar` (barra de progreso), `LevelUpModal` y `LevelDownModal`.
- **canvas-confetti:** Celebración visual en el modal de subida de nivel.

### 4.3 Persistencia y Mensajería

- **PostgreSQL:** Motor relacional con **JSONB** para Captura Rápida. Migraciones gestionadas con **Flyway**:
  - `V1` — Schema inicial: `users`, `tasks`, `task_logs`, `categories`, `level_thresholds`, `gamification_events`, `user_achievements`, `category_points_config`.
  - `V2` — Seed de las 8 categorías del sistema con códigos de color.
  - `V3` — Soporte de tareas rezagadas (`DEFERRED` status, índices de overdue).
  - `V4` — Columna `focus_elapsed_seconds INTEGER NOT NULL DEFAULT 0` en `tasks`.
  - `V5` — Amplía el `CHECK` constraint de `gamification_events.event_type` con `LEVEL_DOWN` y `XP_PENALTY`.

- **Redis:** Almacenamiento en memoria para sesiones activas del Focus Timer (`FocusSession`). TTL de 24 horas. Campos clave: `userId`, `taskId`, `status`, `startTime`, `pausedAt`, `totalPausedSeconds`, `accumulatedSeconds`, `lastHeartbeat`, `nudgeSentAt`.

### 4.4 Infraestructura y Despliegue

- **Docker & Docker Compose:** Contenerización para despliegue "Plug & Play".
- **Vercel:** Despliegue optimizado del frontend (Next.js).
- **Railway:** Alojamiento del backend Spring Boot con PostgreSQL gestionado.
- **GitHub Actions:** Pipeline CI/CD — build → test → deploy automático en push a `main`.

### 4.5 Diagrama Lógico de la Solución

```
┌─────────────────────────────────────────────────────────┐
│              [ CAPA DE CLIENTE / FRONTEND ]             │
│   React + Next.js 14 (App Router)                       │
│   Zustand · TanStack Query · dnd-kit                    │
│   Recharts · Framer Motion · canvas-confetti            │
└──────────────────────────┬──────────────────────────────┘
                           │ HTTPS / WSS
┌──────────────────────────▼──────────────────────────────┐
│           [ CAPA DE SEGURIDAD Y RUTA ]                  │
│   Spring Security · JWT Filter                          │
│   Auth Service (register/login/refresh)                 │
└──────┬────────────┬────────────┬────────────┬───────────┘
       │            │            │            │
┌──────▼──┐ ┌──────▼──┐ ┌───────▼───┐ ┌─────▼──────────┐
│  TASK   │ │  FOCUS  │ │ ANALYTICS │ │  GAMIFICATION  │
│ SERVICE │ │  TIMER  │ │  SERVICE  │ │    SERVICE     │
│  CRUD   │ │  (WS)   │ │ Summary   │ │ XP · Niveles   │
│ States  │ │Heartbeat│ │ Weekly    │ │ Rachas · Penal.│
│ Defer   │ │SmartNudge│ │ FlowIndex │ │ LevelUp/Down   │
└─────────┘ └─────────┘ │ Categories│ └────────────────┘
                        └───────────┘         │
       │                                      │ Spring Events
┌──────▼──────────────────────────────────────▼──────────┐
│                [ CAPA DE PERSISTENCIA ]                 │
│   PostgreSQL (tasks · task_logs · users ·               │
│               categories · gamification_events ·        │
│               level_thresholds · category_points_config)│
│   Redis (timer state · active focus sessions)           │
└─────────────────────────────────────────────────────────┘
                              │
             ┌────────────────▼────────────────┐
             │   DailyPenaltyScheduler          │
             │   @Scheduled cron: 0 55 23 * * * │
             │   −20 XP por tarea NN incumplida │
             └─────────────────────────────────┘
```

**Flujos clave:**

1. **Quick-In:** Cliente → `POST /tasks/quick` → tarea persiste en `RAW` en <150ms → Optimistic UI.
2. **Planificación:** Drag & drop → `PUT /planning/tasks/{id}/week` → tarea pasa de `RAW` a `PENDING` con `planning_week` asignado (inmutable desde ese momento).
3. **Smart Pick + Asignación:** Smart Pick muestra candidatas ordenadas (hoy > activas > inbox > resto) → si la tarea no tiene `targetDate`, se asigna a hoy antes de iniciar el timer (`mutateAsync` garantiza el orden).
4. **Focus Timer:** `POST /focus/start` → WebSocket STOMP → heartbeat cada 30s → `POST /focus/stop` registra `task_log` → `PATCH /tasks/{id}/status COMPLETED` → invalida queries de Inbox y Gamificación.
5. **Gamificación:** `TaskCompletedEvent` (AFTER_COMMIT) → `GamificationService` calcula XP → `checkLevelUp` / `checkLevelDown` → persiste evento → frontend detecta cambio de nivel comparando `prevLevel` con `gamification.level` y muestra modal correspondiente.
6. **Penalización nocturna:** `DailyPenaltyScheduler` (23:55) → consulta tareas NN sin completar del día → −20 XP por tarea → `checkLevelDown` → persistencia.
7. **Analytics:** 5 endpoints independientes consumidos en paralelo por TanStack Query → dashboard Insights renderiza KPIs, gráficos semanales, cuadrante de Flow y distribución por categoría.
8. **Diferimiento:** `POST /planning/tasks/{id}/defer` → original pasa a `DEFERRED` → clon creado en `RAW` con `parent_task_id` → clon aparece en Inbox.

---

## 5. Reglas de Negocio Clave

Esta sección documenta las restricciones del dominio que el sistema aplica de forma automática.

| Regla | Descripción | Impacto |
|-------|-------------|---------|
| **Máx. 3 No Negociables/día** | `is_non_negotiable = true` está limitado a 3 por `user_id` + `target_date` | Protege el foco diario del usuario |
| **`planning_week` inmutable** | Una vez asignada, la semana de planificación no puede modificarse | Preserva el análisis de intención vs. realidad |
| **No asignar a días pasados** | Drop y selector de día bloquean fechas anteriores al día actual | Integridad de la planificación |
| **Máquina de estados estricta** | Transiciones: `RAW→PENDING`, `PENDING→IN_PROGRESS`, `PENDING→RAW`, `IN_PROGRESS→PAUSED`, `IN_PROGRESS→COMPLETED`, `PAUSED→IN_PROGRESS`, `PAUSED→COMPLETED`, `*→DEFERRED` | Consistencia del flujo de trabajo |
| **COMPLETED es inmutable** | Una tarea completada no puede cambiar de estado ni modificarse | Integridad del historial |
| **PAUSED → COMPLETED permitida** | Una tarea pausada puede finalizarse directamente sin reanudar | Evita bloqueos tras auto-pause |
| **Diferimiento solo de semanas pasadas** | Solo tareas con `planning_week < lunes actual` | Evita diferir tareas de la semana en curso |
| **Clon hereda metadatos, no planificación** | Copia título, prioridad, estimado y categoría — sin `planning_week` ni `targetDate` | Re-planificación desde cero con contenido original |
| **Smart Pick — orden de candidatas** | Grupo 1: hoy + PENDING · Grupo 2: IN_PROGRESS/PAUSED · Grupo 3: sin fecha (Inbox) · Grupo 4: resto; dentro de cada grupo: NN → prioridad → creación | Tareas más urgentes siempre primero |
| **Asignación automática desde Smart Pick** | Tarea sin `targetDate` se asigna a hoy antes de iniciar Focus Timer; falla bloqueante si el API retorna error | Garantiza consistencia entre Smart Pick y DayColumn |
| **targetDate asignado al completar** | Si una tarea se completa sin `targetDate`, el sistema asigna `targetDate = today` y calcula `planningWeek` | Garantiza que todas las tareas completadas aparezcan en analytics |
| **Cálculo de minutos consistente** | `focus_elapsed_seconds / 60` se redondea con `ROUND()` en PostgreSQL y `Math.round` en el frontend | Elimina discrepancia entre DayColumn y Smart Pick |
| **Persistencia de tiempo de enfoque** | `focus_elapsed_seconds` se actualiza en BD al pausar; se carga en Redis al iniciar; se resetea a 0 al finalizar (`stop`) | Cronómetro retoma desde tiempo real acumulado |
| **Heartbeat condicional** | Solo se envía si `document.hasFocus() && idleMs < 60s` | Inactividad real en MindFlow, no ausencia del escritorio |
| **Auto-pause persiste en BD** | Al auto-pausar, backend actualiza `task.status = PAUSED` y `focus_elapsed_seconds` en la misma transacción | Consistencia Redis ↔ PostgreSQL |
| **Penalización XP — racha rota** | −10 XP si la racha anterior era > 1 día y se rompe | Refuerza el hábito de constancia diaria |
| **Penalización XP — tarea NN incumplida** | −20 XP por tarea NN sin completar al cierre del día (23:55) | Responsabilidad real sobre compromisos críticos |
| **Protección de nivel mínimo** | `checkLevelDown` nunca baja del nivel 1 ni deja el XP en negativo (mínimo 0) | El usuario siempre puede recuperarse |
| **Penalización XP — fórmula** | XP resultante = `max(0, xpActual − xpPerdido)`; después se evalúa `checkLevelDown` | Consistencia entre XP y nivel |
| **Sin categoría en analytics** | Tareas completadas sin `categoryId` se agrupan bajo "Sin categoría" (color `#94a3b8`) | Analytics completo independiente de enriquecimiento |
| **Categorías del sistema** | Las 8 categorías predefinidas pertenecen al sistema (`user_id IS NULL`) y son compartidas entre todos los usuarios | No se requiere gestión por usuario |

---

## 6. Roadmap de Evolución (Post-MVP)

Una vez consolidada la estabilidad del core técnico en **Java 17** y la interfaz en **Next.js**, el proyecto **MindFlow** evolucionará a través de fases incrementales.

### Fase 1: Inteligencia de Datos y Ecosistema de Gamificación Extendido (Meses 4-6)

- **Algoritmo de Predicción de Enfoque:** Microservicio analítico que identifique ventanas horarias de alta productividad cognitiva.
- **Redistribución Sugerida:** Detección de sobreplanificación y sugerencia de redistribución a días con menor carga.
- **Análisis de Diferimiento:** Identificar qué categorías tiende a diferir más el usuario.
- **Integración de Notificaciones Inteligentes:** Alertas contextuales basadas en el estado de la sesión.
- **Sistema de "Rachas de Flow":** Recompensas visuales por completar los 3 No Negociables consecutivamente durante la semana.
- **Logros por Consistencia:** Desbloqueo de temas visuales y reportes avanzados (infraestructura `user_achievements` ya preparada en BD).
- **Streak Freeze:** Consumo del evento `STREAK_FREEZE_USED` para proteger una racha ante ausencia justificada.
- **Modo Zen Avanzado:** Integración con APIs de música ambiental o bloqueadores de sitios web sincronizados con el Focus-Timer.

### Fase 2: Integración de Biofeedback y Salud Mental (Meses 7-9)

- **Correlación de Bienestar:** Conexión con wearables (Apple Health, Garmin) para cruzar datos fisiológicos con eficiencia en tareas.
- **Detección de Fatiga Digital:** Alerta de "Break Obligatorio" si los tiempos de resolución aumentan.
- **MindFlow para Equipos (B2B):** Dashboards de salud de equipo con carga cognitiva agregada.

---

## Conclusión de la Propuesta

**MindFlow** representa la intersección entre la **Arquitectura de Software robusta** y la **Psicología del Comportamiento**. Al utilizar un stack moderno y escalable, garantizamos un producto que no solo ayuda a organizar tareas, sino que educa al usuario para recuperar su capacidad de enfoque en un mundo hiper-distraído.

La incorporación del **mecanismo de diferimiento con trazabilidad** en v1.3, el **Modo Enfoque completo** en v1.4, el **Dashboard de Analytics** y el **Motor de Gamificación con penalizaciones** en v1.5 cierran el ciclo completo de vida de una tarea: desde la captura sin fricción, pasando por la planificación semanal y la ejecución con enfoque asistido, hasta la gestión honesta de lo no concluido — con aprendizaje y responsabilidad.

El **Smart Pick** garantiza que el usuario siempre tenga claro qué hacer a continuación, respetando el trabajo en curso y priorizando los compromisos del día. El **cuadrante de Flow** y los **KPIs de intención vs. realidad** transforman los datos de enfoque en autoconocimiento accionable. Las **penalizaciones de XP** por incumplimiento de No Negociables y racha rota añaden consecuencias reales y recuperables a los compromisos del usuario, haciendo de MindFlow no solo un registrador, sino un **acompañante de productividad con criterio**.

---

## Historial de Revisiones

| Versión | Fecha | Autor | Cambios |
|---------|-------|-------|---------|
| 1.0 | Marzo 2026 | José Luis Negrete | Versión inicial — visión, alcance MVP, arquitectura y roadmap post-MVP |
| 1.2 | Marzo 2026 | José Luis Negrete | Conversión a formato Markdown desde PDF original |
| 1.3 | Abril 2026 | José Luis Negrete | Agregado estado `DEFERRED` y mecanismo de tareas rezagadas (§2.1, §2.5, §3.6); nueva sección §5 Reglas de Negocio; actualización stack frontend (Zustand, TanStack Query, dnd-kit); regla de días pasados y botón "Hoy" en §2.2; diagrama arquitectura actualizado con flujos clave |
| 1.4 | Abril 2026 | José Luis Negrete | S13 — Modo Enfoque + Focus Timer + Smart Pick (US-07): Smart Pick con barra de capacidad (§2.3); Focus Timer con Web Worker, persistencia `focus_elapsed_seconds`, auto-pause, Smart-Nudge, notificaciones OS, título de pestaña, abandon vs. stop (§2.3); Flyway V4, Redis FocusSession con `accumulatedSeconds` (§4.3); stack frontend @stomp/stompjs + sockjs-client + Web Worker (§4.2); flujo Focus Timer actualizado (§4.5); reglas de negocio nuevas: PAUSED→COMPLETED, Smart Pick candidatos, heartbeat condicional, auto-pause transaccional (§5); conclusión actualizada |
| 1.5 | Abril 2026 | José Luis Negrete | S14+S15 — Analytics Dashboard + Gamificación UI + Penalizaciones XP: nuevo §2.4 Analytics con 5 endpoints documentados, cuadrante Flow 2×2, donut Categorías con "Sin categoría"; nuevo §2.6 Motor de Gamificación (XP, 10 niveles, rachas, penalizaciones −10/−20 XP, LevelDownModal, DailyPenaltyScheduler 23:55); Flyway V5 (§4.3); stack frontend Recharts + Framer Motion + canvas-confetti (§4.2); diagrama arquitectura ampliado con GamificationService y Scheduler (§4.5); 9 nuevas reglas de negocio (§5): orden Smart Pick, asignación automática, targetDate en COMPLETED, ROUND consistente, penalizaciones XP, checkLevelDown, sin categoría en analytics; nuevo §3.7 gamificación con consecuencias; conclusión actualizada |

---

*MindFlow — Propuesta de Proyecto v1.5*  
*Autor: José Luis Negrete · Abril 2026*
