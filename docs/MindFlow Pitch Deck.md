---
marp: true
theme: default
paginate: true
style: |
  :root {
    --color-primary: #2563eb;
    --color-accent: #7c3aed;
    --color-dark: #111827;
    --color-mid: #374151;
    --color-light: #f9fafb;
    --color-muted: #6b7280;
    --color-success: #059669;
    --color-warning: #d97706;
  }

  section {
    font-family: 'Inter', 'Segoe UI', sans-serif;
    background: #ffffff;
    color: var(--color-dark);
    padding: 48px 64px;
  }

  section.cover {
    background: linear-gradient(135deg, #1e3a8a 0%, #7c3aed 100%);
    color: white;
    display: flex;
    flex-direction: column;
    justify-content: center;
  }

  section.cover h1 {
    font-size: 4rem;
    font-weight: 800;
    margin: 0;
    letter-spacing: -2px;
    color: white;
  }

  section.cover p {
    font-size: 1.4rem;
    color: rgba(255,255,255,0.85);
    margin-top: 16px;
  }

  section.cover .badge {
    display: inline-block;
    background: rgba(255,255,255,0.15);
    border: 1px solid rgba(255,255,255,0.3);
    border-radius: 99px;
    padding: 6px 18px;
    font-size: 0.85rem;
    font-weight: 600;
    letter-spacing: 1px;
    text-transform: uppercase;
    margin-bottom: 24px;
    color: rgba(255,255,255,0.9);
  }

  section.dark {
    background: var(--color-dark);
    color: white;
  }

  section.dark h2 { color: white; }
  section.dark p, section.dark li { color: rgba(255,255,255,0.8); }

  section.accent {
    background: linear-gradient(135deg, #7c3aed 0%, #2563eb 100%);
    color: white;
  }
  section.accent h2, section.accent p { color: white; }

  h1 { font-size: 2.6rem; font-weight: 800; color: var(--color-dark); letter-spacing: -1px; }
  h2 { font-size: 2rem; font-weight: 700; color: var(--color-primary); margin-bottom: 12px; }
  h3 { font-size: 1.3rem; font-weight: 600; color: var(--color-mid); }

  p { font-size: 1.05rem; line-height: 1.7; color: var(--color-mid); }
  li { font-size: 1rem; line-height: 1.8; color: var(--color-mid); }

  strong { color: var(--color-primary); }

  .columns {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 40px;
    align-items: start;
  }

  .columns-3 {
    display: grid;
    grid-template-columns: 1fr 1fr 1fr;
    gap: 28px;
  }

  .card {
    background: var(--color-light);
    border-radius: 16px;
    padding: 28px;
    border-left: 4px solid var(--color-primary);
  }

  .card-accent {
    background: var(--color-light);
    border-radius: 16px;
    padding: 24px;
    border-left: 4px solid var(--color-accent);
  }

  .tag {
    display: inline-block;
    background: #ede9fe;
    color: var(--color-accent);
    border-radius: 99px;
    padding: 3px 14px;
    font-size: 0.8rem;
    font-weight: 600;
    margin-bottom: 10px;
  }

  .tag-blue {
    background: #dbeafe;
    color: var(--color-primary);
  }

  .tag-green {
    background: #d1fae5;
    color: var(--color-success);
  }

  .metric {
    font-size: 2.8rem;
    font-weight: 800;
    color: var(--color-primary);
    line-height: 1;
  }

  .metric-label {
    font-size: 0.9rem;
    color: var(--color-muted);
    margin-top: 4px;
  }

  .pill {
    display: inline-block;
    background: #dbeafe;
    color: var(--color-primary);
    border-radius: 8px;
    padding: 4px 12px;
    font-size: 0.85rem;
    font-weight: 600;
    margin: 4px;
  }

  .pill-purple {
    background: #ede9fe;
    color: var(--color-accent);
  }

  .pill-green {
    background: #d1fae5;
    color: var(--color-success);
  }

  footer {
    font-size: 0.75rem;
    color: var(--color-muted);
  }

  hr { border: none; border-top: 2px solid #e5e7eb; margin: 20px 0; }
---

<!-- _class: cover -->

<div class="badge">Producto · Abril 2026</div>

# 🧠 MindFlow

**El cerebro externo que los equipos de alto rendimiento necesitan.**

*Captura · Planifica · Enfócate · Aprende*

---

## El problema real

> "Tengo muchas tareas pero no sé por cuál empezar."

<br>

<div class="columns">
<div>

**La mente dispersa moderna**

- El trabajador promedio cambia de tarea cada **3 minutos**
- **43%** del tiempo se pierde en reorientar el foco
- Las listas de tareas generan ansiedad, no claridad
- Las herramientas actuales premian la *cantidad*, no la *intención*

</div>
<div>

**Lo que falta en el mercado**

<div class="card">💭 Captura instantánea sin fricción</div>
<br>
<div class="card">🎯 Enfoque en lo que realmente importa hoy</div>
<br>
<div class="card">📊 Datos de bienestar, no solo de productividad</div>

</div>
</div>

---

## La solución: MindFlow

<br>

<div style="text-align:center; margin-bottom:32px;">
  <span class="pill">Captura</span>
  <span style="color:#6b7280;">→</span>
  <span class="pill">Planifica</span>
  <span style="color:#6b7280;">→</span>
  <span class="pill">Enfócate</span>
  <span style="color:#6b7280;">→</span>
  <span class="pill-purple">Aprende</span>
  <span style="color:#6b7280;">→</span>
  <span class="pill-green">Crece</span>
</div>

MindFlow es un **sistema de soporte cognitivo** que transforma la gestión de tareas en un ciclo de mejora continua. No es otra lista — es un proceso.

<div class="columns-3">
<div class="card">

**🏃 Sin fricción**
Captura una idea en menos de 2 segundos. Sin categorías obligatorias, sin formularios.

</div>
<div class="card">

**🧭 Con intención**
Planifica tu semana alrededor de lo que no es negociable. El sistema te protege del exceso.

</div>
<div class="card">

**📈 Con aprendizaje**
Descubre si tus tareas más pesadas coinciden con tus peores momentos del día.

</div>
</div>

---

## ⚡ Captura Rápida — Quick-In

> "Tuve una idea en la reunión. Estaba en mi inbox en 2 segundos."

<br>

<div class="columns">
<div>

**El problema que resuelve**

La fricción de capturar interrumpe el flujo. Si anotar algo toma más de 5 segundos, se pierde o distrae.

**Cómo funciona**

1. Un campo de texto siempre visible en el dashboard
2. Enter → la tarea aparece en el **Inbox** al instante (Optimistic UI)
3. Sin campos obligatorios — solo el título
4. El enriquecimiento (categoría, prioridad, tiempo) es opcional y posterior

</div>
<div>

<div class="card-accent">

**Estado en el sistema**
```
RAW  →  enriquecimiento posterior
         ↓
      PENDING  →  planificación
```

</div>

<br>

<div class="card">

✅ **Respuesta del servidor en < 150 ms**
✅ **Rollback automático si falla la red**
✅ **Disponible en móvil y desktop**

</div>

</div>
</div>

---

## 📅 Planificación Semanal Intencional

> "Arrastro mis tareas del inbox al día que corresponde. El sistema me avisa si me paso de 8 horas."

<br>

<div class="columns">
<div>

**Contenedor Semanal**
- Vista de 7 días con drag & drop
- Límite de **8h por día** (respeta la capacidad real)
- Días pasados bloqueados — no se puede planificar en el pasado

**Los 3 No Negociables (NN)**
- Máximo 3 compromisos críticos por día
- Resaltados visualmente con indicador naranja
- El sistema bloquea el cuarto NN automáticamente

</div>
<div>

<div class="card">

**¿Por qué 3?**

El método de los "3 triunfos diarios" viene de la psicología cognitiva: el cerebro puede sostener atención profunda en 3 prioridades antes de entrar en sobrecarga.

</div>

<br>

**Tareas rezagadas**
Las tareas no completadas de semanas anteriores aparecen destacadas en ámbar. Un clic las *retoma* sin perder el historial.

</div>
</div>

---

## 🤖 Smart Pick — "¿Qué hago ahora?"

> "Cuando no sé por dónde empezar, presiono el botón y el sistema me sugiere la tarea correcta."

<br>

<div class="columns">
<div>

**El algoritmo considera:**

1. 🔥 Tareas con `targetDate = hoy` → primero
2. ▶️ Tareas `IN_PROGRESS` o `PAUSED` → siempre visibles (retomar es más eficiente que empezar)
3. 📋 Tareas `PENDING` dentro de la capacidad disponible del día
4. ⭐ No Negociables y prioridad Alta → al frente

</div>
<div>

<div class="card">

**Barra de capacidad diaria**

```
Disponible: 3h 20m / 8h
████████████░░░░░░░░░░  42%
```

La decisión es visible antes de aceptar la sugerencia.

</div>

<br>

<div class="card-accent">

💡 Seleccionar una tarea abre el **Focus Timer** directamente. El cambio de tarea abandona la sesión anterior sin pérdida de datos.

</div>

</div>
</div>

---

## ⏱️ Focus Timer — Modo Enfoque

> "Al activar el timer, la pantalla se limpia. Solo existe la tarea y el tiempo."

<br>

<div class="columns">
<div>

**Diseñado para el trabajo profundo**

- Cronómetro preciso con **Web Worker** — no se degrada en pestañas en background
- Si el usuario se distrae: detección de inactividad a los **10 min** → nudge inteligente
- Si no responde en 12 min: **auto-pause** automático con persistencia en BD
- Al cerrar la pestaña: pausa automática vía `fetch keepalive`

</div>
<div>

**Al finalizar**

<div class="card">

El usuario registra:
- 😓 **Carga Cognitiva** (1–5)
- 😊 **Nivel de Felicidad** (1–5)
- 📝 Nota de interrupción (opcional)

*Estos datos alimentan el Analytics.*

</div>

<br>

<div class="card-accent">

El tiempo acumulado **nunca se pierde** — si la sesión se interrumpe, el próximo start retoma desde donde quedó.

</div>

</div>
</div>

---

## 📊 Analytics — El espejo de datos

> "No solo cuánto trabajé — cómo me sentí haciéndolo."

<br>

<div class="columns">
<div>

**Dashboard de 5 métricas**

<div class="card" style="margin-bottom:12px;">
📈 <strong>Resumen de productividad</strong><br>
<span style="font-size:0.9rem;">Tareas, tasa de completado, focus total, nivel</span>
</div>

<div class="card" style="margin-bottom:12px;">
🗓️ <strong>Intención vs Realidad</strong><br>
<span style="font-size:0.9rem;">Lo planeado vs lo completado cada semana</span>
</div>

<div class="card">
💡 <strong>Flow Index</strong><br>
<span style="font-size:0.9rem;">Promedio ponderado: tiempo × felicidad</span>
</div>

</div>
<div>

**Cuadrante de Flow**

```
Felicidad ▲
   5 │ Fácil  │ Gratificante
     │        │
   3 │────────┼────────
     │        │
   1 │ Vacío  │ Drenante
     └────────┴───────► Carga
              3         5
```

Identifica visualmente qué tareas te dan energía y cuáles te agotan.

**Desglose por categoría**
Donut chart con tiempo de foco y % de completado por área de trabajo.

</div>
</div>

---

## 🎮 Gamificación — Progresión con consecuencias

> "Subir de nivel se siente bien. Perder la racha duele. Ambas cosas funcionan."

<br>

<div class="columns">
<div>

**Sistema de XP y niveles**

| Nivel | Nombre | XP necesario |
|-------|--------|-------------|
| 1 | Aprendiz | 100 |
| 3 | Pensador | 520 |
| 5 | Estratega | 1,118 |
| 8 | Visionario | 2,263 |
| 10 | Maestro | 3,162 |

*Fórmula: `100 × nivel^1.5`*

</div>
<div>

**Mecánicas de penalización (motivación real)**

<div class="card" style="margin-bottom:10px;">
💔 <strong>Racha rota</strong> → −10 XP<br>
<span style="font-size:0.9rem;">Si no completaste nada ayer</span>
</div>

<div class="card" style="margin-bottom:10px;">
❌ <strong>NN incompleto</strong> → −20 XP por tarea<br>
<span style="font-size:0.9rem;">Evaluado a las 23:55 cada día</span>
</div>

<div class="card">
📉 <strong>Bajada de nivel</strong><br>
<span style="font-size:0.9rem;">Si el XP cae por debajo del umbral — con modal motivacional</span>
</div>

</div>
</div>

---

<!-- _class: dark -->

## 🏗️ Stack Tecnológico

*Construido para durar. Cada decisión tiene un porqué.*

<br>

<div class="columns">
<div>

**Backend**
<span class="pill">Java 17</span> <span class="pill">Spring Boot 3</span>
<span class="pill">PostgreSQL</span> <span class="pill">Redis</span>
<span class="pill">WebSocket STOMP</span> <span class="pill">Flyway</span>
<span class="pill">JWT + Refresh Token</span>

<br>

**Arquitectura**
- Spring Events desacoplados para Gamificación
- Redis para estado efímero del Focus Timer
- `@Transactional(REQUIRES_NEW)` para penalizaciones
- Scheduled jobs para racha y penalizaciones NN

</div>
<div>

**Frontend**
<span class="pill-purple">Next.js 14 App Router</span>
<span class="pill-purple">TypeScript</span>
<span class="pill-purple">TanStack Query</span>
<span class="pill-purple">Tailwind CSS</span>
<span class="pill-purple">Framer Motion</span>
<span class="pill-purple">Recharts</span>
<span class="pill-purple">dnd-kit</span>

<br>

**Decisiones clave**
- Optimistic UI en todas las mutaciones
- Web Worker para cronómetro preciso en background
- Zustand + persist para estado de auth
- `staleTime: Infinity` en datos de sistema

</div>
</div>

---

<!-- _class: dark -->

## 🔒 Calidad y Confiabilidad

<br>

<div class="columns-3">

<div style="text-align:center;">
<div class="metric">91</div>
<div class="metric-label">Casos de prueba<br>API (Backend)</div>
</div>

<div style="text-align:center;">
<div class="metric">128</div>
<div class="metric-label">Casos de prueba<br>Frontend</div>
</div>

<div style="text-align:center;">
<div class="metric">15</div>
<div class="metric-label">Sprints<br>completados</div>
</div>

</div>

<br>

<div class="columns">
<div>

**Garantías técnicas**
- Diferimiento atómico (`@Transactional`) — no hay DEFERRED sin clon
- XP nunca negativo (`Math.max(0, xp - loss)`)
- Nivel mínimo garantizado: nivel 1
- Sesión de Focus nunca pierde tiempo acumulado
- Rollback automático en toda la UI

</div>
<div>

**Cobertura de documentación**
- PRD v1.5 · Roadmap v1.3
- Doc. Técnica Backend v1.6 · Frontend v1.3
- Plan de pruebas BE + FE
- Matrices de trazabilidad RF → TC
- Colecciones Bruno para cada endpoint

</div>
</div>

---

## 🗺️ Estado actual y roadmap

<br>

**Completado (S1–S15)**

<span class="pill-green">✅ Auth + Inbox</span>
<span class="pill-green">✅ Planificación Semanal</span>
<span class="pill-green">✅ Focus Timer</span>
<span class="pill-green">✅ Smart Pick</span>
<span class="pill-green">✅ Tareas Rezagadas</span>
<span class="pill-green">✅ Analytics Dashboard</span>
<span class="pill-green">✅ Gamificación + Penalizaciones</span>

<br>

**Próximos sprints**

| Sprint | Feature | Valor |
|--------|---------|-------|
| S16 | Badges y logros desbloqueables | Hitos motivacionales personalizados |
| S17 | Modo colaborativo (equipos) | Visibilidad de cargas entre miembros |
| S18 | Notificaciones push + recordatorios | Cierre del ciclo offline |
| S19 | App móvil nativa (React Native) | Captura desde cualquier contexto |
| S20 | IA: sugerencias de planificación | Aprendizaje de patrones personales |

---

## 🎯 ¿Por qué MindFlow gana?

<br>

<div class="columns">
<div>

**vs. Todoist / Things**
Los gestores de tareas clásicos listan — MindFlow *procesa*. La diferencia entre un inbox lleno y un día intencional.

<br>

**vs. Notion / ClickUp**
Exceso de configuración, ausencia de flujo. MindFlow tiene opiniones: 3 NN, 8h máximo, una tarea a la vez.

<br>

**vs. Forest / Pomodoro apps**
El timer solo no basta. MindFlow conecta el tiempo de foco con datos de bienestar, planificación y progresión.

</div>
<div>

<div class="card" style="border-left-color: #7c3aed;">

**El diferenciador real**

MindFlow es la primera herramienta que conecta los 4 pilares:

1. **Captura** sin fricción
2. **Planificación** con límites intencionales
3. **Ejecución** con datos de bienestar
4. **Retroalimentación** gamificada con consecuencias reales

*No es una lista. Es un sistema.*

</div>

</div>
</div>

---

<!-- _class: accent -->

## Únete a MindFlow

<br>

**Para equipos técnicos**
El stack está documentado, los endpoints están probados, las colecciones Bruno están listas. El onboarding de un nuevo developer toma horas, no días.

<br>

**Para usuarios finales**
Si alguna vez terminaste el día sin saber qué hiciste, o empezaste la semana con buenas intenciones y la terminaste con culpa — MindFlow es para ti.

<br>

---

*"La productividad no es hacer más cosas. Es hacer las cosas correctas, en el momento correcto, sin destruirte en el proceso."*

<br>

**José Luis Negrete** · Fundador & Developer
📧 Disponible para demos y conversaciones

*MindFlow v1.5 · Abril 2026*
