# Guía de pruebas con Docker

Esta guía explica cómo construir, levantar y verificar la API de `super-goggles` usando Docker y Docker Compose de forma local.

---

## 1. Requisito previo: archivo `compras.csv`

`docker-compose.yml` monta `./compras.csv` dentro del contenedor en `/app/data/compras.csv`.  
Asegúrate de tener un archivo `compras.csv` en la raíz del proyecto antes de levantar los contenedores (si no existe, Docker creará una carpeta vacía con ese nombre y la lectura fallará).

Ejemplo de `compras.csv`:

```csv
id,producto,monto,unidad,fecha
1,Notebook,25.5,UF,2026-09-01
2,Monitor,300,USD,2026-09-02
3,Escritorio,8.0,UF,2026-09-04
```

---

## 2. Opción A: Levantar con Docker Compose

Desde la raíz del proyecto:

```powershell
docker compose up --build
```

Para ejecutarlo en segundo plano, ver logs y detenerlo:

```powershell
docker compose up --build -d
docker compose logs -f
docker compose down
```

---

## 3. Opción B: Probar requisitos manualmente con Docker

1. **Construir la imagen sin compilar previamente:**

   ```powershell
   docker build -t super-goggles:local .
   ```

2. **Verificar que la imagen pese menos de 250 MB:**

   ```powershell
   docker images super-goggles:local
   ```

3. **Verificar que `compras.csv` no quedó dentro de la imagen** (debe mostrar `/app/data` vacío):

   ```powershell
   docker run --rm --entrypoint sh super-goggles:local -c "ls -la /app/data"
   ```

4. **Ejecutar el contenedor montando `compras.csv`:**

   ```powershell
   docker run --rm -p 3001:3001 -v "${PWD}/compras.csv:/app/data/compras.csv:ro" --name compras-api super-goggles:local
   ```

   Para probar un puerto configurable distinto mediante `APP_PORT` (por ejemplo `8080`):

   ```powershell
   docker run --rm -p 8080:8080 -e APP_PORT=8080 -v "${PWD}/compras.csv:/app/data/compras.csv:ro" --name compras-api super-goggles:local
   ```

5. **Verificar usuario no-root y variables de entorno** (en otra terminal mientras el contenedor está corriendo):

   ```powershell
   docker exec compras-api id
   docker exec compras-api env
   ```

   - `id` debe mostrar `appuser` (no `root`).
   - `env` debe incluir `APP_ENV=production`, `APP_PORT=3001` y `CSV_PATH=/app/data/compras.csv`.

---

## 4. Probar los endpoints de la API

Con el contenedor corriendo en el puerto `3001`, ejecuta en otra terminal:

### Casos exitosos (`200 OK`)

```powershell
curl.exe -i http://localhost:3001/compras/uf
curl.exe -i http://localhost:3001/compras/dolar
curl.exe -i http://localhost:3001/compras/detalle/1
```

### Casos de error (`400 Bad Request` y `404 Not Found`)

```powershell
curl.exe -i http://localhost:3001/compras/euro
curl.exe -i http://localhost:3001/compras/detalle/999
```

---

## 5. Cambiar el CSV sin reconstruir la imagen

1. Edita `compras.csv` en la raíz del proyecto.
2. Vuelve a consultar cualquiera de los endpoints (`GET /compras/uf`, `GET /compras/dolar` o `GET /compras/detalle/{id}`): los cambios se reflejan de inmediato sin reconstruir la imagen ni reiniciar el contenedor.
