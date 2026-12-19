#!/usr/bin/env bash
# Backup de las bases persona y rutina a un archivo .sql.gz comprimido.
#
# Uso:
#   bash deploy/local/backup.sh [carpeta-destino]
#
# Variables opcionales:
#   BACKUP_DIR=/ruta/a/backups    carpeta destino (por defecto ~/limitless-backups)
#   BACKUP_KEEP=30                cuántos backups conservar (los más viejos se borran)
#
# Restaurar: ver deploy/local/README.md (sección Backups).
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

MYSQL_ROOT_PASSWORD="$(leer_env MYSQL_ROOT_PASSWORD)"
if [[ -z "$MYSQL_ROOT_PASSWORD" ]]; then
    echo "ERROR: no se encontró MYSQL_ROOT_PASSWORD en .env" >&2
    exit 1
fi

if ! docker compose ps --services --status running 2>/dev/null | grep -qx "mysql"; then
    echo "ERROR: el contenedor de MySQL no está corriendo. Levantá el stack primero." >&2
    exit 1
fi

DESTINO="${1:-${BACKUP_DIR:-$HOME/limitless-backups}}"
CONSERVAR="${BACKUP_KEEP:-30}"
mkdir -p "$DESTINO"

FECHA="$(date +%Y%m%d-%H%M%S)"
TMP="$DESTINO/.limitless-$FECHA.sql.gz.part"
FINAL="$DESTINO/limitless-$FECHA.sql.gz"

limpiar() {
    rm -f "$TMP"
}
trap limpiar EXIT

# --single-transaction evita bloquear tablas mientras se copian los datos.
docker compose exec -T \
    -e MYSQL_PWD="$MYSQL_ROOT_PASSWORD" \
    mysql sh -c 'mysqldump -uroot --databases persona rutina --single-transaction --routines --triggers --events' \
    | gzip -9 > "$TMP"

# Validamos que el .gz esté íntegro antes de darlo por bueno.
gzip -t "$TMP"
mv "$TMP" "$FINAL"
trap - EXIT

echo "Backup guardado: $FINAL ($(du -h "$FINAL" | cut -f1))"

# Rotación: conservar los últimos $CONSERVAR archivos.
if compgen -G "$DESTINO/limitless-*.sql.gz" >/dev/null; then
    ls -1t "$DESTINO"/limitless-*.sql.gz \
        | tail -n +"$((CONSERVAR + 1))" \
        | while IFS= read -r viejo; do
            rm -f -- "$viejo"
            echo "Backup antiguo eliminado: $viejo"
        done
fi
