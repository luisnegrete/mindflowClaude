# QC-003 — Especificación de Casos de Prueba
## MindFlow Frontend v1.3

| Campo        | Valor                                          |
|-------------|------------------------------------------------|
| Documento   | QC-003                                         |
| Versión     | 1.3                                            |
| Fecha       | Abril 2026                                     |
| Autor       | José Luis Negrete                              |
| Proyecto    | MindFlow Frontend — S9–S15                     |
| Referencia  | QC-002 Plan de Pruebas Frontend v1.3           |

> **Cambios respecto a v1.2 (S14 Analytics + S15 Gamification UI):** §15 Analytics (TC-FE-ANLT-001/008), §16 Gamification (TC-FE-GAM-001/005). Apéndice A actualizado. Total: 128 casos (+13 vs v1.2).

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
10. [Módulo ENRIQUECIMIENTO — Edición de Tarea (S12)](#10-módulo-enriquecimiento--edición-de-tarea-s12)
11. [Módulo NN-LIMIT — Límite No Negociables (S12)](#11-módulo-nn-limit--límite-no-negociables-s12)
12. [Módulo SMART PICK — Selección Inteligente (S13)](#12-módulo-smart-pick--selección-inteligente-s13)
13. [Módulo FOCUS TIMER — Temporizador de Enfoque (S13)](#13-módulo-focus-timer--temporizador-de-enfoque-s13)
14. [Módulo STOP FOCUS MODAL — Cierre de Sesión (S13)](#14-módulo-stop-focus-modal--cierre-de-sesión-s13)
15. [Módulo ANALYTICS — Dashboard de Analíticas (S14)](#15-módulo-analytics--dashboard-de-analíticas-s14)
16. [Módulo GAMIFICATION — UI de Gamificación (S15)](#16-módulo-gamification--ui-de-gamificación-s15)
17. [Apéndice A — Mapa de casos por módulo](#apéndice-a--mapa-de-casos-por-módulo)
18. [Apéndice B — Preparación de datos de prueba](#apéndice-b--preparación-de-datos-de-prueba)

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

## 10. Módulo ENRIQUECIMIENTO — Edición de Tarea (S12)

### TC-FE-ENRICH-001 — Abrir panel de edición desde Inbox haciendo clic en el título

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-03 |
| **Pre-cond.** | Sesión activa; al menos una tarea en Inbox |

| # | Acción | Verificación |
|---|--------|-------------|
| 1 | Cargar `/dashboard` | Sección Inbox visible con al menos una tarjeta |
| 2 | Hover sobre una tarjeta de Inbox | Ícono de lapiz NO aparece |
| 3 | `[CLIC]` en el título de la tarjeta | Se despliega overlay oscuro + panel de edición centrado |
| 4 | Observar el panel | Muestra: título, descripción, prioridad, estimación, NN toggle, categoría |
| 5 | `[CLIC]` fuera del panel (en el overlay) | Panel se cierra; tarjeta permanece en Inbox sin cambios |

**Notas:** Técnica Visual. El panel debe aparecer como modal flotante con fondo `bg-black/30`.

---

### TC-FE-ENRICH-002 — Abrir panel de edición desde card de día haciendo clic en el título

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-03 |
| **Pre-cond.** | Sesión activa; al menos una tarea planificada en la semana actual |

| # | Acción | Verificación |
|---|--------|-------------|
| 1 | Cargar `/dashboard` | Contenedor semanal con al menos una columna con tarea |
| 2 | `[CLIC]` en el título de una tarea dentro de una columna de día | Se despliega overlay oscuro + panel de edición centrado |
| 3 | Observar el panel | Muestra: título, descripción, prioridad horizontal, estimación, NN toggle, categoría |
| 4 | `[CLIC]` fuera del panel | Panel se cierra; tarea permanece visible en la columna |

**Notas:** Técnica Visual. El panel debe ser el mismo `TaskEditPanel` usado desde Inbox.

---

### TC-FE-ENRICH-003 — Guardar tarea con todos los campos completos

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-03 |
| **Pre-cond.** | Sesión activa; tarea en Inbox sin descripción ni categoría |

| # | Acción | Verificación |
|---|--------|-------------|
| 1 | Abrir panel de edición de la tarea | Panel visible |
| 2 | Modificar el título | Campo título actualizado |
| 3 | `[ESCRIBE]` una descripción | Campo descripción con texto |
| 4 | `[CLIC]` en prioridad "Alta" | Botón "Alta" se muestra con fondo rojo sólido + texto blanco |
| 5 | `[ESCRIBE]` "30" en estimación de minutos | Campo muestra 30 |
| 6 | Seleccionar una categoría del dropdown | Chip de categoría con color visible en el trigger |
| 7 | `[CLIC]` en "Guardar" | Panel se cierra; sin modal de advertencia |
| 8 | Reabrir el panel de la misma tarea | Todos los valores guardados se muestran correctamente |
| 9 | Verificar DevTools Network | `PUT /api/v1/tasks/{id}` → 200 OK; payload incluye todos los campos |

**Notas:** Técnica DevTools Network + Visual.

---

### TC-FE-ENRICH-004 — Modal de validación al guardar con campos vacíos

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-03 |
| **Pre-cond.** | Sesión activa; tarea en Inbox solo con título |

| # | Acción | Verificación |
|---|--------|-------------|
| 1 | Abrir panel de edición de una tarea sin descripción, prioridad, estimación ni categoría | Panel visible con esos campos vacíos |
| 2 | `[CLIC]` en "Guardar" | Modal de advertencia aparece sobre el panel con lista de campos faltantes |
| 3 | Verificar contenido del modal | Menciona los campos: descripción, prioridad, estimación, categoría |
| 4 | `[CLIC]` en "Regresar" | Modal se cierra; panel permanece abierto para editar |
| 5 | `[CLIC]` en "Guardar" nuevamente → `[CLIC]` en "Guardar de todas formas" | Panel se cierra; `PUT` enviado sin esos campos |

**Notas:** Técnica Visual + DevTools Network. Verificar que "Guardar de todas formas" envíe el request con los campos nulos.

---

### TC-FE-ENRICH-005 — Selección y cambio de categoría con dropdown coloreado

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-03 |
| **Pre-cond.** | Sesión activa; `GET /api/v1/categories` devuelve 8 categorías |

| # | Acción | Verificación |
|---|--------|-------------|
| 1 | Abrir panel de edición de cualquier tarea | Panel visible |
| 2 | `[CLIC]` en el trigger del dropdown de categorías | Se despliega lista con 8 opciones; cada una tiene un punto de color y nombre |
| 3 | `[CLIC]` en una categoría (ej. "Trabajo") | Dropdown se cierra; trigger muestra punto de color + nombre seleccionado |
| 4 | `[CLIC]` en el trigger nuevamente | Opción previamente seleccionada visible; resto disponibles |
| 5 | `[CLIC]` en la misma categoría (deseleccionar) | Trigger vuelve a mostrar "Sin categoría" (null) |
| 6 | `[CLIC]` en "Guardar" → reabrir panel | categoryId refleja el valor null |

**Notas:** Técnica Visual + BD. `SELECT category_id FROM tasks WHERE task_id = X`.

---

### TC-FE-ENRICH-006 — Estado visual claro en selección de prioridad

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-03 |
| **Pre-cond.** | Panel de edición abierto con prioridad sin seleccionar |

| # | Acción | Verificación |
|---|--------|-------------|
| 1 | Observar los 3 botones de prioridad sin selección activa | Todos muestran fondo blanco/gris (sin color sólido) |
| 2 | `[CLIC]` en "Baja" | Botón "Baja" → fondo azul sólido + texto blanco; otros sin cambio |
| 3 | `[CLIC]` en "Media" | Botón "Media" → fondo amarillo sólido + texto blanco; "Baja" vuelve a estado neutro |
| 4 | `[CLIC]` en "Alta" | Botón "Alta" → fondo rojo sólido + texto blanco |

**Notas:** Técnica Visual. Solo un botón debe estar activo a la vez.

---

### TC-FE-ENRICH-007 — Toggle No Negociable activar y desactivar

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-03 |
| **Pre-cond.** | Panel de edición abierto; tarea con `isNonNegotiable = false`; día con < 3 NN |

| # | Acción | Verificación |
|---|--------|-------------|
| 1 | Observar el toggle NN | Apagado (gris); sin mensaje de límite |
| 2 | `[CLIC]` en el toggle | Toggle se activa (naranja); texto confirma NN activado |
| 3 | `[CLIC]` en "Guardar" | Panel se cierra |
| 4 | Reabrir el panel de la misma tarea | Toggle aparece encendido |
| 5 | `[CLIC]` en el toggle nuevamente | Toggle vuelve a estado apagado |
| 6 | `[CLIC]` en "Guardar" | Panel se cierra |
| 7 | Verificar BD | `is_non_negotiable = false` |

**Notas:** Técnica Visual + BD.

---

### TC-FE-ENRICH-008 — Persistencia de valores tras guardar (Inbox)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-03 |
| **Pre-cond.** | Tarea en Inbox; sesión activa |

| # | Acción | Verificación |
|---|--------|-------------|
| 1 | Abrir panel → llenar todos los campos → `[CLIC]` "Guardar" | Panel se cierra |
| 2 | Reabrir el panel de la misma tarea | Todos los valores ingresados persisten |
| 3 | Recargar la página (`F5`) | Los valores siguen presentes (confirmado por BD o DevTools Network) |
| 4 | Verificar DevTools Network | Al reabrir: `GET /tasks` devuelve la tarea con los campos actualizados |

**Notas:** Técnica DevTools Network + BD.

---

### TC-FE-ENRICH-009 — Editar tarea planificada sin que desaparezca de la columna

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-03 |
| **Pre-cond.** | Al menos una tarea planificada en la semana actual con `targetDate` asignado |

| # | Acción | Verificación |
|---|--------|-------------|
| 1 | Abrir panel de edición desde la columna de un día | Panel abierto |
| 2 | Modificar descripción y estimación | Campos actualizados |
| 3 | `[CLIC]` en "Guardar" | Panel se cierra |
| 4 | Observar la columna del día | La tarea **permanece en la misma columna** (no desaparece) |
| 5 | Verificar DevTools Network | `PUT /api/v1/tasks/{id}` incluye `targetDate` en el payload; 200 OK |

**Notas:** Técnica DevTools Network. Este caso verifica el fix del bug donde `targetDate` se nullificaba al guardar. Verificar que `target_date` en BD no sea null después del PUT.

---

### TC-FE-ENRICH-010 — Cerrar panel con clic en overlay no altera datos

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | US-03 |
| **Pre-cond.** | Panel de edición abierto con cambios no guardados |

| # | Acción | Verificación |
|---|--------|-------------|
| 1 | Abrir panel y modificar el título | Campo con nuevo texto |
| 2 | `[CLIC]` en el overlay oscuro (fuera del panel) | Panel se cierra inmediatamente |
| 3 | Reabrir el panel de la misma tarea | El título sigue siendo el **original** (cambios descartados) |

**Notas:** Técnica Visual. El cierre por overlay descarta cambios sin confirmación.

---

### TC-FE-ENRICH-011 — Categorías cargadas desde el backend (GET /categories)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-03 |
| **Pre-cond.** | Sesión activa; backend corriendo |

| # | Acción | Verificación |
|---|--------|-------------|
| 1 | Abrir DevTools Network antes de cargar el dashboard | Limpiar log de requests |
| 2 | Cargar `/dashboard` | — |
| 3 | Abrir panel de edición de cualquier tarea | — |
| 4 | `[CLIC]` en el dropdown de categorías | Se muestran exactamente 8 categorías |
| 5 | Verificar DevTools Network | `GET /api/v1/categories` → 200 OK; se ejecutó una sola vez (staleTime: Infinity) |
| 6 | Abrir panel de edición de otra tarea → abrir dropdown | No aparece segunda llamada `GET /categories` en Network |

**Notas:** Técnica DevTools Network. Las categorías están en caché permanente.

---

### TC-FE-ENRICH-012 — Estimación de tiempo: solo acepta números positivos

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-03 |
| **Pre-cond.** | Panel de edición abierto |

| # | Acción | Verificación |
|---|--------|-------------|
| 1 | `[ESCRIBE]` "-10" en campo de minutos | Campo acepta/no acepta valor negativo (según implementación) |
| 2 | `[ESCRIBE]` "0" en campo de minutos | Campo muestra 0; al guardar se envía `estimatedMinutes: 0` |
| 3 | `[ESCRIBE]` "90" en campo de minutos | Campo muestra 90 |
| 4 | `[CLIC]` en "Guardar" → reabrir panel | Campo muestra 90 |
| 5 | Borrar el campo (dejar vacío) → "Guardar" | Modal de campos faltantes menciona estimación |

**Notas:** Técnica Visual + DevTools Network.

---

## 11. Módulo NN-LIMIT — Límite No Negociables (S12)

### TC-FE-NN-001 — Bloqueo al arrastrar tarea NN a día con 3 NN

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-03 |
| **Pre-cond.** | Sesión activa; día con exactamente 3 tareas NN planificadas; tarea NN en Inbox |

| # | Acción | Verificación |
|---|--------|-------------|
| 1 | Verificar que el día objetivo tiene 3 puntos naranjas en sus cards | 3 tarjetas con indicador NN visible |
| 2 | Identificar una tarea NN en Inbox (punto naranja en la tarjeta) | Tarea visible con indicador naranja |
| 3 | `[DRAG]` desde el handle de la tarea NN hacia la columna con 3 NN | Tarjeta semitransparente durante drag |
| 4 | `[DROP]` sobre la columna | Tarea **no se mueve**; aparece notificación en la parte superior de la pantalla |
| 5 | Leer el mensaje de la notificación | Indica que el día ya tiene 3 tareas No Negociables y sugiere elegir otro día |
| 6 | Esperar 4 segundos | La notificación desaparece automáticamente |
| 7 | Verificar BD | La tarea sigue en Inbox (`planning_week = null`); no se realizó ningún PUT |

**Notas:** Técnica Visual + BD. La notificación es un banner fijo centrado en la parte superior (`fixed top-4 left-1/2`).

---

### TC-FE-NN-002 — Bloqueo al planificar tarea NN desde botón de calendario

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-03 |
| **Pre-cond.** | Sesión activa; día con 3 tareas NN; tarea NN en Inbox |

| # | Acción | Verificación |
|---|--------|-------------|
| 1 | Hacer hover sobre la tarjeta NN en Inbox | Aparecen íconos de acción |
| 2 | `[CLIC]` en el ícono de calendario (planificar) | Se abre panel flotante con selector de días de la semana |
| 3 | `[CLIC]` en el día que ya tiene 3 NN | El panel **no se cierra**; aparece banner naranja dentro del panel de días |
| 4 | Leer el mensaje de error en el panel | Indica el día concreto que ya tiene 3 NN y sugiere elegir otro |
| 5 | `[CLIC]` en un día diferente (sin 3 NN) | Panel se cierra; tarea se mueve a ese día |
| 6 | Verificar BD | Tarea tiene `target_date` del día elegido, no del bloqueado |

**Notas:** Técnica Visual. El mensaje de error aparece inline dentro del panel de planificación flotante.

---

### TC-FE-NN-003 — Toggle NN deshabilitado en panel de edición cuando día tiene 3 NN

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-03 |
| **Pre-cond.** | Tarea planificada en un día con exactamente 3 tareas NN; la tarea a editar NO es NN |

| # | Acción | Verificación |
|---|--------|-------------|
| 1 | `[CLIC]` en el título de una tarea NO-NN en un día con 3 NN | Panel de edición se abre |
| 2 | Observar el toggle de No Negociable | Toggle aparece **deshabilitado** (opacidad reducida, no interactuable) |
| 3 | Leer el mensaje junto al toggle | Indica "Límite 3 NN alcanzado" o similar |
| 4 | Intentar `[CLIC]` en el toggle | No ocurre ningún cambio de estado |
| 5 | Modificar otro campo (ej. descripción) → `[CLIC]` "Guardar" | Tarea se guarda con `isNonNegotiable = false` |

**Notas:** Técnica Visual. `nnLimitReached` prop se calcula en `DayColumn` y se pasa al panel.

---

## 12. Módulo SMART PICK — Selección Inteligente (S13)

### TC-FE-SP-001 — Botón "¿Qué hacer ahora?" abre SmartPickPanel

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-07 |
| **Pre-cond.** | Usuario autenticado en dashboard; al menos una tarea planificada para hoy |

**Pasos**
1. `[CLIC]` en el botón "¿Qué hacer ahora?" en el dashboard
2. → SmartPickPanel aparece como overlay encima del dashboard

**Esperado** — El panel se muestra con la lista de candidatas; el fondo del dashboard queda oscurecido.

---

### TC-FE-SP-002 — Panel muestra tareas PENDING con targetDate ≤ hoy

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-07, RF-FE-020 |
| **Pre-cond.** | Existen tareas PENDING con `targetDate` igual a hoy o anterior |

**Pasos**
1. Abrir SmartPickPanel (TC-FE-SP-001)
2. Observar la lista de tareas mostradas

**Esperado** — Las tareas PENDING con `targetDate` ≤ hoy del usuario aparecen en la lista. Las tareas con `targetDate` futuro no aparecen.

**Notas:** Técnica DevTools Network — verificar GET /planning/smart-pick devuelve las tareas esperadas.

---

### TC-FE-SP-003 — Panel muestra SIEMPRE IN_PROGRESS y PAUSED sin restricción de fecha

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | US-07, RF-FE-020 |
| **Pre-cond.** | Existe al menos una tarea IN_PROGRESS o PAUSED cuyo `targetDate` es de una semana anterior |

**Pasos**
1. Abrir SmartPickPanel
2. Verificar que la tarea IN_PROGRESS o PAUSED con fecha pasada aparece en el panel

**Esperado** — Las tareas IN_PROGRESS y PAUSED siempre aparecen en el panel independientemente de su `targetDate`.

---

### TC-FE-SP-004 — Barra de capacidad del día

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-FE-020 |
| **Pre-cond.** | Existen tareas con `estimatedMinutes` planificadas para hoy |

**Pasos**
1. Abrir SmartPickPanel
2. Observar la barra de capacidad en la cabecera del panel

**Esperado** — La barra muestra los minutos estimados del día sobre un máximo de 480 min. El color cambia según el porcentaje de ocupación (verde → amarillo → rojo).

---

### TC-FE-SP-005 — Clic en tarea inicia Focus Timer y cierra panel

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-07, RF-FE-020, RF-FE-021 |
| **Pre-cond.** | SmartPickPanel visible con al menos una tarea en la lista |

**Pasos**
1. `[CLIC]` en una tarea de la lista del SmartPickPanel
2. Observar la transición de pantalla

**Esperado** — El SmartPickPanel se cierra; aparece FocusTimerView con el nombre de la tarea seleccionada y el cronómetro arrancando.

---

### TC-FE-SP-006 — Colores de fondo por status en las tarjetas

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-FE-020 |
| **Pre-cond.** | Panel con tareas de distintos status |

**Esperado** — Tarjetas IN_PROGRESS con fondo verde, PAUSED con fondo amarillo, PENDING con fondo blanco (igual que WeeklyTaskCard).

---

## 13. Módulo FOCUS TIMER — Temporizador de Enfoque (S13)

### TC-FE-FT-001 — Iniciar sesión abre FocusTimerView con cronómetro

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-09, RF-FE-021 |
| **Pre-cond.** | Tarea seleccionada desde SmartPickPanel (TC-FE-SP-005); no existe sesión activa previa |

**Pasos**
1. Clic en tarea desde SmartPickPanel
2. Observar FocusTimerView

**Esperado** — El modal aparece con fondo verde, título de la tarea, cronómetro en `00:00` (o en elapsed acumulado si `focusElapsedSeconds > 0`), botones Pausar / Finalizar / Cambiar tarea.

**Notas:** Técnica DevTools Network — verificar POST /focus/start → 200 con `status: "ACTIVE"`.

---

### TC-FE-FT-002 — Cronómetro avanza en background (Web Worker)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-FE-021, RNF-FE-07 |
| **Pre-cond.** | Sesión activa (TC-FE-FT-001) |

**Pasos**
1. Verificar que el cronómetro avanza normalmente en pestaña activa
2. Cambiar a otra pestaña del navegador durante 15 segundos
3. Regresar a la pestaña de MindFlow

**Esperado** — El cronómetro muestra el tiempo correcto (avanzó ~15s), sin congelarse ni retrasarse.

**Notas:** El Web Worker (Blob inline + createObjectURL) opera a 1s de intervalo independientemente del throttling del navegador.

---

### TC-FE-FT-003 — Título de pestaña muestra ⏱ MM:SS durante sesión activa

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-FE-021 |
| **Pre-cond.** | Sesión ACTIVE en curso |

**Esperado** — El título de la pestaña del navegador muestra `⏱ MM:SS — MindFlow` y se actualiza cada segundo.

---

### TC-FE-FT-004 — Pausar sesión: fondo amarillo + cronómetro detenido + título ⏸

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-FE-021 |
| **Pre-cond.** | Sesión ACTIVE |

**Pasos**
1. `[CLIC]` en botón "Pausar"
2. Observar cambios visuales y el título de la pestaña

**Esperado:**
- Fondo del modal cambia de verde a amarillo
- Cronómetro se congela en el tiempo actual
- Título de pestaña muestra `⏸ Pausado — MindFlow`
- Botón cambia a "Reanudar"

**Notas:** DevTools Network — verificar POST /focus/pause → 200.

---

### TC-FE-FT-005 — Reanudar sesión pausada

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-FE-021 |
| **Pre-cond.** | Sesión PAUSED (TC-FE-FT-004) |

**Pasos**
1. `[CLIC]` en botón "Reanudar"

**Esperado:**
- Fondo vuelve a verde
- Cronómetro retoma desde donde pausó
- Título muestra `⏱ MM:SS — MindFlow` actualizándose

**Notas:** DevTools Network — verificar POST /focus/resume → 200.

---

### TC-FE-FT-006 — Sesión con elapsed acumulado carga accumulatedSeconds

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-FE-024 |
| **Pre-cond.** | Tarea con `focusElapsedSeconds > 0` en BD (resultado de sesión anterior pausada) |

**Pasos**
1. Iniciar Focus Timer en esa tarea
2. Observar el valor inicial del cronómetro

**Esperado** — El cronómetro arranca desde el tiempo acumulado (no desde `00:00`), reflejando las sesiones anteriores.

**Notas:** DevTools Network — verificar que GET /focus/session (check-first) devuelve 204, luego POST /focus/start retorna `elapsedSeconds > 0`.

---

### TC-FE-FT-007 — Finalizar sesión abre StopFocusModal

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-FE-021, RF-FE-025 |
| **Pre-cond.** | Sesión activa o pausada |

**Pasos**
1. `[CLIC]` en botón "Finalizar"

**Esperado** — Aparece el StopFocusModal con los sliders de cognitiveLoad y happinessScore. El cronómetro queda suspendido.

---

### TC-FE-FT-008 — Abandon: cambiar tarea cierra timer sin modal

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-FE-021 |
| **Pre-cond.** | Sesión activa |

**Pasos**
1. `[CLIC]` en botón "Cambiar tarea" (abandon)
2. Verificar en BD

**Esperado:**
- FocusTimerView se cierra sin abrir StopFocusModal
- La tarea queda con `status = PAUSED` en BD
- No se crea registro en `task_logs`

**Verificación BD:**
```sql
SELECT status, focus_elapsed_seconds FROM tasks WHERE task_id = :taskId;
-- status = 'PAUSED', focus_elapsed_seconds > 0

SELECT COUNT(*) FROM task_logs WHERE task_id = :taskId;
-- Mismo count que antes del abandon (no aumentó)
```

---

### TC-FE-FT-009 — Banner de nudge STOMP + dismiss

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-FE-022, RNF-FE-07 |
| **Pre-cond.** | Sesión activa; umbrales de prueba configurados (nudge a 180s, auto-pause a 240s) |

**Pasos**
1. Mantener sesión activa sin pausar durante ≥ 180 segundos
2. Observar el banner en FocusTimerView cuando llegue el mensaje STOMP
3. `[CLIC]` en "Ignorar"

**Esperado:**
- Aparece banner de nudge dentro del modal con texto de aviso
- El botón "Ignorar" hace desaparecer el banner
- El cronómetro continúa en marcha

**Notas:** En entorno de producción el umbral es 600s/10 min. Para pruebas usar umbrales reducidos.

---

### TC-FE-FT-010 — Título de pestaña se restaura al cerrar FocusTimerView

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-FE-021 |
| **Pre-cond.** | FocusTimerView abierto con sesión activa o tras finalizar |

**Pasos**
1. Completar o abandonar la sesión
2. Observar el título de la pestaña

**Esperado** — El título vuelve a `MindFlow` (sin el prefijo ⏱ ni ⏸).

---

### TC-FE-FT-011 — Recuperación de sesión al recargar página

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-FE-024, RNF-FE-09 |
| **Pre-cond.** | Sesión ACTIVE o PAUSED en Redis (de una sesión previa sin cerrar) |

**Pasos**
1. Con sesión activa, recargar la página (F5)
2. Navegar al dashboard

**Esperado** — FocusTimerView reaparece automáticamente con el elapsed correcto (accumulatedSeconds + tiempo transcurrido desde `startTime`). El estado (ACTIVE/PAUSED) y colores son coherentes.

---

### TC-FE-FT-012 — beforeunload: cerrar pestaña pausa la sesión en BD

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-FE-023 |
| **Pre-cond.** | Sesión ACTIVE en curso; DevTools → Network abierto |

**Pasos**
1. Con sesión ACTIVE abrir DevTools → Network
2. Cerrar la pestaña de MindFlow (o `window.close()` desde consola)
3. Abrir nueva pestaña y verificar estado de la tarea en BD

**Esperado:**
- En DevTools se observa un request POST /focus/pause con `keepalive: true` justo antes de cerrar
- En BD: `SELECT status FROM tasks WHERE task_id = :taskId` → `PAUSED`

---

## 14. Módulo STOP FOCUS MODAL — Cierre de Sesión (S13)

### TC-FE-SFM-001 — Modal muestra sliders cognitiveLoad y happinessScore

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-10, RF-FE-025 |
| **Pre-cond.** | FocusTimerView abierto; `[CLIC]` en "Finalizar" (TC-FE-FT-007) |

**Esperado** — El modal muestra:
- Slider cognitiveLoad (1–5) con etiquetas (Bajo / Medio / Alto o equivalente)
- Slider happinessScore (1–5) con etiquetas
- Campo opcional `interruptionNote` (textarea)
- Botones "Guardar" y "Cancelar"

---

### TC-FE-SFM-002 — Guardar registra TaskLog y completa la tarea

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | US-10, RF-FE-025 |
| **Pre-cond.** | StopFocusModal abierto; sliders en valores distintos de default |

**Pasos**
1. Ajustar cognitiveLoad a 4 y happinessScore a 3
2. `[CLIC]` en "Guardar"
3. Verificar en BD

**Esperado:**
- FocusTimerView y StopFocusModal se cierran
- Caché de planning invalidado (tarea ya no aparece como IN_PROGRESS)
- En BD:
  ```sql
  SELECT cognitive_load, happiness_score FROM task_logs
  WHERE task_id = :taskId ORDER BY created_at DESC LIMIT 1;
  -- cognitive_load = 4, happiness_score = 3

  SELECT status FROM tasks WHERE task_id = :taskId;
  -- COMPLETED
  ```

**Notas:** Técnica DevTools Network — verificar POST /focus/stop → 200, luego PATCH /tasks/{id}/status con `{status: "COMPLETED"}` → 200.

---

### TC-FE-SFM-003 — interruptionNote opcional: guardar sin rellenar no genera error

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-FE-025 |
| **Pre-cond.** | StopFocusModal abierto |

**Pasos**
1. Dejar `interruptionNote` vacío
2. `[CLIC]` en "Guardar"

**Esperado** — La operación se completa sin error; `interruptionNote` se envía como `null` o string vacío.

---

### TC-FE-SFM-004 — Cancelar en StopFocusModal regresa al timer

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-FE-025 |
| **Pre-cond.** | StopFocusModal abierto |

**Pasos**
1. `[CLIC]` en "Cancelar"

**Esperado:**
- StopFocusModal se cierra
- FocusTimerView permanece visible con el cronómetro en el mismo estado (no crea TaskLog, no cambia status)

---

**Verificaciones adicionales v1.2 sobre SEMANAL (S13):**

### TC-FE-WK-018 — DayColumn muestra tiempo estimado total del día *(v1.2)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-FE-026 |
| **Pre-cond.** | Columna del día con tareas que tienen `estimatedMinutes` asignados |

**Esperado** — La cabecera de la columna muestra `NN X/3  · Xh Xm` (p.ej. `NN 2/3  · 1h 30m`). Si ninguna tarea tiene tiempo estimado, muestra `NN 0/3` sin la parte de horas.

---

**Verificaciones adicionales v1.2 sobre E2E (S13):**

### TC-FE-E2E-004 — Flujo completo: Smart Pick → Focus → Pausar → Reanudar → Finalizar → BD *(v1.2)*

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-FE-020, RF-FE-021, RF-FE-025 |
| **Pre-cond.** | Tarea planificada para hoy con estimatedMinutes > 0 |

**Pasos**
```
1. [CLIC] "¿Qué hacer ahora?" → SmartPickPanel visible
2. [CLIC] tarea de la lista → FocusTimerView abre, cronómetro arranca (fondo verde)
3. Esperar 5 segundos → verificar que el cronómetro avanzó
4. [CLIC] "Pausar" → fondo amarillo, cronómetro detenido
5. [CLIC] "Reanudar" → fondo verde, cronómetro retoma
6. [CLIC] "Finalizar" → StopFocusModal aparece
7. Ajustar cognitiveLoad=3, happinessScore=4
8. [CLIC] "Guardar"
   → FocusTimerView y modal se cierran
   → Dashboard visible nuevamente
9. Verificar en BD:
   SELECT status FROM tasks WHERE task_id = :taskId;
   → COMPLETED

   SELECT cognitive_load, happiness_score, duration_seconds
   FROM task_logs WHERE task_id = :taskId ORDER BY created_at DESC LIMIT 1;
   → cognitive_load=3, happiness_score=4, duration_seconds > 0
```

---

## 15. Módulo ANALYTICS — Dashboard de Analíticas (S14)

### TC-FE-ANLT-001 — Navegar a /analytics desde Header

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-FE-027 |
| **Pre-cond.** | Usuario autenticado en dashboard |

**Pasos**
1. `[CLIC]` en el enlace "Analytics" en el Header

**Resultado esperado**
- La ruta cambia a `/analytics`
- Se renderizan las 5 tarjetas de analytics: Resumen, Intención Semanal, Flow Index, Cuadrante de Flow y Categorías

---

### TC-FE-ANLT-002 — Resumen de productividad muestra datos correctos

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-FE-027 |
| **Pre-cond.** | Al menos 1 tarea completada con sesión focus |

**Pasos**
1. Navegar a `/analytics`
2. Observar la tarjeta "Resumen"

**Resultado esperado**
- `tasksCompleted > 0`
- `completionRate` se muestra como porcentaje (%)
- `totalFocusMinutes > 0`
- `currentLevel ≥ 1`

**Notas:** Técnica DevTools Network — verificar `GET /analytics/summary` → 200 con campos `totalTasksCompleted`, `completionRate`, `totalFocusMinutes`, `currentLevel`.

---

### TC-FE-ANLT-003 — Intención Semanal muestra planned vs completed

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-FE-028 |
| **Pre-cond.** | Semana actual con tareas planificadas (algunas completadas) |

**Pasos**
1. Navegar a `/analytics`
2. Observar la tarjeta "Intención Semanal"

**Resultado esperado**
- Muestra `planned` (número de tareas planificadas)
- Muestra `completed` (número completadas)
- Muestra `fulfillmentRate` como porcentaje (%)
- Muestra `totalPlannedMinutes` y `totalFocusMinutes`

**Notas:** Técnica DevTools Network — verificar `GET /analytics/weekly?date=<lunes>` → 200.

---

### TC-FE-ANLT-004 — Flow Index se muestra redondeado

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-FE-029 |
| **Pre-cond.** | Al menos 1 task_log con happiness_score y duration_seconds |

**Pasos**
1. Navegar a `/analytics`
2. Observar la tarjeta "Flow Index"

**Resultado esperado**
- `flowIndex` muestra un valor entre 0 y 5 redondeado (`Math.round`), sin decimales largos
- `avgHappinessScore` visible en la tarjeta
- `totalSessionsAnalyzed` (totalSessions) visible

**Notas:** Técnica DevTools Network — verificar `GET /analytics/flow-index` → 200.

---

### TC-FE-ANLT-005 — Cuadrante de Flow muestra puntos en cuadrantes correctos

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-FE-030 |
| **Pre-cond.** | Al menos 4 task_logs con diferentes combinaciones de cognitiveLoad y happinessScore |

**Pasos**
1. Navegar a `/analytics`
2. Observar la sección "Cuadrante de Flow"

**Resultado esperado**
- Eje X visible: "Carga Cognitiva" (rango 1–5)
- Eje Y visible: "Felicidad" (rango 1–5)
- Líneas de referencia en X=3 e Y=3 dividen el gráfico en 4 cuadrantes
- Etiquetas visibles: "Gratificante" (alto/alto), "Fácil" (bajo/alto), "Drenante" (alto/bajo), "Vacío" (bajo/bajo)
- Cada sesión aparece como punto en el cuadrante correspondiente a sus valores

**Notas:** Técnica Visual — el gráfico usa Recharts ScatterChart 2×2.

---

### TC-FE-ANLT-006 — Categorías donut con Sin categoría

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-FE-031 |
| **Pre-cond.** | Tareas completadas tanto con categoría como sin categoría |

**Pasos**
1. Navegar a `/analytics`
2. Observar la tarjeta "Categorías"

**Resultado esperado**
- El donut incluye un slice "Sin categoría" de color gris (`#94a3b8`)
- El label central del donut muestra el total de tareas completadas
- La lista de categorías debajo del donut está ordenada por porcentaje descendente

---

### TC-FE-ANLT-007 — Estado vacío en analytics (usuario nuevo)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-FE-027 |
| **Pre-cond.** | Usuario sin tareas completadas ni task_logs |

**Pasos**
1. Navegar a `/analytics` con usuario nuevo sin actividad

**Resultado esperado**
- Tarjeta Resumen muestra ceros en todos los campos
- Cuadrante de Flow muestra mensaje "No hay datos de sesiones disponibles"
- Tarjeta Categorías muestra mensaje "Completa tareas para ver el desglose por categoría"

---

### TC-FE-ANLT-008 — Analytics equalized height (cards iguales)

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P3 Medio |
| **Req.**      | RF-FE-030 |
| **Pre-cond.** | Viewport desktop (≥ 1024px); ambas tarjetas con datos |

**Resultado esperado**
- Las tarjetas "Cuadrante de Flow" y "Categorías" tienen la misma altura visual en desktop
- No hay desalineación visible entre las dos tarjetas al lado derecho del layout

---

## 16. Módulo GAMIFICATION — UI de Gamificación (S15)

### TC-FE-GAM-001 — LevelDownModal aparece al bajar de nivel

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-FE-032 |
| **Pre-cond.** | Usuario en nivel 2+ con XP cerca del umbral inferior |

**Pasos**
1. Completar una acción que dispare una penalización de XP suficiente para bajar de nivel
2. Observar si aparece el modal

**Resultado esperado**
- `LevelDownModal` aparece con el emoji 📉
- Muestra el texto "Bajaste de nivel"
- Muestra el número de nivel correcto (nivel al que bajó)
- Muestra el `levelLabel` correspondiente al nuevo nivel
- El modal tiene tema naranja (colores de advertencia)

**Notas:** Técnica Visual — el modal usa animación spring. Verificar que el nivel en el Header también se actualiza.

---

### TC-FE-GAM-002 — LevelDownModal se cierra con "Entendido"

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-FE-032 |
| **Pre-cond.** | LevelDownModal visible (TC-FE-GAM-001) |

**Pasos**
1. `[CLIC]` en el botón "Entendido"

**Resultado esperado**
- El modal se cierra
- El dashboard es visible nuevamente sin ningún modal encima

---

### TC-FE-GAM-003 — Banner racha rota aparece al perder racha

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P1 Crítico |
| **Req.**      | RF-FE-033 |
| **Pre-cond.** | Usuario con streak > 1 que lo pierde (detectado en polling de gamification) |

**Pasos**
1. Simular pérdida de racha (p.ej. esperar polling o forzar streak reset en BD)
2. Observar el dashboard

**Resultado esperado**
- Aparece banner naranja inline con texto: "💔 Racha rota — perdiste 10 XP. ¡Hoy es un nuevo comienzo!"
- El banner es visible en el dashboard

---

### TC-FE-GAM-004 — Banner racha rota se cierra con ×

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-FE-033 |
| **Pre-cond.** | Banner de racha rota visible (TC-FE-GAM-003) |

**Pasos**
1. `[CLIC]` en el botón × del banner

**Resultado esperado**
- El banner desaparece
- El dashboard permanece visible sin el banner

---

### TC-FE-GAM-005 — Evento XP_PENALTY visible en XpBar

| Campo      | Detalle |
|------------|---------|
| **Prioridad** | P2 Alto |
| **Req.**      | RF-FE-034 |
| **Pre-cond.** | Al menos un evento XP_PENALTY en `recentEvents` del estado de gamificación |

**Pasos**
1. Navegar al dashboard
2. Observar el componente XpBar o el historial de eventos recientes

**Resultado esperado**
- El evento `XP_PENALTY` aparece en la lista de `recentEvents` de XpBar
- El evento muestra `pointsEarned` con valor negativo (penalización)

**Notas:** Los `eventType` válidos incluyen: `TASK_COMPLETED`, `LEVEL_UP`, `LEVEL_DOWN`, `XP_PENALTY`, `STREAK_INCREMENT`, `STREAK_RESET`.

---

## Apéndice A — Mapa de casos por módulo

| Módulo           | Total TC | P1 | P2 | P3 | P4 |
|------------------|----------|----|----|----|-----|
| AUTH             | 12       | 7  | 5  | 0  | 0   |
| QUICK-IN         | 7        | 4  | 3  | 0  | 0   |
| INBOX            | 18       | 7  | 10 | 1  | 0   |
| SEMANAL          | 18       | 2  | 10 | 6  | 0   |
| REZAGADAS        | 10       | 1  | 8  | 1  | 0   |
| DARK MODE        | 5        | 0  | 0  | 5  | 0   |
| RESPONSIVE       | 4        | 0  | 0  | 4  | 0   |
| E2E              | 4        | 2  | 2  | 0  | 0   |
| ENRIQUECIMIENTO  | 12       | 2  | 9  | 1  | 0   |
| NN-LIMIT         | 3        | 1  | 2  | 0  | 0   |
| SMART PICK       | 6        | 2  | 3  | 1  | 0   |
| FOCUS TIMER      | 12       | 5  | 6  | 1  | 0   |
| STOP FOCUS MODAL | 4        | 2  | 2  | 0  | 0   |
| ANALYTICS        | 8        | 1  | 5  | 2  | 0   |
| GAMIFICATION     | 5        | 2  | 3  | 0  | 0   |
| **TOTAL**        | **128**  | **40** | **68** | **22** | **0** |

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

*QC-003 Especificación de Casos de Prueba Frontend — MindFlow v1.3*
*128 casos cubriendo S9–S15: Auth, Quick-In, Inbox, Semanal, Rezagadas, Dark Mode, Responsive, E2E, Enriquecimiento, NN-Limit, Smart Pick, Focus Timer, Stop Focus Modal, Analytics, Gamification*
*Documento relacionado: QC-002 Especificación de Casos de Prueba API v1.2*
