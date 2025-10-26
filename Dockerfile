# Step 14: Multi-stage Dockerfile for product-service
# Builder stage: use project Maven Wrapper for consistent versioning
FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /workspace

# Leverage build cache: first copy mvn wrapper + pom and pre-fetch deps
COPY .mvn/ .mvn/
COPY mvnw mvnw
COPY pom.xml .
RUN chmod +x mvnw && ./mvnw -q -DskipTests dependency:go-offline || true

# Copy sources and build the application
COPY src/ src/
RUN ./mvnw -q -DskipTests package && cp target/*.jar /workspace/app.jar

# Runtime stage: slim JRE, non-root user
FROM eclipse-temurin:21-jre

# OCI labels (can be overridden via --build-arg)
ARG SOURCE="https://gitlab.com/e-commerce-group3553939/product-service"
ARG VCS_REF="unknown"
ARG BUILD_DATE="unknown"
LABEL org.opencontainers.image.title="product-service" \
      org.opencontainers.image.source="$SOURCE" \
      org.opencontainers.image.revision="$VCS_REF" \
      org.opencontainers.image.created="$BUILD_DATE"

# Create non-root user
RUN addgroup --system spring && adduser --system --ingroup spring spring
USER spring:spring

WORKDIR /app
COPY --from=builder /workspace/app.jar /app/app.jar

# JVM defaults (tunable via env)
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0 -XX:+UseG1GC -Djava.security.egd=file:/dev/./urandom"

# Ports: 8080 default, 8081 for local profile in this project
EXPOSE 8080 8081

# Boot app; profile chosen via SPRING_PROFILES_ACTIVE env at runtime
ENTRYPOINT ["java","-jar","/app/app.jar"]

