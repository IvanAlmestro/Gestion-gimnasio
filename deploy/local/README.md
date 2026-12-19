# Limitless Local — instalación en la PC del gimnasio

Guía para instalar Limitless en una PC o mini PC del gimnasio y usarlo desde
celulares y computadoras conectados al WiFi. Los datos viven en MySQL dentro
de Docker, con backups, y no hace falta pagar hosting.

```text
PC del gimnasio (Linux + Docker)
├── frontend (Nginx, puerto 8088)  ← entra el navegador por la red local
├── api-gateway (solo localhost)
├── microservicio-persona
├── microservicio-rutina
└── mysql (volumen persistente, no expuesto a la red)
```

## 1. Requisitos

- **Equipo**: PC de escritorio, mini PC o notebook con Linux (recomendado
  Ubuntu Server 22.04/24.04 o Debian 12), **8 GB de RAM** y SSD. Con 4 GB
  puede andar, pero 8 GB da margen.
- **Software**: Docker Engine + plugin `docker compose` (v2) y `openssl`.
- **Red**: la PC conectada al router del gimnasio (idealmente por cable).
  Conviene reservarle una **IP fija** en el router (DHCP reservation) para que
  la dirección no cambie.
- **Opcional**: UPS o estabilizador, y un pendrive/nube para copiar los backups.

La instalación no necesita internet después de bajar las imágenes Docker y el
primer `npm ci`/Maven del build. Las fuentes de Google sí se piden al navegador;
sin internet la app funciona igual, solo cambia la tipografía.

## 2. Preparar el equipo (una sola vez)

En Ubuntu/Debian:

```bash
# Docker Engine + Compose plugin (en Ubuntu 24.04 suele ser docker-compose-v2;
# en otras versiones puede llamarse docker-compose-plugin o instalar el repo oficial de Docker)
sudo apt update
sudo apt install -y docker.io docker-compose-v2 git curl openssl

# Que Docker arranque solo al prender la PC y no se caiga si el usuario cierra sesión
sudo systemctl enable --now docker

# Opcional: permitir usar docker sin sudo
sudo usermod -aG docker "$USER"
# Cerrar sesión y volver a entrar para que aplique el grupo
```

Comprobar que Docker funciona:

```bash
docker --version
docker compose version
docker info >/dev/null && echo "Docker OK"
```

### IP fija en el router

Entrá a la configuración del router y reservá la MAC de la PC a una IP fija,
por ejemplo `192.168.1.50`. Anotá esa IP: la vas a usar para entrar desde los
celulares. También podés fijarla en el sistema operativo, pero la reserva del
router evita conflictos.

## 3. Instalar Limitless

```bash
git clone <url-del-repo> limitless
cd limitless
bash deploy/local/install.sh
```

El script:

1. Verifica Docker, Compose y openssl.
2. Genera un `.env` con contraseñas de MySQL, secreto JWT y código de invitación
   de profesor **aleatorios**, con permisos `600`. Si ya existe `.env`, no lo
   pisa.
3. Construye las imágenes y levanta MySQL, persona, rutina, gateway y frontend.
4. Espera a que el frontend responda y muestra las URLs y el código de
   invitación.

Al terminar vas a ver algo como:

```text
Acceso desde esta PC:   http://localhost:8088
Acceso desde la LAN:    http://192.168.1.50:8088
Código de invitación de profesor: 3f9a1c7b2e4d
```

### Crear el primer profesor

1. Abrí `http://192.168.1.50:8088/register` (o desde la misma PC
   `http://localhost:8088/register`).
2. Completá tus datos y en **Código de profesor (opcional)** pegá el código que
   mostró el script (también está en `.env` como `TRAINER_INVITE_CODE`).
3. Al registrarte, la cuenta queda con rol **TRAINER** y al iniciar sesión vas
   directo a **Alumnos**.

> El código de invitación se puede cambiar editando `TRAINER_INVITE_CODE` en
> `.env` y reiniciando: `docker compose up -d --force-recreate persona`.
> Si lo dejás vacío, nadie puede registrarse como profesor desde la web.

Alternativa por SQL (si preferís no usar código de invitación):

```bash
# Reemplazá TU_PASSWORD_ROOT por el valor de MYSQL_ROOT_PASSWORD en .env
docker compose exec -T mysql sh -c \
  'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" persona -e "UPDATE personas SET rol = '\''TRAINER'\'' WHERE email = '\''profe@ejemplo.com'\'';"'
```

El profesor debe cerrar sesión y volver a entrar para recibir un token nuevo
con el rol.

### Flujo de uso

1. El profesor entra a **Alumnos** → **+ Nuevo alumno**, carga nombre, email y
   una contraseña temporal.
2. Entra al alumno → **+ Asignar rutina**, arma los días y ejercicios en el
   mismo modal de siempre. Puede activar (🔥), editar datos y revisar peso,
   entrenamientos y racha del alumno.
3. El alumno inicia sesión con el email y la contraseña que le dio el profesor,
   ve su rutina activa en el dashboard y entrena desde su cuenta.
4. Un alumno pertenece a un solo profesor. El profesor solo ve y gestiona sus
   propios alumnos; no puede cambiar contraseñas ni borrar cuentas de alumnos.

## 4. Acceso desde la red local

- Cualquier celular o PC conectada al mismo WiFi entra a
  `http://<IP-de-la-PC>:8088`.
- El gateway (puerto 9000) queda escuchando solo en `127.0.0.1` del host, y
  MySQL no se publica. **No abras** los puertos 3306/9000 en el firewall.
- En el firewall de la PC, si está activo, permití el puerto `8088/tcp` solo
  para la red local. Ejemplo con UFW:

  ```bash
  sudo ufw allow from 192.168.1.0/24 to any port 8088 proto tcp
  sudo ufw enable
  ```

- En el celular podés agregar la página a la pantalla de inicio; funciona como
  una app web.

## 5. Operación diaria

El stack usa `restart: unless-stopped`: si la PC se reinicia (por ejemplo
después de un corte de luz), Docker levanta los contenedores solo. A verificarse
que `docker` esté habilitado en el arranque (`sudo systemctl enable docker`).

```bash
cd /ruta/a/limitless

# Estado de los contenedores
docker compose ps

# Logs en vivo (Ctrl+C para salir)
docker compose logs -f

# Logs de un servicio puntual
docker compose logs -f gateway

# Apagar todo (los datos de MySQL se conservan)
docker compose stop

# Volver a encender
docker compose up -d

# NO usar "docker compose down -v" en producción: borra el volumen de MySQL
```

### Actualizar a una versión nueva

```bash
bash deploy/local/update.sh
```

El script hace un **backup automático**, ejecuta `git pull --ff-only`,
reconstruye las imágenes y reinicia todo. Si el backup falla, aborta antes de
tocar nada. Para saltear el backup (no recomendado): `SKIP_BACKUP=1 bash
deploy/local/update.sh`.

## 6. Backups y restauración

### Backup manual

```bash
bash deploy/local/backup.sh
# o elegir otra carpeta:
bash deploy/local/backup.sh /mnt/pendrive/limitless-backups
```

Guarda un archivo comprimido con ambas bases (`persona` y `rutina`) en
`~/limitless-backups/` por defecto. Conserva los últimos 30 archivos
(configurable con `BACKUP_KEEP=60`). El script verifica la integridad del
`.gz` antes de darlo por bueno.

### Backup automático diario (cron)

```bash
crontab -e
```

Agregá una línea (ajustá la ruta del repo y el usuario):

```cron
0 3 * * * cd /home/gimnasio/limitless && /bin/bash deploy/local/backup.sh >> /home/gimnasio/limitless-backup.log 2>&1
```

Además, copiá periódicamente la carpeta de backups a un pendrive o a una nube.
**Guardá también una copia segura del archivo `.env`**: contiene la contraseña
de MySQL y el secreto JWT; sin eso no se puede restaurar el acceso cómodamente.

### Restaurar un backup

```bash
cd /ruta/a/limitless
set -a; source .env; set +a

# 1. Frenar los servicios que usan la base (dejando MySQL arriba)
docker compose stop persona rutina gateway frontend

# 2. Restaurar el dump descomprimido (los CREATE DATABASE/USE vienen dentro)
gunzip -c ~/limitless-backups/limitless-20260101-030000.sql.gz | \
  docker compose exec -T -e MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql sh -c 'mysql -uroot'

# 3. Volver a levantar todo
docker compose start persona rutina gateway frontend
docker compose ps
```

Hacelo con el sitio sin uso y probá primero la restauración en una carpeta
temporal si podés. El backup incluye las instrucciones de creación de las bases
`persona` y `rutina`.

Si además se perdió `.env` o el volumen de MySQL, recreá el `.env` y levantá el
stack; el dump incluye la creación de las bases y las tablas. Los usuarios de
MySQL se crean en el primer arranque del contenedor con las variables de `.env`.

## 7. Acceso desde fuera del gimnasio (opcional)

Si el profesor o los alumnos quieren entrar desde sus casas, **no hace falta
abrir puertos en el router**. Opciones sencillas y gratuitas:

- **Cloudflare Tunnel**: instalá `cloudflared` en la PC y apuntá el túnel a
  `http://localhost:8088`. Te da una URL HTTPS pública sin tocar el router.
- **Tailscale**: instalalo en la PC y en los dispositivos del gimnasio; solo
  esos dispositivos ven la IP privada de Tailscale. Más privado, ideal si solo
  lo usa el profesor.

Recomendaciones si lo exponés a internet:

- Poné un dominio propio y HTTPS (Cloudflare Tunnel ya lo da).
- Agregá el dominio nuevo a `FRONTEND_ORIGIN` en `.env` y reiniciá el gateway.
- Mantené el equipo actualizado y el `.env` con permisos `600`.
- Tené backups fuera del equipo antes de exponerlo.

## 8. Seguridad y mantenimiento

- `.env` tiene permisos `600`; no lo subas a git ni lo compartas.
- El gateway no se publica a la LAN; solo Nginx del frontend.
- MySQL solo es accesible dentro de la red de Docker.
- El código de invitación permite crear profesores; si ya tenés tus profesores
  creados, podés vaciar `TRAINER_INVITE_CODE` y recrear persona para bloquear
  nuevos registros de profesor.
- El frontend guarda el token en el navegador; los tokens vencen en 1 hora.
- No hay recuperación de contraseña por email: si un alumno la olvida, por
  ahora el profesor puede crearle una cuenta nueva o se puede cambiar por SQL.
- Hacé backups periódicos y **probá una restauración** al menos una vez.
- Si la PC se usa también para otras cosas, creá un usuario sin privilegios
  para operar el gimnasio y dejá Docker actualizado.

## 9. Problemas comunes

| Síntoma | Qué revisar |
| --- | --- |
| `docker: permission denied` | `sudo usermod -aG docker $USER`, cerrar sesión y volver a entrar. |
| El puerto 8088 está ocupado | Cambiá `FRONTEND_PORT=8089` en `.env` y `docker compose up -d`. |
| El celular no carga la página | Verificá que esté en el mismo WiFi, la IP de la PC y que el firewall permita 8088. |
| La app no guarda datos tras reiniciar | No uses `docker compose down -v`; el volumen `mysql_data` debe conservarse. |
| `Flyway` falla al arrancar | Revisá los logs de `persona`/`rutina`; no edites tablas a mano y restaurá un backup si hace falta. |
| El login responde error de red | Verificá `VITE_API_URL=/api` en `.env` y reconstruí el frontend: `docker compose up -d --build frontend`. |
| Olvidé el código de profesor | Está en `.env` como `TRAINER_INVITE_CODE` o se puede cambiar por SQL. |
| ¿Cómo veo los logs de un contenedor? | `docker compose logs -f persona` (o `rutina`, `gateway`, `frontend`, `mysql`). |
