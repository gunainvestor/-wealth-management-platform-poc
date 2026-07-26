FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build

# Copy parent pom and build common module
COPY ../pom.xml ./
COPY ../common ./common
COPY ../client-service ./client-service

# Build the project
RUN mvn -f client-service/pom.xml clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copy built jar from builder
COPY --from=builder /build/client-service/target/client-service-*.jar app.jar

# Health check
HEALTHCHECK --interval=10s --timeout=5s --retries=5 CMD wget --quiet --tries=1 --spider http://localhost:8081/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
