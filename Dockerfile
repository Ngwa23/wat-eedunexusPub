# syntax=docker/dockerfile:1
# =============================================================================
# WAT-EEduNexus — application image (multi-stage, distroless, non-root)
#
#   Stage 1 (build)   Maven + JDK 21 → build the fat jar (deps layer cached)
#   Stage 2 (layers)  explode the Spring Boot layered jar for cacheable copies
#   Stage 3 (runtime) gcr.io/distroless/java21 — no shell, no apt, runs nonroot
# =============================================================================

# ---------- Stage 1: build the application ----------
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# Resolve dependencies first so the (slow) download layer is cached across
# source-only changes.
COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 mvn -B -q dependency:go-offline

COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -q package -DskipTests

# ---------- Stage 2: explode the layered jar into cacheable layers ----------
# Uses the `tools` jarmode (Spring Boot 3.3): `layertools` is deprecated. This
# writes extracted/{dependencies,spring-boot-loader,snapshot-dependencies,application}
# where application/ holds a thin, runnable app.jar.
# (pom.xml pins <finalName>app</finalName> and enables layered jars.)
FROM eclipse-temurin:21-jre-alpine AS layers
WORKDIR /workspace
COPY --from=build /workspace/target/app.jar app.jar
RUN java -Djarmode=tools -jar app.jar extract --layers --destination extracted

# ---------- Stage 3: minimal, non-root runtime ----------
FROM gcr.io/distroless/java21-debian12:nonroot AS runtime
WORKDIR /app

# Ordered least → most likely to change so unchanged layers stay cached.
COPY --from=layers /workspace/extracted/dependencies/ ./
COPY --from=layers /workspace/extracted/spring-boot-loader/ ./
COPY --from=layers /workspace/extracted/snapshot-dependencies/ ./
COPY --from=layers /workspace/extracted/application/ ./

# Keep the JVM heap inside the container memory limit and seed entropy cheaply.
# (docker-compose overrides this with its own value; harmless when it does.)
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom"

# The base image already runs as the "nonroot" user (uid/gid 65532); make it explicit.
USER nonroot
EXPOSE 8080

# distroless has no shell, so a Dockerfile HEALTHCHECK (CMD-SHELL) can't run here —
# wire liveness/readiness probes at the orchestrator level (see k8s/) instead.
# The thin app.jar knows how to find the sibling extracted layers.
ENTRYPOINT ["java", "-jar", "app.jar"]
