# syntax=docker/dockerfile:1

# ---------- BUILD ----------
FROM maven:3.9-eclipse-temurin-21 AS build
ARG SERVICE
WORKDIR /workspace

# Parent POM + every module POM (Maven needs all of them to load the reactor)
COPY pom.xml .
COPY common-events/pom.xml            common-events/
COPY productCommandService/pom.xml    productCommandService/
COPY productQueryService/pom.xml      productQueryService/
COPY inventoryService/pom.xml         inventoryService/
COPY orderService/pom.xml             orderService/
COPY paymentService/pom.xml           paymentService/
COPY notificationService/pom.xml      notificationService/
COPY userService/pom.xml              userService/
COPY authService/pom.xml              authService/
COPY cartService/pom.xml              cartService/

# Sources: only the shared library and the service being built
COPY common-events/src common-events/src
COPY ${SERVICE}/src    ${SERVICE}/src

# -am builds common-events first and resolves it from the reactor
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -pl ${SERVICE} -am -DskipTests package \
    && cp ${SERVICE}/target/*.jar /workspace/app.jar

# ---------- RUNTIME ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 appuser
COPY --from=build --chown=appuser:appuser /workspace/app.jar app.jar
USER appuser
ENTRYPOINT ["java", "-jar", "app.jar"]