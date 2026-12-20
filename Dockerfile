# ADDED: Compile the application and run its tests in the build stage.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src/ src/
RUN mvn -B -ntp clean verify

# ADDED: Only the executable JAR is copied into the runtime stage.
FROM eclipse-temurin:17-jre AS runtime
WORKDIR /app
COPY --from=build /workspace/target/reading-time-calculator.jar app.jar
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
