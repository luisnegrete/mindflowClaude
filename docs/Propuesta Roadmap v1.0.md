# Propuesta de Roadmap — MindFlow
## Versión 1.0

**Proyecto:** MindFlow — Sistema de Soporte Cognitivo  
**Documento:** Propuesta de Roadmap  
**Versión:** 1.0  
**Autor:** José Luis Negrete  
**Fecha:** Marzo 2026  
**Estado:** Activo

---

## Índice de Contenido

1. [Roadmap de Acción — Una sola persona, perfil backend](#1-roadmap-de-acción--una-sola-persona-perfil-backend)
2. [Cómo Usar el AI en Cada Fase — La Guía Práctica](#2-cómo-usar-el-ai-en-cada-fase--la-guía-práctica)

---

## 1. Roadmap de Acción — Una sola persona, perfil backend

La premisa central del plan es esta: tú dominas el backend, así que el riesgo técnico real está en el frontend. La estrategia con AI invierte esa asimetría: usas tu conocimiento para liderar las decisiones de Spring Boot, y le delegas al AI la generación del código React/Next.js que todavía no controlas. El calendario está calibrado a **5–10 horas semanales**.

A continuación el mapa de las cuatro fases, seguido del calendario detallado semana a semana.

---

### Mapa de Fases

| Fase | Descripción | Semanas | Horas est. | Entregables |
|------|-------------|---------|------------|-------------|
| **Fase 1** | Cimientos | S1–S3 | ~20h total | Entorno local listo · DB + Docker OK |
| **Fase 2** | Core Backend | S4–S8 | ~40h total | API REST completa · Tests + Swagger |
| **Fase 3** | Frontend AI-First | S9–S14 | ~45h total | UI funcional MVP · Integración con API |
| **Fase 4** | Deploy | S15–S17 | ~20h total | App en prod · CI/CD básico |

**AI por fase:**

| AI | Rol |
|----|-----|
| **Claude** | Arquitectura, auditoría SQL, revisión lógica y decisiones de diseño |
| **GitHub Copilot** | Autocompletar mientras escribes en el IDE · Boilerplate Java/TS |
| **ChatGPT** | Generar componentes React completos y debugging rápido |

---

### Fase 1 — Cimientos (Sem. 1–3)

| Semana | Tarea Principal | AI Líder | Entregable |
|--------|----------------|----------|------------|
| **S1** | **Entorno de desarrollo** — Java 17 (jenv), Spring Boot 3, PostgreSQL + Docker Compose, IntelliJ + Copilot plugin | Claude | `docker-compose.yml` con PostgreSQL + Redis levantados localmente |
| **S2** | **Proyecto Spring Boot base** — Spring Initializr, estructura de paquetes, Flyway + schema v1.3, variables de entorno | Copilot | App arranca, migración Flyway aplica el esquema sin errores |
| **S3** | **Auth con Spring Security + JWT** — Register/Login endpoints, JWT filter, refresh token, BCrypt password hash | Claude + Copilot | `POST /auth/register` y `/auth/login` probados con Postman |

---

### Fase 2 — Core Backend (Sem. 4–8)

| Semana | Tarea Principal | AI Líder | Entregable |
|--------|----------------|----------|------------|
| **S4** | **Task Service — CRUD completo** — Endpoints Quick-In, inbox, enriquecimiento, estados RAW→COMPLETED, trigger NN | Copilot | `TaskController` + tests unitarios con JUnit 5 |
| **S5** | **Planning Service** — No Negociables, workload diario, `planning_week`, endpoint de re-planificación | Copilot | `GET /planning/workload` devuelve carga proyectada por día |
| **S6** | **Focus Timer + WebSockets** — STOMP sobre WebSocket, task_logs con columna generada, heartbeat, recuperación de sesión | Claude | Timer persiste aunque el cliente se desconecte y reconecte |
| **S7** | **Gamification Service** — `TaskCompletedEvent`, cálculo de XP, multiplicadores, streaks, scheduled job medianoche | Claude + Copilot | `GamificationService` con puntos calculados correctamente |
| **S8** | **Analytics + Swagger** — Wellness-check endpoint, queries nativas PostgreSQL, OpenAPI/Swagger configurado | Claude | Swagger UI con todos los endpoints documentados y funcionales |

---

### Fase 3 — Frontend AI-First (Sem. 9–14)

| Semana | Tarea Principal | AI Líder | Entregable |
|--------|----------------|----------|------------|
| **S9** | **Proyecto Next.js 14 + setup** — App Router, Tailwind, cliente HTTP (axios/fetch), manejo de JWT en cookies, dark mode | ChatGPT | Layout base con login funcional conectado a Spring Boot |
| **S10** | **Quick-In + Inbox** — Input con Optimistic UI, lista de tareas RAW, swipe to delete, autofocus en mobile | ChatGPT | Captura de tarea aparece en Inbox en menos de 1 segundo |
| **S11** | **Contenedor semanal + Drag & Drop** — dnd-kit, columnas por día, No Negociables resaltados, contador NN | ChatGPT | Mover tareas entre días con Drag & Drop sincronizado al backend |
| **S12** | **Modo Enfoque + Focus Timer** — Web Worker para el timer, UI minimalista, cambio de favicon/título, Smart-Nudge popup a los 10 min | ChatGPT + Claude | Timer corre en background, pop-up de inactividad aparece a los 10 minutos |
| **S13** | **Dashboard de Analytics** — Recharts: tiempo estimado vs real, distribución por categoría, scatter cognitivo/felicidad | ChatGPT | 3 gráficos con datos reales del backend |
| **S14** | **Gamificación en UI** — Barra XP animada (Framer Motion), confetti, badges, streak counter en header | ChatGPT | Flujo completo: completar tarea → puntos → animación → nivel |

---

### Fase 4 — Despliegue (Sem. 15–17)

| Semana | Tarea Principal | AI Líder | Entregable |
|--------|----------------|----------|------------|
| **S15** | **Dockerizar Spring Boot** — Dockerfile multi-stage, variables de entorno para prod, Railway como hosting | Claude | Backend en Railway con PostgreSQL gestionado |
| **S16** | **Deploy frontend + dominio** — Vercel deploy, variables de entorno `NEXT_PUBLIC_API_URL`, HTTPS, CORS configurado | Claude | App accesible en internet con URL pública |
| **S17** | **CI/CD + smoke tests** — GitHub Actions: build → test → deploy en push a main, alertas básicas | Claude + Copilot | Pipeline automático: push a main despliega en 3 min |

---

## 2. Cómo Usar el AI en Cada Fase — La Guía Práctica

### Fase 1 y 2 (tu terreno)

Aquí eres tú quien lidera. **Copilot** acelera el boilerplate de Spring Boot que ya conoces. A **Claude** lo usas como par técnico para decisiones de diseño:

> *"¿tiene sentido hacer este servicio con `@Async` o prefiero WebSocket aquí?"*

**No delegues la lógica de negocio al AI en esta fase** — es donde tu formación aporta más valor.

---

### Fase 3 (el cambio de estrategia)

Aquí inviertes el flujo. Le das a **ChatGPT** el contrato de la API (Swagger) y le pides que genere el componente React completo. Tu trabajo es revisar, integrar y depurar, no escribir el JSX desde cero.

**Ejemplo de prompt efectivo:**

```
Genera un componente Next.js 14 App Router que consuma este endpoint
[pega el Swagger] y muestre la lista con Optimistic UI.
Usa Tailwind y TypeScript.
```

> **Regla de oro para el frontend con AI:** nunca le pidas un componente sin darle el contrato de la API. El AI genera basura cuando no tiene el shape exacto de los datos. Como tienes Swagger desde la semana 8, esto lo tienes cubierto.

---

### Fase 4 (Docker y deploy)

Con experiencia básica en Docker, la **semana 15** puede ser la más frustrante del proyecto. Se recomienda empezar a leer sobre Railway y Dockerfile multi-stage desde la **semana 10** en paralelo — solo 30 minutos, sin construir nada todavía. Cuando llegues a esa semana, el terreno no será desconocido.

---

## Historial de Revisiones

| Versión | Fecha | Autor | Cambios |
|---------|-------|-------|---------|
| 1.0 | Marzo 2026 | José Luis Negrete | Versión inicial — 17 semanas, 4 fases, ~125h totales |

---

*Propuesta de Roadmap — MindFlow v1.0*  
*Autor: José Luis Negrete · Marzo 2026*