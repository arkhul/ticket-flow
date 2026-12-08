# syntax=docker/dockerfile:1

# Build stage: builds the jar inside Docker, so no local JDK or Maven is needed.
FROM eclipse-temurin:21-jdk-noble AS build
WORKDIR /workspace

# Copy only what the build needs (never COPY . .).
COPY --chmod=0755 mvnw ./
COPY .mvn/ .mvn/
COPY pom.xml ./
COPY src/ src/

# The cache keeps the local Maven repository and the Maven distribution the wrapper downloads.
# Tests are skipped here: integration tests need Docker, which is not available inside the build.
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -DskipTests package

# Runtime stage: slim JRE, non-root user.
# The compose healthcheck uses curl, which this Ubuntu-based Temurin image ships (Alpine variants do not).
FROM eclipse-temurin:21-jre-noble
WORKDIR /app

RUN groupadd --system ticketflow && useradd --system --gid ticketflow --no-create-home ticketflow

COPY --from=build /workspace/target/*.jar /app/app.jar

USER ticketflow
EXPOSE 8080
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
ENTRYPOINT ["java","-jar","/app/app.jar"]
