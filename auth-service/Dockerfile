# === Build Stage ===
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy pom.xml and preload dependencies
COPY pom.xml .
RUN mvn dependency:go-offline

# Copy all source files
COPY src ./src
COPY .env .env

# Build JAR
RUN mvn clean package -DskipTests

# === Runtime Stage ===
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy the generated JAR and .env
COPY --from=build /app/target/*.jar app.jar
COPY --from=build /app/.env .env

# Expose the correct port
EXPOSE 8081

# Launch the app
ENTRYPOINT ["java", "-jar", "app.jar"]

