#!/bin/sh
# Arranca persona (8080), rutina (8081) y nginx en el puerto público.
# Pensado para los 512 MB del plan free de Render: los JVM van con heap chico
# y compilador C1 (arrancan más rápido y ocupan menos).
set -u

PORT="${PORT:-10000}"
JAVA_OPTS="${JAVA_OPTS:--Xms24m -Xmx128m -XX:MaxMetaspaceSize=96m -XX:ReservedCodeCacheSize=32m -XX:MaxDirectMemorySize=24m -Xss512k -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -Xshare:auto}"

# shellcheck disable=SC2086
java $JAVA_OPTS -jar /app/persona.jar \
  --spring.profiles.active=demo \
  --server.port=8080 &

# shellcheck disable=SC2086
java $JAVA_OPTS -jar /app/rutina.jar \
  --spring.profiles.active=demo \
  --server.port=8081 \
  --persona.service.url=http://127.0.0.1:8080 &

sed "s/__PORT__/${PORT}/" /app/nginx.conf.template > /tmp/nginx.conf

exec nginx -c /tmp/nginx.conf -g 'daemon off;'
