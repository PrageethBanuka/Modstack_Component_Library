# syntax=docker/dockerfile:1

## Build stage
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Copy pom and sources
COPY pom.xml .
COPY src ./src

# Build the application (skip tests for faster image build)
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests package

## Runtime stage
FROM eclipse-temurin:17-jre
WORKDIR /app

# Environment variables (override at runtime)
ENV JAVA_OPTS=""

# Copy the built jar
COPY --from=build /app/target/*.jar /app/backend/target/backend-0.0.1-SNAPSHOT.jar
EXPOSE 8080

# Run the application
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/backend/target/backend-0.0.1-SNAPSHOT.jar"]