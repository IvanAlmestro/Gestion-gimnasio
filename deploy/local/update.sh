#!/usr/bin/env bash
# Actualiza Limitless local: backup -> git pull -> reconstruir y reiniciar.
#
# Uso:
#   bash deploy/local/update.sh
#
# Variables opcionales:
#   SKIP_BACKUP=1   omitir el backup automático previo (no recomendado)
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"
cd "$REPO_ROOT"

if [[ ! -f .env ]]; then
    echo "ERROR: falta .env. Ejecutá primero: bash deploy/local/install.sh" >&2
    exit 1
fi

leer_env() {
    local key="$1" val
    val="$(grep -E "^${key}=" .env | tail -n1 | cut -d= -f2- || true)"
    val="${val%\"}"
    val="${val#\"}"
    printf '%s' "$val"
}

if [[ "${SKIP_BACKUP:-0}" != "1" ]]; then
    echo "== 1/3 · Backup previo =="
    bash "$SCRIPT_DIR/backup.sh"
fi

echo
echo "== 2/3 · Actualizando código =="
if [[ -d .git ]]; then
    git pull --ff-only
else
    echo "No es un repo git; se omite git pull."
fi

echo
echo "== 3/3 · Reconstruyendo y reiniciando servicios =="
docker compose up -d --build

FRONTEND_PORT="$(leer_env FRONTEND_PORT)"
FRONTEND_PORT="${FRONTEND_PORT:-8088}"

if command -v curl >/dev/null 2>&1; then
    echo "Esperando a que el frontend responda..."
    for _ in $(seq 1 60); do
        if curl -fsS -o /dev/null "http://localhost:${FRONTEND_PORT}/" 2>/dev/null; then
            break
        fi
        sleep 3
    done
fi

echo
docker compose ps
echo
echo "Actualización terminada. Ver logs: docker compose logs -f"
