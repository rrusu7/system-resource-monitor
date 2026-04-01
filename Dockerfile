# Build
FROM maven:3-eclipse-temurin-25 AS build
WORKDIR /app
# Copy pom.xml to download dependencies (cache optimization)
COPY pom.xml .
RUN mvn dependency:go-offline
# Generate Jar
COPY src ./src
RUN mvn clean package -DskipTests

# Run
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]