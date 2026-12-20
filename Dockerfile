FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src/ src/
RUN mvn -B -ntp clean verify

FROM eclipse-temurin:17-jre AS runtime
WORKDIR /app
COPY --from=build /workspace/target/reading-time-calculator.jar app.jar
USER 10001:10001
# UPDATED: run the API by default. Override CMD with --demo for the CLI.
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
CMD ["--server"]
