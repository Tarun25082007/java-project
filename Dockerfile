# Multi-stage Dockerfile for CodeJudge Backend + Sandbox Toolchains
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY backend/pom.xml ./pom.xml
RUN mvn -B dependency:go-offline
COPY backend/src ./src
RUN mvn -B package -DskipTests

FROM eclipse-temurin:21-jdk-jammy
RUN apt-get update && apt-get install -y --no-install-recommends \
    gcc \
    libc6-dev \
    python3 \
    docker.io \
    && rm -rf /var/lib/apt/lists/*

RUN groupadd -r appuser && useradd -r -g appuser -m appuser \
    && mkdir -p /tmp/codejudge-work && chmod 1777 /tmp/codejudge-work

WORKDIR /app
COPY --from=build /app/target/codejudge-backend-0.0.1-SNAPSHOT.jar app.jar
RUN chown root:appuser /app/app.jar && chmod 0440 /app/app.jar

USER appuser

EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=5s --start-period=25s --retries=5 \
  CMD python3 -c "import urllib.request; urllib.request.urlopen('http://localhost:8080/actuator/health')" || exit 1
ENTRYPOINT ["java", "-Djava.io.tmpdir=/tmp/codejudge-work", "-XX:MaxRAMPercentage=75.0", "-XX:InitialRAMPercentage=50.0", "-Djava.security.egd=file:/dev/./urandom", "-jar", "/app/app.jar"]
