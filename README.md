# MindFlow

> *Tu cerebro externo. Captura ideas en segundos, ejecuta lo que importa.*

---

## El problema que todos conocemos

Tienes 20 tareas pendientes, abres tu gestor de tareas y... no sabes por dónde empezar. Cierras la app. No hiciste nada.

El problema no es la falta de disciplina. Es que las herramientas de productividad tradicionales fueron diseñadas para gestionar proyectos, no para gestionar **energía mental**. Te piden fechas, categorías y prioridades antes de dejarte escribir una sola idea. Para cuando terminaste de rellenar campos, ya perdiste el hilo.

**MindFlow nace para cerrar la brecha entre lo que planeamos hacer y lo que realmente logramos.**

---

## Qué es MindFlow

MindFlow es un **Sistema de Soporte Cognitivo** — un cerebro externo adaptativo que entiende que una hora de arquitectura técnica agota más que una hora respondiendo correos, y que el éxito de una semana no se mide por cumplir un horario rígido, sino por haber hecho lo que realmente importaba.

No es otro to-do list. Es una herramienta construida sobre psicología del comportamiento y arquitectura de software moderna, con un único objetivo: **devolverte el estado de Flow**.

---

## Cómo funciona

### 1. Captura en menos de 3 segundos
Abre la app, escribe tu idea y presiona Enter. Sin categorías obligatorias, sin fechas, sin fricción. La tarea queda guardada. Tu mente, despejada.

### 2. Organiza cuando tengas energía
Un panel de Inbox agrupa todo lo capturado. Cuando estés listo, asignas contexto, prioridad, categoría y esfuerzo estimado — en el momento adecuado, no en el momento del impulso.

### 3. Los 3 No Negociables
Cada día puedes marcar hasta **3 tareas críticas** como No Negociables. El sistema las prioriza visualmente. Terminarlas es una victoria completa.

### 4. Planificación semanal con límite de carga
Arrastra tareas del Inbox a cualquier día de la semana. MindFlow aplica un **límite de 8 horas diarias** para que tu plan sea realista. Tareas rezagadas de semanas anteriores aparecen con un panel de recuperación.

### 5. Smart Pick
Cuando estés listo para trabajar, Smart Pick analiza tu capacidad disponible del día y te sugiere la mejor tarea para empezar, considerando prioridad, tiempo estimado y carga acumulada.

### 6. Modo Enfoque
Al iniciar el cronómetro de una tarea, la interfaz se centra en lo que importa. Si te alejas sin interactuar, el sistema pausa la sesión automáticamente. Al terminar registras carga cognitiva y satisfacción en segundos.

### 7. Aprende de tus patrones
Los Insights muestran actividad semanal (intención vs. realidad), distribución por categoría, mapa de calidad de enfoque (carga cognitiva × bienestar) y un panel de tareas incompletas para hacer seguimiento.

### 8. Productividad que se siente como un juego
Cada tarea completada suma XP. Las rachas de días consecutivos se acumulan. Subir o bajar de nivel genera feedback visual inmediato. Las penalizaciones por inactividad mantienen el ritmo honesto.

---

## Para quién es MindFlow

- Desarrolladores que pierden el hilo entre tickets, reuniones e ideas sueltas
- Creativos que tienen decenas de proyectos mentales y ninguno terminado
- Cualquier persona que siente que trabaja mucho pero avanza poco

---

## Stack Tecnológico

| Capa | Tecnología |
|------|-----------|
| Backend | Java 17 + Spring Boot 3.3 |
| Frontend | Next.js 14 + React 18 + Tailwind CSS |
| Base de datos | PostgreSQL 15 |
| Caché / Timer | Redis 7 |
| Autenticación | Spring Security + JWT |
| Migraciones | Flyway |
| Tiempo real | WebSockets (STOMP + SockJS) |
| Estado cliente | Zustand + TanStack Query |
| Drag & Drop | @dnd-kit |
| Gráficas | Recharts |
| Animaciones | Framer Motion |
| i18n | next-intl (ES / EN / FR) |
| Infraestructura | Docker + Docker Compose |

---

## Arquitectura

```
[ Next.js 14 — App Router ]
        ↓  REST + WebSocket
[ Spring Boot 3.3 — API única ]
        ↓
┌──────────┬────────────┬────────────┬────────────┬────────────┐
│   Auth   │   Tasks    │  Planning  │   Focus    │  Gamific.  │
│  (JWT)   │  (CRUD +   │ (Semana +  │ (Timer WS  │  (XP, lvl  │
│          │  estados)  │  NN + 8h)  │  + nudge)  │  streaks)  │
└──────────┴────────────┴────────────┴────────────┴────────────┘
        ↓                                    ↓
[ PostgreSQL 15 ]                       [ Redis 7 ]
```

---

## Funcionalidades implementadas

### Backend

| Módulo | Endpoints principales |
|--------|-----------------------|
| **Auth** | `POST /auth/register`, `POST /auth/login` |
| **Tasks** | CRUD completo, estados (PENDING / IN_PROGRESS / PAUSED / COMPLETED), filtros por semana e inbox |
| **Planning** | Asignación semanal con validación NN (máx. 3/día) y límite de 8 h/día |
| **Focus Timer** | Inicio, pausa, reanudación y cierre de sesión vía WebSocket; auto-pausa por inactividad; registro de carga cognitiva y satisfacción |
| **Overdue Tasks** | Detección de tareas no completadas de semanas anteriores; acción de recuperación (defer) |
| **Categories** | 8 categorías del sistema: Trabajo, Personal, Salud, Aprendizaje, Finanzas, Proyectos, Familia, Ocio |
| **Gamification** | XP por tarea completada, niveles (1–10), rachas, penalizaciones diarias por inactividad |
| **Analytics** | Actividad semanal, distribución por categoría, mapa de flujo cognitivo, tareas incompletas |

**Migraciones Flyway:**
- `V1__initial_schema.sql` — esquema base
- `V2__seed_categories.sql` — 8 categorías del sistema
- `V3__overdue_tasks.sql` — soporte de tareas rezagadas
- `V4__focus_elapsed_seconds.sql` — tiempo real de enfoque
- `V5__gamification_penalties.sql` — tablas de penalizaciones

### Frontend

| Sección | Descripción |
|---------|-------------|
| **Auth** | Login y registro con validaciones, manejo de errores i18n |
| **Dashboard** | Saludo personalizado, Quick Capture, Inbox con drag-and-drop a la semana |
| **Inbox** | Listado de tareas no planificadas, edición inline (prioridad, categoría, tiempo estimado, NN) |
| **Weekly View** | Vista de 7 días, drag-and-drop desde Inbox, validación de límite 8 h y NN |
| **Overdue Tasks** | Panel de tareas rezagadas con acción de diferimiento |
| **Smart Pick** | Sugerencias basadas en capacidad disponible del día, asignación con estimación inline |
| **Focus Timer** | Cronómetro en overlay, estados (activo / pausado), modal de cierre con registro de métricas |
| **Gamification** | XpBar con nivel y racha, modales de subida/bajada de nivel, banner de racha rota |
| **Analytics** | Tarjetas resumen, gráfica semanal, mapa de flujo (scatter), distribución por categoría, tareas incompletas con filtros |
| **Tutorial** | Tour de bienvenida de 7 pasos (React Joyride) al primer inicio de sesión, por usuario |
| **i18n** | Español, Inglés y Francés con selector de idioma en el Header |
| **Dark Mode** | Toggle persistente en el Header |

---

## Arranque local

### Prerequisitos
- Docker Desktop
- Java 17 (Temurin recomendado)
- Node.js 20+

### 1. Clonar y configurar entorno
```bash
git clone https://github.com/Luisnegretej/mindflow.git
cd mindflow
cp .env.example .env
```

### 2. Levantar la base de datos y caché
```bash
docker compose up -d
```

PostgreSQL queda disponible en `localhost:5432` y Redis en `localhost:6379`. El esquema se aplica automáticamente vía Flyway en el primer arranque.

### 3. Arrancar el backend
```bash
cd backend
./mvnw spring-boot:run
```

O desde VSCode: `Cmd+Shift+D` → `MindFlow API — Run` → ▶

Verificar: `GET http://localhost:8080/api/v1/health` → `{ "status": "UP" }`

Documentación interactiva: `http://localhost:8080/swagger-ui.html`

### 4. Arrancar el frontend
```bash
cd frontend
npm install
npm run dev
```

La app queda disponible en `http://localhost:3000`.

---

## Estructura del proyecto

```
mindflow/
├── backend/
│   └── src/main/java/com/negrete/mindflow/
│       ├── config/           ← Security, WebSocket, CORS
│       ├── controller/       ← Auth, Tasks, Planning, Focus, Categories,
│       │                        Gamification, Analytics, Health
│       ├── service/          ← Lógica de negocio + DailyPenaltyScheduler
│       ├── repository/       ← JPA Repositories
│       ├── entity/           ← User, Task, Category, LevelThreshold…
│       └── dto/              ← Request / Response objects
│   └── src/main/resources/
│       ├── application.yml
│       └── db/migration/     ← V1–V5 Flyway scripts
│
├── frontend/
│   ├── app/
│   │   ├── [locale]/         ← Rutas con i18n (dashboard, analytics, auth)
│   │   └── dashboard/        ← Implementación principal del dashboard
│   ├── components/
│   │   ├── analytics/        ← Charts, FlowScatter, SummaryCards, modales
│   │   ├── focus/            ← FocusTimerView, SmartPickPanel, StopFocusModal
│   │   ├── gamification/     ← XpBar, LevelUpModal, LevelDownModal
│   │   ├── inbox/            ← InboxList, InboxCard, QuickInBar, TaskEditPanel
│   │   ├── tutorial/         ← WelcomeTour (React Joyride)
│   │   ├── ui/               ← Header, DarkModeToggle, LocaleSelector,
│   │   │                        PasswordInput, TimeEstimateInput
│   │   └── weekly/           ← WeeklyContainer, DayColumn, WeeklyTaskCard,
│   │                            OverdueTasks
│   ├── hooks/                ← 13 hooks de TanStack Query
│   ├── store/                ← authStore, tutorialStore (Zustand)
│   ├── lib/                  ← types, axios client, date utils
│   └── messages/             ← es.json, en.json, fr.json
│
├── docs/                     ← Manuales de usuario (ES/EN), capturas, scripts
├── docker-compose.yml
└── .env.example
```

---

## Autor

**José Luis Negrete** — [github.com/Luisnegretej](https://github.com/Luisnegretej)

---

*MindFlow v1.2 — Abril 2026*
