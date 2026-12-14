# Backend completo de Limitless en un solo servicio para Render free (512 MB).
#
# Build desde la raíz del repo:
#   docker build -f deploy/render/Dockerfile -t limitless-render .
#
# nginx expone el puerto público y reparte /personas a persona y el resto a
# rutina, así el frontend sigue usando una sola URL y no hace falta CORS en los
# microservicios.
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /src

COPY pom.xml ./
COPY microservicio-persona/pom.xml microservicio-persona/
COPY microservicio-rutina/pom.xml microservicio-rutina/

RUN mvn -B -q -pl microservicio-persona,microservicio-rutina -DskipTests dependency:go-offline || true

COPY microservicio-persona/src microservicio-persona/src
COPY microservicio-rutina/src microservicio-rutina/src

RUN mvn -B -q -pl microservicio-persona,microservicio-rutina -DskipTests package

FROM eclipse-temurin:17-jre-alpine

RUN apk add --no-cache nginx

WORKDIR /app

COPY --from=build /src/microservicio-persona/target/microservicio-persona-0.0.1-SNAPSHOT.jar /app/persona.jar
COPY --from=build /src/microservicio-rutina/target/microservicio-rutina-0.0.1-SNAPSHOT.jar /app/rutina.jar
COPY deploy/render/start.sh deploy/render/nginx.conf.template /app/

RUN chmod +x /app/start.sh

ENV PORT=10000
EXPOSE 10000

CMD ["/app/start.sh"]
