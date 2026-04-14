# QC-FE-004 — Plantilla de Reporte de Ejecución de Pruebas
## MindFlow Frontend v1.0

> **Instrucciones de uso**: Copiar este archivo por cada ciclo de ejecución.
> Renombrar como `QC-FE-004-RUN-{N}-{fecha}.md` (ej. `QC-FE-004-RUN-001-2026-04-08.md`).
> Completar todos los campos marcados con `[COMPLETAR]`.

---

## 1. Encabezado del ciclo

| Campo                  | Valor                       |
|-----------------------|-----------------------------|
| **Reporte ID**        | QC-FE-004-RUN-[COMPLETAR]   |
| **Ciclo #**           | [COMPLETAR]                 |
| **Fecha inicio**      | [COMPLETAR]                 |
| **Fecha fin**         | [COMPLETAR]                 |
| **Ejecutado por**     | [COMPLETAR]                 |
| **Entorno**           | Local / Staging             |
| **Versión Frontend**  | v1.0                        |
| **Versión API (backend)** | v1.3                    |
| **Rama Git**          | [COMPLETAR]                 |
| **Commit SHA**        | [COMPLETAR]                 |
| **Navegador(es)**     | [ej. Chrome 130, Safari 17] |
| **Dispositivo(s)**    | [ej. MacBook 1440px, iPhone 14 390px] |
| **Build resultado**   | ✅ SUCCESS / ❌ FAILURE      |

---

## 2. Resumen ejecutivo

### 2.1 Resultado global

| Métrica                  | Valor        |
|--------------------------|--------------|
| Total TCs planificados   | 128          |
| Total TCs ejecutados     | [COMPLETAR]  |
| PASS                     | [COMPLETAR]  |
| FAIL                     | [COMPLETAR]  |
| SKIP                     | [COMPLETAR]  |
| BLOCKED                  | [COMPLETAR]  |
| **Tasa de éxito (%)**    | [COMPLETAR]  |
| **Tasa de fallo (%)**    | [COMPLETAR]  |

> Fórmula tasa de éxito: `(PASS / TCs ejecutados) × 100`

### 2.2 Resultado por módulo

| Módulo        | Plan | Ejec. | PASS | FAIL | SKIP | Éxito% |
|---------------|------|-------|------|------|------|--------|
| AUTH          | 12   |       |      |      |      |        |
| QUICK-IN      | 7    |       |      |      |      |        |
| INBOX         | 18   |       |      |      |      |        |
| SEMANAL       | 17   |       |      |      |      |        |
| REZAGADAS     | 10   |       |      |      |      |        |
| DARK MODE     | 5    |       |      |      |      |        |
| RESPONSIVE    | 4    |       |      |      |      |        |
| E2E           | 3    |       |      |      |      |        |
| ANALYTICS     | 8    |       |      |      |      |        |
| GAMIFICATION  | 5    |       |      |      |      |        |
| **TOTAL**     | **128** |    |      |      |      |        |

### 2.3 Resultado por prioridad

| Prioridad | Plan | PASS | FAIL | SKIP | Éxito% |
|-----------|------|------|------|------|--------|
| P1        | 40   |      |      |      |        |
| P2        | 68   |      |      |      |        |
| P3        | 20   |      |      |      |        |

### 2.4 Veredicto del ciclo

```
[ ] APROBADO     — Todos los P1 en PASS; FAILs P2–P3 documentados con workaround
[ ] CONDICIONAL  — ≤ 2 FAILs P1 con plan de corrección comprometido
[ ] RECHAZADO    — ≥ 3 FAILs P1 o cualquier fallo en TC-FE-E2E-001
```

**Justificación**: [COMPLETAR si aplica]

---

## 3. Detalle de ejecución

> **Convención de resultados**: `✅ PASS` · `❌ FAIL` · `⏭ SKIP` · `🔒 BLOCKED`
>
> **Técnica de verificación Optimistic UI**: usar DevTools → Network → throttle a **Slow 3G**
> para observar el estado de la UI antes de recibir la respuesta del servidor.

### 3.1 Módulo AUTH

| TC ID             | Título resumido                                      | P  | Resultado | Navegador | Observaciones |
|-------------------|------------------------------------------------------|----|-----------|-----------|---------------|
| TC-FE-AUTH-001    | Registro exitoso — campos completos                  | P1 |           |           |               |
| TC-FE-AUTH-002    | Registro email ya registrado → error inline          | P1 |           |           |               |
| TC-FE-AUTH-003    | Registro password < 8 chars → error inline           | P1 |           |           |               |
| TC-FE-AUTH-004    | Registro email formato inválido → error inline       | P1 |           |           |               |
| TC-FE-AUTH-005    | Registro campos vacíos → botón deshabilitado         | P1 |           |           |               |
| TC-FE-AUTH-006    | Login exitoso → redirección /dashboard               | P1 |           |           |               |
| TC-FE-AUTH-007    | Login credenciales incorrectas → mensaje error       | P1 |           |           |               |
| TC-FE-AUTH-008    | Acceso /dashboard sin sesión → redirige /login       | P1 |           |           |               |
| TC-FE-AUTH-009    | Logout limpia cookie y store → redirige /login       | P1 |           |           |               |
| TC-FE-AUTH-010    | Token expirado → refresh transparente                | P1 |           |           |               |
| TC-FE-AUTH-011    | Logout pestaña A → pestaña B redirige /login         | P1 |           |           |               |
| TC-FE-AUTH-012    | Refresh token expirado → logout automático           | P2 |           |           |               |

### 3.2 Módulo QUICK-IN

| TC ID          | Título resumido                                      | P  | Resultado | Navegador | Observaciones |
|----------------|------------------------------------------------------|----|-----------|-----------|---------------|
| TC-FE-QI-001   | Captura con solo título → aparece en Inbox           | P1 |           |           |               |
| TC-FE-QI-002   | Optimistic UI — aparece antes de respuesta API       | P1 |           |           |               |
| TC-FE-QI-003   | Campo vacío → botón deshabilitado                    | P1 |           |           |               |
| TC-FE-QI-004   | Campo se limpia tras submit exitoso                  | P2 |           |           |               |
| TC-FE-QI-005   | Envío con Enter = botón                              | P2 |           |           |               |
| TC-FE-QI-006   | Error de red → rollback (tarea desaparece)           | P1 |           |           |               |
| TC-FE-QI-007   | Tareas nuevas aparecen al tope del Inbox             | P2 |           |           |               |

### 3.3 Módulo INBOX

| TC ID              | Título resumido                                         | P  | Resultado | Navegador | Observaciones |
|--------------------|---------------------------------------------------------|----|-----------|-----------|---------------|
| TC-FE-INBOX-001    | Lista tareas RAW del usuario                            | P1 |           |           |               |
| TC-FE-INBOX-002    | Inbox vacío → mensaje "Sin tareas"                      | P2 |           |           |               |
| TC-FE-INBOX-003    | Swipe-to-delete revela botón eliminar                   | P1 |           |           |               |
| TC-FE-INBOX-004    | Eliminar → Optimistic UI (desaparece al instante)       | P1 |           |           |               |
| TC-FE-INBOX-005    | Confirmar eliminación en modal                          | P1 |           |           |               |
| TC-FE-INBOX-006    | Cancelar eliminación → tarea permanece                  | P2 |           |           |               |
| TC-FE-INBOX-007    | Tarea eliminada no reaparece tras invalidation          | P1 |           |           |               |
| TC-FE-INBOX-008    | Pull-to-refresh recarga lista                           | P2 |           |           |               |
| TC-FE-INBOX-009    | Error de red al eliminar → rollback (tarea reaparece)   | P1 |           |           |               |
| TC-FE-INBOX-010    | Orden conservado tras refresh                           | P2 |           |           |               |
| TC-FE-INBOX-011    | Selector días pasados gris/disabled                     | P1 |           |           |               |
| TC-FE-INBOX-012    | Planificar para día válido → PENDING + planningWeek     | P1 |           |           |               |
| TC-FE-INBOX-013    | Día pasado no disponible en selector                    | P1 |           |           |               |
| TC-FE-INBOX-014    | Drag desde handle → drop en columna futura              | P1 |           |           |               |
| TC-FE-INBOX-015    | Drop exitoso → aparece en semanal, sale de Inbox        | P1 |           |           |               |
| TC-FE-INBOX-016    | Drag sin handle (body) no inicia drag                   | P2 |           |           |               |
| TC-FE-INBOX-017    | Ghost de drag muestra título                            | P2 |           |           |               |
| TC-FE-INBOX-018    | Cancelar drag (Escape) → permanece en Inbox             | P2 |           |           |               |

### 3.4 Módulo SEMANAL

| TC ID           | Título resumido                                         | P  | Resultado | Navegador | Observaciones |
|-----------------|---------------------------------------------------------|----|-----------|-----------|---------------|
| TC-FE-WK-001    | Semana actual visible al entrar                         | P1 |           |           |               |
| TC-FE-WK-002    | Columnas lun–dom con fecha de cada día                  | P1 |           |           |               |
| TC-FE-WK-003    | Navegación → semana siguiente                           | P2 |           |           |               |
| TC-FE-WK-004    | Navegación ← semana anterior                            | P2 |           |           |               |
| TC-FE-WK-005    | Scroll horizontal en pantalla < 768 px                  | P2 |           |           |               |
| TC-FE-WK-006    | Tareas en columna correcta del día                      | P1 |           |           |               |
| TC-FE-WK-007    | Columna semana pasada visible pero no editable          | P2 |           |           |               |
| TC-FE-WK-008    | Loading skeleton mientras carga datos                   | P2 |           |           |               |
| TC-FE-WK-009    | Botón "Hoy" resalta columna del día actual              | P1 |           |           |               |
| TC-FE-WK-010    | Botón "Hoy" vuelve a semana actual desde futuro         | P1 |           |           |               |
| TC-FE-WK-011    | Columna pasada rechaza drop (cursor no-drop)            | P1 |           |           |               |
| TC-FE-WK-012    | Restricción día pasado respeta zona horaria local       | P1 |           |           |               |
| TC-FE-WK-013    | Drop en columna futura → tarea aparece                  | P1 |           |           |               |
| TC-FE-WK-014    | Re-drop en mismo día de la semana                       | P2 |           |           |               |
| TC-FE-WK-015    | Drag cancelado → regresa a Inbox                        | P2 |           |           |               |
| TC-FE-WK-016    | WeeklyTaskCard no inicia drag (fromInbox=false)         | P2 |           |           |               |
| TC-FE-WK-017    | Indicador de carga en columna durante drop              | P2 |           |           |               |

### 3.5 Módulo REZAGADAS

| TC ID           | Título resumido                                              | P  | Resultado | Navegador | Observaciones |
|-----------------|--------------------------------------------------------------|----|-----------|-----------|---------------|
| TC-FE-OVD-001   | Lista rezagadas con datos                                    | P1 |           |           |               |
| TC-FE-OVD-002   | Vista vacía cuando no hay rezagadas                          | P2 |           |           |               |
| TC-FE-OVD-003   | Orden: planningWeek ASC, isNonNegotiable DESC                | P1 |           |           |               |
| TC-FE-OVD-004   | Retomar → tarea pasa a Inbox                                 | P1 |           |           |               |
| TC-FE-OVD-005   | Retomar: Optimistic UI (desaparece al instante)              | P1 |           |           |               |
| TC-FE-OVD-006   | Retomar: rollback si API falla (reaparece en rezagadas)      | P1 |           |           |               |
| TC-FE-OVD-007   | Diferir → badge DEFERRED + clon en Inbox                     | P1 |           |           |               |
| TC-FE-OVD-008   | Diferir: Optimistic UI + clon en Inbox simultáneo            | P1 |           |           |               |
| TC-FE-OVD-009   | Diferir: rollback si POST /defer falla                       | P1 |           |           |               |
| TC-FE-OVD-010   | Tras diferir: OVERDUE e INBOX_QUERY_KEY invalidados          | P2 |           |           |               |

### 3.6 Módulo DARK MODE

| TC ID           | Título resumido                                      | P  | Resultado | Navegador | Observaciones |
|-----------------|------------------------------------------------------|----|-----------|-----------|---------------|
| TC-FE-DM-001    | Toggle activa dark → clase `dark` en `<html>`        | P1 |           |           |               |
| TC-FE-DM-002    | Toggle desactiva dark → clase `dark` removida        | P2 |           |           |               |
| TC-FE-DM-003    | Dark mode persiste tras recarga                      | P2 |           |           |               |
| TC-FE-DM-004    | Dark mode persiste entre navegaciones                | P2 |           |           |               |
| TC-FE-DM-005    | Todos los colores respetan paleta dark               | P3 |           |           |               |

### 3.7 Módulo RESPONSIVE

| TC ID            | Título resumido                                      | P  | Resultado | Dispositivo | Observaciones |
|------------------|------------------------------------------------------|----|-----------|-------------|---------------|
| TC-FE-RESP-001   | Layout correcto en 320 px                            | P2 |           |             |               |
| TC-FE-RESP-002   | Layout correcto en 375 px (iPhone SE)                | P2 |           |             |               |
| TC-FE-RESP-003   | Layout correcto en 768 px (tablet)                   | P2 |           |             |               |
| TC-FE-RESP-004   | Sin overflow horizontal en ningún breakpoint         | P2 |           |             |               |

### 3.8 Módulo E2E

| TC ID            | Título resumido                                                    | P  | Resultado | Navegador | Observaciones |
|------------------|--------------------------------------------------------------------|----|-----------|-----------|---------------|
| TC-FE-E2E-001    | Registro → Quick-In → planificar → semanal                         | P1 |           |           |               |
| TC-FE-E2E-002    | Dark mode + multi-tab logout                                       | P2 |           |           |               |
| TC-FE-E2E-003    | Ver rezagadas → diferir → verificar Inbox + Semanal actualizado    | P1 |           |           |               |

---

## 4. Registro de defectos

> Completar una fila por cada TC con resultado FAIL.

| DEF ID   | TC Origen    | Módulo     | Prioridad | Descripción del fallo                               | Componente afectado | Estado    |
|----------|--------------|------------|-----------|-----------------------------------------------------|---------------------|-----------|
| DEF-001  | [COMPLETAR]  |            |           |                                                     |                     | ABIERTO   |
| DEF-002  | [COMPLETAR]  |            |           |                                                     |                     | ABIERTO   |

### 4.1 Plantilla de defecto individual

```
ID:               DEF-XXX
TC origen:        TC-FE-MODULO-NNN
Módulo:           [Auth / Quick-In / Inbox / Semanal / Rezagadas / Dark Mode / Responsive / E2E]
Prioridad:        P1 / P2 / P3
Fecha:            YYYY-MM-DD
Ejecutado por:    [nombre]
Navegador:        [Chrome 130 / Safari 17 / Firefox 131]
Dispositivo:      [Desktop 1440px / iPhone 14 390px / ...]

Descripción:
  [Qué falló y cómo se manifiesta en la UI]

Pasos para reproducir:
  1. ...
  2. ...
  3. ...

Resultado actual:
  [Descripción visual del comportamiento incorrecto]
  [Capturas de pantalla si aplica]

Resultado esperado:
  [Descripción del comportamiento correcto según QC-FE-002]

Logs relevantes:
  Console errors:   [extracto de errores en DevTools Console]
  Network:          [request/response relevante de DevTools Network]
  React Query:      [estado del cache en DevTools TanStack Query]

Estado:        ABIERTO / EN CORRECCIÓN / RESUELTO / CERRADO
Resolución:    [descripción del fix cuando se cierre]
Commit fix:    [SHA del commit que resuelve el defecto]
```

---

## 5. Verificaciones de comportamiento específico Frontend

### 5.1 Optimistic UI (RNF-FE-01)

> Verificar con DevTools → Network → **Slow 3G** activo.

| Flujo                          | UI actualiza antes de respuesta | Rollback correcto en error | TC asociado          |
|--------------------------------|:-------------------------------:|:--------------------------:|----------------------|
| Quick-In nueva tarea           | ☐ Sí / ☐ No                    | ☐ Sí / ☐ No               | TC-FE-QI-002/006     |
| Eliminar tarea (Inbox)         | ☐ Sí / ☐ No                    | ☐ Sí / ☐ No               | TC-FE-INBOX-004/009  |
| Retomar tarea rezagada         | ☐ Sí / ☐ No                    | ☐ Sí / ☐ No               | TC-FE-OVD-005/006    |
| Diferir tarea rezagada         | ☐ Sí / ☐ No                    | ☐ Sí / ☐ No               | TC-FE-OVD-008/009    |

### 5.2 Zona horaria local (RNF-FE-03)

> Simular UTC-5 (CDT) en DevTools → Sensors → Location Override.

| Verificación                                                             | Resultado     | TC asociado        |
|--------------------------------------------------------------------------|---------------|--------------------|
| Selector de día muestra días correctos en UTC-5                          | ☐ OK / ☐ FAIL | TC-FE-INBOX-012    |
| Restricción de día pasado correcta a medianoche local (no UTC)           | ☐ OK / ☐ FAIL | TC-FE-WK-012       |
| `toISODate()` envía fecha en partes locales (no desplazada por offset)   | ☐ OK / ☐ FAIL | TC-FE-INBOX-012    |

### 5.3 TanStack Query cache (RNF-FE-05)

> Verificar con **TanStack Query DevTools** (botón flotante en esquina inferior).

| Query Key                     | Invalida tras acción   | Datos refrescados correctamente | TC asociado         |
|-------------------------------|------------------------|---------------------------------|---------------------|
| `['tasks', 'RAW']`            | Tras Quick-In          | ☐ Sí / ☐ No                    | TC-FE-QI-001        |
| `['tasks', 'RAW']`            | Tras eliminar tarea    | ☐ Sí / ☐ No                    | TC-FE-INBOX-007     |
| `['tasks', 'RAW']`            | Tras diferir rezagada  | ☐ Sí / ☐ No                    | TC-FE-OVD-010       |
| `['planning', 'week', fecha]` | Tras drop en semanal   | ☐ Sí / ☐ No                    | TC-FE-INBOX-015     |
| `['planning', 'overdue']`     | Tras retomar/diferir   | ☐ Sí / ☐ No                    | TC-FE-OVD-005/008   |

### 5.4 Hidratación Zustand (RNF-FE-02)

| Verificación                                                             | Resultado     | TC asociado        |
|--------------------------------------------------------------------------|---------------|--------------------|
| Sin flash de pantalla de carga al recargar página con sesión activa       | ☐ OK / ☐ FAIL | TC-FE-AUTH-006     |
| `_hasHydrated = true` antes de renderizar contenido protegido            | ☐ OK / ☐ FAIL | TC-FE-AUTH-006     |

### 5.5 Drag & Drop (dnd-kit)

| Verificación                                                             | Resultado     | TC asociado        |
|--------------------------------------------------------------------------|---------------|--------------------|
| Drag solo inicia desde el handle (grip icon)                             | ☐ OK / ☐ FAIL | TC-FE-INBOX-016    |
| `fromInbox: true` presente en data del draggable (DevTools)              | ☐ OK / ☐ FAIL | TC-FE-WK-016       |
| Columnas pasadas tienen `useDroppable({ disabled: true })`               | ☐ OK / ☐ FAIL | TC-FE-WK-011       |
| Ghost/overlay visible durante drag                                       | ☐ OK / ☐ FAIL | TC-FE-INBOX-017    |

---

## 6. Cobertura de requisitos en este ciclo

| Req.      | TCs asociados (QC-FE-003)                                    | Ejec. | PASS | FAIL | Cubierto |
|-----------|--------------------------------------------------------------|-------|------|------|----------|
| RF-FE-001 | TC-FE-AUTH-001–005                                           |       |      |      |          |
| RF-FE-002 | TC-FE-AUTH-006–009                                           |       |      |      |          |
| RF-FE-003 | TC-FE-AUTH-010, 012                                          |       |      |      |          |
| RF-FE-004 | TC-FE-AUTH-009, 011, 012                                     |       |      |      |          |
| RF-FE-005 | TC-FE-AUTH-008                                               |       |      |      |          |
| RF-FE-006 | TC-FE-QI-001–007                                             |       |      |      |          |
| RF-FE-007 | TC-FE-INBOX-001–010                                          |       |      |      |          |
| RF-FE-008 | TC-FE-INBOX-011–013                                          |       |      |      |          |
| RF-FE-009 | TC-FE-INBOX-014–018, TC-FE-WK-013–017                        |       |      |      |          |
| RF-FE-010 | TC-FE-WK-001–008                                             |       |      |      |          |
| RF-FE-011 | TC-FE-WK-009–010                                             |       |      |      |          |
| RF-FE-012 | TC-FE-INBOX-011, 013, TC-FE-WK-011–012                       |       |      |      |          |
| RF-FE-013 | TC-FE-OVD-001–003                                            |       |      |      |          |
| RF-FE-014 | TC-FE-OVD-004–006                                            |       |      |      |          |
| RF-FE-015 | TC-FE-OVD-007–010                                            |       |      |      |          |
| RF-FE-016 | TC-FE-DM-001–005                                             |       |      |      |          |
| RF-FE-017 | TC-FE-RESP-001–004                                           |       |      |      |          |
| RNF-FE-01 | TC-FE-QI-002, TC-FE-INBOX-004, TC-FE-OVD-005, TC-FE-OVD-008 |       |      |      |          |
| RNF-FE-02 | TC-FE-AUTH-006                                               |       |      |      |          |
| RNF-FE-03 | TC-FE-INBOX-012, TC-FE-WK-012                                |       |      |      |          |
| RNF-FE-04 | TC-FE-QI-006, TC-FE-INBOX-009, TC-FE-OVD-006, TC-FE-OVD-009 |       |      |      |          |
| RNF-FE-05 | TC-FE-OVD-008, TC-FE-OVD-010, TC-FE-INBOX-015               |       |      |      |          |

---

## 7. Criterios de salida — evaluación

> Basado en los criterios definidos en QC-FE-001 §8.

| Criterio                                                          | Cumple        |
|-------------------------------------------------------------------|---------------|
| 100% de TCs P1 ejecutados (40 TCs)                                | ☐ Sí / ☐ No  |
| Tasa de éxito P1 ≥ 95%                                            | ☐ Sí / ☐ No  |
| Tasa de éxito total ≥ 85%                                         | ☐ Sí / ☐ No  |
| TC-FE-E2E-001 en PASS                                             | ☐ Sí / ☐ No  |
| TC-FE-E2E-003 en PASS (flujo rezagadas completo)                  | ☐ Sí / ☐ No  |
| Cero defectos P1 abiertos sin plan de corrección                  | ☐ Sí / ☐ No  |
| Auth: TC-FE-AUTH-008 en PASS (protección de rutas)                | ☐ Sí / ☐ No  |
| Optimistic UI funcionando en los 4 flujos (§5.1 completo)         | ☐ Sí / ☐ No  |
| Rollback correcto en todos los flujos de error (§5.1 completo)    | ☐ Sí / ☐ No  |

**Decisión de liberación**: `[ ] GO` / `[ ] NO-GO`

**Firmado por**: _________________________ **Fecha**: ___________

---

## 8. Observaciones y notas del ciclo

```
[COMPLETAR: aspectos del entorno, versión del navegador usada,
 DevTools utilizado (TanStack Query DevTools, Network throttle),
 comportamientos inesperados no clasificados como defecto,
 sugerencias para el siguiente ciclo]
```

---

## 9. Historial de ciclos de ejecución

> Esta sección se mantiene en el archivo plantilla como registro histórico.
> Cada entrada apunta al reporte generado en ese ciclo.

| Ciclo | Fecha | Entorno | Navegador | PASS | FAIL | Éxito% | Veredicto | Reporte |
|-------|-------|---------|-----------|------|------|--------|-----------|---------|
| 001   |       |         |           |      |      |        |           | QC-FE-004-RUN-001-YYYY-MM-DD.md |
| 002   |       |         |           |      |      |        |           | QC-FE-004-RUN-002-YYYY-MM-DD.md |

---

*Plantilla QC-FE-004 v1.0 — MindFlow Frontend sprints S9–S11. 76 TCs, 17 RF-FE, 5 RNF-FE. Referencia: QC-FE-001, QC-FE-002, QC-FE-003.*