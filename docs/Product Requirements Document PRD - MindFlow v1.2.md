# Product Requirements Document — PRD
## MindFlow v1.2

**Proyecto:** MindFlow — Sistema de Soporte Cognitivo  
**Documento:** Product Requirements Document  
**Versión:** 1.2  
**Autor:** José Luis Negrete  
**Fecha:** Marzo 2026  
**Estado:** Activo

---

## Índice de Contenido

1. [Épicas y Casos de Uso](#1-épicas-y-casos-de-uso)
2. [Historias de Usuario](#2-historias-de-usuario)
3. [Requerimientos No Funcionales (RNF)](#3-requerimientos-no-funcionales-rnf)
4. [Propuesta de Valor Expandida (Cierre Técnico)](#4-propuesta-de-valor-expandida-cierre-técnico)

---

## 1. Épicas y Casos de Uso

En MindFlow, las épicas están diseñadas para seguir el flujo cognitivo del usuario: desde que tiene una idea hasta que la analiza para mejorar su comportamiento.

### 1.1 Épica 1: Captura y Descarga Mental (Cerebro Externo)

**Objetivo:** Eliminar la fricción para capturar tareas mediante un input rápido y flexible. El sistema debe ser el repositorio inmediato de cualquier pensamiento para liberar la memoria de trabajo del usuario.

- **Caso de Uso 01: Captura Ultra-Rápida**
  - **Actor:** Usuario.
  - **Flujo:** El usuario abre la app y, en un único campo de texto, escribe la tarea y presiona 'Enter'. El sistema guarda la tarea automáticamente con el estado `RAW`, permitiendo la persistencia inmediata sin requerir categoría, prioridad o fechas en esta etapa inicial.

- **Caso de Uso 02: Enriquecimiento de Tarea**
  - **Actor:** Usuario.
  - **Flujo:** El usuario accede a su bandeja de entrada, selecciona una tarea capturada y le asigna categoría, prioridad y nivel de esfuerzo estimado.

### 1.2 Épica 2: Planificación Flexible y Priorización Dinámica

**Objetivo:** Dar estructura a la semana sin imponer la rigidez de una agenda por horas, permitiendo la adaptación constante.

- **Caso de Uso 03: Definición de "No Negociables"**
  - **Actor:** Usuario.
  - **Flujo:** De la lista de tareas de la semana, el usuario selecciona hasta 3 tareas para el día actual. El sistema las resalta y bloquea visualmente el resto para evitar distracciones.

- **Caso de Uso 04: Re-planificación Semanal**
  - **Actor:** Usuario / Sistema.
  - **Flujo:** El usuario mueve tareas entre los días de la semana mediante drag-and-drop. El sistema actualiza la carga proyectada de cada día en tiempo real.

### 1.3 Épica 3: Ejecución y Enfoque (Anti-dispersión)

**Objetivo:** Asegurar que el usuario no solo planee, sino que ejecute, proporcionando herramientas que protejan su atención.

- **Caso de Uso 05: Activación de Modo Enfoque**
  - **Actor:** Usuario.
  - **Flujo:** El usuario inicia el timer de una tarea. La interfaz oculta menús, notificaciones y otras tareas, dejando solo la información necesaria para la actividad actual.

- **Caso de Uso 06: Detección de Abandono (Smart-Nudge)**
  - **Actor:** Sistema.
  - **Flujo:** El sistema detecta que el timer está corriendo pero no hay actividad en la pestaña por 10 minutos (600 segundos). Dispara una notificación preguntando si el usuario sigue en la tarea, basándose en el parámetro `inactivity_timeout_s` configurado en las preferencias del usuario.

### 1.4 Épica 4: Trazabilidad Inteligente y Analytics

**Objetivo:** Medir el rendimiento real frente a la intención inicial para generar conciencia de productividad.

- **Caso de Uso 07: Cierre de Sesión con Carga Cognitiva**
  - **Actor:** Usuario.
  - **Flujo:** Al detener el timer, el usuario selecciona en una escala del 1 al 5 qué tan "pesada" mentalmente fue la tarea. El sistema registra tiempo + esfuerzo.

- **Caso de Uso 08: Visualización de Insights de Mejora**
  - **Actor:** Usuario.
  - **Flujo:** El usuario accede al dashboard. El sistema muestra gráficos comparando el tiempo estimado vs. real y la distribución de su energía por categoría.

### 1.5 Épica 5: Gamificación y Motivación (Engagement)

**Objetivo:** Transformar el cumplimiento de tareas en una experiencia gratificante y lúdica. El sistema debe incentivar la consistencia mediante recompensas visuales y mecánicas de juego que refuercen los hábitos positivos sin añadir presión innecesaria.

- **Caso de Uso 09: Cálculo y Asignación de Recompensas**
  - **Actor:** Sistema.
  - **Flujo:** Al marcar una tarea como "Completada", el sistema calcula los puntos basados en la base de la categoría y aplica multiplicadores por prioridad. Notifica al frontend para disparar la animación.

- **Caso de Uso 10: Gestión de Rachas Semanales (Streaks)**
  - **Actor:** Sistema.
  - **Flujo:** Al finalizar el domingo (00:00), el sistema evalúa el porcentaje de completitud. Si es ≥ 70%, incrementa el contador de racha; de lo contrario, lo reinicia a cero.

- **Caso de Uso 11: Desbloqueo de Hitos (Achievements)**
  - **Actor:** Sistema / Usuario.
  - **Flujo:** El sistema monitorea eventos (primera tarea, variedad de categorías). Al cumplirse una condición, registra el logro en el perfil del usuario y muestra un "Badge" conmemorativo.

---

## 2. Historias de Usuario

### 2.1 Épica 1 — Captura y Descarga Mental

El foco de estas historias es la velocidad. Si el usuario tiene que pensar más de 3 segundos en cómo llenar un formulario, la épica ha fallado.

| ID | Historia de Usuario | Criterios de Aceptación | Prioridad |
|----|--------------------|-----------------------|-----------|
| US-01 | Captura de Texto Libre (Quick-In) | 1. El cursor debe estar en el input al cargar la app. 2. Al presionar "Enter", la tarea se guarda sin campos obligatorios. 3. Feedback visual instantáneo de "Tarea guardada". | Crítica |
| US-02 | Bandeja de Entrada (Inbox) | 1. Vista dedicada para tareas "Sin clasificar". 2. Indicador numérico de tareas pendientes de procesar. 3. Opción de borrado rápido (Swipe o un clic). | Alta |
| US-03 | Enriquecimiento de Tarea | 1. Poder asignar Categoría y Esfuerzo desde la lista. 2. Cambio de prioridad (Baja, Media, Alta) con un clic. 3. Guardado automático (Autosave) al editar. | Alta |
| US-04 | Conversión de Nota a Tarea | 1. Permitir pegar párrafos largos. 2. El backend (Java) debe extraer la primera línea como título automáticamente. 3. El resto del texto se guarda como "Descripción". | Media |

#### 2.1.1 Especificaciones Técnicas para el Equipo de Desarrollo

Para cumplir con la US-01, el equipo debe considerar los siguientes puntos de diseño:

**A. Backend (Spring Boot 3 + Java 17)**
- **Endpoint:** `POST /api/v1/tasks/quick`
- **Lógica:** El endpoint debe aceptar un JSON minimalista.
- **Base de Datos:** Las columnas `category_id`, `due_date` y `priority` en PostgreSQL deben permitir valores `NULL`. El registro debe crearse con `status = 'RAW'` por defecto.
- **Respuesta:** El servidor debe responder con un `201 Created` en menos de 100ms.

**B. Frontend (Next.js + Tailwind)**
- **Componente de Input:** Utilizar un componente de React controlado con `useFocus` para que el teclado se despliegue automáticamente en móviles.
- **Optimistic UI:** El frontend debe mostrar la tarea en la lista antes de recibir la confirmación del servidor (Actualización Optimista). Si el servidor falla, se muestra un error y se revierte la acción.

#### 2.1.2 Caso de Prueba: Captura Bajo Presión

**Escenario:** El usuario está en una reunión y recuerda que debe "Comprar boletos de avión".

1. **Acción:** Abre la app y escribe "Comprar boletos".
2. **Resultado Esperado:** La tarea aparece en el "Inbox" en menos de 1 segundo.
3. **Post-condición:** Al terminar la reunión, el usuario entra al Inbox, asigna la categoría "Viajes" y prioridad "Alta".

---

### 2.2 Épica 2 — Planificación Flexible

El objetivo es permitir que el usuario organice su semana basándose en su capacidad real y no en deseos idealizados.

| ID | Historia de Usuario | Criterios de Aceptación | Prioridad |
|----|--------------------|-----------------------|-----------|
| US-05 | Contenedor Semanal Dinámico | 1. Visualizar todas las tareas de la semana actual en una sola vista. 2. Permitir mover tareas entre días mediante Drag & Drop. 3. Opción de "Mover a la siguiente semana" con un solo clic. | Alta |
| US-06 | Los "3 No Negociables" | 1. Limitar la selección de prioridad "Top" a 3 elementos por día. 2. Mostrar un contador visual (0/3) de tareas críticas. 3. Alerta suave si el usuario intenta agregar una cuarta tarea. | Crítica |
| US-07 | Sugerencia de Tarea (Smart Pick) | 1. Botón "Sugerirme qué hacer ahora". 2. Algoritmo elige basándose en: Prioridad Alta + Esfuerzo bajo (si es tarde) o Esfuerzo alto (si es mañana). | Media |
| US-08 | Re-planificación en Lote | 1. Seleccionar múltiples tareas para cambiarles la categoría. 2. Botón para "Limpiar día" (pasa lo no hecho al día siguiente). 3. Historial de cambios para deshacer (Undo). | Baja |

#### 2.2.1 Especificaciones Técnicas (Planning Engine)

Para lograr la fluidez que requiere un usuario disperso, el equipo técnico debe implementar:

**A. Backend (Java 17 / Spring Boot)**
- **Lógica de "No Negociables":** El `TaskService` debe validar en cada `UPDATE` que no existan más de 3 tareas con el flag `is_non_negotiable = true` para un mismo `user_id` y `target_date`.
- **Cálculo de Carga Proyectada:** Un endpoint `GET /api/v1/planning/workload` que sume los puntos de "Esfuerzo Estimado" de las tareas de un día para mostrar una barra de energía (ej. "Día al 80% de capacidad").

**B. Frontend (React + Next.js + dnd-kit)**
- **Librería de Arrastre:** Se recomienda `dnd-kit` por su accesibilidad y ligereza para mover tareas entre columnas de días.
- **Persistencia Optimista:** Al mover una tarea de "Lunes" a "Martes", la interfaz debe cambiar instantáneamente, enviando la petición al backend en segundo plano (Background Sync).

#### 2.2.2 Caso de Uso: La Re-planificación del Lunes

**Escenario:** El usuario inicia su semana con 15 tareas en el Inbox.

1. **Acción:** Arrastra 5 tareas al "Lunes" y 5 al "Martes".
2. **Acción 2:** Marca 3 tareas del Lunes como "No Negociables".
3. **Resultado Esperado:** El dashboard del Lunes se limpia, resaltando visualmente solo las 3 tareas críticas.
4. **Validación:** Si intenta marcar una 4ta tarea, el sistema sombrea el botón indicando que el cupo de enfoque está lleno.

---

### 2.3 Épica 3 — Ejecución y Enfoque (Anti-dispersión)

El objetivo es reducir el ruido visual y proteger el "Estado de Flow" del usuario, detectando proactivamente cuándo la atención se ha desviado.

| ID | Historia de Usuario | Criterios de Aceptación | Prioridad |
|----|--------------------|-----------------------|-----------|
| US-09 | Activación de Modo Enfoque | 1. Al dar "Play", la UI oculta el backlog y otras tareas. 2. Mostrar solo: Título, Timer gigante y botón de pausa. 3. Cambiar el favicon o título de la pestaña para mostrar el tiempo. | Crítica |
| US-10 | Detección de Inactividad (Smart-Nudge) | 1. Si no hay movimiento de mouse o teclado en 10 min, mostrar pop-up. 2. El pop-up debe preguntar: "¿Sigues aquí?" o "¿Te dispersaste?". 3. Si no hay respuesta en 2 min, pausar el timer automáticamente. | Alta |
| US-11 | Gestión de Interrupciones Rápidas | 1. Botón "Fui interrumpido" que pausa el timer y pide una etiqueta breve (ej. "Llamada", "Urgencia"). 2. Al reanudar, mostrar el tiempo total de interrupción. | Media |
| US-12 | Cierre de Tarea con Feedback de Carga | 1. Al marcar "Completada", abrir modal de "Carga Cognitiva" (1-5). 2. Impedir el cierre de la tarea sin haber registrado el esfuerzo percibido. 3. Mostrar mensaje de felicitación breve. | Alta |

#### 2.3.1 Especificaciones Técnicas (Focus-Engine)

Para que el sistema sea reactivo y no pierda datos, el equipo técnico implementará:

**A. Backend (Java 17 + WebSockets)**
- **WebSocket Controller:** Mantener una conexión abierta con el cliente. Si la conexión se cierra inesperadamente (cierre de pestaña), el backend debe registrar la hora de desconexión como una "pausa forzada" para no perder el tracking.
- **Service Heartbeat:** Un servicio que verifique cada minuto si el timer sigue activo y envíe una señal de "Check-in" al frontend para la US-10.

**B. Frontend (Next.js + Web Workers)**
- **Precision Timer:** El cronómetro debe ejecutarse en un **Web Worker**. Esto garantiza que, aunque el hilo principal de la UI esté ocupado o la pestaña esté en segundo plano, el tiempo se siga contando con precisión de milisegundos.
- **State Persistence (Local Storage):** Guardar el estado del timer localmente cada 5 segundos para que, ante un refresco accidental, el usuario regrese exactamente al segundo donde estaba.

#### 2.3.2 Caso de Uso: La Trampa de la Distracción

**Escenario:** El usuario inicia una tarea de "Redacción de Reporte".

1. **Acción:** Activa el Modo Enfoque. La pantalla se limpia de distracciones.
2. **Acción 2:** A los 15 minutos, el usuario abre otra pestaña para ver redes sociales y olvida la app.
3. **Resultado Esperado (10 min después):** El sistema detecta la falta de interacción en la pestaña de MindFlow y dispara una notificación sonora y visual: *"¿Sigues en 'Redacción de Reporte' o necesitas un descanso?"*.
4. **Validación:** El usuario regresa, hace clic en "Sigo aquí" y el sistema registra el tiempo de inactividad como un "posible desvío" en las analíticas de mejora.

---

### 2.4 Épica 4 — Trazabilidad e Índice de Bienestar

El objetivo de esta épica es proporcionar un espejo de datos al usuario, permitiéndole ver no solo cuánto trabajó, sino cómo se sintió, identificando la correlación entre esfuerzo, enfoque y felicidad.

| ID | Historia de Usuario | Criterios de Aceptación | Prioridad |
|----|--------------------|-----------------------|-----------|
| US-13 | Registro de Esfuerzo y Felicidad | 1. Tras completar una tarea, mostrar selector de carga (1-5) y selector de humor (emojis). 2. Ambos selectores deben permitir el envío de valores nulos si el usuario decide omitirlos para ahorrar tiempo. 3. Guardado atómico en la tabla `task_logs`. | Crítica |
| US-14 | Dashboard de Intención vs. Realidad | 1. Gráfico comparativo de Tiempo Estimado vs. Tiempo Real. 2. Desglose visual de los "3 No Negociables" cumplidos en la semana. 3. Alerta de desviaciones mayores al 25%. | Alta |
| US-15 | Matriz de Correlación (Flow Zone) | 1. Gráfico de dispersión: Eje X (Carga Cognitiva) vs Eje Y (Nivel de Felicidad). 2. Identificar visualmente tareas "Gratificantes" (Alta carga/Alta felicidad) y "Drenantes". | Alta |
| US-16 | Mapa de Calor de Energía Semanal | 1. Visualización de bloques horarios con mayor reporte de "Felicidad". 2. Cruce de datos con la métrica de interrupciones (Smart-Nudge). | Media |
| US-17 | Reporte de "Victorias Emocionales" | 1. Resumen semanal: "Tu felicidad promedio fue de 4.2/5". 2. Destacar la categoría que más satisfacción generó al usuario. | Baja |

#### 2.4.1 Especificaciones Técnicas (Wellness & Analytics Service)

Para que el análisis sea profundo y útil para un perfil con dispersión, el equipo técnico implementará:

**A. Backend (Java 17 / Spring Boot)**
- **Cálculo del Índice de Flow:** Implementación de un servicio que cruce el `focus_time` con el `happiness_score`. Tareas con alto tiempo de enfoque y alta felicidad se marcan como "Estado de Flow".
- **Agregación de Datos:** Uso de consultas nativas en PostgreSQL para agrupar el humor por categorías (ej. "Programación" genera más felicidad que "Administración").
- **Endpoint de Insights:** `GET /api/v1/analytics/wellness-check` que devuelve el sentimiento predominante de los últimos 7 días.

**B. Frontend (Next.js + Recharts + Framer Motion)**
- **Selector Emocional:** Uso de micro-interacciones con Framer Motion para que los emojis reaccionen al hover, haciendo el registro menos "administrativo" y más lúdico.
- **Gráficos de Dispersión (Scatter Charts):** Uso de Recharts para ubicar cada tarea en un cuadrante de bienestar, permitiendo al usuario hacer clic en un punto para ver qué tarea fue.

#### 2.4.2 Caso de Uso: Identificando el "Burnout" Temprano

**Escenario:** El usuario nota que su barra de progreso semanal está al 90%, pero se siente agotado.

1. **Acción:** Revisa el Dashboard de Correlación.
2. **Resultado Esperado:** El sistema muestra un cúmulo de tareas en el cuadrante de "Baja Felicidad / Alta Carga" durante los últimos 3 días.
3. **Insight Generado:** El sistema sugiere: *"Has acumulado muchas tareas drenantes. Tus niveles de felicidad han bajado un 20%. Considera programar una tarea de 'Baja Carga' o 'Alta Felicidad' para mañana"*.
4. **Validación:** El usuario ajusta su planificación y recupera el equilibrio.

---

### 2.5 Épica 5 — Gamificación y Engagement

El objetivo es transformar la gestión de tareas en una experiencia de "progresión de personaje", donde el usuario visualiza su crecimiento personal a través de puntos, niveles y trofeos.

| ID | Historia de Usuario | Criterios de Aceptación | Prioridad |
|----|--------------------|-----------------------|-----------|
| US-20 | Cálculo de Puntos por Tarea | 1. Sumar puntos base por categoría. 2. Aplicar multiplicador ×2 si la tarea es "No Negociable". 3. Bono extra de +20% si el humor reportado es "Feliz" o superior. | Alta |
| US-21 | Racha de Enfoque (Flow Streak) | 1. El contador aumenta al completar ≥ 70% de la carga diaria planeada. 2. Mostrar icono de "Fuego" en el Header con el número de días. 3. Notificación de "Racha en riesgo" si no se ha completado nada a las 18:00. | Alta |
| US-22 | Desbloqueo de Logros (Badges) | 1. Registrar hitos (ej: "Primer No Negociable", "Semana Perfecta", "Maestro del Lunes"). 2. Galería de trofeos visual en el perfil del usuario. 3. Pop-up de celebración al momento de ganar el logro. | Media |
| US-23 | Celebraciones de Fin de Ciclo | 1. Animación de confetti a pantalla completa al cerrar el 100% de la semana. 2. Sonido de éxito (opcional/configurable). 3. Resumen de "Nivel Alcanzado" al final del mes. | Baja |

#### 2.5.1 Especificaciones Técnicas (Gamification Engine)

Para asegurar que el sistema de puntos sea justo y en tiempo real, el equipo técnico implementará:

**A. Backend (Java 17 / Spring Boot)**
- **GamificationService:** Un servicio desacoplado que escucha eventos de `TaskCompletedEvent`. Esto permite que si el sistema de puntos falla, la tarea se marque como completada de todos modos (tolerancia a fallos).
- **Lógica de Niveles:** Implementación de una progresión logarítmica para los niveles:

  ```
  Experiencia(Nivel) = 100 × (Nivel)^1.5
  ```

- **Scheduled Jobs:** Un proceso de Spring Boot que corre cada medianoche para evaluar las rachas y actualizar los estados de los "Streaks".

**B. Frontend (Next.js + Framer Motion + Canvas Confetti)**
- **Feedback Inmediato:** Uso de la librería `canvas-confetti` para las celebraciones de alta fidelidad que no degraden el rendimiento de la CPU.
- **Barra de Progreso Animada:** Al ganar puntos, la barra de experiencia en el Header debe "llenarse" con una transición suave de Framer Motion.

#### 2.5.2 Caso de Uso: El Impulso de la Tarde

**Escenario:** Es jueves, el usuario se siente desmotivado y tiene una tarea de "Alta Carga" pendiente.

1. **Situación:** El sistema muestra que tiene una racha de 4 días y le faltan solo 50 puntos para subir al "Nivel 5".
2. **Acción:** El usuario completa su tarea "No Negociable".
3. **Resultado Esperado:** Al marcarla, aparece un "+100 Puntos (Multiplicador x2)" animado. Se dispara un aviso de "¡Subiste de Nivel!".
4. **Efecto:** El usuario recibe una descarga de dopamina positiva que refuerza la conexión entre "Esfuerzo" y "Recompensa", reduciendo la probabilidad de abandono del sistema.

---

## 3. Requerimientos No Funcionales (RNF)

Esta sección define los atributos de calidad del sistema. En un entorno de "Cerebro Externo", la confianza del usuario en la disponibilidad y velocidad de sus datos es el pilar de la retención.

### 3.1 Rendimiento y Eficiencia (Performance)

| ID | Requerimiento | Métrica |
|----|--------------|---------|
| RNF-01 | Tiempo de Respuesta de Captura | El endpoint de "Captura Rápida" en Java 17 debe procesar y confirmar la recepción de la tarea en menos de **150ms**. |
| RNF-02 | Carga de Interfaz (LCP) | Utilizando las bondades de Next.js, la pintura del contenido principal del Dashboard debe ocurrir en menos de **1.2 segundos** para evitar el abandono por lentitud. |
| RNF-03 | Sincronización en Tiempo Real | Las actualizaciones del Focus-Timer vía WebSockets deben tener una latencia menor a **50ms** para asegurar que el cronómetro se sienta "vivo". |

### 3.2 Seguridad y Privacidad (Security)

| ID | Requerimiento | Detalle |
|----|--------------|---------|
| RNF-04 | Encriptación de Datos | Todos los datos en reposo dentro de PostgreSQL deben estar encriptados. Las comunicaciones entre el cliente y el servidor deben viajar estrictamente sobre **TLS 1.3**. |
| RNF-05 | Gestión de Identidad | Implementación de Spring Security con **JWT** (JSON Web Tokens) con tiempo de expiración corto (1 hora) y Refresh Tokens para sesiones seguras pero cómodas. |
| RNF-06 | Aislamiento de Datos | Garantizar mediante arquitectura Multi-tenant que un usuario jamás pueda acceder, ni por error, a las tareas o notas de otro. |

### 3.3 Disponibilidad y Fiabilidad (Reliability)

| ID | Requerimiento | Detalle |
|----|--------------|---------|
| RNF-07 | Uptime del Sistema | El servicio debe garantizar una disponibilidad del **99.9%** (SLA empresarial). |
| RNF-08 | Tolerancia a Fallos del Cronómetro | Si el frontend de React se cierra o pierde conexión, el backend debe mantener el estado del timer "en el aire" basándose en el último heartbeat recibido, permitiendo recuperar la sesión al reconectar. |
| RNF-09 | Respaldos Automáticos | Realización de copias de seguridad incrementales cada **6 horas** en una zona de disponibilidad distinta a la de producción. |

### 3.4 Escalabilidad y Mantenibilidad

| ID | Requerimiento | Detalle |
|----|--------------|---------|
| RNF-10 | Arquitectura Desacoplada | El módulo de Gamificación debe ser capaz de escalar horizontalmente de forma independiente si el volumen de eventos de "puntos" aumenta drásticamente. |
| RNF-11 | Documentación de API | Toda la lógica de Spring Boot debe estar documentada automáticamente mediante **Swagger/OpenAPI**, permitiendo una integración sencilla con futuros clientes (como una App Móvil). |

---

## 4. Propuesta de Valor Expandida (Cierre Técnico)

Para concluir el documento, resumimos por qué MindFlow es la inversión correcta:

1. **Tecnología de Vanguardia:** El uso de Java 17 y Next.js no es caprichoso; busca la máxima estabilidad y la menor fricción posible para el usuario final.

2. **Productividad Humana:** A diferencia de Jira o Trello, MindFlow entiende la psicología del usuario disperso, priorizando la **Carga Cognitiva** y la **Felicidad** sobre la métrica fría de horas trabajadas.

3. **Sistema Motivacional:** La gamificación integrada convierte la disciplina en un juego, eliminando la ansiedad que suele producir una lista de tareas interminable.

---

## Historial de Revisiones

| Versión | Fecha | Autor | Cambios |
|---------|-------|-------|---------|
| 1.2 | Marzo 2026 | José Luis Negrete | Versión inicial — cubre Épicas 1–5, historias US-01 a US-23, RNF-01 a RNF-11 |

---

*Product Requirements Document — MindFlow v1.2*  
*Autor: José Luis Negrete · Marzo 2026*