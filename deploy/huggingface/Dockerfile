# Backend completo de Limitless en un solo contenedor para Hugging Face Spaces.
#
# El frontend vive en Vercel y apunta a la URL pública de este Space.
# El Space solo necesita este Dockerfile, start.sh y README.md: el código se
# clona desde GitHub durante el build (mantené main actualizado).
FROM maven:3.9-eclipse-temurin-17 AS build

ARG REPO_URL=https://github.com/IvanAlmestro/Gestion-gimnasio.git
ARG REPO_REF=main

RUN git clone --depth 1 --branch "$REPO_REF" "$REPO_URL" /src
WORKDIR /src

RUN mvn -B -q -pl microservicio-persona,microservicio-rutina -DskipTests package \
    && cd api-gateway && mvn -B -q -DskipTests package

FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /src/microservicio-persona/target/microservicio-persona-0.0.1-SNAPSHOT.jar /app/persona.jar
COPY --from=build /src/microservicio-rutina/target/microservicio-rutina-0.0.1-SNAPSHOT.jar /app/rutina.jar
COPY --from=build /src/api-gateway/target/api-gateway-0.0.1-SNAPSHOT.jar /app/gateway.jar
COPY start.sh /app/start.sh

RUN chmod +x /app/start.sh

ENV PORT=7860
EXPOSE 7860

CMD ["/app/start.sh"]
