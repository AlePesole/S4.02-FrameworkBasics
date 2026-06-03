# ─────────────────────────────────────────────────────────────────────────────
# STAGE 1 – BUILD
# Uses a full JDK image to compile the project and package it as a .jar
# ─────────────────────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /app

# Copy Maven wrapper and pom.xml first to leverage Docker layer caching:
# if dependencies haven't changed, this layer is reused without re-downloading
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Download all Maven dependencies (offline cache for the build)
RUN ./mvnw dependency:go-offline -B

# Copy the actual source code
COPY src ./src

# Compile, run tests, and package into a .jar
RUN ./mvnw package -B

# ─────────────────────────────────────────────────────────────────────────────
# STAGE 2 – RUNTIME (production image)
# Uses a minimal JRE-only image — no compiler, no build tools, smaller attack surface
# ─────────────────────────────────────────────────────────────────────────────
FROM eclipse-temurin:21-jre-alpine AS runtime

# Create a non-root user for security best practices
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

# Copy ONLY the built .jar from the build stage — nothing else is needed at runtime
COPY --from=build /app/target/*.jar app.jar

# Switch to the non-root user
USER appuser

EXPOSE 9000

# -Djava.security.egd speeds up startup on Linux containers (Tomcat uses SecureRandom)
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
