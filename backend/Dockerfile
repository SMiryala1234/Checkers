# Stage 1: build the jar with Maven (and run the unit tests).
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q package

# Stage 2: only the Java runtime and the jar.
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/checkers.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
