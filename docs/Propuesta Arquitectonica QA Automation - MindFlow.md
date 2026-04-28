# Propuesta Arquitectónica — Automatización QA MindFlow

**Proyecto:** MindFlow — Productivity App  
**Versión:** 1.0  
**Fecha:** Abril 2026  
**Autor:** José Luis Negrete  
**Stack bajo prueba:** Spring Boot 3.3.5 / Java 17 · Next.js 14 / TypeScript 5 · PostgreSQL · Redis  

---

## Tabla de Contenidos

1. [Contexto y alcance](#1-contexto-y-alcance)
2. [Estrategia general de testing](#2-estrategia-general-de-testing)
3. [Proyecto 1 — Suite de API con RestAssured](#3-proyecto-1--suite-de-api-con-restassured)
4. [Proyecto 2 — Suite E2E con Playwright](#4-proyecto-2--suite-e2e-con-playwright)
5. [Integración CI/CD](#5-integración-cicd)
6. [Alternativas consideradas](#6-alternativas-consideradas)
7. [Matriz de decisión](#7-matriz-de-decisión)
8. [Roadmap de implementación](#8-roadmap-de-implementación)

---

## 1. Contexto y alcance

MindFlow es una aplicación de productividad personal cuyo MVP ha concluido con los siguientes módulos implementados:

| Módulo | Endpoints | Complejidad |
|--------|-----------|-------------|
| Auth | `POST /register`, `/login`, `/refresh` | JWT + refresh token |
| Tasks | 7 endpoints — CRUD + máquina de estados (RAW → COMPLETED) | Transiciones con restricciones |
| Planning | 5 endpoints — asignación semanal, defer, smart-pick, overdue | Lógica de fechas + clonado de tareas |
| Focus | 7 endpoints — start/pause/resume/stop/abandon/heartbeat/session | Redis + WebSocket STOMP |
| Gamification | 1 endpoint — summary XP/nivel/streak | Eventos asíncronos post-commit |
| Analytics | 6 endpoints — summary/weekly/flow-index/categories/sessions/incomplete | Consultas de agregación |
| Categories | 1 endpoint — listar 8 categorías del sistema | Solo lectura |

El frontend consume esta API mediante Next.js 14 con rutas internacionalizadas (ES/EN), autenticación por cookie HttpOnly y WebSocket para sesiones de enfoque en tiempo real.

### Alcance de los proyectos QA

- **Proyecto Backend (`qa-api`)**: pruebas de API REST (contrato, lógica de negocio, seguridad, casos límite)
- **Proyecto Frontend (`qa-e2e`)**: pruebas end-to-end de UI (flujos críticos, internacionalización, responsive)
- **Fuera de alcance v1.0**: pruebas de carga/performance, pruebas de accesibilidad automatizadas, pruebas de WebSocket directas

---

## 2. Estrategia general de testing

Se adopta la **pirámide de testing** clásica adaptada al stack de MindFlow:

```
         ╔══════════╗
         ║   E2E    ║  ← qa-e2e (Playwright)  ~20% — flujos críticos de usuario
        ╔╩══════════╩╗
        ║  API/Integ ║  ← qa-api (RestAssured) ~50% — contrato, lógica, seguridad
       ╔╩════════════╩╗
       ║ Unit/Service  ║  ← Spring Boot tests ya existentes ~30%
       ╚══════════════╝
```

### Principios guía

1. **Tests independientes por defecto.** Cada test gestiona su propio estado (crear usuario → operar → limpiar). No se asume estado global de BD.
2. **Datos de prueba aislados.** Cada ejecución crea un usuario único con email `test+{uuid}@mindflow.dev` para evitar colisiones.
3. **Sin mocks en los tests de API.** RestAssured habla directamente con el servidor levantado; los mocks quedan para los unit tests del backend.
4. **Contratos explícitos.** Los asserts validan estructura del response (campos, tipos, rangos) no solo el HTTP status.
5. **Fallos descriptivos.** Cada test fallido debe indicar qué campo falló y el valor recibido vs esperado.

---

## 3. Proyecto 1 — Suite de API con RestAssured

### 3.1 Tecnologías

| Tecnología | Versión | Rol |
|------------|---------|-----|
| **Java** | 17 LTS | Lenguaje base (mismo que el backend) |
| **Maven** | 3.9.x | Build & gestión de dependencias |
| **RestAssured** | 5.4.x | Cliente HTTP DSL para tests de API |
| **JUnit 5 (Jupiter)** | 5.10.x | Runner de tests, anotaciones, extensiones |
| **Testcontainers** | 1.19.x | PostgreSQL + Redis en Docker para entorno aislado |
| **Allure** | 2.27.x | Reporte HTML enriquecido con capturas y logs |
| **Lombok** | 1.18.x | Reducción de boilerplate en POJOs de request/response |
| **Jackson** | 2.17.x | Serialización/deserialización JSON |
| **AssertJ** | 3.25.x | Aserciones fluidas y mensajes de error legibles |
| **Java Faker** | 1.0.x | Generación de datos de prueba realistas |
| **dotenv-java** | 3.x | Carga de variables de entorno por ambiente |

### 3.2 Estructura del proyecto

```
qa-api/
├── pom.xml
├── .env.local                       # vars locales (gitignored)
├── .env.example                     # plantilla de vars requeridas
├── allure.properties
│
└── src/
    ├── main/java/com/mindflow/qa/
    │   ├── config/
    │   │   ├── Environment.java     # carga .env, expone baseUrl, dbUrl, etc.
    │   │   └── RestConfig.java      # RequestSpecification base (baseUrl, logs)
    │   ├── helpers/
    │   │   ├── AuthHelper.java      # register+login, devuelve tokens
    │   │   └── TaskHelper.java      # crear tarea en estado deseado (PENDING, etc.)
    │   ├── models/
    │   │   ├── request/             # POJOs de request body (TaskRequest, etc.)
    │   │   └── response/            # POJOs de response (TaskResponse, etc.)
    │   └── utils/
    │       ├── DataFactory.java     # genera emails únicos, títulos, fechas
    │       └── Assertions.java      # aserciones reutilizables entre suites
    │
    └── test/java/com/mindflow/qa/
        ├── BaseTest.java            # @BeforeEach: crea usuario + token; @AfterEach: cleanup
        ├── auth/
        │   ├── RegisterTest.java
        │   └── LoginTest.java
        ├── tasks/
        │   ├── TaskCrudTest.java
        │   ├── TaskStatusTest.java   # transiciones de estado
        │   └── TaskSecurityTest.java # acceso entre usuarios
        ├── planning/
        │   ├── WeekAssignTest.java
        │   ├── SmartPickTest.java
        │   └── DeferTest.java
        ├── focus/
        │   ├── FocusLifecycleTest.java  # start→pause→resume→stop
        │   ├── FocusHeartbeatTest.java
        │   └── FocusSecurityTest.java
        ├── gamification/
        │   └── GamificationTest.java
        ├── analytics/
        │   └── AnalyticsTest.java
        ├── categories/
        │   └── CategoriesTest.java
        └── e2e/
            ├── TaskCompletionFlowTest.java   # Quick-In → planificar → focus → completar
            └── FocusSessionFlowTest.java     # sesión completa con verificación de XP
```

### 3.3 Patrones de diseño

#### BaseTest — aislamiento por usuario

```java
// Cada clase de test hereda de BaseTest.
// @BeforeEach crea un usuario fresco con su propio token.
// @AfterEach puede limpiar recursos si el test los dejó creados.
public abstract class BaseTest {

    protected String accessToken;
    protected String userId;
    protected RequestSpecification spec;

    @BeforeEach
    void setUp() {
        UserCredentials creds = DataFactory.uniqueUser();
        AuthHelper.register(creds);
        accessToken = AuthHelper.login(creds).accessToken();
        spec = RestConfig.authenticatedSpec(accessToken);
    }
}
```

#### RequestSpecification base

```java
// RestConfig.java
public static RequestSpecification authenticatedSpec(String token) {
    return given()
        .baseUri(Environment.get("BASE_URL"))
        .basePath("/api/v1")
        .header("Authorization", "Bearer " + token)
        .contentType(ContentType.JSON)
        .log().ifValidationFails();
}
```

#### Helpers de estado previo

```java
// TaskHelper.java — crea una tarea en el estado deseado para el test
public static TaskResponse createPendingTask(RequestSpecification spec) {
    TaskResponse raw = createRawTask(spec);
    return transitionTo(spec, raw.taskId(), "PENDING");
}
```

### 3.4 Gestión de entornos

```properties
# .env.local
BASE_URL=http://localhost:8080
DB_URL=jdbc:postgresql://localhost:5432/mindflow
REDIS_URL=redis://localhost:6379

# .env.ci  (usado en GitHub Actions)
BASE_URL=http://app:8080
DB_URL=jdbc:postgresql://postgres:5432/mindflow_test
REDIS_URL=redis://redis:6379
```

Con Testcontainers se puede ejecutar la suite en modo **standalone** (sin depender de un servidor externo):

```java
@Testcontainers
class FocusLifecycleTest extends BaseTest {
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:7-alpine").withExposedPorts(6379);
}
```

### 3.5 Cobertura objetivo por módulo

| Módulo | Happy path | Error path | Seguridad |
|--------|-----------|------------|-----------|
| Auth | ✓ register, login, refresh | ✓ email dup, pwd corto, creds inválidas | — |
| Tasks | ✓ CRUD completo, transiciones | ✓ transición inválida, NN limit, body vacío | ✓ acceso cross-user → 404 |
| Planning | ✓ assign, defer, smart-pick, overdue | ✓ fecha fuera de semana, defer no-overdue | ✓ defer tarea de otro user |
| Focus | ✓ ciclo completo, heartbeat, session | ✓ doble start, pause-pause, stop rango | ✓ sin token → 401 |
| Gamification | ✓ summary XP tras completar | ✓ usuario sin historial | ✓ sin token |
| Analytics | ✓ todos los endpoints | ✓ usuario sin datos | ✓ sin token |
| Categories | ✓ lista 8 categorías | — | ✓ sin token → 401 |

---

## 4. Proyecto 2 — Suite E2E con Playwright

### 4.1 Tecnologías

| Tecnología | Versión | Rol |
|------------|---------|-----|
| **Node.js** | 20 LTS | Runtime |
| **TypeScript** | 5.x | Tipado estático, mismo lenguaje que el frontend |
| **@playwright/test** | 1.44.x | Framework E2E: runner, fixtures, assertions, trazas |
| **Allure Playwright** | 2.x | Reporte enriquecido con screenshots y vídeos |
| **@faker-js/faker** | 9.x | Generación de datos de prueba |
| **dotenv** | 16.x | Variables de entorno por ambiente |
| **axe-playwright** | 2.x | Verificación básica de accesibilidad (WCAG AA) |

### 4.2 Estructura del proyecto

```
qa-e2e/
├── playwright.config.ts             # config global: baseURL, retries, reporteros
├── tsconfig.json
├── package.json
├── .env.local                       # gitignored
├── .env.example
│
├── fixtures/
│   ├── auth.fixture.ts              # fixture que inyecta página ya autenticada
│   └── index.ts                     # re-exporta todos los fixtures
│
├── pages/                           # Page Object Model
│   ├── BasePage.ts                  # navegación, waits comunes
│   ├── LoginPage.ts
│   ├── RegisterPage.ts
│   ├── DashboardPage.ts
│   ├── InboxPage.ts                 # Quick-In, lista de tareas
│   ├── WeeklyPage.ts                # vista semanal + drag & drop
│   ├── FocusPage.ts                 # timer, controles start/pause/stop
│   ├── GamificationPage.ts          # XP bar, nivel, streak
│   └── SettingsPage.ts
│
├── helpers/
│   ├── ApiHelper.ts                 # llamadas REST directas para setup/teardown
│   └── DataFactory.ts              # genera usuarios, tareas, fechas
│
├── tests/
│   ├── auth/
│   │   ├── login.spec.ts
│   │   └── register.spec.ts
│   ├── tasks/
│   │   ├── quick-in.spec.ts
│   │   ├── task-edit.spec.ts
│   │   └── task-status.spec.ts
│   ├── weekly/
│   │   ├── weekly-view.spec.ts
│   │   └── drag-drop.spec.ts
│   ├── focus/
│   │   ├── focus-timer.spec.ts      # start → pause → resume → stop
│   │   └── focus-notifications.spec.ts
│   ├── gamification/
│   │   └── xp-progression.spec.ts
│   ├── i18n/
│   │   └── locale-switch.spec.ts   # verifica ES/EN en páginas clave
│   └── e2e/
│       ├── task-completion-flow.spec.ts   # flujo completo de productividad
│       └── weekly-planning-flow.spec.ts
│
└── utils/
    ├── waitForApi.ts                # esperar respuesta de red antes de assert
    └── dateUtils.ts
```

### 4.3 Patrones de diseño

#### Page Object Model

```typescript
// pages/InboxPage.ts
export class InboxPage extends BasePage {
  readonly quickInInput = this.page.getByPlaceholder(/escribe una tarea/i);
  readonly taskList      = this.page.getByTestId('task-list');

  async addTask(title: string) {
    await this.quickInInput.fill(title);
    await this.quickInInput.press('Enter');
    await this.page.waitForResponse((r) => r.url().includes('/tasks/quick') && r.ok());
  }

  taskByTitle(title: string) {
    return this.taskList.getByText(title);
  }
}
```

#### Auth Fixture — reutilizar sesión autenticada

```typescript
// fixtures/auth.fixture.ts
// Crea usuario vía API, guarda el storageState (cookies) y reutiliza por suite.
export const test = base.extend<{ authenticatedPage: Page }>({
  authenticatedPage: async ({ browser }, use) => {
    const user = DataFactory.uniqueUser();
    await ApiHelper.register(user);
    const context = await browser.newContext({ storageState: await ApiHelper.loginAndGetState(user) });
    const page = await context.newPage();
    await use(page);
    await ApiHelper.deleteUser(user);
    await context.close();
  },
});
```

#### Estrategia de setup/teardown vía API

Los tests E2E no navegan por pantallas para crear estado previo. Usan `ApiHelper` para llamadas REST directas:

```typescript
// tests/focus/focus-timer.spec.ts
test.beforeEach(async ({ authenticatedPage }) => {
  // Crea tarea en estado PENDING vía API, no via UI
  taskId = await ApiHelper.createPendingTask(accessToken, 'Revisar PR de backend');
});
```

Esto mantiene los tests rápidos y enfocados en la interacción UI, no en la preparación de datos.

### 4.4 Configuración multi-entorno

```typescript
// playwright.config.ts
export default defineConfig({
  use: {
    baseURL: process.env.BASE_URL ?? 'http://localhost:3000',
    trace: 'on-first-retry',
    screenshot: 'only-on-failure',
    video: 'retain-on-failure',
    locale: 'es-MX',
  },
  projects: [
    { name: 'chromium', use: { ...devices['Desktop Chrome'] } },
    { name: 'firefox',  use: { ...devices['Desktop Firefox'] } },
    { name: 'mobile',   use: { ...devices['iPhone 14'] } },
  ],
  reporter: [
    ['html', { outputFolder: 'playwright-report' }],
    ['allure-playwright'],
  ],
});
```

### 4.5 Flujos E2E críticos a cubrir

| Flujo | Pasos | Verificación clave |
|-------|-------|-------------------|
| **Task Completion** | Quick-In → editar prioridad → asignar semana → iniciar focus → stop → completar | XP aumentó, task en COMPLETED, elapsed seconds en tarjeta |
| **Weekly Planning** | Login → arrastrar tareas al día → verificar capacidad diaria | Indicador de capacidad se actualiza |
| **Focus Session** | Iniciar timer → pausar → reanudar → stop con cognitive load | Timer muestra tiempo correcto, estado persiste en reload |
| **Locale Switch** | Cambiar idioma ES ↔ EN | Labels en idioma correcto, rutas actualizadas |
| **Auth Flow** | Register → Login → Logout | Redirecciones correctas, cookie limpiada |

---

## 5. Integración CI/CD

### Pipeline GitHub Actions propuesto

```
┌─────────────────────────────────────────────┐
│                  on: push / PR              │
└───────────────────────┬─────────────────────┘
                        │
         ┌──────────────┴──────────────┐
         ▼                             ▼
   ┌───────────┐                 ┌───────────┐
   │  backend  │                 │  frontend │
   │  build +  │                 │  build +  │
   │unit tests │                 │lint + tsc │
   └─────┬─────┘                 └─────┬─────┘
         │                             │
         └──────────────┬──────────────┘
                        ▼
              ┌──────────────────┐
              │  docker-compose  │
              │  (app + pg + redis)│
              └────────┬─────────┘
                       │
         ┌─────────────┴──────────────┐
         ▼                            ▼
   ┌───────────┐                ┌───────────┐
   │  qa-api   │                │  qa-e2e   │
   │RestAssured│                │Playwright │
   └─────┬─────┘                └─────┬─────┘
         │                            │
         └──────────────┬─────────────┘
                        ▼
              ┌──────────────────┐
              │  Allure Report   │
              │  publicado en    │
              │  GitHub Pages    │
              └──────────────────┘
```

---

## 6. Alternativas consideradas

### 6.1 Alternativas para la suite de API Backend

| Herramienta | Ventajas | Desventajas | Veredicto |
|-------------|----------|-------------|-----------|
| **RestAssured** ✅ | DSL fluido para REST, integración nativa con JUnit 5, amplio ecosistema Java, mismo lenguaje que el backend | Verboso para tests complejos, curva inicial | **Seleccionado** |
| **Karate DSL** | Sintaxis Gherkin sin código Java, ideal para QA no-técnico, soporta WebSocket | Mezcla DSL/Java dificulta lógica compleja, menos control tipado | Descartado: el equipo tiene perfil técnico Java |
| **Spring Boot Test** (`@SpringBootTest`) | Integrado en el backend, sin servidor externo, acceso directo a beans | No valida HTTP headers/serialization real, acoplado al código fuente | Complementario, no reemplaza |
| **Postman/Newman** | Reutiliza colecciones Bruno existentes, zero code | Sin versioning real, difícil lógica condicional, reportes básicos | Descartado como suite principal |
| **Gatling** | Tests de carga + funcionales | Orientado a performance, DSL Scala/Java menos intuitivo | Reservado para fase de load testing |

### 6.2 Alternativas para la suite E2E Frontend

| Herramienta | Ventajas | Desventajas | Veredicto |
|-------------|----------|-------------|-----------|
| **Playwright** ✅ | Auto-wait nativo, soporte multi-browser, TypeScript de primera clase, trazas y vídeos integrados, activo desarrollo | Más recursos que Cypress en CI | **Seleccionado** |
| **Cypress** | DX excelente, documentación exhaustiva, Component Testing integrado | Single-tab, sin soporte Firefox real hasta v12, modelo de pricing en Cypress Cloud | Descartado: limitaciones multi-tab para flujos de WebSocket |
| **Selenium / WebDriver** | Estándar de industria, soporte total de browsers | Verboso, manejo manual de waits, setup complejo | Descartado: DX inferior para un proyecto moderno |
| **TestCafé** | Sin dependencias de driver, fácil setup | Ecosistema pequeño, comunidad en declive | Descartado |
| **WebdriverIO** | Protocolo CDP + WebDriver, flexible | Configuración compleja, overhead de setup | Descartado para este alcance |

### 6.3 Alternativas para reporte de resultados

| Herramienta | Ventajas | Desventajas | Veredicto |
|-------------|----------|-------------|-----------|
| **Allure** ✅ | Reporte visual enriquecido, soporte para JUnit 5 y Playwright, historial de ejecuciones | Requiere servidor o gh-pages para hosting | **Seleccionado** |
| **ReportPortal** | Dashboard centralizado, AI para análisis de fallos, historial | Infraestructura pesada (Docker stack completo) | Reservado para escalar a múltiples proyectos |
| **HTML nativo de Playwright** | Zero config, integrado | Sin historial, sin integración con JUnit | Complementario (local dev) |
| **Extent Reports** | Muy visual, fácil integración Java | Sin soporte oficial Playwright, menos activo | Descartado |

### 6.4 Alternativas para gestión de datos de prueba

| Enfoque | Ventajas | Desventajas | Veredicto |
|---------|----------|-------------|-----------|
| **Usuario único por test (dinámico)** ✅ | Aislamiento total, sin conflictos entre tests paralelos | Más lento (register+login en cada test) | **Seleccionado** |
| **Dataset fijo en BD** | Tests más rápidos | Acoplamiento fuerte, difícil paralelizar | Descartado |
| **Mocks / WireMock** | Sin dependencia de backend real | No valida integración real | Solo para unit tests del frontend |
| **DB snapshots (Flyway + rollback)** | Reproducible | Complejo de gestionar en CI paralelo | Considerado para fase avanzada |

---

## 7. Matriz de decisión

| Criterio | Peso | RestAssured | Karate | Spring Test |
|----------|------|-------------|--------|-------------|
| Alineación con stack del equipo (Java) | 30% | 10 | 6 | 10 |
| Validación de contrato HTTP real | 25% | 10 | 9 | 4 |
| Facilidad de mantenimiento | 20% | 8 | 7 | 9 |
| Integración CI/CD | 15% | 9 | 8 | 9 |
| Soporte de reportes (Allure) | 10% | 9 | 7 | 6 |
| **Score ponderado** | | **9.4** | **7.4** | **7.7** |

| Criterio | Peso | Playwright | Cypress | Selenium |
|----------|------|------------|---------|----------|
| TypeScript nativo | 25% | 10 | 8 | 4 |
| Multi-browser real | 20% | 10 | 6 | 9 |
| Auto-wait y estabilidad | 25% | 10 | 9 | 5 |
| DX y velocidad de escritura | 15% | 9 | 10 | 5 |
| Soporte WebSocket/Tab | 15% | 9 | 5 | 7 |
| **Score ponderado** | | **9.7** | **7.7** | **5.9** |

---

## 8. Roadmap de implementación

### Sprint QA-1 — Fundamentos (1 semana)
- [x] Scaffolding `qa-api` (Maven, dependencias, `BaseTest`, `AuthHelper`, `DataFactory`)
- [ ] Scaffolding `qa-e2e` (Playwright config, fixtures de auth, `ApiHelper`, `BasePage`)
- [ ] Pipeline CI básico (build + smoke test en PR)
- [x] Suite Auth completa en `qa-api`

### Sprint QA-2 — Cobertura core (1 semana)
- [x] `qa-api`: Tasks (CRUD, transiciones, seguridad)
- [ ] `qa-api`: Planning (assign, defer, smart-pick)
- [ ] `qa-e2e`: Flujos Auth + Quick-In + Task Edit
- [ ] Allure Report publicado en GitHub Pages

### Sprint QA-3 — Módulos avanzados (1 semana)
- [x] `qa-api`: Focus (ciclo completo — start/pause/resume/stop/abandon/heartbeat/session)
- [ ] `qa-api`: Gamification + Analytics
- [ ] `qa-e2e`: Focus timer E2E
- [ ] `qa-e2e`: Vista semanal + drag & drop

### Sprint QA-4 — Calidad y cobertura final (1 semana)
- [ ] `qa-e2e`: Flujos E2E críticos completos
- [ ] `qa-e2e`: Tests i18n (ES/EN)
- [ ] `qa-e2e`: Tests mobile viewport
- [ ] Métricas de cobertura y reporte ejecutivo

---

*Documento generado como propuesta inicial. Los sprints y el alcance pueden ajustarse según la velocidad del equipo y prioridades del producto.*

---

## Historial de cambios

| Fecha | Descripción |
|-------|-------------|
| Abril 2026 | Scaffolding `qa-api` implementado: `Environment`, `RestConfig`, `BaseTest`, `AuthHelper`, `TaskHelper`, `DataFactory`, suites Auth/Tasks/Categories/Focus |
