# Reutilización de Pipeline, Dockerfile y Docker Compose para Java + Spring Boot

Los tres archivos del proyecto (`pipeline.yml`, `Dockerfile` y `docker-compose.yml`) ya siguen buenas prácticas para **Java + Spring Boot**. Si los llevas a otro proyecto Spring Boot, esta guía muestra exactamente **qué se mantiene igual, qué cambia y en qué casos usar cada variante**.

---

## 1. Resumen: qué cambia entre proyectos Spring Boot

| Archivo | Qué suele mantenerse igual | Qué puede cambiar en otro proyecto Spring Boot |
| :--- | :--- | :--- |
| **[pipeline.yml](file:///c:/Users/hayat/IdeaProjects/super-goggles/.github/workflows/pipeline.yml)** | Flujo `test -> build -> publish`, `GITHUB_TOKEN`, tags `latest` + SHA corto | Versión de Java (`17`, `21`, `25`), Maven (`./mvnw`) vs Gradle (`./gradlew`), `services:` de BD para tests de integración, o registro destino (GHCR / Docker Hub / AWS ECR) |
| **[Dockerfile](file:///c:/Users/hayat/IdeaProjects/super-goggles/Dockerfile)** | Multi-stage (`builder` JDK + `runtime` JRE Alpine), usuario no-root (`appuser`), `ENTRYPOINT` con `exec java -jar` | Versión de Java, compilar con `./mvnw` vs `mvn` vs Gradle, `EXPOSE` / puerto (`8080` vs `3001`), `SPRING_PROFILES_ACTIVE`, `JAVA_OPTS` (memoria) y si necesita o no carpetas externas como `/app/data` |
| **[docker-compose.yml](file:///c:/Users/hayat/IdeaProjects/super-goggles/docker-compose.yml)** | Levantar la API con `docker compose up --build` | Servicios extra (PostgreSQL, MySQL, Redis, RabbitMQ/Kafka), archivo `.env`, `SPRING_DATASOURCE_*`, volúmenes de BD y `depends_on` con `healthcheck` |

---

## 2. Qué puede cambiar en `pipeline.yml` (Spring Boot)

1. **Versión de Java y herramienta de build:**
   - Si el proyecto usa Java 17 y Gradle en lugar de Maven 21:
     ```yaml
     - uses: actions/setup-java@v4
       with:
         java-version: "17"
         distribution: "temurin"
         cache: "gradle" # o "maven"

     - run: |
         chmod +x gradlew
         ./gradlew test
     ```
2. **Tests de integración con base de datos en CI:**
   - Si tus tests usan PostgreSQL real (sin H2 ni Testcontainers), puedes agregar un servicio temporal dentro del job `test`:
     ```yaml
     test:
       runs-on: ubuntu-latest
       services:
         postgres:
           image: postgres:16-alpine
           env:
             POSTGRES_DB: testdb
             POSTGRES_USER: app
             POSTGRES_PASSWORD: secret
           ports:
             - 5432:5432
           options: >-
             --health-cmd pg_isready
             --health-interval 10s
             --health-timeout 5s
             --health-retries 5
     ```
   - Si usas **H2** en memoria o **Testcontainers**, no necesitas `services:` (GitHub `ubuntu-latest` ya trae Docker para Testcontainers).
3. **Proyecto multimódulo o perfiles en test:**
   - A veces cambia el comando Maven a `./mvnw test -Dspring.profiles.active=test` o `./mvnw -B verify` (si tienes pruebas `*IT.java` con Failsafe).

---

## 3. Qué puede cambiar en `Dockerfile` (Spring Boot)

1. **Usar `./mvnw` en vez de `mvn` fijo (ej. `maven:3.9.9`):**
   - Útil si quieres que Docker compile exactamente con la versión definida en `.mvn/wrapper/maven-wrapper.properties`:
     ```dockerfile
     FROM eclipse-temurin:21-jdk-alpine AS builder
     WORKDIR /build
     COPY .mvn/ .mvn
     COPY mvnw pom.xml ./
     RUN chmod +x mvnw && ./mvnw -B dependency:go-offline
     COPY src ./src
     RUN ./mvnw -B package -DskipTests
     ```
2. **Si el proyecto usa Gradle en vez de Maven:**
   - Cambia la etapa 1 por `gradle:8-jdk21-alpine` (o `./gradlew bootJar -x test`) y copia `/build/build/libs/*.jar`.
3. **Puerto, perfil de Spring y memoria JVM:**
   - La mayoría de apps Spring Boot usan el puerto `8080` por defecto (en este proyecto es `3001` por `APP_PORT`).
   - En producción suele agregarse `JAVA_OPTS` para controlar memoria en contenedores y `SPRING_PROFILES_ACTIVE`:
     ```dockerfile
     ENV SPRING_PROFILES_ACTIVE=prod
     ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0"
     EXPOSE 8080
     ENTRYPOINT ["sh", "-c", "exec java ${JAVA_OPTS} -Dserver.port=${SERVER_PORT:-8080} -jar /app/app.jar"]
     ```
4. **Sin archivos externos:**
   - En este proyecto existe `mkdir -p /app/data` y `CSV_PATH` porque lee un CSV montado; en una API Spring Boot conectada a base de datos ese directorio no es necesario.

---

## 4. Qué puede cambiar en `docker-compose.yml` (Spring Boot)

1. **API Spring Boot + PostgreSQL (caso más común en backend):**
   ```yaml
   services:
     db:
       image: postgres:16-alpine
       container_name: spring-postgres
       environment:
         POSTGRES_DB: appdb
         POSTGRES_USER: appuser
         POSTGRES_PASSWORD: ${DB_PASSWORD:-secret}
       ports:
         - "5432:5432"
       volumes:
         # Mantiene los datos de la BD entre reinicios
         - pgdata:/var/lib/postgresql/data
       healthcheck:
         test: ["CMD-SHELL", "pg_isready -U appuser -d appdb"]
         interval: 5s
         timeout: 5s
         retries: 5

     api:
       build: .
       container_name: spring-api
       ports:
         - "8080:8080"
       environment:
         # Spring Boot mapea automáticamente estas variables a application.properties
         SPRING_PROFILES_ACTIVE: prod
         SPRING_DATASOURCE_URL: jdbc:postgresql://db:5432/appdb
         SPRING_DATASOURCE_USERNAME: appuser
         SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD:-secret}
       depends_on:
         db:
           condition: service_healthy
       restart: unless-stopped

   volumes:
     pgdata:
   ```
2. **¿Cuándo usar o no `docker-compose.yml`?**
   - **Úsalo** cuando tu Spring Boot necesite BD/caché/mensajería en local o cuando montes archivos y variables sin escribir comandos largos de `docker run`.
   - **No hace falta** si despliegas la imagen ya publicada en una plataforma administrada (Cloud Run, ECS, Kubernetes), aunque sigue sirviendo para probar todo en local.
