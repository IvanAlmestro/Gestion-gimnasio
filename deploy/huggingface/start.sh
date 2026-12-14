#!/usr/bin/env bash
# Arranca persona, rutina y gateway dentro del mismo contenedor.
# Persona y rutina quedan en puertos internos (H2 en memoria, perfil demo);
# el gateway expone el puerto público que espera Hugging Face (7860).
set -uo pipefail

JAVA_OPTS="${JAVA_OPTS:--Xmx384m -XX:MaxMetaspaceSize=192m}"

# shellcheck disable=SC2086
java $JAVA_OPTS -jar /app/persona.jar \
  --spring.profiles.active=demo \
  --server.port=8080 &

# shellcheck disable=SC2086
java $JAVA_OPTS -jar /app/rutina.jar \
  --spring.profiles.active=demo \
  --server.port=8081 \
  --persona.service.url=http://localhost:8080 &

# El gateway lee estas URLs del entorno.
export PERSONA_SERVICE_URL=http://localhost:8080
export RUTINA_SERVICE_URL=http://localhost:8081

# shellcheck disable=SC2086
exec java $JAVA_OPTS -jar /app/gateway.jar \
  --server.port="${PORT:-7860}"
