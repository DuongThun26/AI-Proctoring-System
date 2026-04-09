# Multi-stage build for smaller runtime image
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests clean package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /app/target/analytics-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 5003
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
