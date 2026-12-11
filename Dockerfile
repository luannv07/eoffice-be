FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre

# curl is used only by the HEALTHCHECK below. The runtime process runs as a
# dedicated non-root user; /app (including the default ./uploads storage and
# PKI keystore directories under it) is owned by that user so the application
# can create files at startup without running as root. The unused `pebble`
# supervisor binary shipped in the base image is removed (not our entrypoint,
# and its bundled Go stdlib was flagged by Trivy).
RUN apt-get update \
    && apt-get upgrade -y \
    && apt-get install -y --no-install-recommends curl \
    && rm -f /usr/bin/pebble \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system appgroup \
    && useradd --system --gid appgroup --home-dir /app --shell /usr/sbin/nologin appuser \
    && mkdir -p /app/uploads

WORKDIR /app

COPY --from=build --chown=appuser:appgroup /app/target/*.jar app.jar
RUN chown -R appuser:appgroup /app

USER appuser

EXPOSE 8080

# Actuator health endpoint. The staging profile mounts the API under the
# /api/v1 context path, the default/prod profiles serve it at the root, so
# probe both locations on the effective port (${PORT} on Heroku, else 8080).
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD curl -fsS "http://127.0.0.1:${PORT:-8080}/actuator/health" \
        || curl -fsS "http://127.0.0.1:${PORT:-8080}/api/v1/actuator/health" \
        || exit 1

ENTRYPOINT ["java", "-Xmx300m", "-jar", "app.jar"]
