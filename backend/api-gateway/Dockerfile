FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /build

COPY ../pom.xml ./
COPY ../common ./common
COPY ../api-gateway ./api-gateway

RUN mvn -f api-gateway/pom.xml clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

COPY --from=builder /build/api-gateway/target/api-gateway-*.jar app.jar

HEALTHCHECK --interval=10s --timeout=5s --retries=5 CMD wget --quiet --tries=1 --spider http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "app.jar"]
