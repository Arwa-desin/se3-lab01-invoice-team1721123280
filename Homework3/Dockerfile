# Build the Spring Boot application using Java 17 and Maven.
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml ./
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B package

# Run only the packaged application, without Maven or source files.
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
RUN groupadd --system app && useradd --system --gid app app
COPY --from=build --chown=app:app /build/target/books-api.jar /app/books-api.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/books-api.jar"]
