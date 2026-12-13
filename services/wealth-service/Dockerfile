# Stage 1: Build the application
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Runtime image (openjdk:17 is deprecated on Docker Hub; temurin is the maintained equivalent)
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /app/target/wealth-service.jar app.jar
EXPOSE 1616
ENTRYPOINT ["java", "-jar", "app.jar"]
