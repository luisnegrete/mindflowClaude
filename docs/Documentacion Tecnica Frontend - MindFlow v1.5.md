# Documentación Técnica Frontend — MindFlow v1.5

**Proyecto:** MindFlow — Sistema de Soporte Cognitivo  
**Versión:** 1.5  
**Autor:** José Luis Negrete  
**Fecha:** Abril 2026  
**Stack:** Next.js 14 (App Router) · TypeScript · Tailwind CSS · TanStack Query · Zustand · dnd-kit · axios · js-cookie · @stomp/stompjs · sockjs-client · Recharts · Framer Motion · react-joyride  
**Sprints cubiertos:** S9 (setup), S10 (Quick-In + Inbox), S11 (Contenedor Semanal + Tareas Rezagadas), S12 (Enriquecimiento de Tarea), S13 (Modo Enfoque + Smart Pick), S14 (Analytics Dashboard), S15 (Gamification UI + Penalizaciones XP), S16 (i18n + Tutorial Bienvenida)

---

## Historial de Revisiones

> **Cambios respecto a v1.4 (fix/qa-api-adjustments):** `CategoryChart` — `wrapperStyle={{ zIndex: 50 }}` en `<Tooltip>` para evitar solapamiento del tooltip del donut con otros elementos; `useFocusTimer` — texto del nudge de inactividad ajustado a "Sigues ahí, llevas un tiempo sin actividad."; `dates.ts` — `formatMinutes` usa `parseFloat(n.toFixed(2))` para evitar imprecisiones de punto flotante en minutos y horas residuales.

| Versión | Fecha | Autor | Cambios |
|---------|-------|-------|---------|
| 1.5 | Abril 2026 | José Luis Negrete | fix: Tooltip z-index en `CategoryChart`, texto nudge en `useFocusTimer`, precisión flotante en `formatMinutes` (dates.ts) |
| 1.0 | Abril 2026 | José Luis Negrete | Versión inicial: S9–S11 (setup, Quick-In, Inbox, Contenedor Semanal, Tareas Rezagadas) |
| 1.1 | Abril 2026 | José Luis Negrete | S12: Enriquecimiento de Tarea — TaskEditPanel, validación NN, dropdown categorías, tipos TaskUpdateRequest/CategoryResponse |
| 1.2 | Abril 2026 | José Luis Negrete | S13: Modo Enfoque — SmartPickPanel, FocusTimerView, StopFocusModal, useFocusTimer (Web Worker, STOMP, heartbeat, polling), useSmartPick; tipos FocusSessionResponse, StopFocusRequest, NudgeMessage |
| 1.4 | Abril 2026 | José Luis Negrete | fix post-S17: WebSocket routing via rewrite Next.js (/ws), exclusión /ws del matcher next-intl; useFocusTimer — mousemove eliminado de activity listeners, wsBase simplificado a /ws relativo, Notification.requestPermission movido a start(), dismissNudge envía heartbeat REST; WelcomeTour guard isAuthenticated; DayColumn opacity 60→80%; WeeklyTaskCard tooltip via createPortal. |
| 1.3 | Abril 2026 | José Luis Negrete | S14: página Analytics (/analytics), 5 hooks (useProductivitySummary, useWeeklyIntention, useFlowIndex, useCategoryAnalytics, useSessionScatter), componentes FlowScatter (cuadrante 2×2 Recharts) y CategoryChart (donut + lista categorías); link Analytics en Header. S15: LevelDownModal, streakBroken banner en dashboard, tipos GamificationRecentEvent actualizados (LEVEL_DOWN/XP_PENALTY); correcciones UX (outline SVG, labels cognitivos, Math.round). |

---

## Tabla de Contenidos

1. [Visión General](#1-visión-general)
2. [Stack Tecnológico](#2-stack-tecnológico)
3. [Estructura del Proyecto](#3-estructura-del-proyecto)
4. [Capa de Configuración Global](#4-capa-de-configuración-global)
5. [Autenticación y Sesión](#5-autenticación-y-sesión)
6. [Capa de Tipos — `lib/types.ts`](#6-capa-de-tipos--libtypests)
7. [Utilidades de Fecha — `lib/dates.ts`](#7-utilidades-de-fecha--libdatests)
8. [Cliente HTTP — `lib/axios.ts`](#8-cliente-http--libaxiosts)
9. [Estado Global — `store/authStore.ts`](#9-estado-global--storeauthstorets)
10. [Rutas y Páginas](#10-rutas-y-páginas)
11. [Componentes UI Globales](#11-componentes-ui-globales)
12. [Módulo Inbox](#12-módulo-inbox)
13. [Módulo Semanal](#13-módulo-semanal)
14. [Módulo Tareas Rezagadas](#14-módulo-tareas-rezagadas)
15. [Módulo Enriquecimiento de Tarea — S12](#15-módulo-enriquecimiento-de-tarea--s12)
16. [Módulo Focus Timer — S13](#16-módulo-focus-timer--s13)
17. [Hooks de Datos](#17-hooks-de-datos)
18. [Drag and Drop — Arquitectura](#18-drag-and-drop--arquitectura)
19. [Reglas de Negocio en Frontend](#19-reglas-de-negocio-en-frontend)
20. [Patrones de TanStack Query](#20-patrones-de-tanstack-query)
21. [Decisiones de Diseño](#21-decisiones-de-diseño)
22. [Módulo Analytics — S14](#22-módulo-analytics--s14)
23. [Módulo Gamification UI — S15](#23-módulo-gamification-ui--s15)

---

## 1. Visión General

El frontend de MindFlow es una Single Page Application construida con Next.js 14 App Router. Todos los sprints de la Fase 3 siguen la estrategia **AI-First**: los componentes React se generan asistidos por IA utilizando los contratos de la API (Swagger) como fuente de verdad.

### Principios aplicados

| Principio | Implementación |
|-----------|---------------|
| **Fricción Cero** | Quick-In captura con un solo campo, autofocus al abrir la página |
| **Optimistic UI** | Todas las mutaciones muestran el resultado antes de la respuesta del servidor |
| **Rollback ante error** | Cada mutación restaura el estado previo si el servidor falla |
| **Inmutabilidad de `planning_week`** | El frontend refleja la regla de negocio bloqueando drop en días pasados y eliminando esas opciones del selector |
| **Dark mode first** | Tailwind con `darkMode: 'class'` — el tema se persiste en localStorage |

---

## 2. Stack Tecnológico

| Librería | Versión | Rol |
|----------|---------|-----|
| Next.js | 14+ | Framework React con App Router, SSR selectivo, middleware |
| TypeScript | 5+ | Tipado estático en toda la aplicación |
| Tailwind CSS | 3+ | Utility-first CSS, dark mode via clase |
| TanStack Query | 5+ | Server state: fetching, caching, invalidación, Optimistic UI |
| Zustand | 4+ | Client state: sesión del usuario, persistido en localStorage |
| dnd-kit | 6+ | Drag & Drop accesible, soporte touch y pointer |
| axios | 1+ | Cliente HTTP con interceptores para JWT y refresh automático |
| js-cookie | 3+ | Gestión de cookies JWT en el cliente |
| @stomp/stompjs | 7+ | Cliente STOMP para WebSocket — recibe nudges del backend (S13) |
| sockjs-client | 1+ | Fallback de transporte cuando WebSocket nativo no está disponible (S13) |
| Recharts | (S14) | Gráficos de analytics — ScatterChart (FlowScatter), PieChart donut (CategoryChart) |
| Framer Motion | (S15) | Animaciones de gamificación — spring animations en modales de nivel |

---

## 3. Estructura del Proyecto

```
frontend/
│
├── app/                              ← Next.js App Router
│   ├── layout.tsx                    ← RootLayout: fuentes, Providers, dark mode
│   ├── page.tsx                      ← Ruta raíz → redirect a /dashboard
│   ├── globals.css                   ← Estilos globales + variables Tailwind
│   ├── providers.tsx                 ← QueryClientProvider + CrossTabLogoutListener
│   ├── (auth)/
│   │   ├── login/page.tsx            ← Página de login
│   │   └── register/page.tsx         ← Página de registro
│   ├── dashboard/
│   │   └── page.tsx                  ← Dashboard principal (DndContext raíz)
│   └── analytics/
│       └── page.tsx                  ← S14: Página de Analytics (5 secciones)
│
├── components/
│   ├── ui/                           ← Componentes genéricos reutilizables
│   │   ├── Header.tsx                ← Barra superior: usuario, XP, logout, dark mode, link Analytics (S14)
│   │   ├── DarkModeToggle.tsx        ← Toggle light/dark
│   │   └── PasswordInput.tsx         ← Input con show/hide password
│   ├── inbox/                        ← Módulo de captura rápida y edición
│   │   ├── QuickInBar.tsx            ← Input Quick-In con autofocus
│   │   ├── InboxList.tsx             ← Lista de tareas RAW
│   │   ├── InboxCard.tsx             ← Tarjeta individual: drag, swipe, planificar, editar, eliminar
│   │   └── TaskEditPanel.tsx         ← Panel flotante de edición (S12): título, desc, prioridad, categoría, minutos, NN
│   ├── weekly/                       ← Módulo semanal
│   │   ├── WeeklyContainer.tsx       ← Contenedor: navegación ←/→, botón Hoy, 7 columnas
│   │   ├── DayColumn.tsx             ← Columna de un día: droppable, regla días pasados, nnCount + minutos estimados
│   │   ├── WeeklyTaskCard.tsx        ← Tarjeta en semana: handle separado, click título → edición flotante
│   │   └── OverdueTasks.tsx          ← Sección ámbar de tareas rezagadas
│   ├── focus/                        ← Módulo de ejecución y enfoque (S13)
│   │   ├── SmartPickPanel.tsx        ← Lista de sugerencias del día con barra de capacidad
│   │   ├── FocusTimerView.tsx        ← Modal del timer: cronómetro, controles, nudge banner
│   │   └── StopFocusModal.tsx        ← Modal de cierre: cognitiveLoad, happinessScore, interruptionNote
│   ├── analytics/                    ← S14: Módulo de gráficas de Analytics
│   │   ├── FlowScatter.tsx           ← Recharts ScatterChart: cuadrante 2×2 (cognitiveLoad × happinessScore)
│   │   └── CategoryChart.tsx         ← Recharts PieChart donut + lista de categorías con barras
│   └── gamification/                 ← S15: Módulo de gamificación UI
│       └── LevelDownModal.tsx        ← Modal naranja de bajada de nivel (spring animation)
│
├── hooks/                            ← React hooks de datos (TanStack Query)
│   ├── useInbox.ts                   ← Query: tareas RAW
│   ├── useQuickCreate.ts             ← Mutation: crear tarea rápida (Optimistic UI)
│   ├── useDeleteTask.ts              ← Mutation: eliminar tarea (Optimistic UI)
│   ├── useAssignToWeek.ts            ← Mutation: asignar tarea a semana/día (Optimistic UI)
│   ├── useWeeklyContainer.ts         ← Query: contenedor semanal por fecha
│   ├── useDeferTask.ts               ← Mutation: diferir tarea rezagada (Optimistic UI)
│   ├── useOverdueTasks.ts            ← Query: tareas rezagadas de semanas anteriores
│   ├── useUpdateTask.ts              ← Mutation: actualizar campos de tarea (S12, Optimistic UI)
│   ├── useCategories.ts              ← Query: lista de categorías del sistema (S12, staleTime: Infinity)
│   ├── useFocusTimer.ts              ← Hook maestro del Focus Timer: sesión, cronómetro, STOMP, polling (S13)
│   ├── useSmartPick.ts               ← Query: sugerencias Smart Pick del día (S13)
│   ├── useProductivitySummary.ts     ← S14: Query GET /analytics/summary → ProductivitySummaryResponse
│   ├── useWeeklyIntention.ts         ← S14: Query GET /analytics/weekly?date=<monday> → WeeklyIntentionResponse
│   ├── useFlowIndex.ts               ← S14: Query GET /analytics/flow-index → FlowIndexResponse
│   ├── useCategoryAnalytics.ts       ← S14: Query GET /analytics/categories → CategoryAnalyticsResponse[]
│   └── useSessionScatter.ts          ← S14: Query GET /analytics/sessions → SessionDataPoint[]
│
├── lib/
│   ├── types.ts                      ← Tipos TypeScript: DTOs, enums
│   ├── dates.ts                      ← Utilidades de fecha (local, no UTC)
│   └── axios.ts                      ← apiClient, interceptores JWT, saveSession, clearSession
│
├── store/
│   └── authStore.ts                  ← Zustand store con persist: user, isAuthenticated
│
├── middleware.ts                     ← Next.js middleware: protección de rutas por cookie
├── tailwind.config.ts                ← darkMode: 'class', fuentes personalizadas
└── global.d.ts                       ← Declaraciones globales de módulos
```

---

## 4. Capa de Configuración Global

### `app/layout.tsx` — RootLayout
Layout raíz de la aplicación.

- **Fuentes:** Geist Sans + Geist Mono (local, con `localFont`)
- **Dark mode:** `<html lang="es" suppressHydrationWarning>` — `suppressHydrationWarning` evita el mismatch de hidratación cuando Tailwind aplica la clase `dark` del localStorage antes que React renderiza
- **Body:** `bg-white dark:bg-gray-950 text-gray-900 dark:text-gray-100 antialiased`
- **Providers:** todos los hijos reciben `QueryClientProvider` via `<Providers>`

---

### `app/providers.tsx` — Providers + CrossTabLogoutListener

**`Providers`:**
- Instancia `QueryClient` con `useState` para que no se comparta entre renders de servidor
- `defaultOptions.queries`: `staleTime: 60_000` (60s), `retry: 1`
- Envuelve los children en `<QueryClientProvider>`
- Renderiza `<CrossTabLogoutListener>` dentro del provider (necesita acceso al router)

**`CrossTabLogoutListener`:**
- Escucha el evento `storage` del navegador
- Cuando Zustand elimina la clave `mindflow-auth` del localStorage (logout), el evento `storage` se dispara en **otras pestañas**
- Si `e.key === 'mindflow-auth' && e.newValue === null` → ejecuta `logout()` + redirige a `/login`
- Garantiza que el logout en una pestaña cierre la sesión en todas las demás

---

### `tailwind.config.ts`
- `darkMode: 'class'` — el dark mode se activa añadiendo la clase `dark` al `<html>`
- Fuentes configuradas como variables CSS `--font-geist-sans` y `--font-geist-mono`

---

### `next.config.mjs` — Rewrites y configuración Next.js

```javascript
async rewrites() {
  return [
    { source: '/api/v1/:path*', destination: 'http://localhost:8080/api/v1/:path*' },
    { source: '/ws/:path*',     destination: 'http://localhost:8080/ws/:path*' },  // v1.4
  ];
}
```

- El rewrite `/api/v1/:path*` proxea todas las llamadas REST al backend; `apiClient` usa rutas relativas (`/api/v1/...`) que Next.js redirige al puerto 8080
- El rewrite `/ws/:path*` *(v1.4)* proxea las peticiones SockJS al endpoint WebSocket del backend — permite que `useFocusTimer` use la URL relativa `/ws` sin hard-codear el host del backend. Soluciona el error `GET /es/ws/info 404` causado por next-intl añadiendo prefijo de locale a rutas WebSocket no excluidas del matcher

---

### `middleware.ts` — Protección de rutas

```typescript
const PUBLIC_PATHS = ['/login', '/register'];

// Usuario autenticado en ruta pública → /dashboard
// Usuario no autenticado en ruta protegida → /login
// La cookie se llama 'mindflow_access'
```

- Se ejecuta en el **Edge Runtime** de Next.js antes de servir cada página
- Lee la cookie `mindflow_access` directamente (sin acceso al localStorage del cliente)
- El matcher excluye assets estáticos (`_next/static`, `_next/image`, `favicon.ico`), rutas con extensión (`.*\\..*`), rutas `api` y rutas `ws` *(v1.4 — evita que next-intl añada prefijo de locale a las peticiones SockJS)*
- Este middleware es la primera línea de defensa contra acceso no autorizado; el axios interceptor es la segunda

---

## 5. Autenticación y Sesión

El sistema de autenticación combina tres capas:

```
Cookie JWT ←→ axios (request interceptor)
     ↑
  js-cookie (saveSession / clearSession)
     ↑
Zustand store (isAuthenticated, user data)
     ↑
Next.js middleware (protección SSR)
```

### Flujo de login
```
1. Usuario envía email/password
2. POST /auth/login → AuthResponse { accessToken, refreshToken, ... }
3. saveSession(accessToken, refreshToken)
   → Cookies.set('mindflow_access', accessToken, { sameSite: 'strict', path: '/' })
   → Cookies.set('mindflow_refresh', refreshToken, { sameSite: 'strict', path: '/' })
4. useAuthStore.login(data)
   → Zustand persiste { user, isAuthenticated: true } en localStorage 'mindflow-auth'
5. Router.push('/dashboard')
```

### Flujo de refresh automático (axios interceptor)
```
Request → 401 response
  → Si NOT _retry AND NOT auth endpoint:
      _retry = true
      Cookies.get('mindflow_refresh') → POST /auth/refresh
      → Actualiza cookie 'mindflow_access' con nuevo token
      → Reintenta request original con nuevo token
  → Si falla el refresh o no hay refresh token:
      clearSession() + window.location.href = '/login'
```

**Exclusión de endpoints de auth:** `AUTH_URLS = ['/auth/login', '/auth/register', '/auth/refresh']` — sus 401 son errores de credenciales legítimos, no deben disparar refresh.

### `COOKIE_OPTS`
```typescript
const COOKIE_OPTS: Cookies.CookieAttributes = { sameSite: 'strict', path: '/' };
```
La misma constante se usa en `set` y `remove` para garantizar que la cookie se elimine correctamente (mismo path/scope).

---

## 6. Capa de Tipos — `lib/types.ts`

Define todos los contratos de datos entre frontend y backend.

### Auth

```typescript
interface RegisterRequest { username: string; email: string; password: string; }
interface LoginRequest    { email: string; password: string; }
interface AuthResponse    { accessToken, refreshToken, tokenType, username, email, level, experiencePoints }
interface RefreshRequest  { refreshToken: string; }
```

### Tasks

```typescript
type TaskStatus = 'RAW' | 'PENDING' | 'IN_PROGRESS' | 'PAUSED' | 'COMPLETED' | 'DEFERRED';
type Priority   = 'LOW' | 'MEDIUM' | 'HIGH';

interface TaskResponse {
  taskId: number;
  title: string;
  description: string | null;
  status: TaskStatus;
  priority: Priority | null;
  isNonNegotiable: boolean;
  estimatedMinutes: number;
  targetDate: string | null;        // YYYY-MM-DD local
  categoryId: number | null;
  rawData: Record<string, unknown> | null;
  createdAt: string;                // ISO 8601
  completedAt: string | null;
  parentTaskId: number | null;      // FK a tarea original al diferir
  focusElapsedSeconds: number;      // S13: tiempo acumulado de enfoque (para cargar cronómetro)
}

interface QuickTaskRequest { title: string; rawData?: Record<string, unknown>; }

// S12 — Enriquecimiento de Tarea
interface TaskUpdateRequest {
  title: string;                        // obligatorio (backend @NotBlank)
  description?: string | null;
  priority?: Priority | null;
  isNonNegotiable?: boolean;
  estimatedMinutes?: number | null;
  categoryId?: number | null;
  targetDate?: string | null;           // se preserva siempre del task original
  rawData?: Record<string, unknown> | null; // se preserva siempre del task original
}
```

### Planning

```typescript
interface WeekAssignRequest {
  weekDate: string;     // lunes de la semana (YYYY-MM-DD)
  targetDate?: string;  // día específico (opcional)
}

interface WeeklyContainerResponse {
  weekStart: string;
  weekEnd: string;
  totalTasks: number;
  totalEstimatedMinutes: number;
  nonNegotiableCount: number;
  tasks: TaskResponse[];
}
```

### Categories (S12)

```typescript
interface CategoryResponse {
  categoryId: number;
  name: string;
  colorCode: string;  // hex, e.g. "#3B82F6"
}
```

### Focus (S13)

```typescript
// Estado de la sesión de enfoque en Redis, devuelto por GET /focus/session
interface FocusSessionResponse {
  taskId: number;
  status: 'ACTIVE' | 'PAUSED' | 'COMPLETED';
  elapsedSeconds: number;       // incluye accumulatedSeconds del backend
  totalPausedSeconds: number;
}

// Payload del modal de cierre de tarea
interface StopFocusRequest {
  cognitiveLoad: number;        // 1–5
  happinessScore: number;       // 1–5
  interruptionNote?: string;
}

// Mensaje recibido vía WebSocket STOMP en /user/queue/focus
interface NudgeMessage {
  type: 'NUDGE' | 'AUTO_PAUSE';
  message: string;
  elapsedSeconds: number;
}
```

### Analytics (S14)

```typescript
// GET /analytics/flow-index
export interface FlowIndexResponse {
  flowIndex: number;
  avgFocusMinutes: number;
  avgHappinessScore: number;
  totalSessionsAnalyzed: number;
}

// GET /analytics/categories
export interface CategoryAnalyticsResponse {
  categoryId: number | null;
  name: string;
  colorCode: string;
  tasksCompleted: number;
  totalFocusMinutes: number;
}

// GET /analytics/sessions — punto individual en el cuadrante de Flow
export interface SessionDataPoint {
  focusMinutes: number;
  cognitiveLoad: number;
  happinessScore: number;
}
```

> `ProductivitySummaryResponse` y `WeeklyIntentionResponse` se definen en sus respectivos hooks; sus estructuras exactas las dicta el backend.

### Gamification (S15)

```typescript
export interface GamificationRecentEvent {
  eventType:
    | 'TASK_COMPLETED'
    | 'LEVEL_UP'
    | 'LEVEL_DOWN'
    | 'STREAK_INCREMENT'
    | 'STREAK_RESET'
    | 'XP_PENALTY'
    | 'STREAK_FREEZE_USED'
    | 'BADGE_UNLOCKED';
  pointsEarned: number;
  createdAt: string;
}
```

### Errores API

```typescript
interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
}
```

---

## 7. Utilidades de Fecha — `lib/dates.ts`

> **Regla crítica:** todas las fechas se calculan con partes locales (`getFullYear`, `getMonth`, `getDate`) — **nunca** con `toISOString()` que devuelve UTC y puede desfasar un día en zonas horarias con offset negativo.

| Función | Descripción |
|---------|-------------|
| `getMondayOf(date)` | Retorna el lunes de la semana de `date`. Maneja el caso especial del domingo (getDay = 0). |
| `toISODate(date)` | Formatea `Date` como `YYYY-MM-DD` usando partes locales. |
| `addDays(date, n)` | Suma `n` días a `date`. Usado para navegación de semana y generación de columnas. |
| `getWeekDays(monday)` | Genera array de 7 `Date` a partir del lunes. |
| `formatDayLabel(date)` | Formatea como `"lun 7"` (es-MX, weekday short + día). |
| `isToday(date)` | Compara día/mes/año con `new Date()`. Usado para resaltar la columna de hoy. |
| `isPast(date)` | Retorna `true` si `date < hoy` (con horas a 0). Bloquea drops y filtra el selector de días. |
| `formatMinutes(n)` | Convierte minutos a `"Xm"`, `"Xh"` o `"Xh Xm"`. Usa `parseFloat(n.toFixed(2))` para evitar residuos de punto flotante (e.g., `"1h 29.999...m"`). |

**Implementación de `getMondayOf`:**
```typescript
const day = date.getDay(); // 0=Dom, 1=Lun, ..., 6=Sab
const diff = day === 0 ? -6 : 1 - day;
// Ej: martes (2) → diff = -1 → retrocede 1 día → lunes
// Ej: domingo (0) → diff = -6 → retrocede 6 días → lunes anterior
```

---

## 8. Cliente HTTP — `lib/axios.ts`

### `apiClient`
Instancia axios con:
- `baseURL: process.env.NEXT_PUBLIC_API_URL` — configurable sin rebuild via variable de entorno
- `Content-Type: application/json` por defecto

### Request interceptor
Adjunta el `accessToken` de la cookie en cada request:
```typescript
config.headers.Authorization = `Bearer ${Cookies.get('mindflow_access')}`;
```

### Response interceptor
Maneja 401 con refresh automático (ver sección 5).

### Funciones exportadas

| Función | Descripción |
|---------|-------------|
| `saveSession(access, refresh)` | Guarda ambos tokens como cookies con `COOKIE_OPTS` |
| `clearSession()` | Elimina ambas cookies con las mismas opciones (mismo path/sameSite) |
| `getAccessToken()` | Devuelve el `accessToken` actual desde la cookie |

---

## 9. Estado Global — `store/authStore.ts`

Zustand store con middleware `persist` que sincroniza con `localStorage`.

### Estado

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `user` | `Pick<AuthResponse, 'username'\|'email'\|'level'\|'experiencePoints'>` \| null | Datos del usuario autenticado |
| `isAuthenticated` | boolean | Estado de autenticación |
| `_hasHydrated` | boolean | Flag interno: indica que Zustand terminó de leer localStorage |

### Acciones

| Acción | Descripción |
|--------|-------------|
| `login(data)` | Llama `saveSession()` + actualiza store |
| `logout()` | Llama `clearSession()` + limpia store (esto borra `mindflow-auth` de localStorage, lo que dispara `CrossTabLogoutListener` en otras pestañas) |
| `setHasHydrated(value)` | Llamado por `onRehydrateStorage` al terminar la rehidratación |

### Persistencia
- **Clave localStorage:** `mindflow-auth`
- **Campos persistidos:** solo `user` e `isAuthenticated` (excluye `_hasHydrated` con `partialize`)
- **`_hasHydrated`:** permite que los componentes esperen a que el store esté rehidratado antes de mostrar datos del usuario, evitando flash de "Cargando…"

**Uso del flag:**
```tsx
// En dashboard/page.tsx
const hasHydrated = useAuthStore((s) => s._hasHydrated);
{hasHydrated ? `Hola, ${user?.username}` : 'Cargando…'}
```

---

## 10. Rutas y Páginas

### Estructura de rutas

| Ruta | Archivo | Acceso | Descripción |
|------|---------|--------|-------------|
| `/` | `app/page.tsx` | Público | Redirect a `/dashboard` |
| `/login` | `app/(auth)/login/page.tsx` | Público | Formulario de login |
| `/register` | `app/(auth)/register/page.tsx` | Público | Formulario de registro |
| `/dashboard` | `app/dashboard/page.tsx` | Protegido | Vista principal del usuario |
| `/analytics` | `app/analytics/page.tsx` | Protegido | S14: Dashboard de Analytics |

El grupo de rutas `(auth)` es un **Route Group** de Next.js — el paréntesis indica que no forma parte de la URL. Permite un layout compartido para login/register sin afectar la ruta.

---

### `app/dashboard/page.tsx` — Dashboard Principal

Es el componente de más alto nivel de la aplicación activa. Sus responsabilidades:

**Estado local:**
- `weekDate: string` — lunes de la semana actual visible (inicializa con `toISODate(getMondayOf(new Date()))`)

**DndContext (raíz única):**
- `DndContext` envuelve todo el dashboard — es el único contexto de drag & drop
- **`PointerSensor`:** activación con `distance: 8` (evita clicks accidentales)
- **`TouchSensor`:** activación con `delay: 200, tolerance: 8` (móvil)

**`handleDragEnd`:**
```typescript
// Solo actúa cuando:
// 1. Hay un destino (over !== null)
// 2. La tarea viene del Inbox (fromInbox === true)
// 3. El destino tiene targetDate (es una columna de día)
//
// Validación NN (S12):
// Si la tarea es isNonNegotiable=true, lee el cache del contenedor semanal
// y cuenta los NN del día destino. Si dayNnCount >= 3, cancela el drop y
// muestra notificación naranja fija en top-center (auto-cierre 4s).
assignToWeek({ taskId, weekDate: targetWeek, targetDate })
```

**Estado adicional (S12):**
- `nnWarning: string | null` — mensaje de límite NN para el overlay top-center
- Usa `useQueryClient()` para leer `WeeklyContainerResponse` del cache sin refetch

**Estado adicional (S13):**
- `showSmartPick: boolean` — controla visibilidad del panel Smart Pick
- `focusTask: TaskResponse | null` — tarea seleccionada para Focus Timer (null = timer cerrado)

**Integraciones S13:**
- Botón **"¿Qué hacer ahora?"** — abre `SmartPickPanel` como overlay (`showSmartPick = true`)
- `SmartPickPanel` llama `onSelect(task)` → cierra el panel, abre `FocusTimerView` con la tarea elegida
- `FocusTimerView` llama `onClose()` → `focusTask = null`, invalida caches de planning

**Estado adicional (S15):**
- `levelDownData` — datos del nivel anterior para mostrar `LevelDownModal` al bajar de nivel
- `prevLevelRef` — referencia al nivel anterior (para detectar bajada)
- `streakBroken: boolean` — activado cuando la racha se rompe (streakCount vuelve a 1)
- `prevStreakRef` — referencia a la racha anterior (para detectar rotura)

**Integraciones S15:**
- **Detección de bajada de nivel:** compara `gamification.level` con `prevLevelRef.current`; si es menor, muestra `LevelDownModal`
- **Detección de racha rota:** si `prev > 1 && gamification.streakCount === 1`, activa `streakBroken = true`
- **Banner de racha rota:** banner naranja con mensaje "💔 Racha rota — perdiste 10 XP. ¡Hoy es un nuevo comienzo!" con botón × para descartar
- `LevelDownModal` se renderiza cuando `levelDownData !== null`

**Layout:**
```
Header
DndContext
  main
    Saludo (username, nivel, XP)
    Botón "¿Qué hacer ahora?"    ← S13: abre SmartPickPanel
    Banner streakBroken (naranja) ← S15: visible solo si streakBroken === true
    OverdueTasks                 ← visible solo si hay rezagadas
    QuickInBar                   ← captura rápida
    InboxList                    ← tareas RAW
    WeeklyContainer              ← 7 columnas + navegación

Overlays (fuera del flujo normal):
  SmartPickPanel                 ← S13: modal sobre todo
  FocusTimerView                 ← S13: modal sobre todo
  LevelDownModal                 ← S15: modal de bajada de nivel (naranja)
```

---

### `app/analytics/page.tsx` — Analytics Dashboard (S14)

Página de análisis de productividad. Accesible desde el link "Analytics" en el Header.

**Estructura de 5 secciones:**

| Sección | Datos | Hook |
|---------|-------|------|
| Resumen | Métricas generales de productividad | `useProductivitySummary` |
| Intención Semanal | Completitud de la semana actual | `useWeeklyIntention` |
| Flow Index | Índice compuesto de enfoque y satisfacción | `useFlowIndex` |
| Cuadrante de Flow | Scatter plot cognitiveLoad × happinessScore | `useSessionScatter` |
| Categorías | Donut chart con distribución por categoría | `useCategoryAnalytics` |

**Layout:**
- CSS Grid de 2 columnas en pantallas `lg+`
- `align-items: stretch` (por defecto) — las tarjetas de FlowScatter y CategoryChart tienen igual altura
- Componente `Section` acepta prop `stretch?: boolean` que aplica `h-full flex flex-col` a la tarjeta
- Los wrappers de gráficas dentro de las tarjetas usan `flex-1 min-h-0` para ocupar el espacio disponible sin desbordarse

---

## 11. Componentes UI Globales

### `Header.tsx`
Barra superior fija con:
- Logo / nombre de la app
- Información del usuario: username, nivel, XP (desde `useAuthStore`)
- **Link "Analytics"** → `/analytics` (añadido en S14)
- `DarkModeToggle`
- Botón de logout (llama `useAuthStore.logout()` + `router.push('/login')`)

**Hidratación:** usa `_hasHydrated` para evitar mostrar datos de usuario vacíos en el primer render.

---

### `DarkModeToggle.tsx`
Toggle entre modo claro y oscuro. Añade/elimina la clase `dark` del elemento `<html>` y persiste la preferencia en localStorage.

---

### `PasswordInput.tsx`
Input de tipo password con botón para alternar visibilidad (show/hide). Usado en login y registro para mejorar la UX en mobile.

---

## 12. Módulo Inbox

El Inbox agrupa los tres componentes de captura y listado de tareas RAW.

### `QuickInBar.tsx`
Input de captura rápida. Propiedades clave:
- `autoFocus` al cargar — el usuario puede escribir sin hacer clic
- Al enviar (Enter o botón): llama `useQuickCreate.mutate({ title })`
- Limpia el campo inmediatamente (sin esperar respuesta del servidor — Optimistic UI)
- Deshabilita el input durante la mutación para evitar doble envío

---

### `InboxList.tsx`
Lista las tareas con `status = 'RAW'` usando `useInbox()`. Muestra:
- **Skeleton** durante la carga
- Mensaje de vacío si no hay tareas
- `InboxCard` por cada tarea

---

### `InboxCard.tsx`
La tarjeta más compleja del frontend. Combina cinco interacciones:

#### 1. Drag & Drop (desde el handle)
```typescript
const { attributes, listeners, setNodeRef, transform, isDragging } = useDraggable({
  id: `inbox-${task.taskId}`,
  data: { task, fromInbox: true },
});
```
- El `data.fromInbox = true` es la señal que usa `handleDragEnd` en el dashboard para saber que viene del inbox
- Los `listeners` de dnd-kit se aplican **solo al handle** (icono de 6 puntos) — no a toda la tarjeta, para que el swipe no interfiera

#### 2. Swipe para eliminar (táctil)
```
onTouchStart → registra startX
onTouchMove  → calcula delta, limita entre -120 y 0
onTouchEnd   → si delta ≤ -80: muestra confirmación
               si no: vuelve a posición 0
```

#### 3. Planificación por selector de día (S12: ahora flotante)
- Botón de calendario (visible en hover en desktop)
- Abre un **panel flotante** (`position: fixed`, backdrop `bg-black/30`) centrado en pantalla
- Muestra días de la semana actual **filtrados por `!isPast(day)`**
- **Validación NN (S12):** si la tarea es NN, verifica el cache del contenedor semanal antes de asignar; si el día tiene ≥3 NN, muestra mensaje de error inline en el panel (no cierra el selector)
- Al elegir un día válido: llama `useAssignToWeek.mutate({ taskId, weekDate, targetDate })`

#### 4. Edición de tarea — click en título (S12)
- El título es ahora un `<p>` con `cursor-pointer`; al hacer clic abre `TaskEditPanel` como **overlay flotante**
- Los estados `editing`, `planning` y `confirming` son mutuamente excluyentes
- Indicador visual: **punto naranja** (`●`) antes del título si `task.isNonNegotiable === true`

#### 5. Eliminación con confirmación
- Botón X (visible en hover) o swipe: pone `confirming = true`
- Muestra panel rojo con "¿Eliminar esta tarea?" + botones Cancelar / Sí, eliminar
- Confirmar llama `useDeleteTask.mutate(taskId)`

---

## 13. Módulo Semanal

### `WeeklyContainer.tsx`
Contenedor del calendario semanal. Recibe `weekDate` (lunes) y `onWeekChange` del dashboard.

**Navegación de semana:**
- `prevWeek()` / `nextWeek()` — suman/restan 7 días y llaman `onWeekChange`
- Botón **"Hoy"** — visible solo cuando `weekDate !== currentWeek`. Llama `goToCurrentWeek()` que invoca `onWeekChange(currentWeek)`

**Métricas en cabecera:**
```
{totalTasks} tareas · {totalEstimatedMinutes} min · NN {nonNegotiableCount}
```

**Distribución de tareas:**
```typescript
tasksForDay(dateStr) → tasks.filter(t => t.targetDate === dateStr)
unassigned           → tasks.filter(t => !t.targetDate)
```

**Tareas sin día asignado:** se muestran debajo del grid como chips con borde punteado.

**Estados de carga:**
- **Skeleton:** 7 rectángulos animados con `animate-pulse`
- **Error:** mensaje rojo
- **Success:** 7 columnas `DayColumn` + sección "Sin día asignado"

---

### `DayColumn.tsx`
Columna droppable para un día de la semana. Implementa las reglas de días pasados y propaga el conteo NN a las tarjetas hijas.

```typescript
const past = isPast(date);

const { setNodeRef, isOver } = useDroppable({
  id: `day-${dateStr}`,
  data: { targetDate: dateStr, weekDate },
  disabled: past,    // dnd-kit: no acepta drops en días pasados
});
```

**Estilos adaptativos:**

| Estado | Header | Zona droppable |
|--------|--------|----------------|
| Hoy | `text-blue-600` | Normal |
| Pasado | `text-gray-300 dark:text-gray-600` | Opacidad 80% *(v1.4: era 60%)*, sin "Arrastra aquí" |
| Activo con drag encima | Normal | `bg-blue-50 border-blue-400 border-dashed` |
| Normal | `text-gray-500` | `bg-gray-50 border-gray-200` |

**Contador NN:**
```tsx
<span className={nnCount >= 3 ? 'text-orange-500 font-semibold' : 'text-gray-400'}>
  NN {nnCount}/3
</span>
```
Se torna naranja cuando se alcanza el límite de 3 No Negociables.

---

### `WeeklyTaskCard.tsx`
Tarjeta draggable dentro del contenedor semanal. Refactorizada en S12 para separar drag handle de título clickable.

```typescript
const { attributes, listeners, setNodeRef, transform, isDragging } = useDraggable({
  id: `task-${task.taskId}`,
  data: { task, weekDate },
  // fromInbox: undefined — handleDragEnd ignora drops sin fromInbox=true
});
```

> Nota: las tarjetas del contenedor semanal **no pueden arrastrarse a otras columnas** — `handleDragEnd` filtra por `fromInbox === true`. Esto es intencional por la regla de inmutabilidad de `planning_week`.

**Props (S12):**
- `nnCount: number` — número de tareas NN en el día; pasado por `DayColumn`

**Estructura interna (S12):**
- **Grip handle** (`{...listeners}` solo aquí): icono de 6 puntos, `cursor-grab`; separa el drag del clic
- **Punto naranja**: indicador visual de No Negociable
- **Título clickable**: `onClick → setEditing(v => !v)` — abre/cierra `TaskEditPanel` como overlay flotante
- **Panel flotante**: `position: fixed; inset: 0; z-50` con backdrop `bg-black/30`; `TaskEditPanel` con `max-w-sm` centrado

**Visuales:**
- Punto naranja para No Negociables
- Tiempo estimado en gris a la derecha
- Opacidad 40% mientras se arrastra

**Tooltip flotante *(v1.4)*:**
Al hacer hover sobre la tarjeta aparece un tooltip con detalles completos (estado, descripción, prioridad, categoría, tiempo). Renderizado con `createPortal(tooltip, document.body)` para escapar el stacking context del `DayColumn` padre — sin el portal, `opacity < 1` en el DayColumn crea un nuevo stacking context y el tooltip aparecería detrás de otros elementos.

---

## 14. Módulo Tareas Rezagadas

### `OverdueTasks.tsx`
Sección ámbar que aparece sobre el Inbox cuando hay tareas de semanas anteriores no completadas.

**Comportamiento:**
```typescript
if (isLoading || !tasks || tasks.length === 0) return null;
```
El componente **no renderiza nada** si no hay tareas rezagadas — no ocupa espacio en el layout.

**Información por tarjeta:**
- Título de la tarea
- Estado en español: `PENDING → "Pendiente"`, `IN_PROGRESS → "En progreso"`, `PAUSED → "Pausada"`
- Semana original: `· semana del YYYY-MM-DD`
- Botón **"Retomar"** → llama `useDeferTask.mutate(task.taskId)`

**Estilo ámbar:**
```
border-amber-200 dark:border-amber-900
bg-amber-50 dark:bg-amber-950/40
text-amber-500 dark:text-amber-400
```

**Deshabilitación durante operación:**
```typescript
const { mutate: defer, isPending } = useDeferTask();
<button disabled={isPending}>Retomar</button>
```
Se deshabilitan todos los botones mientras cualquier diferimiento esté en vuelo (un solo `isPending` para todas las tarjetas — diseño deliberado para simplificar).

---

## 15. Módulo Enriquecimiento de Tarea — S12

Sprint 12 agrega la capacidad de editar todos los campos de una tarea desde un panel flotante, tanto desde el Inbox como desde las cards de días.

### `TaskEditPanel.tsx`

Panel de edición de tarea compartido entre Inbox y vista semanal. Se renderiza como overlay flotante desde el componente padre.

**Props:**

| Prop | Tipo | Descripción |
|------|------|-------------|
| `task` | `TaskResponse` | Tarea a editar (fuente de valores iniciales) |
| `onClose` | `() => void` | Callback al cerrar (Cancelar o guardado exitoso) |
| `nnLimitReached?` | `boolean` | Deshabilita toggle NN cuando el día ya tiene 3 NN y la tarea no lo es |
| `verticalPriority?` | `boolean` | (obsoleto desde revisión) Orientación de botones de prioridad |

**Campos editables:**

| Campo | Control | Validación |
|-------|---------|------------|
| Título | `<input type="text">` | No puede quedar vacío (botón Guardar deshabilitado) |
| Descripción | `<textarea rows={2}>` | Opcional |
| Prioridad | 3 botones toggle (Baja/Media/Alta) | Nullable; activo = fondo sólido color + texto blanco |
| Categoría | Dropdown custom con `● colorCode` por opción | Nullable; opción "Sin categoría" al inicio |
| Tiempo estimado | `<input type="number" min={0}>` | Opcional |
| No Negociable | Toggle switch | Deshabilitado con mensaje si `nnLimitReached` |

**Flujo de guardado — validación de campos incompletos:**
```
Clic "Guardar" → requestSave()
  → verifica: description, priority, categoryId, estimatedMinutes
  → si falta alguno: muestra modal inline (position: absolute sobre el panel)
      con lista de campos faltantes y dos opciones:
        "Regresar" → cierra el modal, vuelve al formulario
        "Guardar de todas formas" → llama handleSave()
  → si todo completo: llama handleSave() directamente
```

**Preservación de campos no editables:**
```typescript
// PUT /tasks/{id} requiere title + preservar targetDate y rawData
data: {
  title: trimmedTitle,
  // ... campos editados ...
  targetDate: task.targetDate,  // preservado para no romper planificación
  rawData: task.rawData,        // preservado
}
```

**Dropdown de Categoría — implementación custom:**
- `useState<boolean>(catOpen)` + `useRef` para detectar clic fuera
- `useEffect` con `mousedown` listener → `setCatOpen(false)` al clic externo
- Cada opción: `<button>` con `<span style={{ backgroundColor: cat.colorCode }} className="w-2.5 h-2.5 rounded-full">` + nombre

**Colores de Prioridad (activo = sólido):**

| Nivel | Inactivo | Activo |
|-------|---------|--------|
| Baja (LOW) | border-blue, text-blue | `bg-blue-500 text-white` |
| Media (MEDIUM) | border-yellow, text-yellow | `bg-yellow-500 text-white` |
| Alta (HIGH) | border-red, text-red | `bg-red-500 text-white` |

---

## 16. Módulo Focus Timer — S13

Sprint 13 añade el motor de ejecución: Smart Pick para elegir qué hacer ahora, y Focus Timer para ejecutarlo con protección de atención integrada.

---

### `SmartPickPanel.tsx`

Overlay modal que lista las tareas candidatas para hoy y permite iniciar el Modo Enfoque.

**Props:**
| Prop | Tipo | Descripción |
|------|------|-------------|
| `onSelect` | `(task: TaskResponse) => void` | Callback al elegir una tarea — cierra el panel y abre el timer |
| `onClose` | `() => void` | Callback al cerrar sin elegir |

**Contenido:**
- Barra de capacidad diaria visual: `minutesAlreadyPlanned / dailyCapacityMinutes` con barra de progreso (azul → naranja → rojo según porcentaje)
- Lista de candidatas ordenadas: **IN_PROGRESS y PAUSED siempre al frente** (con su fondo de color correspondiente), luego PENDING
- Chip de estado coloreado por `status`: verde para `IN_PROGRESS`, amarillo para `PAUSED`, gris para `PENDING`
- Tiempo estimado a la derecha de cada tarjeta
- Al hacer clic en una tarea: llama `onSelect(task)`

**Query key:** `['planning', 'smart-pick']` — invalidada por `FocusTimerView` al cerrar la sesión

---

### `FocusTimerView.tsx`

Modal de pantalla completa del Modo Enfoque. Se monta sobre todo el dashboard y gestiona el ciclo de vida completo de la sesión.

**Props:**
| Prop | Tipo | Descripción |
|------|------|-------------|
| `task` | `TaskResponse` | Tarea en foco |
| `onClose` | `() => void` | Callback al salir del modo enfoque |

**Estado visual por `session.status`:**
| Estado | Fondo del modal | Punto de estado |
|--------|----------------|----------------|
| `ACTIVE` | `bg-green-50` / `dark:bg-green-950/40` | Verde animado (`animate-pulse`) |
| `PAUSED` | `bg-yellow-50` / `dark:bg-yellow-950/40` | Amarillo estático |
| Sin sesión | Blanco / gris | Gris (iniciando) |

**Comportamientos clave:**

1. **Inicio automático:** `useEffect` con `start(task)` al montar — `startLockRef` evita doble invocación en React StrictMode
2. **Título de pestaña en tiempo real:**
   - Sesión `ACTIVE` → `⏱ MM:SS — MindFlow`
   - Sesión `PAUSED` → `⏸ Pausado — MindFlow`
   - Al desmontar: restaura el título original
3. **Auto-pause al cerrar pestaña:** listener `beforeunload` llama `POST /focus/pause` con `fetch(url, { keepalive: true })` — garantiza que el request se complete aunque la página esté descargando
4. **Polling de caché al cerrar:** `onClose` e `invalidateQueries` sobre `['planning', 'week']` y `['planning', 'smart-pick']` para evitar datos stale en el dashboard

**Controles:**
- Sesión `ACTIVE` → botón **Pausar** + botón **Finalizar Tarea**
- Sesión `PAUSED` → botón **Continuar** + botón **Finalizar Tarea**
- Sin sesión + sin error → botón **Cancelar**
- Sin sesión + con error → botones **Reintentar** + **Cerrar**

**Confirmación de cierre (mientras ACTIVE):**
- Botón X muestra overlay de confirmación: "¿Cerrar el modo enfoque?"
- Dos opciones: "Continuar trabajando" o "Pausar y cerrar"
- Si está PAUSED: cierra directamente sin confirmación

**Flujo `finishTask(req)`:**
```typescript
await stop(req)                                      // POST /focus/stop
await apiClient.patch(`/tasks/${taskId}/status`, { status: 'COMPLETED' }) // PATCH
queryClient.invalidateQueries(['planning', 'week'])
queryClient.invalidateQueries(['planning', 'smart-pick'])
onClose()
```

---

### `StopFocusModal.tsx`

Overlay de finalización de tarea con feedback de carga cognitiva y satisfacción.

**Props:**
| Prop | Tipo | Descripción |
|------|------|-------------|
| `isPending` | `boolean` | Deshabilita controles durante la petición |
| `onConfirm` | `(req: StopFocusRequest) => void` | Envía datos del feedback |
| `onSkip` | `() => void` | Omite el feedback con valores por defecto (3, 3) |

**Campos:**
- `cognitiveLoad` (1–5): selector de carga cognitiva con chips numerados
  - Labels (S15 corrección): 1 = "Fácil", 5 = "Difícil"
- `happinessScore` (1–5): selector de satisfacción con chips numerados
- `interruptionNote` (texto libre, opcional): nota de interrupciones
- Botón "Omitir" → `onSkip({ cognitiveLoad: 3, happinessScore: 3 })`

---

### `useFocusTimer.ts` — Hook Maestro

El hook más complejo del frontend. Centraliza toda la lógica del Focus Timer.

**Estado expuesto:**
```typescript
{
  session: FocusSessionResponse | null,  // sesión activa en Redis
  localElapsed: number,                   // segundos mostrados (tick local)
  isPending: boolean,
  nudge: NudgeMessage | null,
  error: string | null,
}
```

**Funciones expuestas:**
| Función | Descripción |
|---------|-------------|
| `start(task)` | Verifica sesión existente, abandona si es otra tarea, inicia nueva |
| `pause()` | `POST /focus/pause` |
| `resume()` | `POST /focus/resume` |
| `stop(req)` | `POST /focus/stop` con StopFocusRequest |
| `dismissNudge()` | Limpia el nudge del estado local |

**Flujo de `start(task)` — sin 409:**
```
1. startLockRef.current = true  (mutex contra StrictMode)
2. GET /focus/session (validateStatus: 200 | 204)
   → 200: hay sesión existente
     → misma tarea: adoptSession()  (no crea nueva)
     → otra tarea: POST /focus/abandon → POST /focus/start
   → 204: no hay sesión → POST /focus/start directamente
3. adoptSession(task, data):
   - setState(session, localElapsed desde data.elapsedSeconds)
   - startTick(data.elapsedSeconds)
   - connectStomp()
   // requestNotificationPermission() eliminado de adoptSession (v1.4)
   // — Chrome solo permite requestPermission() desde un gesto de usuario (click)
   // — se llama directamente al inicio de start() antes del primer await
4. startLockRef.current = false
```

**Web Worker — Precision Timer:**
```typescript
// El ticker corre en un Web Worker inline (Blob + createObjectURL)
// para no verse afectado por el throttling de setTimeout en pestañas en background
function startTick(fromSeconds: number) {
  const workerBody = `
    self.onmessage = function(e) {
      var elapsed = e.data;
      setInterval(function() { elapsed += 1; self.postMessage(elapsed); }, 1000);
    };
  `;
  const blob = new Blob([workerBody], { type: 'text/javascript' });
  const worker = new Worker(URL.createObjectURL(blob));
  worker.onmessage = (e) => setState(s => ({ ...s, localElapsed: e.data }));
  worker.postMessage(fromSeconds);
  workerRef.current = worker;
}
```

**STOMP WebSocket:**
```typescript
connectStomp():
  client = new Client({ webSocketFactory: () => new SockJS('/ws') })
  subscribe('/user/queue/focus', (msg) => {
    const nudge: NudgeMessage = JSON.parse(msg.body)
    setState(s => ({ ...s, nudge }))
    if (nudge.type === 'AUTO_PAUSE') {
      // sincroniza estado local con lo que hizo el backend
      setState(s => ({ ...s, session: { ...s.session, status: 'PAUSED' } }))
    }
    showSystemNotification(nudge.message)
  })
```

**Heartbeat (cada 30s, condicional) *(v1.4)*:**
```typescript
// Solo envía heartbeat STOMP si la pestaña está en foco Y el usuario ha interactuado recientemente
condition: document.hasFocus() && (Date.now() - lastInteractionRef.current < 60_000)
// Listeners de actividad: keydown, click, touchstart → actualizan lastInteractionRef
// mousemove eliminado (v1.4): causaba heartbeats constantes impidiendo que el backend
// detectara inactividad real. Solo interacciones intencionales cuentan como actividad.
```

**`dismissNudge()` — heartbeat REST inmediato *(v1.4)*:**
```typescript
dismissNudge = () => {
  setState(s => ({ ...s, nudge: null }));
  lastInteractionRef.current = Date.now();
  apiClient.post('/focus/heartbeat').catch(() => {});
  // HTTP es más confiable que STOMP cuando el socket puede estar reconectando
  // Evita que el nudge reaparezca si el backend no recibió la señal de actividad
}
```

**Polling de respaldo (cuando pestaña pierde foco):**
```typescript
// window.blur → activa setInterval de 30s
// Llama GET /focus/session para detectar auto-pause del backend
// si session.status === 'PAUSED' → sincroniza estado local
// window.focus → desactiva el polling
```

**Notificaciones del sistema *(v1.4)*:**
```typescript
// En start() — antes del primer await, dentro del handler de click del usuario:
if (Notification.permission === 'default') await Notification.requestPermission();
// Chrome solo permite requestPermission() en contexto síncrono de un gesto de usuario.
// Llamarlo tras un await viola esta restricción y el prompt se bloquea silenciosamente.

showSystemNotification(title, body):
  if (Notification.permission === 'granted') new Notification(title, { body, icon: '/favicon.ico' })
  else if (permission === 'default') Notification.requestPermission().then(r => { if (r==='granted') new Notification(...) })
```

**Cleanup al desmontar:**
```typescript
return () => {
  workerRef.current?.terminate()  // detiene el Web Worker
  stompClient?.deactivate()       // cierra la conexión STOMP
  clearInterval(pollIntervalRef)  // detiene el polling
}
```

---

### `useSmartPick.ts`

```typescript
queryKey: ['planning', 'smart-pick']
queryFn: GET /planning/smart-pick
// Devuelve SmartPickResponse:
// { dailyCapacityMinutes, minutesAlreadyPlanned, minutesAvailable, tasks: TaskResponse[] }
// tasks incluye: IN_PROGRESS + PAUSED (siempre) + PENDING con targetDate ≤ hoy
```

---

## 17. Hooks de Datos — Query Keys

Todos los hooks siguen el mismo patrón: encapsulan la llamada a la API y la llave de caché, dejando a los componentes completamente desacoplados de axios.

### Query keys

| Constante | Valor | Dónde se define |
|-----------|-------|-----------------|
| `INBOX_QUERY_KEY` | `['tasks', 'RAW']` | `useInbox.ts` |
| `weeklyQueryKey(weekDate)` | `['planning', 'week', weekDate]` | `useWeeklyContainer.ts` |
| `OVERDUE_QUERY_KEY` | `['planning', 'overdue']` | `useDeferTask.ts` |
| `CATEGORIES_QUERY_KEY` | `['categories']` | `useCategories.ts` |
| `SMART_PICK_QUERY_KEY` *(S13)* | `['planning', 'smart-pick']` | `useSmartPick.ts` |
| `PRODUCTIVITY_SUMMARY_QUERY_KEY` *(S14)* | `['analytics', 'summary']` | `useProductivitySummary.ts` |
| `WEEKLY_INTENTION_QUERY_KEY` *(S14)* | `['analytics', 'weekly', monday]` | `useWeeklyIntention.ts` |
| `FLOW_INDEX_QUERY_KEY` *(S14)* | `['analytics', 'flow-index']` | `useFlowIndex.ts` |
| `CATEGORY_ANALYTICS_QUERY_KEY` *(S14)* | `['analytics', 'categories']` | `useCategoryAnalytics.ts` |
| `SESSION_SCATTER_QUERY_KEY` *(S14)* | `['analytics', 'sessions']` | `useSessionScatter.ts` |

---

### `useInbox`
```typescript
queryKey: INBOX_QUERY_KEY
queryFn: GET /tasks?status=RAW
```
Query simple sin Optimistic UI — es la fuente de verdad del Inbox.

---

### `useQuickCreate`
Mutation con Optimistic UI completo:
```
onMutate  → cancela queries inbox
            guarda snapshot
            inserta tarea optimista con taskId = Date.now() (temporal)
onError   → restaura snapshot
onSettled → invalidateQueries(INBOX_QUERY_KEY)  ← sincroniza con servidor
```

---

### `useDeleteTask`
```
onMutate  → filtra la tarea del cache (quita inmediatamente de la UI)
onError   → restaura snapshot
onSettled → invalidateQueries(INBOX_QUERY_KEY)
```

---

### `useAssignToWeek`
La mutation más compleja. Maneja dos caches simultáneamente:

```
onMutate:
  1. Busca la tarea en INBOX cache
  2. La elimina del INBOX optimistamente
  3. La agrega al WEEKLY cache con status=PENDING y targetDate asignado
  4. Guarda ambos snapshots para rollback

onError:
  Restaura INBOX y WEEKLY a sus estados anteriores

onSettled:
  invalidateQueries(weeklyQueryKey(weekDate))
  invalidateQueries(INBOX_QUERY_KEY)
```

---

### `useWeeklyContainer`
```typescript
queryKey: weeklyQueryKey(weekDate)
queryFn: GET /planning/week?date={weekDate}
enabled: !!weekDate  // no ejecuta con fecha vacía
```

---

### `useDeferTask`
```
mutationFn: POST /planning/tasks/{taskId}/defer

onMutate:
  Cancela queries OVERDUE e INBOX
  Guarda snapshot de OVERDUE
  Filtra la tarea de OVERDUE optimistamente

onError:
  Restaura OVERDUE al snapshot

onSettled:
  invalidateQueries(OVERDUE_QUERY_KEY)  ← actualiza la lista de rezagadas
  invalidateQueries(INBOX_QUERY_KEY)    ← el clon aparece en Inbox
```

Exporta `OVERDUE_QUERY_KEY` para que `useOverdueTasks` use la misma clave.

---

### `useOverdueTasks`
```typescript
queryKey: OVERDUE_QUERY_KEY  // importado de useDeferTask
queryFn: GET /planning/overdue
```
Query simple. La invalidación la maneja `useDeferTask.onSettled`.

---

### `useUpdateTask` (S12)
Mutation para `PUT /tasks/{id}`. Optimistic UI sobre el cache del Inbox; invalida también el contenedor semanal.

```
mutationFn: PUT /tasks/{taskId} con TaskUpdateRequest

onMutate:
  Cancela INBOX queries
  Guarda snapshot INBOX
  Actualiza la tarea en INBOX cache (title, description, priority,
    isNonNegotiable, estimatedMinutes, categoryId)

onError:
  Restaura INBOX al snapshot

onSettled:
  invalidateQueries(INBOX_QUERY_KEY)
  invalidateQueries(['planning', 'week'])   ← invalida todos los contenedores semanales
```

> El optimistic update solo afecta INBOX. Las tareas planificadas se sincronizan vía invalidación de `['planning', 'week']` en `onSettled`.

---

### `useCategories` (S12)
```typescript
queryKey: CATEGORIES_QUERY_KEY  // ['categories']
queryFn: GET /categories
staleTime: Infinity              // las 8 categorías del sistema no cambian
```
Query sin invalidación. Las categorías son datos del sistema fijos (seed en BD). `staleTime: Infinity` evita refetches innecesarios.

---

### `useProductivitySummary` (S14)
```typescript
queryKey: ['analytics', 'summary']
queryFn: GET /analytics/summary
// Devuelve ProductivitySummaryResponse con métricas generales de productividad
```

---

### `useWeeklyIntention` (S14)
```typescript
queryKey: ['analytics', 'weekly', monday]
queryFn: GET /analytics/weekly?date=<monday>
// monday: lunes de la semana a analizar (YYYY-MM-DD)
// Devuelve WeeklyIntentionResponse con completitud de la semana
```

---

### `useFlowIndex` (S14)
```typescript
queryKey: ['analytics', 'flow-index']
queryFn: GET /analytics/flow-index
// Devuelve FlowIndexResponse:
// { flowIndex, avgFocusMinutes, avgHappinessScore, totalSessionsAnalyzed }
```

---

### `useCategoryAnalytics` (S14)
```typescript
queryKey: ['analytics', 'categories']
queryFn: GET /analytics/categories
// Devuelve CategoryAnalyticsResponse[]:
// [{ categoryId, name, colorCode, tasksCompleted, totalFocusMinutes }]
// Incluye entradas con categoryId null ("Sin categoría")
```

---

### `useSessionScatter` (S14)
```typescript
queryKey: ['analytics', 'sessions']
queryFn: GET /analytics/sessions
// Devuelve SessionDataPoint[]:
// [{ focusMinutes, cognitiveLoad, happinessScore }]
// Datos de sesiones individuales para el cuadrante de Flow
```

---

## 18. Drag and Drop — Arquitectura

### Un solo DndContext
El `DndContext` vive en `dashboard/page.tsx`. `WeeklyContainer` y `DayColumn` **no tienen su propio contexto** — todos comparten el mismo. Esto es necesario porque el drag cruza límites de componentes (de InboxCard a DayColumn).

### Flujo de un drag completo
```
1. Usuario arrastra InboxCard desde el handle (listeners solo en el handle)
2. dnd-kit activa PointerSensor (distance≥8) o TouchSensor (delay≥200ms)
3. DayColumn.useDroppable recibe el evento — si disabled=true (día pasado), ignora
4. Al soltar: DndContext dispara onDragEnd
5. handleDragEnd extrae:
   - active.data.current.task       → la tarea
   - active.data.current.fromInbox  → true (es del inbox)
   - over.data.current.targetDate   → fecha del día destino
   - over.data.current.weekDate     → semana del contenedor
6. Llama assignToWeek → Optimistic UI en ambos caches
```

### Identificadores de draggables/droppables

| Componente | ID | data |
|------------|----|------|
| `InboxCard` | `inbox-{taskId}` | `{ task, fromInbox: true }` |
| `WeeklyTaskCard` | `task-{taskId}` | `{ task, weekDate }` |
| `DayColumn` | `day-{dateStr}` | `{ targetDate, weekDate }` |

### Sensores
- **PointerSensor** con `activationConstraint: { distance: 8 }` — evita activar drag en clicks normales
- **TouchSensor** con `activationConstraint: { delay: 200, tolerance: 8 }` — evita activar drag en scrolls táctiles

---

## 19. Reglas de Negocio en Frontend

| Regla | Implementación | Archivo |
|-------|---------------|---------|
| No asignar tareas a días pasados (drag) | `useDroppable({ disabled: isPast(date) })` | `DayColumn.tsx` |
| No asignar tareas a días pasados (selector) | `weekDays.filter(day => !isPast(day))` | `InboxCard.tsx` |
| Navegación de semana muestra el lunes | `getMondayOf(date)` normaliza siempre al lunes | `WeeklyContainer.tsx` |
| Botón "Hoy" solo visible fuera de la semana actual | `weekDate !== currentWeek` | `WeeklyContainer.tsx` |
| Columnas de días pasados visualmente degradadas | `opacity-60`, sin texto "Arrastra aquí", header gris | `DayColumn.tsx` |
| NN counter se vuelve naranja al llegar a 3 | `nnCount >= 3 ? 'text-orange-500'` | `DayColumn.tsx` |
| Rezagadas: solo PENDING/IN_PROGRESS/PAUSED | La API filtra; el componente confía en la respuesta | `OverdueTasks.tsx` |
| Tareas DEFERRED no aparecen en ninguna lista | El endpoint `/tasks?status=RAW` no las incluye; `planning/overdue` tampoco | `useInbox.ts`, `useOverdueTasks.ts` |
| `planning_week` es inmutable | No existe UI para cambiar la semana de una tarea ya planificada | — |
| Solo se puede arrastrar desde el Inbox al contenedor semanal | `handleDragEnd` filtra por `fromInbox === true` | `dashboard/page.tsx` |
| **Límite NN en drag & drop (S12)** | Lee cache semanal en `handleDragEnd`; si `dayNnCount >= 3` bloquea y muestra notificación naranja | `dashboard/page.tsx` |
| **Límite NN en selector de día (S12)** | `handlePlanDay` lee cache semanal; si límite, muestra error inline en panel flotante | `InboxCard.tsx` |
| **Límite NN en panel de edición (S12)** | Toggle NN deshabilitado si `nnLimitReached && !task.isNonNegotiable` | `TaskEditPanel.tsx` |
| **`targetDate` se preserva en edición (S12)** | `TaskUpdateRequest` incluye siempre `targetDate: task.targetDate` | `TaskEditPanel.tsx` |
| **Título de tarea es editable desde el panel (S12)** | Campo obligatorio; botón Guardar deshabilitado si vacío | `TaskEditPanel.tsx` |
| **Smart Pick muestra IN_PROGRESS/PAUSED siempre (S13)** | La API devuelve esas tareas sin filtro de fecha; el panel las muestra al frente con fondo de color | `SmartPickPanel.tsx` |
| **Timer inicia automáticamente al abrir FocusTimerView (S13)** | `useEffect` llama `start(task)` al montar; `startLockRef` evita doble llamado en StrictMode | `FocusTimerView.tsx`, `useFocusTimer.ts` |
| **Auto-pause al cerrar pestaña (S13)** | `beforeunload` → `fetch(/focus/pause, { keepalive: true })` — persiste aunque la página descargue | `FocusTimerView.tsx` |
| **Cronómetro continúa desde tiempo acumulado (S13)** | `start()` carga `task.focusElapsedSeconds` → backend lo pone en `accumulatedSeconds` → `FocusSessionResponse.elapsedSeconds` ya lo incluye | `useFocusTimer.ts` |
| **Detección de auto-pause con polling (S13)** | `window.blur` → polling GET /focus/session cada 30 s para detectar PAUSED si el mensaje STOMP se perdió | `useFocusTimer.ts` |
| **Heartbeat solo si pestaña activa y con interacción reciente (S13)** | `document.hasFocus() && idleMs < 60_000` — evita mantener sesiones vivas en pestañas olvidadas | `useFocusTimer.ts` |
| **Finalizar tarea requiere dos requests (S13)** | `POST /focus/stop` (crea task_log) + `PATCH /tasks/{id}/status COMPLETED` — separados por diseño del backend | `FocusTimerView.tsx` |
| **Cambio de tarea abandona la sesión previa (S13)** | `start()` detecta sesión de otra tarea → `POST /focus/abandon` antes de `POST /focus/start` — sin 409 | `useFocusTimer.ts` |
| **Flow Index se muestra redondeado (S14/S15)** | `Math.round(flowIndex)` — evita decimales largos en la UI | `analytics/page.tsx` |
| **Cuadrante de Flow: umbrales para cuadrantes (S14)** | `cognitiveLoad < 3` = bajo, `≥ 3` = alto; `happinessScore < 3` = bajo, `≥ 3` = alto; líneas de referencia en x=3 y y=3 | `FlowScatter.tsx` |
| **CategoryChart incluye "Sin categoría" (S14)** | Entradas con `categoryId null` se renderizan igual que las categorizadas | `CategoryChart.tsx` |
| **Detección de bajada de nivel (S15)** | Compara `gamification.level` con `prevLevelRef`; si es menor muestra `LevelDownModal` | `dashboard/page.tsx` |
| **Banner de racha rota (S15)** | Si `prev > 1 && streakCount === 1`, muestra banner naranja con dismiss | `dashboard/page.tsx` |
| **SVG focus ring eliminado (S15)** | `outline: none` en `.recharts-wrapper svg:focus` en globals.css | `app/globals.css` |
| **Labels cognitivos simplificados (S15)** | 1 = "Fácil", 5 = "Difícil" (eliminados "Muy fácil" / "Muy difícil") | `StopFocusModal.tsx` |

---

## 20. Patrones de TanStack Query

### Optimistic UI — Patrón estándar
Todos los hooks de mutación siguen este mismo patrón de tres fases:

```typescript
// 1. onMutate: aplica cambio inmediato
async onMutate(variables) {
  await queryClient.cancelQueries({ queryKey: KEY }); // cancela refetch en vuelo
  const previous = queryClient.getQueryData(KEY);      // guarda snapshot
  queryClient.setQueryData(KEY, (old) => transform(old, variables)); // aplica cambio
  return { previous };                                 // contexto para rollback
},

// 2. onError: revierte si el servidor falla
onError(_err, _vars, context) {
  queryClient.setQueryData(KEY, context.previous);
},

// 3. onSettled: sincroniza con servidor (éxito o error)
onSettled() {
  queryClient.invalidateQueries({ queryKey: KEY });
}
```

### Invalidación cruzada
`useAssignToWeek` y `useDeferTask` invalidan **dos caches** en `onSettled`:
- La cache de origen (inbox/overdue) — para confirmar que la tarea desapareció
- La cache de destino (weekly/inbox) — para que aparezca el resultado del servidor

### `staleTime: 60_000`
Los datos se consideran frescos durante 60 segundos. El refetch automático ocurre al re-enfocar la ventana o reconectar. Configurado en `Providers` para todos los queries.

---

## 21. Decisiones de Diseño

| Decisión | Alternativa considerada | Motivo |
|----------|------------------------|--------|
| **DndContext único en dashboard** | Contexto en WeeklyContainer | Un contexto por defecto no puede cruzar límites entre componentes hermanos; el drag Inbox → DayColumn requiere que ambos sean hijos del mismo contexto |
| **Listeners de drag solo en el handle (InboxCard)** | Listeners en toda la tarjeta | El swipe táctil y el drag comparten el mismo eje X; si toda la tarjeta es draggable, el swipe activa el drag. El handle separa las dos interacciones |
| **`toISODate()` con partes locales** | `date.toISOString().slice(0,10)` | `toISOString()` devuelve UTC; en zonas con offset negativo (CDMX: UTC-5/UTC-6) una fecha local como `2026-04-07T01:00` se convertiría a `2026-04-06T...` en UTC, enviando la fecha incorrecta al backend |
| **`isPast()` con horas a 0** | Comparar con `new Date()` directamente | Si se compara con la hora actual, un drag a las 23:59 hacia "hoy" fallaría porque en un microsegundo `today < new Date()`. Al normalizar a medianoche, "hoy" es siempre válido |
| **Zustand + persist** | Context API o Redux | Zustand es mínimo, con `persist` en una línea; el estado de auth sobrevive a recargas sin boilerplate |
| **`_hasHydrated` flag** | `useEffect` en cada componente | Un solo flag centralizado evita el flash de "Cargando..." en múltiples componentes que consumen el store simultáneamente |
| **`CrossTabLogoutListener` en Providers** | `useEffect` en cada página | Un solo listener global basta; Providers es el ancestro común de todas las páginas protegidas |
| **Axios interceptor para refresh** | `useEffect` o middleware Next.js | El interceptor es transparente a los hooks — ningún hook necesita saber sobre el refresh. El middleware Next.js corre en Edge Runtime y no tiene acceso a las mismas cookies en todos los contextos |
| **Botón "Retomar" deshabilita todas las tarjetas** | Deshabilitar solo la tarjeta activa | Simplificación válida: el diferimiento es rápido (<200ms según RNF-12); el usuario raramente hace dos retomados simultáneos |
| **`OverdueTasks` retorna `null` si vacío** | Espacio reservado siempre visible | No desperdiciar espacio en el 99% del tiempo (semana en curso) |
| **`parentTaskId` en `TaskResponse`** | No exponer en frontend | Necesario para futura trazabilidad en la UI de analytics (CU-10: Análisis de Diferimiento) |
| **Panel flotante vs. expand-below (S12)** | Expand-below (como planning/delete en S11) | Las columnas de días son muy estrechas; expandir inline empuja el resto del contenido. El overlay flotante no depende del ancho del contenedor padre |
| **Overlay `position: fixed` sin portal (S12)** | `createPortal` al `document.body` | La jerarquía z-index es suficiente; `fixed` con `z-50` funciona correctamente sin portal en este contexto de Next.js App Router |
| **Dropdown custom para categorías (S12)** | `<select>` nativo | `<option>` no soporta styling de color cross-browser; el dropdown custom permite mostrar el `colorCode` de cada categoría como punto de color |
| **`staleTime: Infinity` en `useCategories` (S12)** | `staleTime` por defecto (60s) | Las 8 categorías son datos del sistema hardcodeados en BD; nunca cambian en runtime |
| **Validación NN desde cache local (S12)** | Request al servidor antes de asignar | Evita latencia perceptible en una operación que el usuario siente como inmediata; el cache de TanStack Query ya tiene los datos actuales |
| **Modal de incompletos inline sobre el panel (S12)** | Alert nativo o toast externo | Mantiene el contexto; el usuario ve exactamente qué le falta sin perder el estado del formulario |
| **Web Worker para el cronómetro (S13)** | `setInterval` en el hilo principal | Los navegadores throttlan `setTimeout`/`setInterval` a ≥1s (a veces mucho más) cuando la pestaña está en background. El Worker corre en un thread separado sin ese throttling, manteniendo el contador preciso |
| **Web Worker inline vía Blob (S13)** | Archivo `worker.ts` separado | En Next.js App Router un archivo Worker separado requiere configuración especial de `next.config.js`. El Blob inline es autocontenido y funciona sin cambios de configuración |
| **`startLockRef` como mutex (S13)** | Throttling de requests | React StrictMode invoca los effects dos veces en desarrollo (`useEffect` → cleanup → `useEffect`). Un `useRef` booleano es O(1), síncrono y no causa re-renders innecesarios. Throttling con `setTimeout` introduciría latencia perceptible |
| **GET /session primero, no POST directo (S13)** | POST y absorber 409 | Con StrictMode, dos POSTs simultáneos inevitablemente provocan 409/404 en cascada. Verificar primero con GET es idempotente — el segundo efecto ve la sesión ya creada y la adopta sin error |
| **`fetch` con `keepalive: true` en `beforeunload` (S13)** | axios o XMLHttpRequest | Los navegadores cancelan las requests pendientes al descargar la página. `keepalive: true` en la Fetch API garantiza que la petición llegue al servidor aunque la página ya no exista. axios/XHR no tienen este mecanismo |
| **Polling de respaldo en `window.blur` (S13)** | Solo STOMP | Los mensajes WebSocket pueden perderse si la conexión se cierra mientras la pestaña está en background. El polling cada 30 s actúa como red de seguridad, permitiendo que el frontend sincronice el auto-pause del backend aunque el mensaje STOMP no haya llegado |
| **`document.title` para el cronómetro (S13)** | Favicon dinámico | Cambiar el favicon requiere canvas + URL.createObjectURL y no funciona en todos los navegadores. `document.title` es universalmente soportado y suficiente para el caso de uso |
| **`abandon` vs `stop` — separación conceptual (S13)** | Un solo endpoint con flag | `abandon` no crea `TaskLog` — es una cancelación limpia sin registro. `stop` registra la sesión en analytics. Si se usara un flag, la API perdería semántica clara y el backend necesitaría lógica condicional adicional |
| **CSS Grid con `align-items: stretch` para analytics (S14)** | `align-items: start` o heights fijas | Con `stretch` (valor por defecto), FlowScatter y CategoryChart ocupan la misma altura sin necesidad de fijar un número de píxeles. `flex-1 min-h-0` en los wrappers de gráficas evita el overflow sin romper el layout |
| **`cursor={false}` en Tooltip de FlowScatter (S14)** | Tooltip con cursor por defecto | El cursor por defecto de Recharts dibuja un rectángulo sobre el área del scatter, que en un chart de puntos resulta visualmente confuso. `cursor={false}` elimina ese artefacto |
| **Color de CategoryChart desde `fill` del dato, no `Cell` (S14)** | `<Cell fill={...}>` por cada segmento | Cuando el color viene del objeto de datos (`fill` property), no es necesario iterar con `Cell`; Recharts lo aplica directamente. Reduce el JSX y la lógica de mapeo |
| **`LevelDownModal` tema naranja, no rojo (S15)** | Rojo (como error) | La bajada de nivel es un evento de retroalimentación, no un error del sistema. El naranja transmite advertencia sin alarmar; es consistente con el color de los NN y el banner de racha rota |
| **`outline: none` en `.recharts-wrapper svg:focus` (S15)** | Ignorar el focus ring | El SVG recibe foco al interactuar con el chart (hover/click), mostrando el outline azul del navegador sobre el gráfico. La regla CSS en globals.css elimina ese artefacto de forma global para todos los charts |

---

## 22. Módulo Analytics — S14

Sprint 14 añade una página dedicada de análisis de productividad accesible desde el Header.

### `app/analytics/page.tsx`

Página principal de analytics. Importa los 5 hooks y renderiza las 5 secciones usando el componente `Section`.

**Arquitectura de layout:**
- CSS Grid de 2 columnas en `lg+` (`grid-cols-1 lg:grid-cols-2`)
- `Section` acepta `stretch?: boolean` para tarjetas que deben igualar la altura de su vecina
- FlowScatter y CategoryChart están en la misma fila y reciben `stretch`
- Los wrappers de `<FlowScatter>` y `<CategoryChart>` dentro de las tarjetas usan `flex-1 min-h-0`

**Secciones:**

| Sección | Descripción |
|---------|-------------|
| **Resumen** | Cards con métricas clave (sesiones, minutos totales, tareas completadas) — datos de `useProductivitySummary` |
| **Intención Semanal** | Barra de progreso + porcentaje de completitud de la semana actual — datos de `useWeeklyIntention` |
| **Flow Index** | Número destacado + subtítulo descriptivo — `Math.round(flowIndex)` para evitar decimales — datos de `useFlowIndex` |
| **Cuadrante de Flow** | `<FlowScatter>` — datos de `useSessionScatter` |
| **Categorías** | `<CategoryChart>` — datos de `useCategoryAnalytics` |

---

### `FlowScatter.tsx`

Gráfica de dispersión (scatter plot) que ubica las sesiones de enfoque en un cuadrante 2×2 según carga cognitiva y satisfacción.

**Props:**
```typescript
interface FlowScatterProps {
  data: SessionDataPoint[];
}
```

**Configuración Recharts:**
- `<ScatterChart>` con `margin={{ top: 20, right: 20, bottom: 20, left: 20 }}`
- Eje X: `cognitiveLoad` (1–5), label "Carga cognitiva"
- Eje Y: `happinessScore` (1–5), label "Satisfacción"
- `<ReferenceLine x={3}>` y `<ReferenceLine y={3}>` — dividen el área en 4 cuadrantes
- `<Tooltip cursor={false}>` — evita el rectángulo de hover sobre el scatter

**Cuadrantes y etiquetas:**

| Cuadrante | cognitiveLoad | happinessScore | Label |
|-----------|--------------|----------------|-------|
| Arriba derecha | ≥ 3 (alto) | ≥ 3 (alto) | **Gratificante** |
| Abajo derecha | ≥ 3 (alto) | < 3 (bajo) | **Drenante** |
| Arriba izquierda | < 3 (bajo) | ≥ 3 (alto) | **Fácil** |
| Abajo izquierda | < 3 (bajo) | < 3 (bajo) | **Vacío** |

Las etiquetas de cuadrante se renderizan como texto SVG posicionado absolutamente sobre la gráfica.

---

### `CategoryChart.tsx`

Gráfica de dona (donut) con distribución de tiempo y tareas por categoría, más una lista ordenada debajo.

**Props:**
```typescript
interface CategoryChartProps {
  data: CategoryAnalyticsResponse[];
}
```

**Configuración Recharts:**
- `<PieChart>` con `<Pie innerRadius={62} outerRadius={90}>`
- Color de cada segmento: propiedad `fill` del objeto de datos (no necesita `<Cell>`)
- Etiqueta central: número total de tareas completadas + `formatMinutes(totalMinutes)`
- `formatMinutes(n)` convierte minutos a formato `"Xh Xm"` (e.g., `"2h 30m"`)

**Lista debajo del donut:**
- Categorías ordenadas por `totalFocusMinutes` descendente
- Por cada categoría: punto de color + nombre + barra de progreso proporcional + porcentaje
- Incluye entradas "Sin categoría" (`categoryId === null`) — se tratan igual que las categorizadas

---

## 23. Módulo Gamification UI — S15

Sprint 15 añade retroalimentación visual de eventos negativos de gamificación: bajada de nivel y racha rota.

### `LevelDownModal.tsx`

Modal de notificación al bajar de nivel. Sigue el mismo patrón de animación que `LevelUpModal`.

**Props:**
```typescript
interface LevelDownModalProps {
  level: number;         // nuevo nivel (ya bajado)
  levelLabel: string;    // nombre del nivel
  onClose: () => void;
}
```

**Diseño:**
- Tema naranja: `border-orange-200 bg-orange-50 dark:bg-orange-950`
- Emoji 📉 + subtítulo "Bajaste de nivel"
- Número del nivel + `levelLabel`
- Botón "Entendido" → `onClose()`

**Animación:**
- Framer Motion con spring animation (mismo patrón que `LevelUpModal`)
- Entrance: escala 0.8 → 1.0, opacidad 0 → 1

---

### Integraciones en `dashboard/page.tsx` (S15)

**Detección de bajada de nivel:**
```typescript
// useEffect que observa gamification.level
if (prevLevelRef.current !== null && gamification.level < prevLevelRef.current) {
  setLevelDownData({ level: gamification.level, levelLabel: gamification.levelLabel });
}
prevLevelRef.current = gamification.level;
```

**Detección de racha rota:**
```typescript
// useEffect que observa gamification.streakCount
if (prevStreakRef.current !== null && prevStreakRef.current > 1 && gamification.streakCount === 1) {
  setStreakBroken(true);
}
prevStreakRef.current = gamification.streakCount;
```

**Banner de racha rota:**
```tsx
{streakBroken && (
  <div className="bg-orange-100 dark:bg-orange-950 border border-orange-300 ...">
    <span>💔 Racha rota — perdiste 10 XP. ¡Hoy es un nuevo comienzo!</span>
    <button onClick={() => setStreakBroken(false)}>×</button>
  </div>
)}
```

---

### Correcciones UX (S15)

**`app/globals.css` — eliminación de SVG focus ring:**
```css
.recharts-wrapper svg:focus {
  outline: none;
}
```
Elimina el outline azul del navegador que aparecía al interactuar con cualquier gráfica Recharts.

**`StopFocusModal.tsx` — labels de carga cognitiva:**
- Antes: 1 = "Muy fácil", 5 = "Muy difícil"
- Después: 1 = "Fácil", 5 = "Difícil"
- Motivación: los usuarios reportaban que "Muy fácil" tenía connotación negativa para tareas simples pero valiosas.

**`analytics/page.tsx` — redondeo de Flow Index:**
```typescript
// Antes: flowIndex podía mostrarse como 3.666...
// Después:
Math.round(data.flowIndex)
```

---

*MindFlow v1.3 — Fase 3 completa (S9–S15 completados).*
