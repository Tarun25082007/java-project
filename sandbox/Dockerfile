# Isolated Judge Sandbox Image (codejudge-sandbox:latest)
FROM eclipse-temurin:21-jdk-jammy

RUN apt-get update && apt-get install -y --no-install-recommends \
    gcc \
    libc6-dev \
    python3 \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /workspace
USER 65534:65534
