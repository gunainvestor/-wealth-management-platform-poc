FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build

COPY pom.xml ./
COPY common ./common
COPY client-service ./client-service
COPY portfolio-service ./portfolio-service
COPY advisor-service ./advisor-service
COPY analytics-service ./analytics-service
COPY backend-monolith ./backend-monolith

RUN mvn -f backend-monolith/pom.xml clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=builder /build/backend-monolith/target/backend-monolith-*.jar app.jar

HEALTHCHECK --interval=10s --timeout=5s --retries=5 CMD wget --quiet --tries=1 --spider http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
