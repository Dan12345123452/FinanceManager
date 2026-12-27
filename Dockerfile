# Stage 1: Build application
FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package

# Stage 2: Run application
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/target/FinanceManager-1.0-SNAPSHOT.jar app.jar

RUN mkdir -p /app/data

VOLUME ["/app/data"]

ENTRYPOINT ["java", "-jar", "app.jar"]
