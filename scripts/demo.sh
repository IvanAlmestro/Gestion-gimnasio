#!/usr/bin/env bash
# Demo pública y gratuita: levanta el stack con Docker Compose y lo publica
# con un túnel rápido de Cloudflare (sin cuenta ni tarjeta).
#
# Uso:
#   bash scripts/demo.sh
#
# La URL https://...trycloudflare.com se imprime al final: compartila.
# Ctrl+C cierra el túnel; el stack sigue corriendo (docker compose down para apagarlo).
set -euo pipefail

cd "$(dirname "$0")/.."

FRONTEND_PORT="${FRONTEND_PORT:-8088}"
export FRONTEND_PORT

# Secreto solo para la demo: si no hay .env ni JWT_SECRET, se usa uno fijo.
export JWT_SECRET="${JWT_SECRET:-demo-only-jwt-secret-change-me-0123456789}"

mkdir -p .tools
CLOUDFLARED=".tools/cloudflared"

if [ ! -x "$CLOUDFLARED" ]; then
  case "$(uname -m)" in
    x86_64|amd64) ARCH="amd64" ;;
    aarch64|arm64) ARCH="arm64" ;;
    *) echo "Arquitectura no soportada: $(uname -m)"; exit 1 ;;
  esac
  echo "Descargando cloudflared ($ARCH)..."
  curl -fsSL -o "$CLOUDFLARED" \
    "https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-$ARCH"
  chmod +x "$CLOUDFLARED"
fi

echo "Levantando el stack..."
docker compose up -d --build

echo "Esperando al frontend en http://localhost:$FRONTEND_PORT ..."
for _ in $(seq 1 60); do
  if curl -fsS -o /dev/null "http://localhost:$FRONTEND_PORT"; then break; fi
  sleep 2
done

echo
echo "Abriendo el túnel público. Copiá la URL https://...trycloudflare.com que aparece abajo."
echo
exec "$CLOUDFLARED" tunnel --url "http://localhost:$FRONTEND_PORT" --no-autoupdate
