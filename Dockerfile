# ==============================================================================
# GUÍA DE REUTILIZACIÓN (Java + Spring Boot):
# El patrón multi-stage (compilar JAR en etapa 1 -> JRE liviano sin root en etapa 2)
# aplica a cualquier Spring Boot; en otro proyecto solo suele cambiar:
#   - Versión de Java en ambas imágenes (17, 21, 25) y herramienta (maven vs gradle, o ./mvnw).
#   - Variables ENV (ej. SPRING_PROFILES_ACTIVE, JAVA_OPTS) y el puerto en EXPOSE.
#   - Carpetas o archivos extra (ej. aquí /app/data para el CSV; en otros no hace falta).
# ==============================================================================
# ==============================================================================
# ETAPA 1: Compilar y empaquetar el JAR con Maven y Java 21
# ==============================================================================
FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder
WORKDIR /build

# Copia primero pom.xml para aprovechar caché de dependencias
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Copia el código fuente y genera el JAR sin repetir tests (ya corrieron en CI)
COPY src ./src
RUN mvn -B package -DskipTests

# ==============================================================================
# ETAPA 2: Imagen final liviana (< 250 MB) sin usuario root
# ==============================================================================
FROM eclipse-temurin:21-jre-alpine AS runtime
LABEL org.opencontainers.image.source="https://github.com/HernandezVicente/super-goggles"

# Crea usuario y grupo sin privilegios de root
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Crea directorio de trabajo y directorio externo para datos/CSV
WORKDIR /app
RUN mkdir -p /app/data && chown -R appuser:appgroup /app

# Variables de entorno solicitadas en el enunciado
ENV APP_ENV=production
ENV APP_PORT=3001
ENV CSV_PATH=/app/data/compras.csv

# Copia únicamente el JAR compilado desde la etapa anterior
COPY --from=builder --chown=appuser:appgroup /build/target/*.jar /app/app.jar

# Cambia al usuario no-root antes de exponer y arrancar
USER appuser

# Expone el puerto por defecto 3001
EXPOSE 3001

# Inicia Spring Boot respetando APP_PORT
ENTRYPOINT ["sh", "-c", "exec java -Dserver.port=${APP_PORT} -jar /app/app.jar"]