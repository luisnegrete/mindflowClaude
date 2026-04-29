# Generar escenarios BDD desde la Especificación de Casos de Prueba

Genera escenarios Gherkin (backend) o specs E2E (frontend) a partir de los casos de prueba documentados en los archivos QC-BE-002 o QC-FE-002. Sigue estos pasos en orden.

---

## Cómo invocar este skill

```
/generate-bdd [scope] [filtro]
```

- **`scope`**: `be` (backend API) o `fe` (frontend E2E). Si se omite, pregunta al usuario.
- **`filtro`** (opcional): ID exacto (`TC-AUTH-001`), módulo (`auth`, `planning`, `tasks`) o vacío para procesar todos.

Ejemplos:
- `/generate-bdd be TC-AUTH-001` → genera solo ese TC
- `/generate-bdd be planning` → genera todos los TCs del módulo PLANNING
- `/generate-bdd fe auth` → genera los TCs de TC-FE-AUTH
- `/generate-bdd be` → genera todos los TCs de backend no implementados aún

---

## 1. Localiza el documento de especificación

Según el scope indicado:

```bash
# Backend
ls "docs/QC-BE-002 Especificacion de Casos de Prueba - MindFlow API"*.md

# Frontend
ls "docs/QC-FE-002 Especificacion de Casos de Prueba - MindFlow Frontend"*.md
```

Lee el archivo completo encontrado. Si no existe, avisa al usuario y termina.

---

## 2. Identifica los TCs a convertir

Extrae del documento los casos de prueba que coincidan con el filtro dado.

Si no se especificó filtro para backend, cruza con los escenarios ya existentes en `qa-api/src/test/resources/features/` para identificar **solo los TCs no implementados**:

```bash
grep -rh "@TC-" qa-api/src/test/resources/features/ | sort
```

Un TC ya está implementado si su tag `@TC-XXX-NNN` aparece en algún `.feature`. Incluye únicamente los que faltan.

Para cada TC a procesar, extrae estos campos del documento:

| Campo doc | Uso en BDD |
|-----------|-----------|
| **ID** | Tag `@TC-XXX-NNN` + parte del título del Scenario |
| **Título** | Título del Scenario |
| **Pre-cond.** | Determina si necesita `@logged`, `Given` de setup, o precondiciones implícitas |
| **Pasos / Datos** | Genera los `When` y sus parámetros |
| **Resultado esperado** | Genera los `Then` (status code, campos del body) |

---

## 3. Reglas de traducción para Backend (Cucumber/Gherkin)

### 3a. Tags

Siempre asigna estos tags al Scenario:

- `@TC-XXX-NNN` — ID del caso exacto
- `@logged` — si la Pre-cond. menciona autenticación, token JWT o un usuario registrado/logueado
- No añadir más tags que los ya establecidos en el Feature padre

### 3b. Given (Pre-condiciones)

Usa los `Given` steps del proyecto cuando apliquen:

| Pre-cond del doc | Given Gherkin |
|-----------------|---------------|
| "usuario autenticado" / "token válido" | *(resuelto por `@logged` + hook, no necesita Given explícito)* |
| "tarea existe" / "tarea en status X" | `Given una tarea en status "X"` |
| "tarea creada en el sistema" | `Given una tarea creada en el sistema` |
| "dos usuarios / segundo usuario" | `Given dos usuarios autenticados con una tarea del primer usuario` |
| "existe al menos una tarea" | `Given existe al menos una tarea creada` |
| Sin pre-cond especial (solo auth) | *(solo `@logged`, sin Given)* |

Si la pre-cond necesita un Given que no existe aún en los step definitions, escríbelo igual en Gherkin y añade un comentario `# TODO: implementar step definition`.

### 3c. When (Acciones)

Traduce cada llamada HTTP del doc a un step `When`:

- Prefiere reusar steps existentes en los `*Steps.java` del proyecto.
- Para endpoints nuevos (sin step), escribe un `When` descriptivo en español siguiendo el patrón del proyecto y añade `# TODO: implementar step definition`.
- Los parámetros de los steps van entre comillas: `When cambia el status a "PENDING"`.
- Si el doc indica múltiples pasos de acción consecutivos, usa `And` para el segundo en adelante.

### 3d. Then (Verificaciones)

Siempre incluye al menos:
1. `Then la respuesta es <statusCode>` — usando el step de `CommonSteps`
2. Si el resultado esperado valida un campo del body, añade un `And` con el step correspondiente. Si no existe, escríbelo y marca `# TODO`.

### 3e. Estructura del bloque completo

```gherkin
  @TC-XXX-NNN
  Scenario: TC-XXX-NNN — <Título del caso>
    Given <pre-condición si aplica>
    When <acción principal>
    Then la respuesta es <statusCode>
    And <validación adicional del body si aplica>
```

---

## 4. Reglas de traducción para Frontend (E2E — Playwright)

> Si el proyecto no tiene directorio `qa-e2e/`, genera los escenarios en formato Gherkin igualmente y avisa al usuario que deberá crear la infraestructura E2E.

### 4a. Estructura base

```gherkin
  @TC-FE-XXX-NNN
  Scenario: TC-FE-XXX-NNN — <Título del caso>
    Given el usuario navega a "<ruta>"
    When <acción UI usando la notación del doc>
    Then <resultado esperado de la UI>
```

### 4b. Traducción de acciones UI

| Notación del doc | Step Gherkin |
|-----------------|-------------|
| `[ESCRIBE] campo: "valor"` | `When escribe "valor" en el campo "<campo>"` |
| `[CLIC] en botón "X"` | `When hace clic en el botón "X"` |
| `[ENTER]` | `When presiona Enter` |
| `[ESC]` | `When presiona Escape` |
| `[DRAG] elemento A → [DROP] en B` | `When arrastra "<A>" y suelta en "<B>"` |
| `[SWIPE-IZQ]` | `When desliza la tarea hacia la izquierda` |

### 4c. Resultado esperado UI

Cada punto del "Resultado esperado" del doc se convierte en un `Then`/`And`:

- Redirección → `Then la página muestra la ruta "/dashboard"`
- Elemento visible → `Then se muestra el mensaje "X"`
- Elemento no visible → `Then no se muestra el modal de confirmación`
- Validación de red (DevTools) → `# Nota: verificar en DevTools Network: <descripción>`

---

## 5. Mapeo de módulos a archivos `.feature`

### Backend

| Módulo del doc | Archivo feature destino |
|----------------|------------------------|
| AUTH | `qa-api/src/test/resources/features/auth.feature` |
| TASKS (CRUD) | `qa-api/src/test/resources/features/tasks_crud.feature` |
| TASKS (status) | `qa-api/src/test/resources/features/tasks_status.feature` |
| TASKS (seguridad) | `qa-api/src/test/resources/features/tasks_security.feature` |
| PLANNING | `qa-api/src/test/resources/features/planning.feature` |
| FOCUS | `qa-api/src/test/resources/features/focus.feature` |
| GAMIFICATION / GAMIFICATION-PENALTIES | `qa-api/src/test/resources/features/gamification.feature` *(crear si no existe)* |
| ANALYTICS | `qa-api/src/test/resources/features/analytics.feature` *(crear si no existe)* |
| SECURITY | `qa-api/src/test/resources/features/tasks_security.feature` |
| E2E | `qa-api/src/test/resources/features/e2e.feature` *(crear si no existe)* |

Para decidir si un TC de TASKS va a `tasks_crud`, `tasks_status` o `tasks_security`, usa esta heurística:
- Contiene transición de status → `tasks_status`
- Contiene "segundo usuario", "sin token", "acceso no autorizado" → `tasks_security`
- Resto (crear, listar, obtener, actualizar, eliminar) → `tasks_crud`

### Frontend

Cada módulo del doc QC-FE-002 mapea a un spec de Playwright en `qa-e2e/specs/<modulo>.spec.ts` (o `.feature` si se usa Cucumber E2E).

---

## 6. Escribe los escenarios generados

Para cada TC procesado:

1. Determina el archivo `.feature` destino según el mapeo del paso 5.
2. Lee el archivo destino si existe.
3. Verifica que el tag `@TC-XXX-NNN` no esté ya presente (evita duplicados).
4. Si el archivo destino no existe, créalo con la cabecera estándar:

```gherkin
@<módulo> @logged
Feature: <Nombre del módulo en español>
```

   Usa `@logged` en el Feature solo si **todos** los TCs del módulo requieren autenticación. Si son mixtos, omite `@logged` del Feature y ponlo en los Scenarios individuales.

5. Añade el bloque del Scenario al final del archivo.

---

## 7. Detecta step definitions pendientes

Después de generar todos los escenarios, revisa si hay steps `When`/`Then`/`Given` que no existen en ningún `*Steps.java`:

```bash
grep -rh "def\|@When\|@Then\|@Given" qa-api/src/test/java/com/mindflow/qa/steps/
```

Para cada step nuevo identifica qué clase `*Steps.java` debería recibirlo según el módulo (p.ej. los steps de PLANNING van a `PlanningSteps.java`).

---

## 8. Reporta al usuario

Al terminar muestra un resumen con:

- Cuántos TCs procesó y de qué módulos
- Qué archivos `.feature` se crearon o modificaron
- Lista de todos los step definitions pendientes de implementar, agrupados por clase `*Steps.java`, con el texto exacto del step para facilitar el copy-paste
- Si algún TC fue saltado por ya estar implementado, listarlos brevemente
