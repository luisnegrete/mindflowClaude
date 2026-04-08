# QC-003 — Especificación de Casos de Prueba
## MindFlow Frontend v1.0

| Campo        | Valor                                          |
|-------------|------------------------------------------------|
| Documento   | QC-003                                         |
| Versión     | 1.0                                            |
| Fecha       | 2026-04-08                                     |
| Autor       | José Luis Negrete                              |
| Proyecto    | MindFlow Frontend — S9–S11                     |
| Referencia  | QC-002 Plan de Pruebas Frontend v1.0           |

---

## Índice

1. [Convenciones](#1-convenciones)
2. [Módulo AUTH — Autenticación y Sesión](#2-módulo-auth)
3. [Módulo QUICK-IN — Captura Rápida](#3-módulo-quick-in)
4. [Módulo INBOX — Gestión de Tareas RAW](#4-módulo-inbox)
5. [Módulo SEMANAL — Contenedor Semanal](#5-módulo-semanal)
6. [Módulo REZAGADAS — Tareas de Semanas Anteriores](#6-módulo-rezagadas)
7. [Módulo DARK MODE — Tema Visual](#7-módulo-dark-mode)
8. [Módulo RESPONSIVE — Adaptación de Pantalla](#8-módulo-responsive)
9. [Módulo E2E — Flujos Extremo a Extremo](#9-módulo-e2e)
10. [Apéndice A — Mapa de casos por módulo](#apéndice-a--mapa-de-casos-por-módulo)
11. [Apéndice B — Preparación de datos de prueba](#apéndice-b--preparación-de-datos-de-prueba)

---

## 1. Convenciones

### 1.1 Estructura de cada caso de prueba

```
ID        Identificador único (e.g., TC-FE-AUTH-001)
Título    Descripción corta del caso
Prioridad P1 Crítico | P2 Alto | P3 Medio | P4 Bajo
Req.      Requisito asociado (US-XX o RNF-XX del PRD v1.3)
Pre-cond. Estado previo necesario
Pasos     Secuencia de acciones del tester
Esperado  Comportamiento esperado de la UI
Notas     Técnica de verificación o aclaración
```

### 1.2 Notación de acciones de UI

| Acción | Notación |
|--------|---------|
| Clic con mouse | `[CLIC]` |
| Tocar en pantalla táctil | `[TOQUE]` |
| Escribir texto | `[ESCRIBE]` |
| Presionar tecla | `[ENTER]`, `[TAB]`, `[ESC]` |
| Arrastrar elemento | `[DRAG]` |
| Soltar elemento | `[DROP]` |
| Deslizar horizontalmente | `[SWIPE-IZQ]`, `[SWIPE-DER]` |
| Esperar resultado visual | `→` |

### 1.3 Técnicas de verificación

| Técnica | Descripción |
|---------|-------------|
| **Visual** | Observar la UI directamente |
| **DevTools Network** | Inspeccionar requests en la pestaña Network de Chrome DevTools |
| **DevTools Throttling** | Reducir velocidad de red: Network → Slow 3G / Offline |
| **BD** | Consulta SQL directa en psql / DBeaver |
| **DevTools Storage** | Inspeccionar cookies y localStorage en Application tab |

### 1.4 Ambiente de referencia

- **URL:** `http://localhost:3000`
- **Navegador primario:** Chrome 124+
- **Backend:** `http://localhost:8080` (Docker corriendo)
- **Usuario de prueba:** `qc@mindflow.dev` / `QcMindflow123!` (registrado vía TC-FE-AUTH-001)

### 1.5 Clasificación de resultados

- **PASS** — La UI se comporta exactamente como se describe en "Esperado".
- **FAIL** — Cualquier diferencia observable. Documentar con screenshot.
- **SKIP** — No ejecutado por bloqueante externo.
- **BLOCKED** — Dependencia sin resolver.

---

## 2. Módulo AUTH

### TC-FE-AUTH-001 — Registro exitoso: redirige a dashboard

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-Registro |
| **Pre-cond.** | Email no registrado; frontend corriendo en localhost:3000 |

**Pasos**
1. Navegar a `http://localhost:3000/register`
2. `[ESCRIBE]` username: `qc_tester`
3. `[ESCRIBE]` email: `qc@mindflow.dev`
4. `[ESCRIBE]` password: `QcMindflow123!`
5. `[CLIC]` en botón "Registrarse"

**Resultado esperado**
- La página redirige automáticamente a `/dashboard`
- El Header muestra `Hola, qc_tester` y `Nivel 1 · 0 XP`
- No hay mensajes de error visibles

**Notas**
- DevTools Network: verificar `POST /api/v1/auth/register` → 201
- DevTools Storage → Cookies: verificar que existen `mindflow_access` y `mindflow_refresh`
- DevTools Storage → localStorage: verificar clave `mindflow-auth` con `isAuthenticated: true`

---

### TC-FE-AUTH-002 — Registro con email duplicado: muestra error

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-Registro |
| **Pre-cond.** | TC-FE-AUTH-001 ejecutado; `qc@mindflow.dev` ya existe |

**Pasos**
1. Navegar a `/register`
2. `[ESCRIBE]` username: `otro_usuario`
3. `[ESCRIBE]` email: `qc@mindflow.dev`
4. `[ESCRIBE]` password: `OtroPass123!`
5. `[CLIC]` en "Registrarse"

**Resultado esperado**
- La página **no** redirige a `/dashboard`
- Se muestra un mensaje de error visible con texto relacionado a "email ya registrado" o similar
- Los campos del formulario siguen visibles para corrección

---

### TC-FE-AUTH-003 — Registro con password corto: validación visual

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-Registro, RNF-04 |
| **Pre-cond.** | Ninguna |

**Pasos**
1. Navegar a `/register`
2. `[ESCRIBE]` todos los campos con password `"abc"` (< 8 caracteres)
3. `[CLIC]` en "Registrarse"

**Resultado esperado**
- Opción A: El botón está deshabilitado hasta que el password tenga ≥ 8 caracteres
- Opción B: Se muestra un mensaje de error de validación bajo el campo password
- En ambos casos: **no se hace** ninguna petición a la API (verificar en DevTools Network)

---

### TC-FE-AUTH-004 — Login con credenciales correctas: accede al dashboard

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-Login |
| **Pre-cond.** | TC-FE-AUTH-001 ejecutado |

**Pasos**
1. Navegar a `/login`
2. `[ESCRIBE]` email: `qc@mindflow.dev`
3. `[ESCRIBE]` password: `QcMindflow123!`
4. `[CLIC]` en "Iniciar sesión"

**Resultado esperado**
- Redirige a `/dashboard`
- Header muestra username y nivel del usuario
- Sección Quick-In visible con campo de texto activo

---

### TC-FE-AUTH-005 — Login con credenciales incorrectas: muestra error

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-Login |
| **Pre-cond.** | TC-FE-AUTH-001 ejecutado |

**Pasos**
1. Navegar a `/login`
2. `[ESCRIBE]` email: `qc@mindflow.dev`
3. `[ESCRIBE]` password: `PasswordIncorrecto!`
4. `[CLIC]` en "Iniciar sesión"

**Resultado esperado**
- La página **no** redirige
- Se muestra mensaje de error visible ("Credenciales inválidas" o similar)
- Los campos permanecen editables

---

### TC-FE-AUTH-006 — Acceso directo a /dashboard sin sesión: redirige a login

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RNF-05 |
| **Pre-cond.** | Sin cookies de sesión (abrir en ventana privada / limpiar cookies) |

**Pasos**
1. Abrir nueva ventana privada
2. Navegar directamente a `http://localhost:3000/dashboard`

**Resultado esperado**
- El navegador redirige automáticamente a `/login`
- No se muestra contenido del dashboard ni brevemente

**Notas** — Este comportamiento lo implementa `middleware.ts` en el Edge Runtime de Next.js.

---

### TC-FE-AUTH-007 — Usuario autenticado visita /login: redirige a dashboard

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RNF-05 |
| **Pre-cond.** | Sesión activa (TC-FE-AUTH-004 ejecutado) |

**Pasos**
1. Con sesión activa, navegar a `http://localhost:3000/login`

**Resultado esperado**
- Redirige automáticamente a `/dashboard`
- No se muestra el formulario de login

---

### TC-FE-AUTH-008 — Logout: cierra sesión y redirige a login

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-Login |
| **Pre-cond.** | Sesión activa |

**Pasos**
1. En el dashboard, `[CLIC]` en botón "Cerrar sesión" (Header)

**Resultado esperado**
- Redirige a `/login`
- DevTools Storage → Cookies: `mindflow_access` y `mindflow_refresh` eliminadas
- DevTools Storage → localStorage: clave `mindflow-auth` eliminada o con `isAuthenticated: false`
- Navegar a `/dashboard` en el mismo tab → redirige a `/login`

---

### TC-FE-AUTH-009 — Logout cross-tab: cierra sesión en todas las pestañas

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RNF-05 |
| **Pre-cond.** | Sesión activa en al menos dos pestañas del mismo navegador |

**Pasos**
1. Abrir pestaña A en `/dashboard`
2. Abrir pestaña B en `/dashboard`
3. En pestaña A: `[CLIC]` en "Cerrar sesión"
4. Observar pestaña B

**Resultado esperado**
- Pestaña A: redirige a `/login` inmediatamente
- Pestaña B: en los próximos segundos (sin recargar), también redirige a `/login`

**Notas** — Implementado por `CrossTabLogoutListener` que escucha el evento `storage`. El tiempo de reacción en pestaña B puede ser de 1-3 segundos.

---

### TC-FE-AUTH-010 — Refresh automático de token: transparente para el usuario

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RNF-05 |
| **Pre-cond.** | Sesión activa con accessToken a punto de expirar o manipulado para simular expiración |

**Pasos**
1. DevTools Application → Cookies → modificar `mindflow_access` para que sea un token expirado (mantener `mindflow_refresh` válido)
2. Realizar cualquier acción que llame a la API (ej. abrir Quick-In)

**Resultado esperado**
- El axios interceptor detecta el 401
- Se llama automáticamente a `POST /auth/refresh`
- La acción original se reintenta y completa exitosamente
- El usuario **no** es redirigido a `/login`
- DevTools Network: se observan dos peticiones: la fallida con 401 y el refresh, seguida de la petición exitosa

---

### TC-FE-AUTH-011 — Token expirado sin refreshToken: redirige a login

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RNF-05 |
| **Pre-cond.** | accessToken expirado Y refreshToken eliminado o inválido |

**Pasos**
1. Modificar ambas cookies para simular expiración total
2. Intentar cualquier acción en el dashboard

**Resultado esperado**
- El interceptor falla el refresh
- Redirige automáticamente a `/login`
- Las cookies se eliminan

---

### TC-FE-AUTH-012 — Header muestra datos correctos del usuario

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-Login |
| **Pre-cond.** | Sesión activa |

**Verificaciones visuales:**
1. El Header muestra el `username` del usuario autenticado
2. Muestra `Nivel X` donde X coincide con el nivel de la cuenta
3. Muestra `Y XP` donde Y coincide con los `experiencePoints` de la cuenta
4. No muestra "Cargando…" después de 1-2 segundos de haberse cargado el dashboard

---

## 3. Módulo QUICK-IN

### TC-FE-QI-001 — Campo Quick-In con autofocus al cargar la página

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-003, RNF-01 |
| **Pre-cond.** | Sesión activa; dashboard cargado |

**Pasos**
1. Cargar el dashboard (o recargar con F5)
2. Sin hacer clic en ningún elemento, observar el campo Quick-In

**Resultado esperado**
- El cursor está activo en el campo Quick-In sin necesidad de hacer clic
- El usuario puede escribir directamente y ver el texto en el campo

---

### TC-FE-QI-002 — Captura con Enter: Optimistic UI

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-003, US-01 |
| **Pre-cond.** | Dashboard cargado; campo Quick-In con foco |

**Pasos**
1. `[ESCRIBE]` "Revisar correos urgentes" en el campo Quick-In
2. `[ENTER]`

**Resultado esperado**
- **Inmediatamente** (sin esperar respuesta del servidor): la tarea aparece en el Inbox con el título escrito
- El campo Quick-In queda vacío inmediatamente
- Opcionalmente: un id temporal (Date.now()) es visible brevemente antes de ser reemplazado por el id real

**Notas** — DevTools Network → Throttle: Slow 3G. Permite observar la tarea aparecer en la UI antes de que la petición termine. Una vez completa la petición, el item optimista es reemplazado por el real.

---

### TC-FE-QI-003 — Captura con botón enviar

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-003 |
| **Pre-cond.** | Dashboard cargado |

**Pasos**
1. `[ESCRIBE]` "Segunda tarea de prueba" en el campo Quick-In
2. `[CLIC]` en el botón de envío (icono enviar o texto "Agregar")

**Resultado esperado**
- Mismo comportamiento que TC-FE-QI-002: tarea aparece en Inbox inmediatamente, campo se limpia

---

### TC-FE-QI-004 — Campo se limpia inmediatamente sin esperar al servidor

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-003, RNF-01 |
| **Pre-cond.** | DevTools Network configurado en Slow 3G |

**Pasos**
1. `[ESCRIBE]` texto en Quick-In
2. `[ENTER]`
3. Observar el campo Quick-In en los primeros milisegundos

**Resultado esperado**
- El campo se limpia **antes** de que el spinner de red termine
- El usuario puede empezar a escribir la siguiente tarea inmediatamente

---

### TC-FE-QI-005 — Input vacío no crea tarea

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-003 |
| **Pre-cond.** | Dashboard cargado |

**Pasos**
1. Con el campo Quick-In vacío, `[ENTER]`
2. Con el campo vacío, `[CLIC]` en botón enviar

**Resultado esperado**
- No se agrega ninguna tarea al Inbox
- No se hace ninguna petición a la API (DevTools Network: sin nuevo POST)
- El campo permanece vacío y con foco

---

### TC-FE-QI-006 — Error de red: tarea optimista se revierte

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-003 |
| **Pre-cond.** | DevTools Network configurado para simular error (Offline momentáneamente) |

**Pasos**
1. `[ESCRIBE]` "Tarea que fallará" en Quick-In
2. Activar Offline en DevTools Network
3. `[ENTER]`
4. Observar Inbox y campo Quick-In

**Resultado esperado**
- La tarea aparece optimistamente en el Inbox por un instante
- Tras el error de red: la tarea **desaparece** del Inbox (rollback)
- El campo Quick-In puede recuperar el texto o quedar vacío (depende de implementación)
- No hay crash ni mensaje de error bloqueante

---

### TC-FE-QI-007 — Tarea persiste en BD tras captura

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-003 |
| **Pre-cond.** | TC-FE-QI-002 ejecutado exitosamente |

**Verificación BD**
```sql
SELECT task_id, title, status, created_at
FROM tasks
WHERE user_id = (SELECT user_id FROM users WHERE email = 'qc@mindflow.dev')
  AND status = 'RAW'
ORDER BY created_at DESC
LIMIT 3;
```

**Resultado esperado** — La fila más reciente tiene `title = 'Revisar correos urgentes'` y `status = 'RAW'`.

---

## 4. Módulo INBOX

### TC-FE-INBOX-001 — Inbox muestra tareas RAW del usuario

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-003 |
| **Pre-cond.** | Al menos una tarea RAW existe para el usuario |

**Pasos**
1. Cargar el dashboard
2. Observar la sección "Inbox"

**Resultado esperado**
- Cada tarea RAW del usuario aparece como tarjeta individual
- Las tarjetas muestran el título de la tarea
- Las tareas están ordenadas por fecha de creación descendente (más reciente arriba)
- No hay tareas de otros usuarios ni tareas con status != RAW

---

### TC-FE-INBOX-002 — Inbox vacío muestra estado vacío

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-003 |
| **Pre-cond.** | El usuario no tiene tareas en estado RAW |

**Resultado esperado**
- Se muestra un mensaje de estado vacío (ej. "No hay tareas en el inbox") o similar
- No hay errores en la consola
- La sección existe pero no muestra tarjetas

---

### TC-FE-INBOX-003 — Estado de carga: skeleton visible

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RNF-01 |
| **Pre-cond.** | DevTools Network configurado en Slow 3G |

**Pasos**
1. Con red lenta configurada, cargar o recargar el dashboard
2. Observar la sección Inbox durante la carga

**Resultado esperado**
- Se muestran placeholders animados (skeleton) mientras llega la respuesta
- No se muestra una pantalla en blanco

---

### TC-FE-INBOX-004 — Hover sobre tarjeta muestra acciones (desktop)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-01 |
| **Pre-cond.** | Al menos una tarea en el Inbox; pantalla desktop |

**Pasos**
1. Posicionar el cursor sobre una tarjeta del Inbox (sin hacer clic)

**Resultado esperado**
- Aparecen dos iconos en el lado derecho de la tarjeta:
  - Icono de calendario (planificar)
  - Icono X (eliminar)
- Los iconos desaparecen al quitar el cursor

---

### TC-FE-INBOX-005 — Botón eliminar abre confirmación

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-01 |
| **Pre-cond.** | TC-FE-INBOX-004 ejecutado |

**Pasos**
1. Hacer hover sobre una tarjeta del Inbox
2. `[CLIC]` en el icono X (eliminar)

**Resultado esperado**
- Aparece un panel de confirmación con el texto "¿Eliminar esta tarea?" o similar
- Aparecen botones "Cancelar" y "Sí, eliminar" (u equivalente)
- La tarjeta de la tarea **no** desaparece todavía

---

### TC-FE-INBOX-006 — Confirmar eliminación: Optimistic UI

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-01 |
| **Pre-cond.** | TC-FE-INBOX-005 ejecutado; panel de confirmación visible |

**Pasos**
1. `[CLIC]` en "Sí, eliminar"

**Resultado esperado**
- La tarjeta desaparece del Inbox **inmediatamente** (Optimistic UI)
- No se necesita recargar la página
- La tarea no vuelve a aparecer al refrescar

**Verificación BD**
```sql
SELECT task_id FROM tasks WHERE task_id = <id_de_tarea_eliminada>;
-- Esperado: 0 filas
```

---

### TC-FE-INBOX-007 — Cancelar eliminación: tarea permanece

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-01 |
| **Pre-cond.** | TC-FE-INBOX-005 ejecutado; panel de confirmación visible |

**Pasos**
1. `[CLIC]` en "Cancelar"

**Resultado esperado**
- El panel de confirmación desaparece
- La tarjeta de la tarea permanece en el Inbox sin cambios
- No se hace ninguna petición DELETE a la API (DevTools Network)

---

### TC-FE-INBOX-008 — Swipe izquierda (≥80px) abre confirmación de eliminación

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-01 |
| **Pre-cond.** | DevTools → Toggle Device Toolbar activo (modo touch) |

**Pasos**
1. `[SWIPE-IZQ]` sobre una tarjeta del Inbox arrastrando ≥ 80px hacia la izquierda
2. Soltar el dedo

**Resultado esperado**
- La tarjeta se desplaza hasta mostrar el área de confirmación
- Aparece el panel "¿Eliminar esta tarea?" con botones Cancelar / Sí, eliminar

---

### TC-FE-INBOX-009 — Swipe corto (<80px): tarjeta vuelve a posición

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-01 |
| **Pre-cond.** | Modo touch activo |

**Pasos**
1. `[SWIPE-IZQ]` < 80px y soltar

**Resultado esperado**
- La tarjeta regresa a su posición original con animación suave
- No aparece el panel de confirmación

---

### TC-FE-INBOX-010 — Botón calendario abre selector de días

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-06, RF-009 |
| **Pre-cond.** | Hover sobre tarjeta en desktop |

**Pasos**
1. Hacer hover sobre una tarjeta
2. `[CLIC]` en el icono de calendario

**Resultado esperado**
- Aparece un panel debajo de la tarjeta con los días de la semana actual como botones
- El panel tiene el título "¿A qué día planificas esta tarea?" o similar
- Aparece un botón "Cancelar"

---

### TC-FE-INBOX-011 — Selector solo muestra días desde hoy en adelante

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013 (regla de días pasados) |
| **Pre-cond.** | TC-FE-INBOX-010 ejecutado; selector de días visible |

**Verificaciones:**
1. Si hoy es miércoles, los botones de lunes y martes **no aparecen** en el selector
2. Los botones de miércoles en adelante (hasta el domingo) **sí aparecen**
3. El selector siempre incluye el día de hoy como primera opción válida

---

### TC-FE-INBOX-012 — Planificar tarea por selector: Optimistic UI

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-009, US-06 |
| **Pre-cond.** | TC-FE-INBOX-010 ejecutado; selector visible |

**Pasos**
1. `[CLIC]` en un día del selector (ej. "jue 9")

**Resultado esperado**
- La tarjeta desaparece del Inbox **inmediatamente** (Optimistic UI)
- El selector se cierra
- En el contenedor semanal, la tarea aparece en la columna del día seleccionado
- Si el contenedor semanal no está en la semana actual, navegar a ella para verificar

**Verificación BD**
```sql
SELECT task_id, title, planning_week, target_date, status
FROM tasks WHERE task_id = <id>;
-- Esperado: status='PENDING', planning_week=<lunes_semana_actual>, target_date=<día_seleccionado>
```

---

### TC-FE-INBOX-013 — Cancelar selector de día: tarjeta permanece

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-009 |
| **Pre-cond.** | TC-FE-INBOX-010 ejecutado |

**Pasos**
1. En el selector visible, `[CLIC]` en "Cancelar"

**Resultado esperado**
- El selector desaparece
- La tarjeta permanece en el Inbox sin cambios

---

### TC-FE-INBOX-014 — Drag & Drop desde handle a columna de día futuro

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-009, US-06 |
| **Pre-cond.** | Al menos una tarea en el Inbox; contenedor semanal visible |

**Pasos**
1. Identificar el icono de 6 puntos (handle) en una tarjeta del Inbox
2. `[DRAG]` desde el handle hacia una columna de día futuro en el contenedor semanal
3. `[DROP]` sobre la columna objetivo

**Resultado esperado**
- Durante el drag: la tarjeta se hace semitransparente (opacidad ~40%)
- La columna objetivo se resalta en azul al pasar por encima
- Al soltar: la tarjeta aparece en la columna del contenedor semanal
- La tarjeta desaparece del Inbox

---

### TC-FE-INBOX-015 — Drag a columna de día pasado: drop ignorado

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013 (regla de días pasados) |
| **Pre-cond.** | Hoy no es lunes (existen columnas de días pasados en el semanal) |

**Pasos**
1. `[DRAG]` desde handle de una tarjeta del Inbox
2. Arrastrar sobre una columna de día pasado (texto gris atenuado)
3. `[DROP]`

**Resultado esperado**
- La columna pasada **no** resalta en azul durante el drag
- La tarjeta **no** se traslada al contenedor semanal
- La tarjeta permanece en el Inbox

---

### TC-FE-INBOX-016 — Columnas pasadas no resaltan durante drag

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013 |
| **Pre-cond.** | Drag activo con tarea del Inbox |

**Resultado esperado** — Al pasar la tarea arrastrada sobre columnas de días pasados, estas mantienen su estilo gris/atenuado sin cambiar a azul.

---

### TC-FE-INBOX-017 — Planificación persiste en BD con datos correctos

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-009 |
| **Pre-cond.** | TC-FE-INBOX-012 o TC-FE-INBOX-014 ejecutado exitosamente |

**Verificación BD**
```sql
SELECT task_id, title, status, planning_week, target_date
FROM tasks WHERE task_id = <id_tarea_planificada>;
```

**Resultado esperado**
- `status = 'PENDING'`
- `planning_week = <lunes de la semana actual>`
- `target_date = <día seleccionado o día del drop>`

---

### TC-FE-INBOX-018 — Swipe no activa drag en mobile

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-01 |
| **Pre-cond.** | DevTools → modo touch activo |

**Pasos**
1. `[SWIPE-IZQ]` suave sobre una tarjeta del Inbox (velocidad normal de swipe)

**Resultado esperado**
- El swipe abre el panel de confirmación (o mueve la tarjeta)
- La tarjeta **no** empieza a seguir el cursor como si fuera un drag (dnd-kit no se activa)

**Notas** — El TouchSensor de dnd-kit tiene `delay: 200ms` de activación para distinguir swipe de drag.

---

## 5. Módulo SEMANAL

### TC-FE-WK-001 — Contenedor semanal muestra semana actual al cargar

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-009 |
| **Pre-cond.** | Dashboard cargado |

**Resultado esperado**
- Se muestran 7 columnas, una por cada día de la semana actual (lunes a domingo)
- El encabezado del contenedor muestra la fecha del lunes de la semana actual
- La columna de hoy tiene el texto en azul (resaltado)

---

### TC-FE-WK-002 — Flecha izquierda navega a semana anterior

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-009 |
| **Pre-cond.** | Dashboard cargado |

**Pasos**
1. `[CLIC]` en la flecha `←` del contenedor semanal

**Resultado esperado**
- La fecha en el encabezado cambia al lunes de la semana anterior
- Se cargan las tareas de esa semana (si las hay)
- Las columnas muestran los días de la semana anterior

---

### TC-FE-WK-003 — Flecha derecha navega a semana siguiente

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-009 |
| **Pre-cond.** | Dashboard cargado |

**Pasos**
1. `[CLIC]` en la flecha `→` del contenedor semanal

**Resultado esperado**
- La fecha cambia al lunes de la semana siguiente
- Las columnas muestran los días de la semana siguiente

---

### TC-FE-WK-004 — Botón "Hoy" NO visible en la semana actual

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-009 |
| **Pre-cond.** | Dashboard recién cargado (muestra semana actual) |

**Resultado esperado**
- No existe ni se muestra el botón "Hoy" en la barra de navegación del contenedor semanal
- Solo se ven las flechas ← y → y la fecha actual

---

### TC-FE-WK-005 — Botón "Hoy" visible al navegar a otra semana

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-009 |
| **Pre-cond.** | TC-FE-WK-002 o TC-FE-WK-003 ejecutado |

**Resultado esperado**
- Después de navegar a una semana diferente, aparece el botón "Hoy" (texto azul, subrayado)
- El botón está visible junto a las flechas de navegación

---

### TC-FE-WK-006 — Botón "Hoy" regresa a la semana actual

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-009 |
| **Pre-cond.** | TC-FE-WK-005 ejecutado; "Hoy" visible |

**Pasos**
1. `[CLIC]` en el botón "Hoy"

**Resultado esperado**
- El contenedor semanal muestra la semana actual
- El botón "Hoy" desaparece nuevamente
- La columna de hoy vuelve a resaltarse en azul

---

### TC-FE-WK-007 — Columna de hoy aparece resaltada en azul

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-009 |
| **Pre-cond.** | Dashboard en semana actual |

**Resultado esperado**
- El texto del encabezado de la columna del día actual (`"mar 8"` o similar) tiene color azul (`text-blue-600`)
- Las demás columnas tienen texto gris o predeterminado

---

### TC-FE-WK-008 — Columnas de días pasados aparecen atenuadas

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013 |
| **Pre-cond.** | Dashboard en semana actual; hoy no es lunes |

**Resultado esperado**
- Las columnas de días anteriores a hoy tienen:
  - Texto del encabezado en gris claro (`text-gray-300` o similar)
  - La zona de drop tiene opacidad reducida (~60%)
  - No aparece el texto "Arrastra aquí"

---

### TC-FE-WK-009 — Columnas pasadas no muestran "Arrastra aquí"

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013 |
| **Pre-cond.** | Hoy no es lunes; columnas de días pasados visibles |

**Resultado esperado**
- Las columnas de días pasados no muestran ningún texto de ayuda como "Arrastra aquí"
- Las columnas de días futuros vacías sí muestran "Arrastra aquí" (u otro texto guía)

---

### TC-FE-WK-010 — Contador NN muestra estado inicial "NN 0/3"

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | US-06 |
| **Pre-cond.** | Columna sin tareas No Negociables |

**Resultado esperado**
- El encabezado de la columna muestra `NN 0/3` en gris
- Texto indicativo sin alarma

---

### TC-FE-WK-011 — Contador NN se vuelve naranja al llegar a 3

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-06 |
| **Pre-cond.** | Una columna tiene exactamente 3 tareas isNonNegotiable=true |

**Resultado esperado**
- El contador muestra `NN 3/3` en color naranja (`text-orange-500`)
- El estilo es visualmente distinguible de columnas con < 3 NNs

---

### TC-FE-WK-012 — Columna destino resalta al arrastrar sobre ella

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-009 |
| **Pre-cond.** | Drag activo desde el Inbox; apuntando a columna futura |

**Resultado esperado**
- La columna sobre la que está el cursor muestra fondo azul claro y borde azul punteado
- Solo la columna activa resalta; las demás mantienen su estilo normal

---

### TC-FE-WK-013 — Métricas del encabezado son correctas

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-009 |
| **Pre-cond.** | Semana con al menos 2 tareas planificadas con estimatedMinutes > 0 |

**Resultado esperado**
- El encabezado muestra `X tareas · Y min · NN Z`
- Los valores X, Y, Z coinciden con los datos en BD:
  ```sql
  SELECT COUNT(*), SUM(estimated_minutes),
         SUM(CASE WHEN is_non_negotiable THEN 1 ELSE 0 END)
  FROM tasks WHERE planning_week = '<lunes>';
  ```

---

### TC-FE-WK-014 — Drop desde Inbox en columna futura: Optimistic UI

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-009 |
| **Pre-cond.** | Tarea en Inbox; columna de día futuro visible en semanal |

**Pasos**
1. `[DRAG]` tarea del Inbox desde su handle
2. `[DROP]` sobre columna futura del contenedor semanal

**Resultado esperado**
- La tarea aparece en la columna **inmediatamente** (Optimistic UI)
- La tarea desaparece del Inbox simultáneamente
- Si la respuesta del servidor falla: la tarea regresa al Inbox y desaparece del semanal (rollback)

---

### TC-FE-WK-015 — Drop en columna pasada: acción ignorada

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-013 |
| **Pre-cond.** | Drag activo desde Inbox |

**Pasos**
1. `[DRAG]` tarea desde Inbox
2. `[DROP]` sobre columna de día pasado

**Resultado esperado**
- La tarea **no** aparece en la columna pasada
- La tarea permanece en el Inbox sin cambios
- No se hace ninguna petición a la API (DevTools Network: sin PUT /planning)

---

### TC-FE-WK-016 — Tarjeta del semanal no puede arrastrarse a otra columna

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | Inmutabilidad planning_week |
| **Pre-cond.** | Al menos una tarea en el contenedor semanal |

**Pasos**
1. `[DRAG]` una tarjeta del contenedor semanal (WeeklyTaskCard)
2. Arrastrarla hacia otra columna del mismo contenedor o al Inbox
3. `[DROP]`

**Resultado esperado**
- La tarjeta vuelve a su posición original
- No se mueve a ningún otro lugar
- No se hace ninguna petición a la API

**Notas** — Implementado porque `handleDragEnd` filtra por `fromInbox === true`. Las tarjetas del semanal tienen `fromInbox: undefined` en sus datos, por lo que el drop es ignorado.

---

### TC-FE-WK-017 — Skeleton de carga durante fetch del contenedor semanal

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RNF-01 |
| **Pre-cond.** | DevTools Network en Slow 3G |

**Pasos**
1. Con red lenta, navegar a otra semana (clic en flecha)

**Resultado esperado**
- Aparecen 7 rectángulos animados (skeleton) mientras carga la respuesta
- No aparece una pantalla en blanco ni error

---

## 6. Módulo REZAGADAS

### TC-FE-OVD-001 — Sección no visible sin tareas rezagadas

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-24 |
| **Pre-cond.** | El usuario no tiene tareas activas con planning_week anterior al lunes actual |

**Resultado esperado**
- La sección "Rezagadas de semanas anteriores" **no aparece** en el dashboard
- No ocupa espacio ni muestra un contenedor vacío
- El dashboard pasa directamente de la sección de saludo a la sección de Quick-In/Inbox

---

### TC-FE-OVD-002 — Sección visible con tareas rezagadas

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-24 |
| **Pre-cond.** | Existe al menos una tarea rezagada (ver Apéndice B); dashboard cargado |

**Resultado esperado**
- Aparece la sección con encabezado "Rezagadas de semanas anteriores" en texto ámbar
- Cada tarea rezagada aparece como tarjeta individual
- La sección está **encima** del Inbox en el layout del dashboard

---

### TC-FE-OVD-003 — Cada tarjeta muestra título, estado y semana

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-24 |
| **Pre-cond.** | TC-FE-OVD-002; al menos una tarjeta de rezagada visible |

**Verificaciones visuales en cada tarjeta:**
1. El título de la tarea es visible y coincide con el dato en BD
2. El estado aparece en español según la tabla:
   - `PENDING` → "Pendiente"
   - `IN_PROGRESS` → "En progreso"
   - `PAUSED` → "Pausada"
3. La semana original aparece como `· semana del YYYY-MM-DD`
4. Hay un botón "Retomar" visible a la derecha

---

### TC-FE-OVD-004 — Labels de estado en español correctos

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-24 |
| **Pre-cond.** | Existen tareas rezagadas con distintos estados |

**Verificaciones:**
1. Tarea con `status=PENDING` → texto "Pendiente" visible en la tarjeta
2. Tarea con `status=IN_PROGRESS` → texto "En progreso" visible
3. Tarea con `status=PAUSED` → texto "Pausada" visible
4. Ninguna tarjeta muestra los valores en inglés (`PENDING`, `IN_PROGRESS`, `PAUSED`)

---

### TC-FE-OVD-005 — Botón "Retomar": Optimistic UI

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-25 |
| **Pre-cond.** | TC-FE-OVD-002; tarjeta rezagada visible |

**Pasos**
1. `[CLIC]` en el botón "Retomar" de una tarjeta rezagada

**Resultado esperado**
- La tarjeta desaparece de la sección **inmediatamente** (Optimistic UI)
- Si era la última tarjeta, la sección completa desaparece
- No hay pantalla de error ni necesidad de recargar

**Notas** — DevTools Network → Slow 3G: permite ver la tarjeta desaparecer antes de que la petición POST complete.

---

### TC-FE-OVD-006 — Tras "Retomar": clon aparece en el Inbox

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-25 |
| **Pre-cond.** | TC-FE-OVD-005 ejecutado |

**Resultado esperado**
- En el Inbox, aparece una nueva tarjeta con el mismo título que la tarea diferida
- La tarjeta del clon es una tarea RAW normal, planificable y eliminable
- El clon aparece sin necesidad de recargar la página (invalidación de cache)

---

### TC-FE-OVD-007 — Tarea original queda en DEFERRED en BD

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-25, RNF-14 |
| **Pre-cond.** | TC-FE-OVD-005 ejecutado; ID de la tarea original conocido |

**Verificación BD**
```sql
SELECT task_id, title, status, parent_task_id
FROM tasks WHERE task_id = <id_original>;
-- Esperado: status='DEFERRED', parent_task_id=NULL
```

---

### TC-FE-OVD-008 — Clon tiene parentTaskId apuntando al original

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-25, RNF-14 |
| **Pre-cond.** | TC-FE-OVD-005 ejecutado |

**Verificación BD**
```sql
SELECT task_id, title, status, parent_task_id
FROM tasks
WHERE parent_task_id = <id_original>;
-- Esperado: 1 fila, status='RAW', parent_task_id=<id_original>
```

---

### TC-FE-OVD-009 — Error de red en defer: rollback de Optimistic UI

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-25 |
| **Pre-cond.** | DevTools Network → Offline configurado |

**Pasos**
1. Activar Offline en DevTools Network
2. `[CLIC]` en "Retomar" de una tarjeta rezagada
3. Observar la sección de rezagadas

**Resultado esperado**
- La tarjeta desaparece optimistamente un instante
- Al fallar la petición: la tarjeta **reaparece** en la sección (rollback)
- No aparece en el Inbox (el clon no se creó)
- No hay crash de la aplicación

---

### TC-FE-OVD-010 — Botones "Retomar" se deshabilitan durante operación

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | US-25 |
| **Pre-cond.** | Múltiples tarjetas rezagadas visibles; DevTools Network → Slow 3G |

**Pasos**
1. `[CLIC]` en "Retomar" de una tarjeta

**Resultado esperado**
- Mientras la petición está en vuelo, **todos** los botones "Retomar" de la sección aparecen deshabilitados (opacidad reducida o cursor "not-allowed")
- Al completar la operación (éxito o fallo), los botones recuperan su estado normal

---

## 7. Módulo DARK MODE

### TC-FE-DM-001 — Toggle activa el modo oscuro

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RNF (preferencias UI) |
| **Pre-cond.** | Dashboard en modo claro (predeterminado) |

**Pasos**
1. `[CLIC]` en el DarkModeToggle del Header

**Resultado esperado**
- El fondo de la página cambia a `#030712` (gray-950) o similar oscuro
- El texto principal cambia a blanco o gris claro
- El ícono del toggle refleja el modo activo (luna/sol)

---

### TC-FE-DM-002 — Toggle regresa al modo claro

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RNF (preferencias UI) |
| **Pre-cond.** | Dashboard en modo oscuro (TC-FE-DM-001 ejecutado) |

**Pasos**
1. `[CLIC]` en el DarkModeToggle del Header

**Resultado esperado**
- El fondo regresa a blanco
- El texto vuelve a gris oscuro / negro
- El ícono refleja modo claro

---

### TC-FE-DM-003 — Preferencia de tema persiste al recargar

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RNF (preferencias UI) |
| **Pre-cond.** | Modo oscuro activo (TC-FE-DM-001) |

**Pasos**
1. Recargar la página con `F5`

**Resultado esperado**
- La página carga directamente en modo oscuro sin flash de modo claro
- DevTools → Application → localStorage: verificar la clave de preferencia de tema

---

### TC-FE-DM-004 — Sección Rezagadas legible en dark mode

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | US-24 |
| **Pre-cond.** | Modo oscuro activo; sección de rezagadas visible |

**Resultado esperado**
- Las tarjetas ámbar son claramente visibles sobre el fondo oscuro
- El texto del título, estado y semana es legible (contraste suficiente)
- El botón "Retomar" es distinguible sobre el fondo ámbar oscuro

---

### TC-FE-DM-005 — Columnas pasadas distinguibles en dark mode

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-013 |
| **Pre-cond.** | Modo oscuro; semana actual con días pasados visibles |

**Resultado esperado**
- Las columnas de días pasados son visualmente distintas a las futuras en dark mode
- El encabezado de columnas pasadas en gris oscuro es legible
- La diferencia visual es suficiente para que el usuario entienda que son días bloqueados

---

## 8. Módulo RESPONSIVE

### TC-FE-RESP-001 — Inbox y Quick-In usables en mobile (375px)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RNF (responsive) |
| **Pre-cond.** | DevTools → Device Toolbar → iPhone 12 Pro (390px) |

**Resultado esperado**
- El campo Quick-In ocupa el ancho disponible sin desbordarse
- Las tarjetas del Inbox son legibles y los iconos de acción son tocables (min 44px × 44px)
- No hay scroll horizontal no intencionado en la sección de Inbox

---

### TC-FE-RESP-002 — Contenedor semanal hace scroll horizontal en mobile

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-009 |
| **Pre-cond.** | Viewport 390px |

**Resultado esperado**
- Las 7 columnas del contenedor semanal son accesibles mediante scroll horizontal
- El scroll es fluido y no afecta el scroll vertical de la página
- Cada columna es suficientemente ancha para leer el encabezado del día

---

### TC-FE-RESP-003 — Sección rezagadas usable en mobile

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | US-24, US-25 |
| **Pre-cond.** | Viewport 390px; sección de rezagadas visible |

**Resultado esperado**
- El título de cada tarjeta es legible (sin truncado extremo)
- El botón "Retomar" es tocable (area mínima 44×44px)
- No hay overflow horizontal en las tarjetas

---

### TC-FE-RESP-004 — Dashboard completo en desktop (1280px+)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-009 |
| **Pre-cond.** | Ventana del navegador a 1280px o más |

**Resultado esperado**
- Todas las secciones (Saludo, Rezagadas, Quick-In, Inbox, Semanal) están visibles sin scroll horizontal
- El contenedor semanal muestra las 7 columnas completas
- El layout está centrado con `max-w-6xl mx-auto`

---

## 9. Módulo E2E

### TC-FE-E2E-001 — Flujo completo: registro → captura → planificar → verificar semanal

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-01, US-06, RF-003, RF-009 |
| **Pre-cond.** | Usuario no registrado; BD limpia |

| # | Acción | Verificación |
|---|--------|-------------|
| 1 | Navegar a `/register` y completar registro | Redirige a `/dashboard` |
| 2 | Escribir "Preparar reunión semanal" en Quick-In y `[ENTER]` | Tarea aparece en Inbox inmediatamente |
| 3 | Hacer hover sobre la tarjeta → `[CLIC]` en calendario → seleccionar día futuro | Tarea desaparece del Inbox |
| 4 | Observar el contenedor semanal en la columna del día seleccionado | La tarea aparece en la columna correcta |
| 5 | Verificar en BD | `status='PENDING'`, `target_date=<día seleccionado>` |

---

### TC-FE-E2E-002 — Flujo Drag & Drop: captura → arrastrar → verificar

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-003, RF-009 |
| **Pre-cond.** | Sesión activa; dashboard cargado |

| # | Acción | Verificación |
|---|--------|-------------|
| 1 | Escribir "Revisar PRs pendientes" en Quick-In y `[ENTER]` | Tarea en Inbox |
| 2 | `[DRAG]` desde el handle de la tarjeta hacia columna de mañana | Tarjeta semitransparente durante drag, columna resalta azul |
| 3 | `[DROP]` sobre la columna | Tarea aparece en columna, desaparece del Inbox |
| 4 | Verificar BD | `planning_week`, `target_date`, `status='PENDING'` correctos |
| 5 | Navegar a semana anterior y regresar con "Hoy" | Botón "Hoy" visible al alejarse, redirige de vuelta |

---

### TC-FE-E2E-003 — Flujo Rezagadas: retomar → planificar clon → verificar

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-24, US-25, RNF-13, RNF-14 |
| **Pre-cond.** | Existe tarea rezagada en BD (ver Apéndice B); sesión activa |

| # | Acción | Verificación |
|---|--------|-------------|
| 1 | Cargar dashboard | Sección "Rezagadas de semanas anteriores" visible en ámbar |
| 2 | Anotar el título y la semana de la primera tarjeta rezagada | — |
| 3 | `[CLIC]` en "Retomar" de esa tarjeta | Tarjeta desaparece inmediatamente (Optimistic UI) |
| 4 | Bajar al Inbox | Clon con mismo título aparece como tarjeta RAW |
| 5 | En el clon: `[CLIC]` en calendario → seleccionar día futuro | Clon desaparece del Inbox |
| 6 | Observar semanal | Clon aparece en columna del día seleccionado con status PENDING |
| 7 | Verificar en BD | Original: DEFERRED. Clon: PENDING, parentTaskId=original.task_id |

---

## Apéndice A — Mapa de casos por módulo

| Módulo        | Total TC | P1 | P2 | P3 | P4 |
|---------------|----------|----|----|----|-----|
| AUTH          | 12       | 7  | 5  | 0  | 0   |
| QUICK-IN      | 7        | 4  | 3  | 0  | 0   |
| INBOX         | 18       | 7  | 10 | 1  | 0   |
| SEMANAL       | 17       | 2  | 10 | 5  | 0   |
| REZAGADAS     | 10       | 1  | 8  | 1  | 0   |
| DARK MODE     | 5        | 0  | 0  | 5  | 0   |
| RESPONSIVE    | 4        | 0  | 0  | 4  | 0   |
| E2E           | 3        | 1  | 2  | 0  | 0   |
| **TOTAL**     | **76**   | **22** | **38** | **16** | **0** |

---

## Apéndice B — Preparación de datos de prueba

### B.1 Usuario de prueba
```
email: qc@mindflow.dev
password: QcMindflow123!
username: qc_tester
```
Registrar vía UI (TC-FE-AUTH-001) o vía API (TC-AUTH-001 de QC-002 API).

### B.2 Tarea rezagada para módulo REZAGADAS
Requerida para TC-FE-OVD-002 a TC-FE-OVD-010 y TC-FE-E2E-003.

```sql
-- Insertar como la semana pasada
INSERT INTO tasks (
  user_id, title, status, planning_week, target_date, created_at
)
VALUES (
  (SELECT user_id FROM users WHERE email = 'qc@mindflow.dev'),
  'Revisar backlog de bugs [REZAGADA]',
  'PENDING',
  (DATE_TRUNC('week', CURRENT_DATE) - INTERVAL '7 days')::DATE,
  (DATE_TRUNC('week', CURRENT_DATE) - INTERVAL '3 days')::DATE,
  NOW() - INTERVAL '7 days'
);
```

### B.3 Verificar datos creados por las pruebas
```sql
-- Ver tareas del usuario de prueba
SELECT task_id, title, status, planning_week, target_date, parent_task_id
FROM tasks
WHERE user_id = (SELECT user_id FROM users WHERE email = 'qc@mindflow.dev')
ORDER BY created_at DESC
LIMIT 10;

-- Ver rezagadas actuales
SELECT task_id, title, status, planning_week
FROM tasks
WHERE user_id = (SELECT user_id FROM users WHERE email = 'qc@mindflow.dev')
  AND status IN ('PENDING', 'IN_PROGRESS', 'PAUSED')
  AND planning_week < DATE_TRUNC('week', CURRENT_DATE);

-- Ver diferimientos realizados
SELECT task_id, title, status, parent_task_id
FROM tasks
WHERE user_id = (SELECT user_id FROM users WHERE email = 'qc@mindflow.dev')
  AND (status = 'DEFERRED' OR parent_task_id IS NOT NULL);
```

---

*QC-003 Especificación de Casos de Prueba Frontend — MindFlow v1.0*  
*76 casos cubriendo S9–S11: Auth, Quick-In, Inbox, Semanal, Rezagadas, Dark Mode, Responsive, E2E*  
*Documento relacionado: QC-002 Especificación de Casos de Prueba API v1.1*