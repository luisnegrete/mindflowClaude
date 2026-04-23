# Actualizar colecciones Bruno con los últimos endpoints del backend

Actualiza los tests de Bruno para reflejar los endpoints nuevos o modificados en la rama actual respecto a `main`. Sigue estos pasos en orden.

---

## 1. Analiza los cambios de la rama

```bash
git diff main...HEAD --name-only
git diff main...HEAD --stat
git log main...HEAD --oneline
```

Clasifica los archivos modificados:
- **Controladores** (`backend/.../controller/*.java`): indican endpoints nuevos o modificados
- **DTOs** (`backend/.../dto/**/*.java`): indican cambios en request/response bodies
- **Rutas de seguridad** (`SecurityConfig.java`, `application.properties`): indican cambios de acceso

Para cada controlador o DTO relevante, lee su contenido completo con:
```bash
git diff main...HEAD -- <archivo>
```

---

## 2. Audita los endpoints existentes vs. los del backend

Ejecuta los siguientes comandos para obtener el inventario completo:

```bash
# Todos los endpoints del backend
grep -rn "@(Get|Post|Put|Delete|Patch)Mapping" backend/src/main/java/com/negrete/mindflow/controller/ --include="*.java"

# Todos los URLs que ya tienen cobertura en Bruno
grep -rn "url:" bruno/ --include="*.bru"
```

Construye una lista de **gaps**: endpoints que existen en el backend pero no tienen ningún archivo `.bru` que los cubra.

---

## 3. Para cada gap o cambio: actúa según el tipo

### 3a. Endpoint nuevo → crear archivo `.bru`

**Carpeta:** usa la carpeta Bruno que corresponde al controlador:
- `TaskController` → `bruno/tasks/`
- `FocusController` → `bruno/focus/`
- `PlanningController` → `bruno/planning/`
- `GamificationController` → `bruno/gamification/`
- `AnalyticsController` → `bruno/analytics/`
- `AuthController` → `bruno/auth/`
- `CategoryController` → `bruno/categories/` ← **crear la carpeta si no existe**
- Cualquier controlador nuevo → crear carpeta `bruno/<nombre-en-minúsculas>/`

**Nombre del archivo:** `TC-<AREA>-<NNN> <descripción clara>.bru`
- `<AREA>`: 4–6 letras en mayúsculas (`FOCUS`, `TASK`, `CAT`, `GAMIF`, `PLAN`, `ANLT`, `AUTH`, `SEC`)
- `<NNN>`: número secuencial dentro del área, continuando desde el último existente
- Descripción: concisa, en español, reflejando el caso de prueba

**Formato del archivo `.bru`:**

```
meta {
  name: TC-<AREA>-<NNN> <descripción>
  type: http
  seq: <número secuencial>
}

<método> {
  url: {{baseUrl}}/api/v1/<ruta>
  body: <json|none>
  auth: bearer
}

auth:bearer {
  token: {{accessToken}}
}

body:json {
  {
    <campos del request body, si aplica>
  }
}

assert {
  res.status: eq <código esperado>
  <aserciones sobre res.body, según el DTO de respuesta>
}
```

**Reglas de formato:**
- Si no hay body: usa `body: none` y omite el bloque `body:json`
- Para respuestas `204 No Content`: solo `res.status: eq 204` en assert
- Para respuestas de lista (arrays): usa `res.body[0].<campo>: isDefined` para el primer elemento
- Para campos opcionales: usa `isDefined` en lugar de valores hardcodeados
- Para campos con valor fijo esperado: usa `eq <valor>`
- Añade comentario `// Precondición:` si el test requiere estado previo (ej. sesión activa)

**Casos mínimos a cubrir por endpoint:**
- Happy path (código 2xx)
- Error de validación si el endpoint valida el body (código 400)
- Error de autorización si el recurso es por usuario (código 401/403/404)
- Conflicto de negocio si aplica (código 409)

### 3b. DTO modificado → actualizar aserciones en `.bru` existentes

Si un DTO de respuesta ganó un campo nuevo:
- Localiza todos los `.bru` que hacen `assert` sobre ese endpoint
- Añade `res.body.<nuevoCampo>: isDefined` a sus bloques `assert`

Si un campo fue renombrado o eliminado:
- Actualiza o elimina la línea `assert` correspondiente

### 3c. Ruta/método cambiado → actualizar el bloque de método en el `.bru`

Si un endpoint cambió de `POST` a `PUT`, o el path cambió:
- Actualiza el bloque `post { url: ... }` / `get { url: ... }` / etc.

---

## 4. Actualiza variables de entorno si hay nuevos vars necesarios

Si los nuevos tests necesitan variables que no están en `bruno/environments/local.bru`:

```
vars {
  <nuevaVar>: <valorPorDefecto>
  ...
}
```

Añade al bloque `vars` existente (no reemplaces las variables que ya están).

---

## 5. Verifica coherencia antes de guardar

Antes de escribir los archivos:
- Confirma que los nombres de campos en `assert` coinciden **exactamente** con los nombres de los DTOs Java (camelCase)
- Confirma que los `seq` son consecutivos y no duplicados dentro de la carpeta
- Confirma que los `{{baseUrl}}` y `{{accessToken}}` son las variables correctas del entorno
- Si existe un `folder.bru` en la carpeta, asegúrate de que el `seq` del folder en el directorio padre sea correcto

---

## 6. Reporta al usuario

Al terminar, muestra:
- Lista de archivos `.bru` creados (con nombre y descripción del caso)
- Lista de archivos `.bru` modificados (con qué cambió)
- Si `local.bru` fue actualizado, qué variables se añadieron
- Endpoints del backend que quedaron **sin cobertura** y por qué (ej. requieren estado complejo de BD, solo se prueban en e2e)
- Si algún caso requiere revisión manual por dependencias de estado difíciles de automatizar