# Build Stage
FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests

# Runtime Stage  
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy WAR file
COPY --from=build /app/target/*.war app.war

# Expose port
EXPOSE 8080

# Run with war
ENTRYPOINT ["java", "-jar", "app.war"]