# MindFlow — Propuesta de Proyecto
## Versión 1.2

**Proyecto:** MindFlow — Sistema de Soporte Cognitivo  
**Documento:** Propuesta de Proyecto  
**Versión:** 1.2  
**Autor:** José Luis Negrete  
**Fecha:** Marzo 2026  
**Estado:** Activo

---

## Índice de Contenido

1. [Visión General](#1-visión-general)
2. [Alcance Funcional (MVP - Capa 1)](#2-alcance-funcional-mvp---capa-1)
3. [Propuesta de Valor: El Diferenciador Estratégico](#3-propuesta-de-valor-el-diferenciador-estratégico)
4. [Arquitectura Técnica y Stack Tecnológico](#4-arquitectura-técnica-y-stack-tecnológico)
5. [Roadmap de Evolución (Post-MVP)](#5-roadmap-de-evolución-post-mvp)
6. [Conclusión de la Propuesta](#conclusión-de-la-propuesta)

---

## 1. Visión General

### 1.1 Introducción

**MindFlow** nace como una respuesta tecnológica a la creciente fragmentación de la atención en el entorno digital moderno. No se define simplemente como un gestor de tareas (*To-Do List*), sino como un **Sistema de Soporte Cognitivo** y un **Cerebro Externo Adaptativo**. El proyecto está diseñado para cerrar la brecha entre la **intención** (lo que planeamos hacer) y la **ejecución** (lo que realmente logramos), atacando directamente problemas como la procrastinación, la parálisis por decisión y la dispersión mental.

### 1.2 Filosofía del Producto: "Fricción Cero"

La arquitectura de MindFlow se basa en el principio de que **la organización no debe ser un trabajo en sí mismo**. La mayoría de las herramientas de Project Management fallan para el usuario disperso porque exigen demasiados datos de entrada (fechas rígidas, etiquetas, sub-proyectos) antes de permitir la creación de una tarea.

MindFlow invierte este proceso:

1. **Captura Primero:** Descarga de la memoria de trabajo de forma inmediata.
2. **Estructura Después:** Organización asistida cuando el usuario tiene la energía mental para hacerlo.

### 1.3 El Problema que Resolvemos

En los sectores de alta demanda intelectual (TI, Creativos, Gestión), el agotamiento no suele venir de la cantidad de trabajo, sino de la **gestión de la carga cognitiva**. Los sistemas actuales tratan todas las horas por igual, pero para una persona dispersa, una hora de "trabajo administrativo" no consume la misma energía que una hora de "arquitectura técnica". MindFlow introduce la variable de **Esfuerzo Percibido** para equilibrar la semana de forma realista.

### 1.4 Propuesta de Valor Única

A diferencia de las soluciones de mercado, MindFlow ofrece:

- **Flexibilidad Arquitectónica:** Una infraestructura en **Spring Boot** preparada para evolucionar de un simple CRUD a un motor de recomendaciones inteligente.
- **Autonomía vs. Rigidez:** El usuario es el dueño de su tiempo, pero el sistema actúa como un "observador silencioso" que detecta patrones de abandono y sugiere reenganches.
- **Enfoque en el Resultado Semanal:** El éxito no se mide por cumplir un horario estricto, sino por la limpieza total del contenedor de tareas semanal, respetando los ritmos biológicos del usuario.

---

## 2. Alcance Funcional (MVP - Capa 1)

El alcance de este MVP se fundamenta en la **'Fricción Cero'** para la captura de información, permitiendo que cualquier entrada sea persistida instantáneamente bajo el estado **'RAW'** sin requerir metadatos obligatorios. A diferencia de soluciones tradicionales, el ecosistema integra de forma nativa el **Motor de Gamificación** (XP, niveles y recompensas por 'No Negociables') y el sistema de recuperación de enfoque **'Smart-Nudge'** configurado a los **10 minutos** de inactividad. Esta combinación garantiza no solo el registro de tareas, sino una retención del usuario superior al transformar la productividad en un proceso lúdico y cognitivamente ligero.

### 2.1 Módulo de Gestión de Actividades (Cerebro Externo)

- **Captura Rápida (Quick-In):** Interfaz simplificada para ingresar tareas con solo un campo de texto. El sistema permite guardar la tarea sin asignar fecha, categoría o prioridad de inmediato.
- **Enriquecimiento Diferido:** Panel de "Tareas Pendientes de Clasificar" donde el usuario, en un momento de mayor enfoque, asigna metadatos a las capturas rápidas.
- **Estados de Tarea Adaptativos:** Flujo de estados simplificado: *Pendiente, En Curso, Pausada y Completada*.

### 2.2 Planificación Semanal y Priorización

- **Contenedor Semanal (Backlog):** Espacio donde se visualizan todas las actividades comprometidas para la semana en curso, independientemente del día específico.
- **Los "3 No Negociables":** Funcionalidad para marcar un máximo de tres tareas diarias como críticas. El sistema resaltará estas tareas sobre las demás para evitar la parálisis por exceso de opciones.
- **Categorización Simple:** Agrupación de tareas por etiquetas de contexto (ej. Trabajo, Hogar, Salud, Creativo).

### 2.3 Ejecución y Enfoque (Anti-dispersión)

- **Focus-Timer:** Cronómetro integrado en cada tarea. Al activarse, el sistema entra visualmente en "Modo Enfoque", ocultando distracciones de otras tareas pendientes.
- **Registro de Carga Cognitiva:** Al finalizar o pausar una tarea, el sistema solicita una valoración rápida (1-5) del esfuerzo mental percibido.
- **Detector de Inactividad Básico:** Alerta visual si el timer está activo pero no se detecta interacción en la aplicación durante un periodo de 10 minutos.

### 2.4 Reportes y Visualización (Insights)

- **Dashboard de Cumplimiento:** Gráfico de progreso semanal que muestra el porcentaje de tareas completadas frente al total planeado.
- **Distribución por Categoría:** Gráfico de pastel que desglosa en qué áreas el usuario invierte más tiempo.
- **Métrica de Esfuerzo:** Comparativa visual entre el tiempo cronológico invertido y la carga cognitiva experimentada.

### 2.5 Exclusiones del MVP (Fuera de Alcance Inicial)

Para garantizar una salida a producción ágil, los siguientes puntos **no** forman parte del MVP:

- Integraciones con calendarios externos (Google Calendar/Outlook).
- Sistema de colaboración entre múltiples usuarios o equipos.
- Algoritmos de recomendación basados en Machine Learning (Inteligencia de Capa 3).
- Aplicación móvil nativa (se utilizará un diseño *Responsive Web*).

---

## 3. Propuesta de Valor: El Diferenciador Estratégico

La propuesta de valor de **MindFlow** se aleja de la productividad tradicional basada en el "hacer más" para centrarse en el **"hacer con intención"**. A continuación, se detallan los pilares que hacen de esta aplicación una solución única en el mercado de software de gestión personal.

### 3.1 Reducción Drástica de la Fricción de Entrada

El mayor enemigo de la persona dispersa es el proceso de organización en sí mismo. MindFlow elimina la "parálisis por captura" mediante una arquitectura de **Cerebro Externo**.

- **Valor:** El usuario puede vaciar su mente en segundos sin preocuparse por etiquetas, fechas o prioridades en el momento del registro. Esto reduce la fatiga de decisión inicial y asegura que ninguna idea se pierda.

### 3.2 Gestión Basada en la Energía, no solo en el Tiempo

A diferencia de un calendario rígido, MindFlow introduce la variable de **Carga Cognitiva (Esfuerzo Percibido)**.

- **Valor:** Permite al usuario entender que 1 hora de "Análisis Técnico" agota más que 1 hora de "Responder Correos". El sistema ayuda a balancear la semana para evitar el *burnout* y optimizar los momentos de alta energía.

### 3.3 El Sistema de "No Negociables" (Foco Extremo)

La dispersión suele venir de ver una lista de 20 tareas pendientes al mismo tiempo.

- **Valor:** Al obligar al usuario a elegir un máximo de **3 "No Negociables"** al día, el software actúa como un filtro mental que protege la atención y garantiza que, aunque no se haga todo, se haga lo que realmente importa.

### 3.4 Arquitectura de Acompañamiento (Anti-Abandono)

MindFlow no es un observador pasivo. Gracias a su motor de eventos en **Spring Boot**, el sistema detecta patrones de inactividad cuando un cronómetro está corriendo.

- **Valor:** Actúa como un 'compañero de trabajo' que ofrece un empujón suave a los **10 minutos** de inactividad, convirtiendo el software en una herramienta de entrenamiento conductual.

### 3.5 Transparencia de Intención vs. Realidad

A través de sus Dashboards, la aplicación revela la brecha entre lo que el usuario *cree* que puede hacer y lo que *realmente* hace.

- **Valor:** Genera una retroalimentación honesta (data-driven) que educa al usuario para planificar semanas futuras de forma más realista, reduciendo el sentimiento de culpa por tareas no terminadas.

### Resumen de Beneficios Clave

| Problema Común | Solución MindFlow | Resultado para el Usuario |
|----------------|-------------------|--------------------------|
| Olvido de ideas por no anotarlas | Captura en < 3 segundos | Mente despejada y tranquila |
| Agobio por listas interminables | Foco en 3 "No Negociables" | Sensación de logro diario |
| Subestimación del esfuerzo | Métrica de Carga Cognitiva | Planificación realista y sostenible |
| Desvío de la atención | Modo Enfoque y Alertas | Mayor tiempo en estado de "Flow" |

---

## 4. Arquitectura Técnica y Stack Tecnológico

La arquitectura de **MindFlow** se basa en un ecosistema de alto rendimiento, diseñado para ser *Cloud Native* y altamente reactivo. El stack seleccionado permite un desarrollo ágil y una separación clara entre la lógica de negocio y la capa de presentación.

### 4.1 Backend: El Motor de Ejecución (Java 17 & Spring Boot 3)

Se utilizará **Java 17** como lenguaje base por su estabilidad de largo plazo (LTS) y mejoras en el rendimiento de la JVM. El núcleo se construye sobre **Spring Boot 3.x**.

- **Spring Boot Starters:** Uso de *Spring Web* para APIs RESTful y *Spring Data JPA* para la persistencia.
- **Seguridad Robustecida:** Implementación de **Spring Security** con **OAuth2/JWT** para asegurar que el "Cerebro Externo" del usuario sea privado y accesible solo por él.
- **Programación Asíncrona:** Uso de `@Async` y **WebSockets** para manejar el cronómetro de tareas y las notificaciones de inactividad sin bloquear el hilo principal.
- **Validación de Datos:** Uso de *Hibernate Validator* para asegurar que las tareas capturadas cumplan con los requisitos mínimos antes de persistirse.

### 4.2 Frontend: Interfaz de Usuario (React & Next.js 14+)

Para la capa de cliente, se ha seleccionado **Next.js**, el framework líder de **React**, para ofrecer una aplicación web con velocidad de respuesta instantánea.

- **Server-Side Rendering (SSR) & Static Generation:** Permite que la aplicación cargue los Dashboards y la lista de tareas de forma casi inmediata.
- **App Router:** Estructura de navegación moderna que facilita la gestión de estados complejos entre el "Modo Enfoque" y la "Planificación Semanal".
- **React Hooks & Context API:** Para gestionar el estado global del timer de forma eficiente sin necesidad de librerías externas pesadas.
- **Tailwind CSS:** Framework de utilidades para un diseño minimalista, limpio y con soporte nativo para "Modo Oscuro" (ideal para sesiones de enfoque nocturnas).

### 4.3 Persistencia y Mensajería

- **PostgreSQL:** Motor relacional robusto para el almacenamiento de Usuarios, Tareas y Logs de Esfuerzo. Se aprovecha el tipo de dato **JSONB** para la flexibilidad de la "Captura Rápida".
- **Flyway / Liquibase:** Control de versiones de la base de datos para asegurar despliegues consistentes en la nube.
- **Redis:** Almacenamiento en memoria para sesiones activas y estados temporales del cronómetro (evita escrituras constantes en disco durante el tracking).

### 4.4 Infraestructura y Despliegue

- **Docker & Docker Compose:** Contenerización de los servicios para un despliegue "Plug & Play".
- **Vercel / AWS Amplify:** Para el despliegue optimizado del frontend (Next.js).
- **AWS ECS / Railway:** Para el alojamiento de los microservicios de Spring Boot en contenedores escalables.

### 4.5 Diagrama Lógico de la Solución

El siguiente diagrama describe la interacción entre el usuario, la capa de presentación (Next.js) y los servicios de backend (Spring Boot), detallando el flujo de datos desde la captura de una tarea hasta su análisis en el dashboard.

```
┌─────────────────────────────────────────┐
│       [ CAPA DE CLIENTE / FRONTEND ]    │
│              React + Next.js            │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│      [ CAPA DE SEGURIDAD Y RUTA ]       │
│          Spring Cloud Gateway           │
│  ◄── Auth Service / JWT                 │
└──────┬──────────┬──────────┬────────────┘
       │          │          │          │
┌──────▼──┐ ┌────▼────┐ ┌───▼─────┐ ┌──▼──────┐
│  TASK   │ │  FOCUS  │ │ METRICS │ │PLANNING │
│ SERVICE │ │  TIMER  │ │   SVC   │ │   SVC   │
│(Spring) │ │  (WS)   │ │(Analyt.)│ │(Prior.) │
└─────────┘ └─────────┘ └─────────┘ └─────────┘
                   │
┌──────────────────▼──────────────────────┐
│      [ CAPA DE PERSISTENCIA Y CACHÉ ]   │
│           PostgreSQL + Redis            │
└─────────────────────────────────────────┘
```

**Descripción de Flujos Técnicos:**

1. **Capa de Cliente (Next.js):** El usuario interactúa con la interfaz de "Captura Rápida". La aplicación utiliza **Server Components** para la carga inicial y **Client Components** para el manejo del Timer en tiempo real, garantizando una latencia mínima.

2. **Gateway & Seguridad:** Todas las peticiones pasan por un **Spring Cloud Gateway**. Este valida el token **JWT** contra el servicio de autenticación antes de permitir el paso a los microservicios core.

3. **Servicios Core (Java 17 / Spring Boot):**
   - **Task Service:** Procesa el CRUD de tareas y maneja la lógica de categorías.
   - **Focus Timer:** Módulo especializado en la persistencia de intervalos de tiempo. Se comunica mediante **WebSockets** para enviar señales de inactividad al cliente.
   - **Metrics Service:** Recolecta los datos de tiempo y carga cognitiva para transformarlos en KPIs de eficiencia.
   - **Planning Service:** Ejecuta la lógica de negocio para la selección de los "3 No Negociables" y la organización del contenedor semanal.

4. **Persistencia Híbrida:**
   - **PostgreSQL** guarda el historial a largo plazo y la estructura de usuarios/tareas.
   - **Redis** se utiliza como un "buzón" de estado rápido para que, si el usuario refresca el navegador, el cronómetro de la tarea activa no se pierda y continúe exactamente donde estaba.

---

## 5. Roadmap de Evolución (Post-MVP)

Una vez consolidada la estabilidad del core técnico en **Java 17** y la interfaz en **Next.js**, el proyecto **MindFlow** evolucionará a través de tres fases incrementales. Esta hoja de ruta asegura que el producto pase de ser una herramienta de registro a un **Asistente Proactivo de Productividad**.

### Fase 1: Inteligencia de Datos y Patrones, Ecosistema de Gamificación y Engagement (Meses 4-6)

- **Algoritmo de Predicción de Enfoque:** Implementación de un microservicio analítico que identifique en qué ventanas horarias el usuario completa tareas de "Alta Carga Cognitiva" con mayor velocidad.
- **Redistribución Sugerida:** El sistema detectará si el usuario ha sobreplanificado un día específico y sugerirá mover tareas de baja prioridad a días con menor carga proyectada.
- **Integración de Notificaciones Inteligentes:** Alertas no intrusivas basadas en el contexto (ej. *"Has estado en tareas administrativas 2 horas, ¿quieres pasar a un 'No Negociable' creativo?"*).
- **Sistema de "Rachas de Flow":** Recompensas visuales por completar los "3 No Negociables" de forma consecutiva durante la semana.
- **Logros por Consistencia:** Desbloqueo de temas visuales y reportes avanzados de productividad histórica al mantener niveles de cumplimiento superiores al 80%.
- **Modo Zen Avanzado:** Integración con APIs de música ambiental o bloqueadores de sitios web (vía extensión de navegador) sincronizados con el **Focus-Timer** de Next.js.

### Fase 2: Integración de Biofeedback y Salud Mental (Meses 7-9)

- **Correlación de Bienestar:** Opción de conectar wearables (Apple Health, Garmin) para cruzar datos de frecuencia cardíaca o calidad de sueño con la eficiencia en las tareas.
- **Detección de Fatiga Digital:** Si los tiempos de resolución de tareas simples comienzan a aumentar drásticamente, el sistema sugerirá un "Break Obligatorio" para prevenir el *burnout*.
- **MindFlow para Equipos (B2B):** Adaptación de la arquitectura para permitir "Dashboards de Salud de Equipo", donde los líderes de proyecto puedan ver la carga cognitiva agregada del grupo sin invadir la privacidad individual.

---

## Conclusión de la Propuesta

**MindFlow** representa la intersección entre la **Arquitectura de Software robusta** y la **Psicología del Comportamiento**. Al utilizar un stack moderno y escalable, garantizamos un producto que no solo ayuda a organizar tareas, sino que educa al usuario para recuperar su capacidad de enfoque en un mundo hiper-distraído.

---

*MindFlow — Propuesta de Proyecto v1.2*  
*Autor: José Luis Negrete · Marzo 2026*