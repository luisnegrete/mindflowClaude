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

Clasifica los archivos modificados:
- **Backend**: cualquier archivo bajo `backend/src/`
- **Frontend**: cualquier archivo bajo `frontend/`
- **Config**: `next.config.mjs`, `middleware.ts`, `pom.xml`, `application.properties`
- **Migraciones**: archivos `Vn__*.sql` en `backend/src/main/resources/db/migration/`

Para cada archivo relevante, lee su contenido completo usando el diff:
```bash
git diff main...HEAD -- <archivo>
```

---

## 2. Determina las versiones actuales

Lee los encabezados de los docs para saber en qué versión están:

- `docs/Documentacion Tecnica Backend - MindFlow v1.6.md` → extrae la versión del título
- `docs/Documentacion Tecnica Frontend - MindFlow v1.3.md` → extrae la versión del título

Incrementa el **parche** de la versión (e.g. v1.6 → v1.7) para cada doc que tenga cambios relevantes.

---

## 3. Actualiza la Documentación Técnica de Backend

Solo si hay cambios en `backend/`. Lee el archivo completo y aplica estas modificaciones:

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

### 3c. Secciones internas relevantes
Actualiza las secciones del documento que correspondan a los cambios:
- **Capa de Controladores**: si se añadieron/modificaron endpoints
- **Capa de Servicios**: si se añadieron/modificaron métodos de servicio
- **Capa de Configuración**: si cambió `application.properties` o beans
- **Migraciones Flyway**: si se añadió una nueva migración
- **Módulo Redis — Focus Session**: si cambió `FocusSession` o `FocusSessionRepository`
- **Flujos Principales**: si cambió algún flujo end-to-end

### 3d. Historial de Revisiones (si existe tabla)
Añade una fila nueva al inicio de la tabla:

```markdown
| X.Y | <Mes Año> | José Luis Negrete | <Descripción de 1 línea> |
```

### 3e. Nombre del archivo
Renombra el archivo para reflejar la nueva versión:
- De: `docs/Documentacion Tecnica Backend - MindFlow v1.6.md`
- A: `docs/Documentacion Tecnica Backend - MindFlow vX.Y.md`

---

## 4. Actualiza la Documentación Técnica de Frontend

Solo si hay cambios en `frontend/`. Lee el archivo completo y aplica estas modificaciones:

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
Renombra el archivo para reflejar la nueva versión.

---

## 5. Actualiza el README.md (solo si aplica)

Actualiza `README.md` solo si los cambios son **visibles para un desarrollador externo**:
- Se añadió un endpoint nuevo → agrega a la tabla de endpoints
- Se añadió una dependencia nueva al stack → actualiza la tabla de stack
- Se añadió una migración Flyway → actualiza la lista de migraciones
- Se añadió una nueva página/ruta frontend → menciona en las secciones de frontend

No actualices el README para fixes internos o refactorizaciones.

---

## 6. Verifica la coherencia

Antes de guardar, revisa que:
- Los números de versión en el título, cabecera y tabla de historial son consistentes
- Los nombres de clases/métodos/hooks mencionados en los docs coinciden exactamente con lo que está en el código (no uses nombres aproximados)
- El bloque `> Cambios respecto a...` describe cambios reales, no intenciones

---

## 7. Reporta al usuario

Al terminar, muestra un resumen con:
- Qué archivos de documentación se actualizaron
- La versión anterior y la nueva de cada uno
- Los cambios clave que se documentaron (3–5 bullets)
- Si algún cambio era demasiado grande para documentar completamente y requiere revisión manual