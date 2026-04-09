# Documentación Técnica Backend — MindFlow v1.4

**Proyecto:** MindFlow — Sistema de Soporte Cognitivo  
**Versión:** 1.4  
**Autor:** José Luis Negrete  
**Fecha:** Abril 2026  
**Stack:** Java 17 · Spring Boot 3.3.5 · PostgreSQL 15 · Redis 7  
**Migraciones activas:** `V1__initial_schema.sql` (schema completo + triggers) · `V2__seed_categories.sql` (8 categorías sistema) · `V3__overdue_tasks.sql` (campo parent_task_id + estado DEFERRED)

> **Cambios respecto a v1.3:** Agregado módulo de Categorías — entidad `Category`, repositorio `CategoryRepository`, DTO `CategoryResponse`, servicio `CategoryService` y controlador `CategoryController` con endpoint `GET /api/v1/categories`. No se requirió nueva migración Flyway (tabla `categories` ya existía desde V1).

> **Cambios respecto a v1.0:** Agregados estado `DEFERRED`, campo `parentTaskId` en `Task`, migración V3, `findOverdueTasks` en repositorio, métodos `deferTask()`/`getOverdueTasks()` en `PlanningService`, y endpoints `POST /planning/tasks/{id}/defer` + `GET /planning/overdue`.

---

## Tabla de Contenidos

1. [Visión General](#1-visión-general)
2. [Arquitectura de Capas](#2-arquitectura-de-capas)
3. [Estructura del Proyecto](#3-estructura-del-proyecto)
4. [Capa de Configuración](#4-capa-de-configuración)
5. [Capa de Seguridad](#5-capa-de-seguridad)
6. [Capa de Entidades](#6-capa-de-entidades)
7. [Capa de Repositorios](#7-capa-de-repositorios)
8. [Capa de Eventos](#8-capa-de-eventos)
9. [Capa de Servicios](#9-capa-de-servicios)
10. [Capa de Controladores](#10-capa-de-controladores)
11. [Capa de DTOs](#11-capa-de-dtos)
12. [Módulo Redis — Focus Session](#12-módulo-redis--focus-session)
13. [Migraciones Flyway](#13-migraciones-flyway)
14. [Mapeo de Casos de Uso](#14-mapeo-de-casos-de-uso)
15. [Flujos Principales](#15-flujos-principales)
16. [Decisiones de Diseño](#16-decisiones-de-diseño)

---

## 1. Visión General

MindFlow es un sistema de soporte cognitivo que cierra la brecha entre intención y ejecución. El backend expone una API REST completa con soporte WebSocket para el timer de enfoque en tiempo real.

### Principios de diseño aplicados

| Principio | Aplicación |
|-----------|------------|
| **Fricción Cero** | Quick-In requiere solo un título para crear una tarea |
| **Desacoplamiento** | Gamificación desacoplada via Spring Application Events |
| **Persistencia de estado** | Timer de enfoque persiste en Redis aunque el cliente se desconecte |
| **Inmutabilidad analítica** | `planning_week` nunca cambia tras ser asignado — base del analytics de Intención vs Realidad |
| **Continuidad sin culpa** | Tareas no completadas se difieren (clonar/diferir) preservando el histórico para analytics |
| **Seguridad por defecto** | Todos los endpoints requieren JWT excepto auth y swagger |

---

## 2. Arquitectura de Capas

```
┌─────────────────────────────────────────────────────┐
│                   CLIENTE (HTTP / WebSocket)         │
└──────────────────────────┬──────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────┐
│              CAPA DE SEGURIDAD                       │
│   JwtAuthenticationFilter · SecurityConfig           │
│   WebSocketConfig (JWT en handshake STOMP)           │
└──────────────────────────┬──────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────┐
│              CAPA DE CONTROLADORES                   │
│   Auth · Task · Planning · Focus · FocusWebSocket    │
│   Gamification · Analytics · Health                  │
└──────────────────────────┬──────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────┐
│              CAPA DE SERVICIOS                       │
│   TaskService · PlanningService · FocusTimerService  │
│   GamificationService · AnalyticsService             │
└────────────┬─────────────┬───────────────────────────┘
             │             │
┌────────────▼──┐   ┌──────▼──────────────────────────┐
│  REDIS        │   │  CAPA DE REPOSITORIOS             │
│  FocusSession │   │  JPA Repositories → PostgreSQL    │
└───────────────┘   └──────────────────────────────────┘
```

### Tecnologías por capa

| Capa | Tecnología |
|------|------------|
| API REST | Spring Web MVC, Jackson |
| WebSocket | Spring WebSocket, STOMP, SockJS |
| Seguridad | Spring Security 6, JJWT 0.12.6 |
| Persistencia relacional | Spring Data JPA, Hibernate 6, PostgreSQL 15 |
| Persistencia temporal | Spring Data Redis, RedisTemplate |
| Migraciones | Flyway 10 |
| Documentación | SpringDoc OpenAPI 3 / Swagger UI |
| Reducción de boilerplate | Lombok |

---

## 3. Estructura del Proyecto

```
backend/src/main/java/com/negrete/mindflow/
│
├── MindflowApiApplication.java       ← Punto de entrada
│
├── config/                           ← Configuración global
│   ├── GlobalExceptionHandler.java
│   ├── OpenApiConfig.java
│   ├── SecurityConfig.java
│   └── WebSocketConfig.java
│
├── security/                         ← Filtros y servicios JWT
│   ├── JwtUtils.java
│   ├── JwtAuthenticationFilter.java
│   └── UserDetailsServiceImpl.java
│
├── entity/                           ← Entidades JPA (tablas)
│   ├── User.java
│   ├── Task.java                     ← v1.3: +parentTaskId
│   ├── TaskStatus.java               ← v1.3: +DEFERRED
│   ├── TaskLog.java
│   ├── GamificationEvent.java
│   ├── GamificationEventType.java
│   ├── Category.java                 ← v1.4: nueva entidad (tabla categories)
│   ├── CategoryPointsConfig.java
│   └── LevelThreshold.java
│
├── repository/                       ← Acceso a datos
│   ├── UserRepository.java
│   ├── TaskRepository.java           ← v1.3: +findOverdueTasks
│   ├── TaskLogRepository.java
│   ├── GamificationEventRepository.java
│   ├── CategoryRepository.java       ← v1.4: nuevo
│   ├── CategoryPointsConfigRepository.java
│   └── LevelThresholdRepository.java
│
├── event/                            ← Spring Application Events
│   └── TaskCompletedEvent.java
│
├── focus/                            ← Módulo Redis (estado efímero)
│   ├── FocusSession.java
│   └── FocusSessionRepository.java
│
├── service/                          ← Lógica de negocio
│   ├── TaskService.java
│   ├── PlanningService.java          ← v1.3: +deferTask, +getOverdueTasks
│   ├── FocusTimerService.java
│   ├── GamificationService.java
│   ├── CategoryService.java          ← v1.4: nuevo
│   └── AnalyticsService.java
│
├── controller/                       ← Endpoints REST y WebSocket
│   ├── AuthController.java
│   ├── TaskController.java
│   ├── PlanningController.java       ← v1.3: +defer, +overdue
│   ├── FocusController.java
│   ├── FocusWebSocketController.java
│   ├── GamificationController.java
│   ├── CategoryController.java       ← v1.4: nuevo
│   ├── AnalyticsController.java
│   └── HealthController.java
│
└── dto/                              ← Objetos de transferencia
    ├── auth/
    │   ├── RegisterRequest.java
    │   ├── LoginRequest.java
    │   └── AuthResponse.java
    ├── task/
    │   ├── QuickTaskRequest.java
    │   ├── TaskRequest.java
    │   ├── TaskResponse.java         ← v1.3: +parentTaskId
    │   └── StatusUpdateRequest.java
    ├── category/
    │   └── CategoryResponse.java     ← v1.4: nuevo
    ├── planning/
    │   ├── WeekAssignRequest.java
    │   ├── WeeklyContainerResponse.java
    │   └── SmartPickResponse.java
    ├── focus/
    │   ├── StartFocusRequest.java
    │   ├── StopFocusRequest.java
    │   ├── FocusSessionResponse.java
    │   └── NudgeMessage.java
    ├── gamification/
    │   └── GamificationSummaryResponse.java
    └── analytics/
        ├── ProductivitySummaryResponse.java
        ├── WeeklyIntentionResponse.java
        └── FlowIndexResponse.java

backend/src/main/resources/db/migration/
    ├── V1__initial_schema.sql
    ├── V2__seed_categories.sql
    └── V3__overdue_tasks.sql         ← v1.3: nuevo
```

---

## 4. Capa de Configuración

### `MindflowApiApplication.java`
Clase principal de la aplicación Spring Boot.

- **Anotaciones:** `@SpringBootApplication`, `@EnableScheduling`
- `@EnableScheduling` activa el scheduler que ejecuta el Smart-Nudge del Focus Timer cada minuto.
- **Casos de uso:** UC-03 (Smart-Nudge automático por inactividad)

---

### `SecurityConfig.java`
Configura la cadena de filtros de Spring Security.

- **Patrón:** `SecurityFilterChain` con DSL fluente
- **Rutas públicas:** `/api/v1/auth/**`, `/api/v1/health`, `/swagger-ui/**`, `/api-docs/**`, `/ws/**`
- **Rutas protegidas:** todo lo demás requiere JWT válido
- **Beans expuestos:**
  - `DaoAuthenticationProvider` — usa `UserDetailsServiceImpl` + `BCryptPasswordEncoder`
  - `AuthenticationManager` — inyectado en `AuthController` para el login
  - `PasswordEncoder` — BCrypt con strength 12
- **Casos de uso:** RNF-05 (JWT), todos los endpoints protegidos

---

### `WebSocketConfig.java`
Configura el broker de mensajes STOMP sobre WebSocket.

- **Endpoint de conexión:** `/ws` (con SockJS como fallback para navegadores sin WebSocket nativo)
- **Broker en memoria:** habilitado para `/user/**` y `/topic/**`
- **Prefijo de aplicación:** `/app` (mensajes que van a `@MessageMapping`)
- **Prefijo de usuario:** `/user` (mensajes punto a punto)
- **Autenticación:** `ChannelInterceptor` que valida el JWT en el frame STOMP `CONNECT` antes de permitir la conexión
- **Casos de uso:** UC-02 (heartbeat), UC-03 (Smart-Nudge via WebSocket)

---

### `GlobalExceptionHandler.java`
Manejador centralizado de excepciones. Implementa RFC 9457 (Problem Details).

| Excepción | HTTP | Título |
|-----------|------|--------|
| `BadCredentialsException` / `AuthenticationException` | 401 | Unauthorized |
| `MethodArgumentNotValidException` | 400 | Validation Error |
| `EntityNotFoundException` | 404 | Not Found |
| `IllegalStateException` | 409 | Business Rule Violation |
| `DataAccessException` (causa: `MINDFLOW_NN_LIMIT`) | 409 | Business Rule Violation |
| `DataAccessException` (otras causas) | 500 | Database Error |

> El handler de `DataAccessException` actúa como segunda línea de defensa: captura la excepción lanzada por el trigger `fn_check_non_negotiable_limit` de PostgreSQL si la validación Java no la interceptó primero.

---

### `OpenApiConfig.java`
Configura SpringDoc para Swagger UI con autenticación JWT.

- **Esquema de seguridad:** `bearerAuth` de tipo HTTP Bearer JWT
- **Requisito global:** todos los endpoints marcados con `bearerAuth` por defecto
- **Acceso:** `http://localhost:8080/swagger-ui.html`
- El botón **Authorize** permite introducir el `accessToken` y probar todos los endpoints protegidos directamente desde la UI

---

## 5. Capa de Seguridad

### `JwtUtils.java`
Utilidad para generación y validación de tokens JWT.

- **Algoritmo:** HMAC-SHA256 (HS256) via JJWT 0.12.6
- **Tokens generados:**
  - `accessToken`: TTL configurable (default 1 hora via `JWT_EXPIRATION_MS`)
  - `refreshToken`: TTL fijo de 7 días
- **Claim principal:** `sub` = email del usuario
- **Métodos clave:**
  - `generateAccessToken(UserDetails)` → String
  - `generateRefreshToken(UserDetails)` → String
  - `extractEmail(String token)` → String
  - `isTokenValid(String token, UserDetails)` → boolean
- **Casos de uso:** RNF-05 (JWT 1h + Refresh Token)

---

### `JwtAuthenticationFilter.java`
Filtro `OncePerRequestFilter` que se ejecuta en cada petición HTTP.

**Flujo:**
1. Lee el header `Authorization: Bearer <token>`
2. Extrae el email del token via `JwtUtils.extractEmail()`
3. Carga el `UserDetails` via `UserDetailsServiceImpl`
4. Valida el token con `JwtUtils.isTokenValid()`
5. Si es válido, registra un `UsernamePasswordAuthenticationToken` en el `SecurityContext`
6. La petición continúa hacia el controller con el usuario autenticado

---

### `UserDetailsServiceImpl.java`
Implementa `UserDetailsService` de Spring Security.

- Busca el usuario en BD por email
- Devuelve un `User` de Spring Security con `ROLE_USER`
- Usado por `DaoAuthenticationProvider` (login) y `JwtAuthenticationFilter` (cada request)

---

## 6. Capa de Entidades

### `User.java`
Mapea la tabla `users`. Representa la identidad del usuario y su estado de gamificación.

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `userId` | Integer PK | Identificador autoincremental |
| `username` | String | Nombre único (max 50 chars) |
| `email` | String | Email único (max 100 chars) |
| `passwordHash` | String | Hash BCrypt — nunca expuesto en JSON |
| `level` | Integer | Nivel actual (default 1) |
| `experiencePoints` | Integer | XP acumulado (default 0) |
| `streakCount` | Integer | Días consecutivos activos |
| `streakFrozen` | Boolean | Freeze activo |
| `streakFreezeExpiresAt` | LocalDate | Expiración del freeze |
| `streakFreezeCount` | Integer | Freezes disponibles |
| `lastStreakDate` | LocalDate | Último día con tarea completada |
| `createdAt` | ZonedDateTime | Timestamp de registro |

**Casos de uso:** US-01 (captura), US-06 (NN), gamificación, streaks

---

### `Task.java`
Mapea la tabla `tasks`. Es la entidad central del sistema.

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `taskId` | Integer PK | Identificador autoincremental |
| `user` | User (ManyToOne) | Propietario de la tarea |
| `categoryId` | Integer | Categoría (nullable) |
| `title` | String | Título (max 255 chars, NOT NULL) |
| `description` | String | Descripción libre (TEXT) |
| `priority` | Priority enum | LOW / MEDIUM / HIGH (nullable) |
| `isNonNegotiable` | Boolean | Tarea crítica del día (máx 3/día) |
| `status` | TaskStatus enum | Estado en la máquina de estados |
| `rawData` | Map<String,Object> | JSONB para captura sin estructura |
| `estimatedMinutes` | Integer | Duración estimada |
| `targetDate` | LocalDate | Fecha objetivo |
| `planningWeek` | LocalDate | Lunes de la semana — INMUTABLE |
| `completedAt` | ZonedDateTime | Timestamp de completitud |
| `createdAt` | ZonedDateTime | Timestamp de creación |
| `parentTaskId` *(v1.3)* | Integer (nullable) | FK self-referencial — apunta a la tarea original al diferir |

> `planning_week` se asigna al planificar y nunca se sobreescribe. Es la base del análisis de Intención vs Realidad.

> `parent_task_id` se establece al clonar una tarea rezagada. Permite trazar la cadena completa de diferimientos para analytics.

**Casos de uso:** US-01 (Quick-In), US-06 (No Negociables), US-09 (Modo Enfoque), US-25 (Retomar tarea rezagada)

---

### `TaskStatus.java`
Enum que modela la máquina de estados de una tarea.

```
RAW → PENDING → IN_PROGRESS → COMPLETED
                    ↕
                  PAUSED

Cualquier estado activo (PENDING/IN_PROGRESS/PAUSED) → DEFERRED
```

| Estado | Significado |
|--------|-------------|
| `RAW` | Captura rápida, sin estructurar |
| `PENDING` | Enriquecida, lista para planificar o ya planificada |
| `IN_PROGRESS` | En ejecución activa |
| `PAUSED` | Pausada durante el Modo Enfoque |
| `COMPLETED` | Finalizada — estado terminal, inmutable |
| `DEFERRED` *(v1.3)* | Tarea diferida — histórico intacto para analytics, no reactivable |

Las transiciones válidas de `RAW/PENDING/IN_PROGRESS/PAUSED` se definen en `TaskService.VALID_TRANSITIONS`. La transición a `DEFERRED` la ejecuta exclusivamente `PlanningService.deferTask()` — no pasa por la máquina de estados de `TaskService`. Cualquier transición no permitida lanza `IllegalStateException` → HTTP 409.

---

### `TaskLog.java`
Mapea la tabla `task_logs`. Registra cada sesión de enfoque completada.

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `logId` | Integer PK | Identificador autoincremental |
| `taskId` | Integer | FK a tasks |
| `userId` | Integer | Denormalizado de tasks.user_id |
| `startTime` | ZonedDateTime | Inicio de la sesión |
| `endTime` | ZonedDateTime | Fin de la sesión |
| `durationSeconds` | Integer | GENERATED ALWAYS (calculado por PostgreSQL) |
| `cognitiveLoad` | Integer | Carga cognitiva percibida (1–5) |
| `happinessScore` | Integer | Satisfacción al terminar (1–5) |
| `interruptionNote` | String | Nota libre sobre interrupciones |
| `logSource` | LogSource enum | TIMER / MANUAL / WEBSOCKET_RECOVERY |

> `durationSeconds` es una columna `GENERATED ALWAYS AS` en PostgreSQL. Hibernate no puede insertarla — se mapea con `insertable=false, updatable=false`.

**Casos de uso:** US-13 (registro de esfuerzo + humor), Flow Index

---

### `GamificationEvent.java`
Mapea la tabla `gamification_events`. Trazabilidad de cada acción de gamificación.

| Campo | Descripción |
|-------|-------------|
| `userId` | Usuario afectado |
| `taskId` | Tarea que originó el evento (nullable) |
| `eventType` | Tipo del evento (ver enum) |
| `pointsEarned` | XP otorgado en este evento |
| `multiplier` | Multiplicador aplicado |
| `meta` | JSONB con datos adicionales del evento |
| `createdAt` | Timestamp del evento |

---

### `GamificationEventType.java`
Enum con los tipos de eventos de gamificación.

| Valor | Cuándo se genera |
|-------|-----------------|
| `TASK_COMPLETED` | Al completar cualquier tarea |
| `STREAK_INCREMENT` | Al completar una tarea en día consecutivo |
| `STREAK_RESET` | Al completar una tarea tras romper la racha |
| `STREAK_FREEZE_USED` | Al consumir un freeze de racha |
| `LEVEL_UP` | Al superar el umbral XP del siguiente nivel |
| `BADGE_UNLOCKED` | Al desbloquear un logro (futuro) |

---

### `Category.java` *(v1.4)*
Mapea la tabla `categories`. Expone las categorías disponibles para clasificar tareas.

| Campo | Columna | Descripción |
|-------|---------|-------------|
| `categoryId` | `category_id` | PK, autogenerado |
| `userId` | `user_id` | NULL para las 8 categorías del sistema |
| `name` | `name` | Nombre de la categoría (ej. "Trabajo") |
| `colorCode` | `color_code` | Hex color para UI (ej. "#3B82F6") |

> Solo se exponen campos necesarios para el frontend. `is_default` no se mapea en esta entidad.

---

### `CategoryPointsConfig.java`
Mapea la tabla `category_points_config`. Define los multiplicadores de XP por categoría.

| Campo | Default | Descripción |
|-------|---------|-------------|
| `basePoints` | 10 | Puntos base por completar una tarea |
| `multiplierNn` | 2.0 | Multiplicador para No Negociables |
| `multiplierHappy` | 1.2 | Multiplicador si `happiness_score = 5` |

Se inicializa automáticamente por el trigger `fn_create_category_points_config` al crear una categoría.

---

### `LevelThreshold.java`
Mapea la tabla `level_thresholds`. Define cuánto XP se necesita para cada nivel.

- **Fórmula del seed:** `xp_required = ROUND(100 × nivel^1.5)`
- **Niveles preconfigurados:** 1 (Principiante) al 10 (Maestro)
- Usado por `GamificationService` para evaluar subida de nivel

---

## 7. Capa de Repositorios

### `UserRepository`
Extiende `JpaRepository<User, Integer>`.

| Método | Uso |
|--------|-----|
| `findByEmail(String)` | Login, carga de usuario en servicios |
| `existsByEmail(String)` | Validación de email único en registro |
| `existsByUsername(String)` | Validación de username único en registro |

---

### `TaskRepository`
Extiende `JpaRepository<Task, Integer>`. Contiene las queries más ricas del sistema.

| Método | Uso |
|--------|-----|
| `findByUserUserIdOrderByCreatedAtDesc` | Listado de tareas del usuario |
| `findByUserUserIdAndStatusOrderByCreatedAtDesc` | Filtrado por estado |
| `findByTaskIdAndUserUserId` | Verificación de ownership (seguridad) |
| `countActiveByUserId` | Dashboard — tareas activas |
| `findByUserUserIdAndPlanningWeek...` | Contenedor semanal |
| `findCandidatesForSmartPick` | Smart Pick: PENDING sin fecha o con fecha ≤ hoy |
| `sumEstimatedMinutesForDate` | Carga proyectada del día |
| `countByUserUserId` | Total tareas creadas (Analytics) |
| `countByUserUserIdAndStatus` | Total completadas (Analytics) |
| `countByUserUserIdAndPlanningWeek` | Tareas planificadas en semana (Analytics) |
| `countCompletedByUserIdAndPlanningWeek` | Completadas de una semana (Analytics) |
| `sumPlannedMinutesForWeek` | Minutos planificados en semana (Analytics) |
| `countNonNegotiableForDate` | Cuenta NNs activos para validación del límite 3/día |
| `findOverdueTasks` *(v1.3)* | PENDING/IN_PROGRESS/PAUSED con `planning_week < lunes actual` |

**`findOverdueTasks` — JPQL:**
```java
SELECT t FROM Task t
WHERE t.user.userId = :userId
  AND t.status IN ('PENDING', 'IN_PROGRESS', 'PAUSED')
  AND t.planningWeek < :currentMonday
ORDER BY t.planningWeek ASC, t.isNonNegotiable DESC
```

---

### `TaskLogRepository`
Extiende `JpaRepository<TaskLog, Integer>`.

| Método | Uso |
|--------|-----|
| `findByTaskIdOrderByStartTimeDesc` | Historial de sesiones de una tarea |
| `sumFocusSecondsByUserId` | Tiempo total de enfoque (Analytics, Gamification) |
| `findLogsForFlowIndex` | Logs últimos 30 días para calcular Flow Index |
| `sumFocusSecondsForWeek` | Tiempo real de enfoque en una semana (Analytics) |

---

### `GamificationEventRepository`
Extiende `JpaRepository<GamificationEvent, Integer>`.

| Método | Uso |
|--------|-----|
| `findTop10ByUserIdOrderByCreatedAtDesc` | Últimos 10 eventos para el summary |
| `findByUserIdAndEventTypeOrderByCreatedAtDesc` | Historial por tipo de evento |

---

### `CategoryRepository` *(v1.4)*
Extiende `JpaRepository<Category, Integer>`.

| Método | Uso |
|--------|-----|
| `findByUserIdIsNull()` | Devuelve las 8 categorías del sistema (user_id IS NULL) |

---

### `CategoryPointsConfigRepository`
Extiende `JpaRepository<CategoryPointsConfig, Integer>`.  
Uso principal: `findById(categoryId)` en `GamificationService` para obtener multiplicadores.

---

### `LevelThresholdRepository`
Extiende `JpaRepository<LevelThreshold, Integer>`.

| Método | Uso |
|--------|-----|
| `findByLevel(Integer)` | Obtener umbral del nivel actual y siguiente |

---

## 8. Capa de Eventos

### `TaskCompletedEvent.java`
Spring `ApplicationEvent` publicado por `TaskService` cuando una tarea cambia a `COMPLETED`.

**Payload:**

| Campo | Descripción |
|-------|-------------|
| `userId` | Usuario propietario de la tarea |
| `taskId` | ID de la tarea completada |
| `isNonNegotiable` | Si aplica multiplicador ×2.0 |
| `categoryId` | Para consultar `CategoryPointsConfig` |

**Patrón de desacoplamiento:**
```
TaskService.updateStatus()
    └─► eventPublisher.publishEvent(TaskCompletedEvent)
            └─► GamificationService.onTaskCompleted()  [AFTER_COMMIT, REQUIRES_NEW]
```

`@TransactionalEventListener(phase = AFTER_COMMIT)` garantiza que la tarea esté persistida antes de procesar la gamificación. `@Transactional(propagation = REQUIRES_NEW)` abre una transacción propia para los registros de XP, independiente de la transacción original.

**Casos de uso:** UC-01 a UC-05 de Gamification (XP, nivel, streak)

---

## 9. Capa de Servicios

### `TaskService.java`
Servicio central de gestión de tareas. Implementa la máquina de estados y el ownership enforcement.

**Responsabilidades:**
- `quickCreate()` — crea tarea en estado `RAW` con solo título y rawData
- `create()` — crea tarea completa en estado `PENDING`
- `listByUser()` — devuelve todas las tareas del usuario autenticado
- `getById()` — obtiene tarea verificando ownership
- `update()` — actualiza campos (bloqueado si `COMPLETED`)
- `updateStatus()` — valida transición, setea `completedAt`, publica `TaskCompletedEvent`
- `delete()` — elimina verificando ownership

**Máquina de estados (VALID_TRANSITIONS):**
```java
RAW         → { PENDING }
PENDING     → { IN_PROGRESS, RAW }
IN_PROGRESS → { PAUSED, COMPLETED }
PAUSED      → { IN_PROGRESS }
COMPLETED   → { }  // estado terminal
// DEFERRED no está en VALID_TRANSITIONS — lo gestiona PlanningService exclusivamente
```

**Límite de No Negociables (doble capa):**
1. **Java** (`create()`): `countNonNegotiableForDate()` verifica que haya < 3 NNs activos para la `targetDate` antes de persistir. Lanza `IllegalStateException` → 409.
2. **BD**: trigger `fn_check_non_negotiable_limit` actúa como segunda línea de defensa. `GlobalExceptionHandler` captura la `DataAccessException` resultante → 409.

**Casos de uso:** US-01 (Quick-In RNF <150ms), US-06 (No Negociables — límite 3/día), US-09 (transición IN_PROGRESS)

---

### `PlanningService.java`
Servicio de planificación semanal. Implementa el contenedor semanal, Smart Pick y gestión de tareas rezagadas.

**Responsabilidades:**
- `assignToWeek()` — asigna `planning_week` (primera vez, **inmutable**: lanza `IllegalStateException` → 409 si ya estaba asignada) y `targetDate`; promueve `RAW → PENDING`
- `getWeeklyContainer()` — devuelve todas las tareas de una semana con métricas agregadas (total tareas, minutos estimados, count NN)
- `smartPick()` — sugiere tareas PENDING candidatas para hoy sin superar `daily_capacity_min` (480 min default); los No Negociables siempre se incluyen
- `getOverdueTasks()` *(v1.3)* — devuelve tareas PENDING/IN_PROGRESS/PAUSED con `planning_week < lunes actual`, ordenadas por semana ASC y No Negociables primero
- `deferTask()` *(v1.3)* — transacción atómica: marca original como `DEFERRED` + crea clon `RAW` con `parentTaskId`

**`deferTask()` — lógica detallada:**
```
Validaciones:
  1. Tarea existe y pertenece al usuario (ownership)
  2. planning_week < lunes actual (es rezagada)
  3. status ∈ {PENDING, IN_PROGRESS, PAUSED} (es deferrable)

Transacción @Transactional:
  original.status = DEFERRED
  clon = new Task {
    title, description, priority, isNonNegotiable,
    categoryId, estimatedMinutes, rawData
    status = RAW
    parentTaskId = original.taskId
    planningWeek = null   // no asignada
    targetDate = null     // aparece en Inbox
  }
  save(original)
  save(clon)
  return TaskResponse.from(clon)
```

**Normalización de fechas:** `toMonday(date)` — cualquier día de la semana se normaliza al lunes con `TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)`.

**Casos de uso:** US-06 (3 No Negociables), Smart Pick, Intención vs Realidad, US-24 (Visualizar Rezagadas), US-25 (Retomar Rezagada)

---

### `FocusTimerService.java`
Servicio del timer de enfoque. Gestiona el ciclo de vida completo de una sesión en Redis.

**Responsabilidades:**
- `start()` — valida que no haya sesión activa, verifica estado de la tarea, crea `FocusSession` en Redis
- `pause()` — registra `pausedAt`, cambia estado a `PAUSED`
- `resume()` — acumula `totalPausedSeconds`, resetea `nudgeSentAt`
- `stop()` — calcula duración real, crea `TaskLog` en PostgreSQL, actualiza estado de tarea, elimina sesión de Redis
- `getSession()` — devuelve estado actual (para reconexión del cliente)
- `heartbeat()` — actualiza `lastHeartbeat` y cancela nudge pendiente
- `checkInactivity()` `@Scheduled(fixedRate=60000)` — itera sesiones activas en Redis; envía `NUDGE` a 10 min, `AUTO_PAUSE` a 12 min via WebSocket

**Cálculo de tiempo real:**
```
elapsedSeconds = (ahora - startTime) - totalPausedSeconds
```

**Casos de uso:** US-09 (Modo Enfoque), US-10 (Smart-Nudge), US-13 (registro esfuerzo + humor), RNF-03 (WebSocket <50ms), RNF-08 (timer persiste)

---

### `GamificationService.java`
Servicio de gamificación. Escucha `TaskCompletedEvent` y aplica la fórmula de XP, nivel y streak.

**Responsabilidades:**
- `onTaskCompleted()` — listener `@TransactionalEventListener(AFTER_COMMIT)`:
  1. Calcula XP con `calculateXp()`
  2. Registra evento `TASK_COMPLETED`
  3. Actualiza `users.experience_points`
  4. Evalúa subida de nivel con `checkLevelUp()`
  5. Actualiza streak con `updateStreak()`
- `getSummary()` — devuelve nivel, XP, progreso al siguiente nivel, streak y últimos 10 eventos

**Fórmula de XP:**
```
XP = base_points
     × (multiplier_nn    si isNonNegotiable)
     × (multiplier_happy si última task_log.happiness_score = 5)
```

**Lógica de streak:**
- `lastStreakDate = ayer` → `streakCount++`, evento `STREAK_INCREMENT`
- `lastStreakDate = hoy` → sin cambio (ya contó hoy)
- cualquier otro caso → `streakCount = 1`, evento `STREAK_RESET`

**Casos de uso:** Gamificación completa — XP logarítmico, niveles, streaks diarios

---

### `AnalyticsService.java`
Servicio de analytics. Calcula métricas de productividad desde PostgreSQL.

**Responsabilidades:**
- `getSummary()` — tareas creadas, completadas, tasa de completitud, minutos totales de enfoque, streak, nivel, XP
- `getWeeklyIntention()` — para una semana dada: tareas planificadas vs completadas, porcentaje de cumplimiento, minutos planificados vs reales de enfoque
- `getFlowIndex()` — promedio de `(duration_minutes × happiness_score)` de los últimos 30 días

**Índice de Flow:**
```
flowIndex = Σ(duration_minutes_i × happiness_i) / n_sesiones
```
Valores más altos indican sesiones largas con alta satisfacción — el estado óptimo de trabajo.

**Casos de uso:** Dashboard Intención vs Realidad, Matriz Flow Zone, métricas de productividad

---

### `CategoryService.java` *(v1.4)*
Servicio de categorías del sistema.

**Responsabilidades:**
- `getSystemCategories()` — invoca `categoryRepository.findByUserIdIsNull()` y mapea a `List<CategoryResponse>` via `CategoryResponse.from(category)`

**Notas:**
- Sin lógica de negocio compleja; las categorías son datos fijos del sistema
- No requiere `email` del usuario — las categorías son globales (user_id = NULL)

---

## 10. Capa de Controladores

### `AuthController` — `/api/v1/auth`

| Método | Ruta | Descripción | HTTP |
|--------|------|-------------|------|
| POST | `/register` | Registra nuevo usuario, devuelve tokens | 201 |
| POST | `/login` | Autentica credenciales, devuelve tokens | 200 |
| POST | `/refresh` | Refresca `accessToken` con `refreshToken` válido | 200 |

---

### `TaskController` — `/api/v1/tasks`

| Método | Ruta | Descripción | HTTP |
|--------|------|-------------|------|
| POST | `/quick` | Quick-In: solo título requerido | 201 |
| POST | `/` | Crear tarea completa | 201 |
| GET | `/` | Listar tareas del usuario (filtrable por `?status=`) | 200 |
| GET | `/{id}` | Obtener tarea por ID | 200 |
| PUT | `/{id}` | Actualizar tarea | 200 |
| PATCH | `/{id}/status` | Transición de estado | 200 |
| DELETE | `/{id}` | Eliminar tarea | 204 |

---

### `PlanningController` — `/api/v1/planning`

| Método | Ruta | Descripción | HTTP |
|--------|------|-------------|------|
| PUT | `/tasks/{id}/week` | Asignar tarea a semana | 200 |
| GET | `/week?date=` | Ver contenedor semanal | 200 |
| GET | `/smart-pick` | Sugerencias para hoy | 200 |
| POST | `/tasks/{id}/defer` *(v1.3)* | Diferir tarea rezagada → clon RAW en Inbox | 200 |
| GET | `/overdue` *(v1.3)* | Listar tareas rezagadas del usuario | 200 |

---

### `FocusController` — `/api/v1/focus`

| Método | Ruta | Descripción | HTTP |
|--------|------|-------------|------|
| POST | `/start` | Iniciar sesión de enfoque | 200 |
| POST | `/pause` | Pausar sesión | 200 |
| POST | `/resume` | Reanudar sesión | 200 |
| POST | `/stop` | Detener + registrar esfuerzo | 200 |
| GET | `/session` | Consultar sesión activa | 200 |

---

### `FocusWebSocketController`

| Destino STOMP | Dirección | Descripción |
|---------------|-----------|-------------|
| `/app/focus/heartbeat` | Cliente → Servidor | Señal de vida cada 30s |
| `/user/queue/focus` | Servidor → Cliente | Nudges y auto-pause |

---

### `CategoryController` — `/api/v1/categories` *(v1.4)*

| Método | Ruta | Descripción | HTTP |
|--------|------|-------------|------|
| GET | `/` | Listar las 8 categorías del sistema | 200 |

- Requiere JWT (igual que todos los endpoints protegidos)
- Devuelve `List<CategoryResponse>` con las categorías cuyo `user_id IS NULL` (sistema)
- Usado por el frontend para poblar el selector de categoría en el panel de edición de tarea

---

### `GamificationController` — `/api/v1/gamification`

| Método | Ruta | Descripción | HTTP |
|--------|------|-------------|------|
| GET | `/summary` | Nivel, XP, streak, últimos eventos | 200 |

---

### `AnalyticsController` — `/api/v1/analytics`

| Método | Ruta | Descripción | HTTP |
|--------|------|-------------|------|
| GET | `/summary` | Resumen general de productividad | 200 |
| GET | `/weekly?date=` | Intención vs Realidad semanal | 200 |
| GET | `/flow-index` | Índice de Flow últimos 30 días | 200 |

---

### `HealthController` — `/api/v1/health`

| Método | Ruta | Descripción | HTTP |
|--------|------|-------------|------|
| GET | `/` | Estado del servicio, versión, timestamp | 200 |

---

## 11. Capa de DTOs

Los DTOs usan **Java Records** — inmutables por defecto, sin boilerplate, y con validación via Bean Validation.

### DTOs de Auth (`dto/auth/`)

| Clase | Dirección | Campos clave |
|-------|-----------|-------------|
| `RegisterRequest` | Request | `username` @NotBlank, `email` @Email, `password` @Size(min=8) |
| `LoginRequest` | Request | `email`, `password` |
| `AuthResponse` | Response | `accessToken`, `refreshToken`, `tokenType="Bearer"`, `username`, `email`, `level`, `experiencePoints` |

### DTOs de Task (`dto/task/`)

| Clase | Dirección | Campos clave |
|-------|-----------|-------------|
| `QuickTaskRequest` | Request | `title` @NotBlank (único requerido), `rawData` Map opcional |
| `TaskRequest` | Request | Todos los campos de una tarea, título requerido |
| `TaskResponse` | Response | Todos los campos públicos de la tarea + `parentTaskId` *(v1.3)* + factory `from(Task)` |
| `StatusUpdateRequest` | Request | `status` @NotNull |

**`TaskResponse` — campos relevantes v1.3:**

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `taskId` | Integer | ID de la tarea |
| `status` | String | Estado actual (incluye DEFERRED) |
| `parentTaskId` | Integer\|null | ID de la tarea original si es un clon |
| `planningWeek` | LocalDate\|null | Semana planificada (null si RAW) |
| `targetDate` | LocalDate\|null | Día específico asignado |

### DTOs de Category (`dto/category/`) *(v1.4)*

| Clase | Dirección | Campos clave |
|-------|-----------|-------------|
| `CategoryResponse` | Response | `categoryId`, `name`, `colorCode` (hex) · factory estático `from(Category)` |

### DTOs de Planning (`dto/planning/`)

| Clase | Dirección | Campos clave |
|-------|-----------|-------------|
| `WeekAssignRequest` | Request | `weekDate` @NotNull (normalizado a lunes), `targetDate` opcional |
| `WeeklyContainerResponse` | Response | `weekStart`, `weekEnd`, métricas, lista de `TaskResponse` |
| `SmartPickResponse` | Response | `dailyCapacityMinutes`, `minutesAlreadyPlanned`, `minutesAvailable`, sugerencias |

### DTOs de Focus (`dto/focus/`)

| Clase | Dirección | Campos clave |
|-------|-----------|-------------|
| `StartFocusRequest` | Request | `taskId` @NotNull |
| `StopFocusRequest` | Request | `cognitiveLoad` @Min(1) @Max(5), `happinessScore` @Min(1) @Max(5), `interruptionNote` opcional |
| `FocusSessionResponse` | Response | `status`, `elapsedSeconds`, `totalPausedSeconds` + factory `from(FocusSession)` |
| `NudgeMessage` | Evento WS | `type` (NUDGE / AUTO_PAUSE), `message`, `elapsedSeconds` |

### DTOs de Gamification y Analytics

| Clase | Descripción |
|-------|-------------|
| `GamificationSummaryResponse` | Nivel, label, XP, progreso al siguiente nivel, streak, lista de `RecentEvent` |
| `ProductivitySummaryResponse` | Total creadas, completadas, tasa de completitud, minutos enfoque, streak, nivel, XP |
| `WeeklyIntentionResponse` | Semana, planificadas, completadas, `fulfillmentRate`, minutos planificados vs reales |
| `FlowIndexResponse` | `flowIndex`, `avgFocusMinutes`, `avgHappinessScore`, total sesiones analizadas |

---

## 12. Módulo Redis — Focus Session

### `FocusSession.java`
Modelo POJO (no JPA) que se serializa como JSON en Redis.

| Campo | Descripción |
|-------|-------------|
| `userId` | Propietario de la sesión |
| `taskId` | Tarea en foco |
| `status` | ACTIVE / PAUSED / COMPLETED |
| `startTime` | `Instant` — inicio de la sesión |
| `pausedAt` | `Instant` — momento en que se pausó |
| `totalPausedSeconds` | Segundos acumulados en pausa |
| `lastHeartbeat` | Último latido del cliente |
| `nudgeSentAt` | Momento en que se envió el nudge (evitar duplicados) |

**Método calculado:**
```java
elapsedSeconds() = (now - startTime) - totalPausedSeconds
// Si está pausada: (pausedAt - startTime) - totalPausedSeconds
```

---

### `FocusSessionRepository.java`
Acceso a Redis usando `StringRedisTemplate` + `ObjectMapper` (Jackson).

| Clave Redis | Tipo | Contenido |
|-------------|------|-----------|
| `focus:session:{userId}` | String (JSON) | `FocusSession` serializada, TTL 24h |
| `focus:active-sessions` | Set | Set de `userId` con sesión activa |

**Métodos:**
- `save(FocusSession)` — serializa a JSON, guarda con TTL 24h, añade userId al Set
- `findByUserId(Integer)` → `Optional<FocusSession>`
- `delete(Integer userId)` — elimina la clave y borra del Set
- `findAllActiveUserIds()` → `Set<String>` — usado por el scheduler del Smart-Nudge

---

## 13. Migraciones Flyway

Flyway aplica las migraciones en orden ascendente de versión al arrancar la aplicación. Si una migración falla, queda registrada con `success = false` en `flyway_schema_history` y bloquea el arranque hasta que se repare manualmente.

### `V1__initial_schema.sql`
Schema completo inicial:
- Tablas: `users`, `tasks`, `task_logs`, `categories`, `category_points_config`, `gamification_events`, `level_thresholds`
- Triggers: `fn_check_non_negotiable_limit` (límite 3 NNs por día), `fn_create_category_points_config` (crea config al crear categoría)
- Índices sobre columnas de alta frecuencia de consulta

### `V2__seed_categories.sql`
Inserta las 8 categorías de sistema predefinidas (Trabajo, Personal, Salud, etc.).

### `V3__overdue_tasks.sql` *(v1.3)*
```sql
-- Trazabilidad de diferimientos: FK self-referencial
ALTER TABLE tasks
    ADD COLUMN IF NOT EXISTS parent_task_id INTEGER
    REFERENCES tasks(task_id) ON DELETE SET NULL;

-- Agregar DEFERRED al CHECK constraint
-- (status es VARCHAR(20), no enum nativo de PostgreSQL)
ALTER TABLE tasks DROP CONSTRAINT IF EXISTS tasks_status_check;
ALTER TABLE tasks
    ADD CONSTRAINT tasks_status_check
    CHECK (status IN ('RAW', 'PENDING', 'IN_PROGRESS', 'PAUSED', 'COMPLETED', 'DEFERRED'));
```

> **Nota de diseño:** el constraint `tasks_status_check` es el nombre auto-generado por PostgreSQL para un `CHECK` anónimo. La migración usa `DROP/ADD` en lugar de `ALTER TYPE` porque `status` es `VARCHAR(20)` — `ALTER TYPE` solo aplica a tipos enum nativos de PostgreSQL.

> **Idempotencia:** `ADD COLUMN IF NOT EXISTS` permite re-ejecutar la migración sin error en caso de necesitar repair manual en `flyway_schema_history`.

---

## 14. Mapeo de Casos de Uso

| Caso de Uso (PRD) | Servicio | Controller | Endpoint |
|-------------------|----------|------------|----------|
| US-01: Quick-In <150ms | `TaskService.quickCreate()` | `TaskController` | POST `/tasks/quick` |
| US-06: 3 No Negociables (doble capa) | `TaskService.create()` + Trigger | `TaskController` | POST `/tasks` |
| US-06: Contenedor semanal | `PlanningService.assignToWeek()` | `PlanningController` | PUT `/planning/tasks/{id}/week` |
| US-09: Modo Enfoque — inicio | `FocusTimerService.start()` | `FocusController` | POST `/focus/start` |
| US-09: Modo Enfoque — pausa | `FocusTimerService.pause()` | `FocusController` | POST `/focus/pause` |
| US-09: Modo Enfoque — reanudar | `FocusTimerService.resume()` | `FocusController` | POST `/focus/resume` |
| US-10: Smart-Nudge (10 min) | `FocusTimerService.checkInactivity()` | `FocusWebSocketController` | WS `/user/queue/focus` |
| US-10: Auto-pause (12 min) | `FocusTimerService.checkInactivity()` | — | WS push automático |
| US-13: Registro esfuerzo + humor | `FocusTimerService.stop()` | `FocusController` | POST `/focus/stop` |
| US-24: Visualizar rezagadas *(v1.3)* | `PlanningService.getOverdueTasks()` | `PlanningController` | GET `/planning/overdue` |
| US-25: Retomar rezagada *(v1.3)* | `PlanningService.deferTask()` | `PlanningController` | POST `/planning/tasks/{id}/defer` |
| RNF-01: Quick-In <150ms | `TaskService.quickCreate()` | `TaskController` | POST `/tasks/quick` |
| RNF-03: WebSocket <50ms | STOMP in-memory broker | `FocusWebSocketController` | WS |
| RNF-05: JWT 1h + Refresh 7d | `JwtUtils` | `AuthController` | POST `/auth/login` |
| RNF-08: Timer persiste sin cliente | `FocusSessionRepository` (Redis) | `FocusController` | GET `/focus/session` |
| RNF-12: Defer <200ms *(v1.3)* | `PlanningService.deferTask()` | `PlanningController` | POST `/planning/tasks/{id}/defer` |
| RNF-13: Atomicidad defer *(v1.3)* | `@Transactional` en `deferTask()` | — | — |
| Dashboard Intención vs Realidad | `AnalyticsService.getWeeklyIntention()` | `AnalyticsController` | GET `/analytics/weekly` |
| Índice de Flow | `AnalyticsService.getFlowIndex()` | `AnalyticsController` | GET `/analytics/flow-index` |
| Gamificación — XP/nivel/streak | `GamificationService.onTaskCompleted()` | `GamificationController` | Automático (evento) |
| Recuperación tras desconexión | `FocusTimerService.getSession()` | `FocusController` | GET `/focus/session` |

---

## 15. Flujos Principales

### Flujo de autenticación

```
POST /auth/register
  → AuthController.register()
  → Verifica unicidad (email, username)
  → BCrypt hash del password
  → Persiste User en BD
  → Genera accessToken + refreshToken
  → 201 Created { AuthResponse }

POST /auth/login
  → AuthController.login()
  → AuthenticationManager.authenticate()
  → DaoAuthenticationProvider verifica BCrypt
  → Genera accessToken + refreshToken
  → 200 OK { AuthResponse }
```

### Flujo completo de una tarea

```
Quick-In                         Enriquecer                    Planificar
POST /tasks/quick [RAW]  →  PUT /tasks/{id} [RAW]  →  PUT /planning/tasks/{id}/week [PENDING]
                                                               ↓
                                               Modo Enfoque
                                    POST /focus/start [IN_PROGRESS]
                                               ↓
                                    (heartbeats cada 30s)
                                               ↓
                                    POST /focus/stop → task_log persiste
                                               ↓
                                    PATCH /tasks/{id}/status COMPLETED
                                               ↓
                                    [AFTER_COMMIT] GamificationService
                                    → XP + nivel + streak
```

### Flujo de diferimiento de tarea rezagada *(v1.3)*

```
GET /planning/overdue
  → PlanningService.getOverdueTasks()
  → TaskRepository.findOverdueTasks(userId, currentMonday)
  → Devuelve [Task] con status PENDING/IN_PROGRESS/PAUSED y planning_week < hoy
  → 200 OK [TaskResponse]

POST /planning/tasks/{id}/defer
  → PlanningService.deferTask(taskId, userId)
  → Valida: tarea existe + ownership + es rezagada + estado deferrable
  → @Transactional {
      original.status = DEFERRED
      clon = Task { ...metadata, status=RAW, parentTaskId=original.taskId }
      save(original) + save(clon)
    }
  → 200 OK { TaskResponse del clon }
  → El clon aparece en GET /tasks?status=RAW (Inbox)
```

### Flujo de gamificación (desacoplado)

```
TaskService.updateStatus(COMPLETED)
  └─► eventPublisher.publishEvent(TaskCompletedEvent)
        └─► [AFTER_COMMIT, tx REQUIRES_NEW]
            GamificationService.onTaskCompleted()
              ├─► calculateXp() → base × nn × happy
              ├─► save GamificationEvent(TASK_COMPLETED)
              ├─► user.experiencePoints += xp
              ├─► checkLevelUp() → save LEVEL_UP si corresponde
              └─► updateStreak() → save STREAK_INCREMENT o STREAK_RESET
```

---

## 16. Decisiones de Diseño

| Decisión | Alternativa considerada | Motivo de la elección |
|----------|------------------------|----------------------|
| **Records para DTOs** | Clases con Lombok | Inmutabilidad garantizada, menos código |
| **JSONB para rawData** | Columnas separadas | Fricción cero en Quick-In — captura sin estructura previa |
| **Redis para FocusSession** | Base de datos relacional | El timer es estado efímero de alta frecuencia; no necesita ACID |
| **Spring Events para gamificación** | Llamada directa desde TaskService | Desacoplamiento — TaskService no sabe nada de puntos ni streaks |
| **AFTER_COMMIT + REQUIRES_NEW** | @EventListener simple | Garantiza que la tarea esté persistida y abre tx propia para gamificación |
| **`planning_week` inmutable** | Actualizable | Es la base del analytics de Intención vs Realidad — cambiarla destruiría las métricas |
| **Clonar/diferir para rezagadas** *(v1.3)* | Re-planificar cambiando `planning_week` | Preserva el histórico de intenciones para analytics; la tarea original en DEFERRED registra qué se prometió y no se cumplió |
| **DEFERRED como estado terminal** *(v1.3)* | Reactivar la original | Un DEFERRED no debe volver a activarse — su clon es la continuación. Esto mantiene la trazabilidad limpia |
| **parentTaskId FK nullable** *(v1.3)* | Tabla separada de linaje | Suficiente para los casos de uso actuales (n niveles de diferimiento se rastrean siguiendo la cadena) |
| **BCrypt strength 12** | Strength menor | Balance entre seguridad y tiempo de hashing aceptable para registro/login |
| **`duration_seconds` GENERATED** | Calculado en Java | PostgreSQL calcula automáticamente y garantiza consistencia |
| **Trigger `fn_check_non_negotiable_limit`** | Validación solo en servicio | La BD es la última línea de defensa ante inserciones directas |
| **CHECK constraint vs enum nativo** | `CREATE TYPE task_status AS ENUM` | Más fácil de evolucionar: `ALTER TYPE` en enums nativos requiere `pg_catalog` en versiones antiguas o `ADD VALUE` sin transacción |

---

*Documento generado como parte del desarrollo de MindFlow v1.3 — Fase 3 parcial (S9–S11 + overdue tasks completados).*