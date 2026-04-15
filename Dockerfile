FROM gradle:8.14.4-jdk21 AS builder
WORKDIR /app

COPY . .
RUN gradle :backend:bootJar --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app

RUN apt-get update && apt-get install -y mariadb-client && rm -rf /var/lib/apt/lists/*

COPY --from=builder /app/backend/build/libs/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]