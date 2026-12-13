# Imagen del microservicio de personas.
# El contexto de build es la raíz del repositorio (necesita el POM padre).
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace

COPY pom.xml .
COPY microservicio-persona/pom.xml microservicio-persona/pom.xml
COPY microservicio-rutina/pom.xml microservicio-rutina/pom.xml
COPY microservicio-persona/src microservicio-persona/src

RUN mvn -B -q -pl microservicio-persona -DskipTests package

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

RUN addgroup -S app && adduser -S app -G app
COPY --from=build /workspace/microservicio-persona/target/microservicio-persona-0.0.1-SNAPSHOT.jar app.jar

USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
