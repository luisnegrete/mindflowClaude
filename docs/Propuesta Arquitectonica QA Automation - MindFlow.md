# Propuesta Arquitectónica — Automatización QA MindFlow

**Proyecto:** MindFlow — Productivity App  
**Versión:** 1.2  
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

1. **BDD con Gherkin.** Los escenarios se describen en archivos `.feature` en lenguaje natural (Given/When/Then), legibles por cualquier stakeholder. Las step definitions implementan esos pasos en código.
2. **Tests independientes por defecto.** Cada escenario gestiona su propio estado (crear usuario → operar → limpiar). No se asume estado global de BD.
3. **Datos de prueba aislados.** Cada ejecución crea un usuario único con email `test+{uuid}@mindflow.dev` para evitar colisiones.
4. **Sin mocks en los tests de API.** RestAssured habla directamente con el servidor levantado; los mocks quedan para los unit tests del backend.
5. **Contratos explícitos.** Los asserts validan estructura del response (campos, tipos, rangos) no solo el HTTP status.
6. **Fallos descriptivos.** Cada escenario fallido indica el paso exacto (Given/When/Then) y el valor recibido vs esperado.

---

## 3. Proyecto 1 — Suite de API con RestAssured

### 3.1 Tecnologías

| Tecnología | Versión | Rol |
|------------|---------|-----|
| **Java** | 17 LTS | Lenguaje base (mismo que el backend) |
| **Maven** | 3.9.x | Build & gestión de dependencias |
| **RestAssured** | 5.4.x | Cliente HTTP DSL para steps de API |
| **Cucumber Java** | 7.18.x | Motor BDD: parsea `.feature` y ejecuta step definitions |
| **Cucumber JUnit Platform Engine** | 7.18.x | Integración Cucumber ↔ JUnit Platform (runner) |
| **Cucumber PicoContainer** | 7.18.x | Inyección de dependencias entre clases de steps (contexto compartido) |
| **JUnit 5 (Jupiter)** | 5.10.x | Plataforma de ejecución de tests |
| **Allure Cucumber 7** | 2.27.x | Adaptador Allure para reportes enriquecidos con pasos Gherkin |
| **Testcontainers** | 1.19.x | PostgreSQL + Redis en Docker para entorno aislado |
| **Lombok** | 1.18.x | Reducción de boilerplate en POJOs de request/response |
| **Jackson** | 2.17.x | Serialización/deserialización JSON |
| **AssertJ** | 3.25.x | Aserciones fluidas y mensajes de error legibles |
| **Java Faker** | 1.0.x | Generación de datos de prueba realistas |
| **dotenv-java** | 3.x | Carga de variables de entorno por ambiente |

### 3.2 Estructura del proyecto

```
qa-api/
├── pom.xml
├── .env.local                            # vars locales (gitignored)
├── .env.example                          # plantilla de vars requeridas
│
└── src/
    ├── main/java/com/mindflow/qa/
    │   ├── config/
    │   │   ├── Environment.java          # carga .env, expone baseUrl
    │   │   └── RestConfig.java           # RequestSpecification base + autenticada
    │   ├── helpers/
    │   │   ├── AuthHelper.java           # register+login, devuelve tokens
    │   │   ├── TaskHelper.java           # crea tarea en estado deseado (PENDING, etc.)
    │   │   └── DbFixtureHelper.java      # acceso JDBC directo para inyectar estado de gamificación (streak, XP, level)
    │   ├── models/
    │   │   ├── request/                  # POJOs de request body
    │   │   └── response/                 # POJOs de response
    │   └── utils/
    │       └── DataFactory.java          # emails únicos, títulos, fechas con Faker
    │
    └── test/
        ├── java/com/mindflow/qa/
        │   ├── CucumberRunner.java       # @Suite + @SelectClasspathResource("features")
        │   ├── context/
        │   │   └── ScenarioContext.java  # estado compartido entre steps (token, spec, response, taskId)
        │   ├── hooks/
        │   │   └── TestHooks.java        # @Before: registerAndLogin → rellena ScenarioContext
        │   └── steps/
        │       ├── CommonSteps.java      # steps compartidos: "el usuario está autenticado", "la respuesta es {int}"
        │       ├── AuthSteps.java        # steps de /auth/register, /login, /refresh
        │       ├── TaskSteps.java        # steps de CRUD + transiciones de estado + seguridad cross-user
        │       ├── FocusSteps.java       # steps de start/pause/resume/stop/abandon/heartbeat/session
        │       ├── PlanningSteps.java    # steps de assign/week/overdue/defer/smart-pick
        │       ├── GamificationSteps.java # steps de GET /gamification/summary + fixtures XP/streak
        │       ├── AnalyticsSteps.java   # steps de GET /analytics/* + task_logs
        │       └── CategoriesSteps.java  # steps de GET /categories
        └── resources/
            ├── features/                 # archivos .feature (estructura plana por módulo)
            │   ├── auth.feature          # registro, login, refresh — 11 escenarios
            │   ├── tasks_crud.feature    # quick-in, CRUD completo
            │   ├── tasks_status.feature  # transiciones RAW→PENDING→IN_PROGRESS→COMPLETED
            │   ├── tasks_security.feature # cross-user + JWT tampering + health check — 6 escenarios
            │   ├── focus.feature         # ciclo completo: start/pause/resume/stop/abandon — 14 escenarios
            │   ├── categories.feature    # listar categorías del sistema — 2 escenarios
            │   ├── planning.feature      # asignación semanal, overdue, defer, smart-pick — 26 escenarios
            │   ├── gamification.feature  # XP, streak, penalizaciones, LEVEL_UP/DOWN — 12 escenarios
            │   ├── analytics.feature     # summary, weekly, flow-index, categories, sessions — 9 escenarios
            │   └── e2e.feature           # flujos de integración extremo a extremo — 3 escenarios
            └── logback-test.xml
```

### 3.3 Patrones de diseño

#### Feature file — escenarios en Gherkin

```gherkin
# features/auth/register.feature
Feature: Registro de usuario

  Scenario: Registro exitoso con datos válidos
    Given un usuario con datos únicos válidos
    When envía la solicitud de registro
    Then la respuesta tiene status 201
    And el cuerpo contiene un accessToken y refreshToken

  Scenario: Registro con email duplicado
    Given un usuario ya registrado
    When intenta registrarse con el mismo email
    Then la respuesta tiene status 409
```

#### ScenarioContext — estado compartido entre steps (PicoContainer)

```java
// context/ScenarioContext.java
// PicoContainer inyecta esta instancia en todas las clases de steps del mismo escenario.
public class ScenarioContext {
    public String accessToken;
    public String refreshToken;
    public RequestSpecification spec;
    public RequestSpecification secondSpec;   // para tests de seguridad cross-user
    public Response lastResponse;
    public RegisterRequest currentUser;
    public Integer lastTaskId;
    public Integer secondTaskId;
}
```

#### TestHooks — ciclo de vida del escenario

```java
// hooks/TestHooks.java
public class TestHooks {
    private final ScenarioContext ctx;

    public TestHooks(ScenarioContext ctx) { this.ctx = ctx; }

    @Before
    public void setUp() {
        RegisterRequest reg = DataFactory.uniqueRegisterRequest();
        AuthResponse auth = AuthHelper.registerAndLogin(reg);
        ctx.accessToken = auth.getAccessToken();
        ctx.refreshToken = auth.getRefreshToken();
        ctx.spec = RestConfig.authenticatedSpec(ctx.accessToken);
        ctx.currentUser = reg;
    }
}
```

#### Step definition — implementa los pasos Gherkin

Los steps usan anotaciones del paquete `io.cucumber.java.es` para que el texto en español del `.feature` compile sin adaptadores adicionales.

```java
// steps/CommonSteps.java — pasos reutilizables entre features
public class CommonSteps {
    private final ScenarioContext ctx;
    public CommonSteps(ScenarioContext ctx) { this.ctx = ctx; }

    @Dado("el usuario está autenticado")
    public void elUsuarioEstaAutenticado() {
        assertThat(ctx.accessToken).isNotNull();  // TestHooks ya registró+logueó
    }

    @Entonces("la respuesta es {int}")
    public void laRespuestaEs(int expectedStatus) {
        assertThat(ctx.lastResponse.getStatusCode()).isEqualTo(expectedStatus);
    }
}

// steps/AuthSteps.java
public class AuthSteps {
    private final ScenarioContext ctx;
    public AuthSteps(ScenarioContext ctx) { this.ctx = ctx; }

    @Cuando("un nuevo usuario realiza el registro")
    public void unNuevoUsuarioRealiza() {
        RegisterRequest req = DataFactory.uniqueRegisterRequest();
        ctx.lastResponse = given().spec(RestConfig.baseSpec())
                .body(req).post("/auth/register")
                .then().extract().response();
    }

    @Entonces("la respuesta contiene accessToken y refreshToken")
    public void bodyHasTokens() {
        assertThat(ctx.lastResponse.jsonPath().getString("accessToken")).isNotNull();
        assertThat(ctx.lastResponse.jsonPath().getString("refreshToken")).isNotNull();
    }
}
```

#### CucumberRunner — punto de entrada

```java
// CucumberRunner.java
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.mindflow.qa")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm,pretty")
public class CucumberRunner {}
```

#### Helpers de estado previo (sin cambios)

```java
// TaskHelper.java — prepara una tarea en el estado requerido por el escenario
public static TaskResponse createPendingTask(RequestSpecification spec) {
    TaskResponse raw = createRawTask(spec);
    return transitionTo(spec, raw.getTaskId(), "PENDING");
}
```

### 3.4 Gestión de entornos

#### Variables de entorno por perfil

```properties
# .env.local
BASE_URL=http://localhost:8080
DB_URL=jdbc:postgresql://localhost:5432/mindflow
REDIS_URL=redis://localhost:6379

# .env.qa  (usa docker-compose.qa.yml — backend en 8081)
BASE_URL=http://localhost:8081

# .env.ci  (usado en GitHub Actions)
BASE_URL=http://app:8080
DB_URL=jdbc:postgresql://postgres:5432/mindflow_test
REDIS_URL=redis://redis:6379
```

#### `docker-compose.qa.yml` — Ambiente QA aislado

Archivo en la raíz del repositorio que levanta un stack efímero dedicado a `qa-api`, sin interferir con el entorno de desarrollo local (puerto 8080):

| Servicio | Puerto host | Característica clave |
|----------|-------------|----------------------|
| `postgres-qa` | 5433 | tmpfs — datos en RAM, desaparecen al hacer `down` |
| `redis-qa` | — (solo red interna) | Sin persistencia (`--save` omitido, sin volumen) |
| `backend-qa` | 8081 | Imagen del `backend/Dockerfile`; Flyway aplica V1–V5 en BD vacía |

**Arranque:**
```bash
# Desde la raíz del repositorio
docker compose -f docker-compose.qa.yml up --build

# Apagar y limpiar datos (tmpfs se borra)
docker compose -f docker-compose.qa.yml down
```

**Ejecución de la suite contra este ambiente:**
```bash
# qa-api/.env.qa contiene BASE_URL=http://localhost:8081
cd qa-api
mvn test -DENV_FILE=.env.qa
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
| **@cucumber/cucumber** | 11.x | Motor BDD: parsea `.feature` y ejecuta step definitions |
| **@playwright/test** | 1.44.x | Gestión de browser/page para los steps E2E |
| **ts-node** | 10.x | Ejecución de TypeScript sin compilación previa |
| **allure-cucumberjs** | 2.x | Adaptador Allure para reportes con pasos Gherkin y screenshots |
| **@faker-js/faker** | 9.x | Generación de datos de prueba |
| **dotenv** | 16.x | Variables de entorno por ambiente |
| **axe-playwright** | 2.x | Verificación básica de accesibilidad (WCAG AA) |

### 4.2 Estructura del proyecto

```
qa-e2e/
├── cucumber.js                      # config Cucumber: features glob, steps, world, reporters
├── tsconfig.json
├── package.json
├── .env.local                       # gitignored
├── .env.example
│
├── features/                        # escenarios en Gherkin
│   ├── auth/
│   │   ├── login.feature
│   │   └── register.feature
│   ├── tasks/
│   │   ├── quick_in.feature
│   │   └── task_edit.feature
│   ├── weekly/
│   │   └── weekly_planning.feature
│   ├── focus/
│   │   └── focus_timer.feature
│   └── e2e/
│       └── task_completion_flow.feature  # flujo completo de productividad
│
├── steps/                           # implementaciones de pasos Gherkin
│   ├── auth.steps.ts
│   ├── tasks.steps.ts
│   ├── weekly.steps.ts
│   ├── focus.steps.ts
│   └── common.steps.ts             # pasos compartidos (login, navegación)
│
├── support/
│   ├── world.ts                     # CustomWorld: browser, page, context, apiToken
│   └── hooks.ts                     # Before/After: lanza browser, crea usuario, limpia
│
├── pages/                           # Page Object Model (sin cambios de interfaz)
│   ├── BasePage.ts
│   ├── LoginPage.ts
│   ├── InboxPage.ts
│   ├── WeeklyPage.ts
│   ├── FocusPage.ts
│   └── GamificationPage.ts
│
├── helpers/
│   ├── ApiHelper.ts                 # llamadas REST para setup/teardown vía API
│   └── DataFactory.ts
│
└── utils/
    ├── waitForApi.ts
    └── dateUtils.ts
```

### 4.3 Patrones de diseño

#### Feature file — escenario E2E en Gherkin

```gherkin
# features/focus/focus_timer.feature
Feature: Timer de sesión de enfoque

  Background:
    Given el usuario ha iniciado sesión
    And existe una tarea en estado PENDING

  Scenario: Ciclo completo start → pause → resume → stop
    When el usuario inicia la sesión de enfoque
    Then el timer muestra estado activo
    When el usuario pausa la sesión
    Then el timer muestra estado pausado
    When el usuario reanuda la sesión
    And detiene la sesión con carga cognitiva 3 y felicidad 4
    Then la tarea aparece como IN_PROGRESS
```

#### CustomWorld — contexto Playwright por escenario

```typescript
// support/world.ts
import { Browser, BrowserContext, Page, chromium } from '@playwright/test';
import { World, setWorldConstructor } from '@cucumber/cucumber';

export class CustomWorld extends World {
  browser!: Browser;
  context!: BrowserContext;
  page!: Page;
  accessToken!: string;

  async init() {
    this.browser = await chromium.launch();
    this.context = await this.browser.newContext({
      baseURL: process.env.BASE_URL ?? 'http://localhost:3000',
    });
    this.page = await this.context.newPage();
  }

  async dispose() {
    await this.context.close();
    await this.browser.close();
  }
}
setWorldConstructor(CustomWorld);
```

#### Hooks — ciclo de vida del escenario

```typescript
// support/hooks.ts
Before(async function (this: CustomWorld) {
  await this.init();
  const user = DataFactory.uniqueUser();
  await ApiHelper.register(user);
  this.accessToken = await ApiHelper.login(user);
});

After(async function (this: CustomWorld) {
  await this.dispose();
});
```

#### Step definitions — usan Page Objects

```typescript
// steps/focus.steps.ts
When('el usuario inicia la sesión de enfoque', async function (this: CustomWorld) {
  const focusPage = new FocusPage(this.page);
  await focusPage.startSession();
});

Then('el timer muestra estado activo', async function (this: CustomWorld) {
  const focusPage = new FocusPage(this.page);
  await focusPage.expectTimerActive();
});
```

#### Page Object Model (sin cambios de interfaz)

```typescript
// pages/InboxPage.ts
export class InboxPage extends BasePage {
  readonly quickInInput = this.page.getByPlaceholder(/escribe una tarea/i);

  async addTask(title: string) {
    await this.quickInInput.fill(title);
    await this.quickInInput.press('Enter');
    await this.page.waitForResponse((r) => r.url().includes('/tasks/quick') && r.ok());
  }
}
```

#### Estrategia de setup vía API (se mantiene)

Los steps no navegan por pantallas para crear estado previo. Usan `ApiHelper` para llamadas REST:

```typescript
// steps/common.steps.ts
Given('existe una tarea en estado PENDING', async function (this: CustomWorld) {
  await ApiHelper.createPendingTask(this.accessToken, 'Revisar PR de backend');
});
```

### 4.4 Configuración multi-entorno

```javascript
// cucumber.js
module.exports = {
  default: {
    require: ['support/hooks.ts', 'steps/**/*.steps.ts'],
    requireModule: ['ts-node/register'],
    format: [
      'progress-bar',
      'allure-cucumberjs/reporter',
    ],
    paths: ['features/**/*.feature'],
    worldParameters: {
      baseUrl:   process.env.BASE_URL    ?? 'http://localhost:3000',
      apiUrl:    process.env.API_URL     ?? 'http://localhost:8080',
    },
  },
};
```

Los browsers se lanzan dentro del `CustomWorld` por cada escenario. Para ejecutar en múltiples navegadores se parametriza a través de la variable `BROWSER`:

```typescript
// support/world.ts
const browserName = process.env.BROWSER ?? 'chromium';
this.browser = await { chromium, firefox, webkit }[browserName].launch();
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

### 6.5 Alternativas para definición de escenarios (BDD)

| Enfoque | Ventajas | Desventajas | Veredicto |
|---------|----------|-------------|-----------|
| **Cucumber + Gherkin** ✅ | Escenarios legibles por no-técnicos, trazabilidad directa con requisitos, ecosistema maduro en Java y TS | Overhead de mapear cada paso, verbosidad en flows complejos | **Seleccionado** |
| **JUnit 5 puro** | Sin overhead BDD, más rápido de escribir, refactoring más fácil | Tests solo legibles por desarrolladores, sin trazabilidad de negocio | Descartado como enfoque principal |
| **Karate DSL** | Gherkin sin Java extra, built-in para API | DSL propietario, difícil lógica compleja, sin soporte E2E UI | Descartado |
| **Serenity BDD** | Reportes narrativos, integra Cucumber + RestAssured | Más pesado que Cucumber vanilla, curva de aprendizaje mayor | Considerado para fase avanzada |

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
- [x] Scaffolding `qa-api` (Maven, dependencias, helpers `Auth`/`Task`/`DataFactory`, modelos request/response)
- [x] Migración a Cucumber BDD: `CucumberRunner`, `ScenarioContext` + `TestHooks` (PicoContainer), step definitions por módulo, `.feature` files — 38 escenarios totales
- [ ] Scaffolding `qa-e2e` (Playwright config, fixtures de auth, `ApiHelper`, `BasePage`)
- [ ] Pipeline CI básico (build + smoke test en PR)
- [x] Suite Auth completa en `qa-api` (`auth.feature` — 8 escenarios)

### Sprint QA-2 — Cobertura core (1 semana)
- [x] `qa-api`: Tasks CRUD (`tasks_crud.feature` — 8 escenarios)
- [x] `qa-api`: Transiciones de estado (`tasks_status.feature` — 6 escenarios)
- [x] `qa-api`: Seguridad cross-user (`tasks_security.feature` — 4 escenarios)
- [x] `qa-api`: Categories (`categories.feature` — 2 escenarios)
- [x] `qa-api`: Planning (assign, defer, smart-pick, overdue — `planning.feature` — 26 escenarios)
- [ ] `qa-e2e`: Flujos Auth + Quick-In + Task Edit
- [ ] Allure Report publicado en GitHub Pages

### Sprint QA-3 — Módulos avanzados (1 semana)
- [x] `qa-api`: Focus ciclo completo (`focus.feature` — 10 escenarios: start/pause/resume/stop/abandon/heartbeat/session)
- [x] `qa-api`: Gamification + Analytics (`gamification.feature` — 12 escenarios, `analytics.feature` — 9 escenarios)
- [x] `qa-api`: E2E flujos de integración (`e2e.feature` — 3 escenarios: productividad diaria, focus timer, diferimiento)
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
| Abril 2026 | Sprint QA-2/3: `planning.feature` (26 TCs), `gamification.feature` (12 TCs), `analytics.feature` (9 TCs), `e2e.feature` (3 TCs); `focus.feature` +5 TCs; `tasks_security` reestructurado +TC-SEC-002/004; nuevos steps `PlanningSteps`, `GamificationSteps`, `AnalyticsSteps`; `DbFixtureHelper` JDBC para gamificación |
| Abril 2026 | Sprint QA-1: scaffolding `qa-api`, migración a Cucumber BDD, 38 escenarios iniciales (AUTH, TASKS, FOCUS, CATEGORIES, SECURITY) |

---

## Historial de cambios

| Fecha | Descripción |
|-------|-------------|
| Abril 2026 | Añadido `docker-compose.qa.yml` (ambiente QA efímero: `postgres-qa` tmpfs puerto 5433, `redis-qa` sin persistencia, `backend-qa` puerto 8081 con Flyway V1–V5); `.env.qa` configurado con `BASE_URL=http://localhost:8081`; `.allure/` añadido a `qa-api/.gitignore` |
| Abril 2026 | Cucumber BDD completado en `qa-api`: `CommonSteps`+`AuthSteps`+`TaskSteps`+`FocusSteps`+`CategoriesSteps`, 6 `.feature` files (38 escenarios), `ScenarioContext` con 8 campos, `TestHooks` con `registerAndLogin`; fix gherkin exclusion en `allure-cucumber7-jvm`; estructura plana de features |
| Abril 2026 | Integración Cucumber: ambos proyectos adoptan BDD con `.feature` Gherkin; `qa-api` usa PicoContainer + ScenarioContext, `qa-e2e` usa CustomWorld Playwright; sección 6.5 añadida |
| Abril 2026 | Scaffolding `qa-api` implementado: `Environment`, `RestConfig`, `AuthHelper`, `TaskHelper`, `DataFactory`, suites Auth/Tasks/Categories/Focus |
