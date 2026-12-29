# ── Etapa 1: compilar el JAR con Gradle ─────────────────────────
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Primero el wrapper y la configuración, para aprovechar la caché
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
RUN chmod +x gradlew && ./gradlew --no-daemon dependencies > /dev/null

# Luego el código
COPY src ./src
RUN ./gradlew --no-daemon bootJar -x test \
 && cp "$(ls build/libs/*.jar | grep -v plain | head -1)" /app/app.jar

# ── Etapa 2: imagen liviana solo con el JRE ─────────────────────
FROM eclipse-temurin:21-jre
WORKDIR /app

# Usuario sin privilegios
RUN useradd --system --create-home appuser \
 && mkdir -p /app/uploads && chown -R appuser /app
USER appuser

COPY --from=build /app/app.jar app.jar

# Render y otros servicios pasan el puerto en PORT (server.port=${PORT:8080})
ENV SPRING_PROFILES_ACTIVE=prod \
    UPLOAD_DIR=/app/uploads \
    JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC -Xss512k"
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
