#!/usr/bin/env bash
# Instalación local de Limitless en la PC del gimnasio (Linux con Docker).
#
# - Genera un .env con contraseñas y secreto JWT aleatorios (nunca los imprime
#   salvo el código de invitación de profesor, que hace falta para crear la
#   primera cuenta de profesor).
# - Levanta todo el stack con Docker Compose (MySQL + persona + rutina + gateway
#   + frontend).
# - No pisa un .env existente: así no se pierden secretos ni el acceso a la
#   base ya inicializada.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"
cd "$REPO_ROOT"

echo "== Limitless · instalación local =="
echo "Repositorio: $REPO_ROOT"

# --- Comprobaciones previas -------------------------------------------------
if ! command -v docker >/dev/null 2>&1; then
    echo "ERROR: Docker no está instalado. Ver deploy/local/README.md (sección Requisitos)." >&2
    exit 1
fi

if ! docker compose version >/dev/null 2>&1; then
    echo "ERROR: falta el plugin 'docker compose' (Docker Compose v2)." >&2
    exit 1
fi

if ! docker info >/dev/null 2>&1; then
    echo "ERROR: el daemon de Docker no está corriendo o tu usuario no tiene permisos." >&2
    echo "Probá: sudo systemctl start docker  (y agregá tu usuario al grupo docker)." >&2
    exit 1
fi

if ! command -v openssl >/dev/null 2>&1; then
    echo "ERROR: se necesita openssl para generar secretos (instalá openssl)." >&2
    exit 1
fi

leer_env() {
    local key="$1" val
    val="$(grep -E "^${key}=" .env | tail -n1 | cut -d= -f2- || true)"
    val="${val%\"}"
    val="${val#\"}"
    printf '%s' "$val"
}

detectar_ip_lan() {
    local ip=""
    if command -v ip >/dev/null 2>&1; then
        ip="$(ip route get 1.1.1.1 2>/dev/null | awk '{for (i=1;i<=NF;i++) if ($i=="src") {print $(i+1); exit}}' || true)"
    fi
    if [[ -z "$ip" ]] && command -v hostname >/dev/null 2>&1; then
        ip="$(hostname -I 2>/dev/null | awk '{print $1}' || true)"
    fi
    if [[ -z "$ip" ]]; then
        ip="127.0.0.1"
    fi
    printf '%s' "$ip"
}

# --- Archivo .env -----------------------------------------------------------
if [[ -f .env ]]; then
    echo "Se encontró un .env existente: no se modifica."
else
    LAN_IP="$(detectar_ip_lan)"
    MYSQL_ROOT_PASSWORD_GEN="$(openssl rand -hex 24)"
    DB_PASSWORD_GEN="$(openssl rand -hex 24)"
    JWT_SECRET_GEN="$(openssl rand -hex 48)"
    if [[ -n "${TRAINER_INVITE_CODE:-}" ]]; then
        INVITE_CODE_GEN="$TRAINER_INVITE_CODE"
    else
        INVITE_CODE_GEN="$(openssl rand -hex 6)"
    fi

    cat > .env <<EOF
# Generado por deploy/local/install.sh el $(date -Iseconds).
# NO subir este archivo a git ni compartirlo: contiene secretos.
# Hacé una copia segura: sin estos valores no se puede recuperar la base.

# --- MySQL (Docker Compose) ---
MYSQL_ROOT_PASSWORD=${MYSQL_ROOT_PASSWORD_GEN}
DB_USERNAME=gim
DB_PASSWORD=${DB_PASSWORD_GEN}

# --- Seguridad ---
JWT_SECRET=${JWT_SECRET_GEN}
JWT_EXPIRATION_MS=3600000
# Código para registrarse como profesor desde /register.
TRAINER_INVITE_CODE=${INVITE_CODE_GEN}

# --- Red / CORS ---
# El navegador llama a /api en el mismo origen (Nginx del frontend reenvía al
# gateway). No usar http://localhost:9000: en la LAN cada equipo apuntaría a sí mismo.
VITE_API_URL=/api
FRONTEND_ORIGIN=http://localhost:8088,http://127.0.0.1:8088,http://${LAN_IP}:8088
RATE_LIMIT_PER_MINUTE=300
RATE_LIMIT_AUTH_PER_MINUTE=10

# --- Puertos publicados ---
# Solo el frontend queda accesible desde la red local. El gateway queda en
# loopback del host y MySQL no se publica.
FRONTEND_PORT=8088
GATEWAY_PORT=9000
GATEWAY_BIND=127.0.0.1

# --- Logs ---
JPA_SHOW_SQL=false
EOF
    chmod 600 .env
    echo "Se creó .env con secretos aleatorios (permisos 600)."
fi

FRONTEND_PORT="$(leer_env FRONTEND_PORT)"
FRONTEND_PORT="${FRONTEND_PORT:-8088}"
INVITE_CODE="$(leer_env TRAINER_INVITE_CODE)"
LAN_IP="$(detectar_ip_lan)"

VITE_URL="$(leer_env VITE_API_URL)"
if [[ "$VITE_URL" == http://localhost* || "$VITE_URL" == http://127.0.0.1* ]]; then
    echo "AVISO: VITE_API_URL=$VITE_URL en .env apunta a localhost."
    echo "       Para usar desde otros equipos de la LAN debe ser VITE_API_URL=/api."
    echo "       Corregilo y reconstruí el frontend: docker compose up -d --build frontend"
fi

# --- Levantar el stack ------------------------------------------------------
echo
echo "Levantando servicios (la primera vez compila las imágenes y puede tardar varios minutos)..."
docker compose up -d --build

# --- Esperar a que responda el frontend ------------------------------------
echo
echo "Esperando a que el frontend responda en el puerto ${FRONTEND_PORT}..."
listo=0
for _ in $(seq 1 80); do
    if command -v curl >/dev/null 2>&1; then
        if curl -fsS -o /dev/null "http://localhost:${FRONTEND_PORT}/" 2>/dev/null; then
            listo=1
            break
        fi
    else
        sleep 5
        listo=1
        break
    fi
    sleep 3
done

if [[ "$listo" != "1" ]]; then
    echo "AVISO: el frontend todavía no respondió. Revisá el estado con:"
    echo "  docker compose ps"
    echo "  docker compose logs --tail=100 frontend gateway persona rutina mysql"
    exit 1
fi

echo
echo "============================================================"
echo " Limitless local está listo"
echo "============================================================"
echo
echo "Acceso desde esta PC:   http://localhost:${FRONTEND_PORT}"
if [[ "$LAN_IP" != "127.0.0.1" ]]; then
    echo "Acceso desde la LAN:    http://${LAN_IP}:${FRONTEND_PORT}"
fi
echo
echo "1) Crear la cuenta de profesor:"
echo "   Abrí /register y usá el código de invitación:"
echo "   ${INVITE_CODE:-[vacío: ver README para promover por SQL]}"
echo "   (También queda guardado en .env como TRAINER_INVITE_CODE.)"
echo
echo "2) Después iniciá sesión como profesor y creá tus alumnos desde Alumnos."
echo
echo "Comandos útiles:"
echo "   docker compose ps"
echo "   docker compose logs -f"
echo "   bash deploy/local/backup.sh"
echo "   bash deploy/local/update.sh"
echo
echo "Guía completa: deploy/local/README.md"
