# Actualizar documentación técnica del proyecto

Actualiza la documentación técnica de MindFlow para reflejar los cambios introducidos en la rama actual respecto a `main`. Sigue estos pasos en orden:

---

## 1. Analiza los cambios de la rama

Ejecuta los siguientes comandos para entender qué cambió:

```bash
git diff main...HEAD --name-only
git diff main...HEAD --stat
git log main...HEAD --oneline
```

Clasifica los archivos modificados en una o más de estas categorías:

- **Backend**: cualquier archivo bajo `backend/src/`
- **Frontend**: cualquier archivo bajo `frontend/`
- **QA-API**: cualquier archivo bajo `qa-api/`
- **QA-E2E**: cualquier archivo bajo `qa-e2e/`
- **Config**: `next.config.mjs`, `middleware.ts`, `backend/pom.xml`, `application.properties`
- **Migraciones**: archivos `Vn__*.sql` en `backend/src/main/resources/db/migration/`
- **Infra**: `docker-compose*.yml`, `backend/Dockerfile`, `qa-api/Dockerfile`, `*.env*`, `.env.qa`, `.env.example`

Para cada archivo relevante, lee su contenido completo usando el diff:
```bash
git diff main...HEAD -- <archivo>
```

Si no hay cambios en ninguna categoría relevante (solo cambios en Bruno, skills `.claude/`, o assets), termina aquí e informa al usuario que no hay documentación que actualizar.

---

## 2. Determina las versiones actuales

Localiza los archivos de documentación actuales con:
```bash
ls docs/Documentacion\ Tecnica\ Backend\ -\ MindFlow\ v*.md
ls docs/Documentacion\ Tecnica\ Frontend\ -\ MindFlow\ v*.md
```

Extrae el número de versión del nombre del archivo encontrado (no uses un número hardcodeado).

- Incrementa el **parche** de la versión (e.g. v1.7 → v1.8) para cada doc de Backend o Frontend que tenga cambios relevantes.
- La propuesta QA (`docs/Propuesta Arquitectonica QA Automation - MindFlow.md`) **no tiene versión en el nombre** — se actualiza en el cuerpo del documento en la sección "Historial de cambios".

---

## 3. Actualiza la Documentación Técnica de Backend

Solo si hay cambios en **Backend** o **Config**. Lee el archivo completo y aplica estas modificaciones:

### 3a. Cabecera del documento
- Cambia el número de versión en el título: `# Documentación Técnica Backend — MindFlow vX.Y`
- Actualiza la línea `**Versión:** X.Y`
- Actualiza la línea `**Fecha:**` si cambió el mes
- Si se añadió una migración Flyway, agrégala a la línea `**Migraciones activas:**`

### 3b. Bloque de cambios (justo antes del `---` de la ToC)
Añade un nuevo bloque `>` al principio (encima de los existentes):

```markdown
> **Cambios respecto a vX.Y (<descripción breve del sprint/fix>):** <lista concisa de los cambios técnicos: clases nuevas, métodos añadidos/modificados, endpoints nuevos, cambios en umbrales/configuración>
```

Sé específico: nombra clases, métodos, constantes, endpoints afectados.

### 3c. Tabla de Contenidos
Si se añadió una sección nueva al documento (nuevo módulo, nueva capa, nueva migración relevante), agrégala al TOC con su ancla correspondiente.

### 3d. Secciones internas relevantes
Actualiza las secciones del documento que correspondan a los cambios:
- **Capa de Controladores**: si se añadieron/modificaron endpoints
- **Capa de Servicios**: si se añadieron/modificaron métodos de servicio
- **Capa de Configuración**: si cambió `application.properties` o beans
- **Migraciones Flyway**: si se añadió una nueva migración
- **Módulo Redis — Focus Session**: si cambió `FocusSession` o `FocusSessionRepository`
- **Flujos Principales**: si cambió algún flujo end-to-end

### 3e. Historial de Revisiones (si existe tabla)
Añade una fila nueva al inicio de la tabla:

```markdown
| X.Y | <Mes Año> | José Luis Negrete | <Descripción de 1 línea> |
```

### 3f. Nombre del archivo
Renombra el archivo para reflejar la nueva versión usando `git mv`:
```bash
git mv "docs/Documentacion Tecnica Backend - MindFlow vX.Y-1.md" \
       "docs/Documentacion Tecnica Backend - MindFlow vX.Y.md"
```
Si el comando falla (cambios sin stagear en el doc), completa el contenido igualmente y avisa al usuario que debe hacer el rename manualmente antes del commit.

---

## 4. Actualiza la Documentación Técnica de Frontend

Solo si hay cambios en **Frontend**. Lee el archivo completo y aplica estas modificaciones:

### 4a. Cabecera del documento
- Cambia número de versión en el título
- Actualiza `**Versión:**` y `**Fecha:**`
- Si se añadió una nueva librería a `package.json`, agrégala a la línea `**Stack:**` y a la tabla del **Stack Tecnológico**
- Si se cubrió un nuevo sprint, añádelo a la línea `**Sprints cubiertos:**`

### 4b. Historial de Revisiones
Añade fila al inicio de la tabla con el nuevo sprint/fix y descripción.

### 4c. Tabla de Contenidos
Si se añadió una sección nueva, agrégala al TOC con su ancla.

### 4d. Secciones internas relevantes
Actualiza o añade las secciones que correspondan:
- Si hay nuevos **hooks**: añade subsección en "Hooks de Datos" con nombre, queryKey, descripción y endpoint
- Si hay nuevos **componentes**: añade subsección en el módulo correspondiente (Inbox, Semanal, Focus, etc.)
- Si hay nuevos **stores Zustand**: añade subsección en "Estado Global"
- Si hay cambios en `lib/types.ts`: actualiza "Capa de Tipos"
- Si hay cambios en `lib/axios.ts` o `middleware.ts` o `next.config.mjs`: actualiza "Capa de Configuración Global" o "Cliente HTTP"
- Si hay nuevo módulo completo (sprint nuevo): añade sección numerada al final con el patrón `## N. Módulo <Nombre> — S<número>`

### 4e. Nombre del archivo
Renombra el archivo para reflejar la nueva versión usando `git mv`.
Si el comando falla (cambios sin stagear en el doc), completa el contenido igualmente y avisa al usuario que debe hacer el rename manualmente antes del commit.

---

## 5. Actualiza la Propuesta de QA Automation

Solo si hay cambios en **QA-API** o **QA-E2E**. Lee el archivo completo `docs/Propuesta Arquitectonica QA Automation - MindFlow.md` y aplica las modificaciones que correspondan:

### 5a. Sección del proyecto afectado

**Si hubo cambios en `qa-api/`:**
- **Nuevas dependencias en `pom.xml`**: actualiza la tabla de tecnologías en "3.1 Tecnologías"
- **Nueva clase de infraestructura** (config, helper, utils): añádela a la estructura del árbol en "3.2 Estructura del proyecto" y descríbela en "3.3 Patrones de diseño" si introduce un patrón nuevo
- **Nueva suite de tests** (nueva clase `*Test.java` o `*Steps.java`): añade la fila correspondiente a la tabla de cobertura en "3.5 Cobertura objetivo por módulo"
- **Nuevos archivos Cucumber**: si se añadieron `*.feature`, `*Steps.java`, `CucumberRunner.java`, hooks (`@Before`/`@After`) o clases de contexto (`ScenarioContext`), actualiza el árbol en "3.2 Estructura del proyecto" y documenta el patrón BDD en "3.3 Patrones de diseño" (Runner, Glue, ScenarioContext)
- **Cambio en `BaseTest` o en un helper**: actualiza el fragmento de código en "3.3 Patrones de diseño"
- **Cambio en gestión de entornos** (`.env.example`, `.env.qa`, `Environment.java`): actualiza "3.4 Gestión de entornos"

**Si hubo cambios en `qa-e2e/`:**
- **Nuevas dependencias en `package.json`**: actualiza la tabla en "4.1 Tecnologías"
- **Nuevos Page Objects**: añádelos al árbol en "4.2 Estructura del proyecto"
- **Nuevos fixtures o helpers**: actualiza "4.3 Patrones de diseño"
- **Nuevos specs**: añade o actualiza filas en la tabla "4.5 Flujos E2E críticos a cubrir"

**Si hubo cambios en **Infra** (`docker-compose*.yml`, `Dockerfile`, `.env.qa`):**
- Actualiza o añade la sección de "Entorno de ejecución" (o equivalente) en la Propuesta QA describiendo cómo levantar los servicios para las pruebas
- Si es la primera vez que se introduce un `docker-compose.qa.yml`, documenta los servicios definidos y el comando de arranque

### 5b. Sección "Roadmap de implementación"
Si un sprint del roadmap quedó completado con los cambios de esta rama, marca sus ítems con `[x]` en lugar de `[ ]`:

```markdown
- [x] Scaffolding `qa-api` (Maven, dependencias, `BaseTest`, `AuthHelper`, `DataFactory`)
```

### 5c. Historial de cambios
Si la sección `## Historial de cambios` no existe al final del documento, créala:

```markdown
---

## Historial de cambios

| Fecha | Descripción |
|-------|-------------|
| <Mes Año> | <descripción de 1 línea de lo que cambió> |
```

Si ya existe, añade una fila nueva al inicio de la tabla.

---

## 6. Actualiza los documentos de QA (QC-BE) y Deuda Técnica

### 6a. Plan de Pruebas (`docs/QC-BE-001 Plan de Pruebas - MindFlow API vX.Y.md`)

Solo si hay cambios en **QA-API** o **QA-E2E**. Localiza el archivo con:
```bash
ls docs/QC-BE-001\ Plan\ de\ Pruebas\ -\ MindFlow\ API\ v*.md
```

Extrae la versión del nombre y aplica:
- **Cabecera**: incrementa el parche de versión, actualiza `**Versión:**` y `**Fecha:**`
- **Alcance**: si se añadió un módulo nuevo a la cobertura, añádelo a la tabla de alcance
- **Recursos / Herramientas**: si se añadió una dependencia nueva (`pom.xml`, `package.json`), refleja el cambio
- **Historial de revisiones**: añade fila al inicio con la nueva versión
- **Rename**: usa `git mv` para reflejar la nueva versión en el nombre de archivo; si falla, notifica al usuario

### 6b. Especificación de Casos de Prueba (`docs/QC-BE-002 Especificacion de Casos de Prueba - MindFlow API vX.Y.md`)

Solo si se añadieron, modificaron o eliminaron casos de prueba (`*.feature`, `*Steps.java`, `*Test.java`). Localiza el archivo con:
```bash
ls docs/QC-BE-002\ Especificacion\ de\ Casos\ de\ Prueba\ -\ MindFlow\ API\ v*.md
```

Aplica:
- **Cabecera**: incrementa el parche de versión, actualiza `**Versión:**` y `**Fecha:**`
- **Nuevos casos de prueba**: añade filas a la tabla del módulo correspondiente siguiendo el patrón `TC-<AREA>-<NNN>` ya establecido en el documento
- **Casos modificados**: actualiza los campos `Precondiciones`, `Pasos`, `Resultado Esperado` que hayan cambiado
- **Casos eliminados**: márcalos como `[ELIMINADO]` o quítalos según la convención del documento
- **Historial de revisiones**: añade fila al inicio
- **Rename**: usa `git mv` si la versión cambia; si falla, notifica al usuario

### 6c. Deuda Técnica (`qa-api/Deuda Técnica - Automatización QA API - Mindflow.md`)

Solo si hay cambios en `qa-api/` que resuelven, añaden o modifican ítems de deuda técnica. Lee el archivo completo y aplica:
- **Ítem resuelto**: si un cambio de la rama cierra una tarea de deuda, márcala como resuelta (ej. `~~descripción~~` o `[x]`) e indica la fecha
- **Nueva deuda identificada**: si el análisis del diff revela deuda nueva (workaround, TODO en el código, dependencia pendiente), añade una fila nueva con descripción, impacto y prioridad siguiendo la estructura existente
- No modifiques ítems que no estén directamente relacionados con los cambios de la rama

---

## 7. Actualiza el README.md (solo si aplica)

Actualiza `README.md` solo si los cambios son **visibles para un desarrollador externo**:
- Se añadió un endpoint nuevo → agrega a la tabla de endpoints
- Se añadió una dependencia nueva al stack → actualiza la tabla de stack
- Se añadió una migración Flyway → actualiza la lista de migraciones
- Se añadió una nueva página/ruta frontend → menciona en las secciones de frontend
- Se añadió el directorio `qa-api/` o `qa-e2e/` por primera vez → añade sección de "Testing automatizado"

No actualices el README para fixes internos o refactorizaciones.

---

## 8. Verifica la coherencia

Antes de guardar, revisa que:
- Los números de versión en el título, cabecera y tabla de historial de los docs técnicos son consistentes
- Los nombres de clases/métodos/hooks/archivos/features mencionados en los docs coinciden **exactamente** con lo que está en el código (no uses nombres aproximados)
- El bloque `> Cambios respecto a...` en los docs técnicos describe cambios reales, no intenciones
- Los ítems marcados como `[x]` en el roadmap QA corresponden a código que realmente existe en la rama
- Los IDs de casos de prueba en QC-BE-002 siguen la secuencia sin huecos ni duplicados

---

## 9. Reporta al usuario

Al terminar, muestra un resumen con:
- Qué archivos de documentación se actualizaron (nombre anterior → nuevo si hubo rename)
- Los cambios clave documentados por archivo (3–5 bullets cada uno)
- Qué ítems del roadmap QA se marcaron como completados, si aplica
- Qué ítems de deuda técnica se cerraron o añadieron, si aplica
- Si algún rename falló y requiere acción manual del usuario
- Si algún cambio era demasiado grande para documentar completamente y requiere revisión manual