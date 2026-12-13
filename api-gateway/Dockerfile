# Imagen del API Gateway.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml .
COPY src src

RUN mvn -B -q -DskipTests package

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN addgroup -S app && adduser -S app -G app
COPY --from=build /workspace/target/api-gateway-0.0.1-SNAPSHOT.jar app.jar

USER app
EXPOSE 9000
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
