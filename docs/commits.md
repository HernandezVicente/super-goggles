# Guía de Convención de Commits (Conventional Commits)

Referencia práctica para escribir mensajes de commit claros, atómicos y compatibles con **Commitlint** y **Husky**.

---

## 1. Formato obligatorio

```text
tipo(zona): mensaje descriptivo
```

### Reglas principales
1. **`tipo` obligatorio:** Debe ser uno de los tipos permitidos en minúsculas.
2. **`(zona)` obligatoria:** Indica el módulo o área afectada en formato `kebab-case` (todo en minúsculas y separado por guiones, sin espacios ni tildes). Ejemplos: `(auth)`, `(base-datos)`, `(supabase)`, `(ui)`, `(api)`.
3. **Dos puntos + espacio (`: `):** Siempre van después del paréntesis de cierre.
4. **Mensaje breve en imperativo:** Describe qué hace el commit (ej. `agregar`, `corregir`, `actualizar`), sin punto final.
5. **Longitud máxima:** Toda la primera línea (`tipo(zona): mensaje`) no debe superar los **100 caracteres**.

---

## 2. Tipos permitidos y cuándo usarlos

| Tipo | Cuándo se usa | Ejemplo |
| :--- | :--- | :--- |
| **`feat`** | Nueva funcionalidad o característica para el usuario o sistema. | `feat(auth): agregar inicio de sesion con correo` |
| **`fix`** | Corrección de un error o falla (bug). | `fix(rls): corregir permiso de lectura en publicaciones` |
| **`docs`** | Cambios exclusivamente en documentación (`.md`, comentarios de guía). | `docs(readme): actualizar pasos de instalacion` |
| **`style`** | Cambios de formato que no alteran la lógica (espacios, indentación, comas). | `style(css): ajustar espaciado en tarjetas` |
| **`refactor`** | Mejora o reestructuración de código sin cambiar su comportamiento ni corregir bugs. | `refactor(api): extraer validacion de token a helper` |
| **`perf`** | Cambios enfocados en mejorar el rendimiento o velocidad. | `perf(db): agregar indice compuesto en tabla publicacion` |
| **`test`** | Creación o corrección de pruebas automatizadas. | `test(auth): verificar rechazo de credenciales invalidas` |
| **`build`** | Cambios en herramientas de compilación o dependencias (`package.json`, Dockerfile). | `build(deps): actualizar version de supabase-js` |
| **`ci`** | Cambios en flujos de integración continua (`.github/workflows/`). | `ci(main): agregar chequeo de tipos antes del build` |
| **`chore`** | Tareas de mantenimiento, configuración, semillas o limpieza de archivos. | `chore(seed): poblar datos iniciales de prueba` |
| **`revert`** | Revierte un commit anterior. | `revert(auth): deshacer cambio temporal en login` |

---

## 3. Commits con descripción extendida (cuerpo)

Si necesitas explicar más detalles o el porqué del cambio, deja **una línea en blanco** después del encabezado:

```text
feat(supabase): crear esquema inicial de base de datos

- Agrega tablas principales y relaciones intermedias en PostgreSQL.
- Activa politicas RLS para lectura publica y escritura autenticada.
- Configura el bucket multimedia en Storage.
```

---

## 4. Buenas prácticas: Commits atómicos

Un **commit atómico** agrupa **un único cambio lógico completo** (por ejemplo, una función, una migración o un documento), en lugar de mezclar muchas cosas distintas en un solo commit gigante.

* **Bien (atómico):**
    1. `feat(functions): implementar endpoint crear-usuario`
    2. `docs(functions): documentar uso de endpoint crear-usuario`
* **Evitar:**
    * `feat(todo): avance del dia con cambios en bd, funciones, estilos y readme`

---

## 5. Errores comunes que Commitlint rechaza

| Ejemplo incorrecto | Motivo del rechazo | Cómo corregirlo |
| :--- | :--- | :--- |
| `feat: agregar boton` | Falta la `(zona)` obligatoria. | `feat(ui): agregar boton de guardar` |
| `feat(BaseDatos): crear tabla` | La zona tiene mayúsculas (debe ser `kebab-case`). | `feat(base-datos): crear tabla` |
| `feat(base datos): crear tabla` | La zona tiene espacios (usar guion `-`). | `feat(base-datos): crear tabla` |
| `update(db): cambiar columna` | `update` no es un tipo válido. | `fix(db): cambiar tipo de columna` |
| `Agregando cosas nuevas` | No sigue el formato `tipo(zona): mensaje`. | `feat(modulo): agregar nueva vista` |

---

## 6. Flujo básico en Git

```bash
# 1. Ver qué archivos se modificaron o crearon
git status

# 2. Agregar solo los archivos correspondientes a este commit
git add ruta/del/archivo

# 3. Hacer el commit
git commit -m "tipo(zona): mensaje breve"

# 4. Subir los cambios a tu rama remota
git push origin nombre-de-tu-rama
```

### Comandos útiles rápidos
* **Mover o renombrar un archivo:** `git add ruta-nueva ruta-antigua` (Git lo detecta como *rename*).
* **Eliminar un archivo ya guardado en Git:** `git rm ruta/archivo` y luego `git commit -m "chore(repo): eliminar archivo innecesario"`.
* **Quitar un archivo del área de preparación (`git add`) sin perder cambios:** `git restore --staged ruta/archivo`.
