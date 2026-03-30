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
Un panel de "Bandeja de entrada" agrupa todo lo capturado. Cuando estés listo, asignas contexto, prioridad y esfuerzo estimado — en el momento adecuado, no en el momento del impulso.

### 3. Los 3 No Negociables
Cada día, el sistema te invita a elegir **máximo 3 tareas críticas**. El resto se oculta. Terminar esas 3 es una victoria. Sin culpa. Sin agobio.

### 4. Modo Enfoque
Cuando inicias el cronómetro de una tarea, la interfaz se limpia: desaparecen listas, notificaciones y distracciones. Solo existe lo que estás haciendo ahora. Si te alejas 10 minutos sin interactuar, el sistema te pregunta suavemente: *"¿Sigues aquí?"*

### 5. Aprende de tus patrones
Al terminar cada tarea registras (en segundos) qué tan pesada fue mentalmente y cómo te sentiste. Con el tiempo, MindFlow te muestra en qué horarios produces más, qué tipo de trabajo te drena y dónde está tu zona de Flow real.

### 6. Productividad que se siente como un juego
Cada tarea completada suma XP. Las rachas de días consistentes se acumulan. Los logros se desbloquean. No para competir con nadie — para que tu cerebro conecte esfuerzo con recompensa y quiera volver mañana.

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
| API en tiempo real | WebSockets (STOMP) |
| Frontend | Next.js 14 + React + Tailwind CSS |
| Base de datos | PostgreSQL 15 |
| Caché / Timer | Redis 7 |
| Autenticación | Spring Security + JWT |
| Migraciones | Flyway |
| Infraestructura | Docker + Docker Compose |

---

## Arquitectura

```
[ Next.js 14 ]
      ↓
[ Spring Cloud Gateway + JWT ]
      ↓
┌─────────────┬──────────────┬────────────────┬─────────────────┐
│ Task Service│ Focus Timer  │ Planning Service│ Gamification    │
│ (CRUD +     │ (WebSockets +│ (No Negociables│ (XP, Streaks,   │
│  estados)   │  heartbeat)  │  + workload)   │  Achievements)  │
└─────────────┴──────────────┴────────────────┴─────────────────┘
      ↓
[ PostgreSQL 15 ]  +  [ Redis 7 ]
```

---

## Arranque local

### Prerequisitos
- Docker Desktop
- Java 17 (Temurin recomendado)
- Node.js 20+
- VSCode con las extensiones recomendadas (el workspace las sugiere automáticamente)

### 1. Clonar y configurar entorno
```bash
git clone <repo>
cd mindflow
cp .env.example .env
```

### 2. Levantar la base de datos y caché
```bash
docker compose up -d
```

PostgreSQL y Redis quedan disponibles en `localhost:5432` y `localhost:6379` respectivamente. El schema se aplica automáticamente en el primer arranque.

### 3. Arrancar el backend
Desde VSCode: `Cmd+Shift+D` → `MindFlow API — Run` → ▶

O desde la terminal:
```bash
cd backend
JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-17.jdk/Contents/Home ./mvnw spring-boot:run
```

### 4. Verificar que todo funciona
```
GET http://localhost:8080/api/v1/health
```
Respuesta esperada: `{ "status": "UP" }`

Documentación interactiva de la API: `http://localhost:8080/swagger-ui.html`

---

## Roadmap

| Fase | Semanas | Estado |
|------|---------|--------|
| Cimientos (entorno, BD, Auth) | S1–S3 | En progreso |
| Core Backend (Task, Timer, Planning, Gamification, Analytics) | S4–S8 | Pendiente |
| Frontend AI-first (Next.js, UI completa) | S9–S14 | Pendiente |
| Deploy (Railway + Vercel + CI/CD) | S15–S17 | Pendiente |

---

## Estructura del proyecto

```
mindflow/
├── backend/                  ← API Spring Boot
│   ├── src/
│   │   ├── main/java/com/negrete/mindflow/
│   │   │   ├── config/       ← Security, WebSocket, CORS
│   │   │   ├── controller/   ← Endpoints REST
│   │   │   ├── service/      ← Lógica de negocio
│   │   │   ├── repository/   ← Acceso a datos (JPA)
│   │   │   ├── entity/       ← Entidades de BD
│   │   │   └── dto/          ← Request / Response objects
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/migration/ ← Scripts Flyway versionados
│   └── http/                 ← Pruebas de API (REST Client VSCode)
├── init/
│   └── 01_schema.sql         ← Schema inicial (Docker)
├── docs/                     ← Documentación del proyecto
├── docker-compose.yml
└── .env.example
```

---

## Autor

**José Luis Negrete** — [github.com/luisnegrete](https://github.com/luisnegrete)

---

*MindFlow v1.2 — Marzo 2026*
