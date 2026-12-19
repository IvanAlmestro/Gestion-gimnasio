# Limitless

Aplicación de gestión de entrenamiento: registro de usuarios, perfiles con historial de peso, catálogo de ejercicios, rutinas personalizadas y registro de sesiones de entrenamiento con series, peso, repeticiones y RIR.

El frontend (React + Vite) consume únicamente el **API Gateway**; este enruta hacia los microservicios de **persona** (identidad y perfiles) y **rutina** (catálogo, rutinas y registros). MySQL es la única infraestructura compartida.

Hay dos roles de uso: **alumno** (`USER`), que entrena con sus rutinas, y **profesor** (`TRAINER`), que crea las cuentas de sus alumnos y les asigna rutinas. `ADMIN` administra el catálogo de ejercicios. Para instalarlo en una PC del gimnasio sin hosting pago, ver [`deploy/local/README.md`](deploy/local/README.md).

## Arquitectura

| Componente | Puerto | Responsabilidad |
| --- | --- | --- |
| `frontend/` | 5173 (dev) / 80 (Docker) | SPA React 19 + Vite. Habla solo con el gateway. |
| `api-gateway/` | 9000 | Spring Cloud Gateway **MVC**: enruta `/personas/**` y rutas de rutinas, valida JWT en el borde y aplica CORS. |
| `microservicio-persona` | 8080 | Registro/login, JWT, perfiles, cambio de contraseña e historial de peso. |
| `microservicio-rutina` | 8081 | Catálogo de ejercicios, rutinas, días, ejercicios por día y registros de entrenamiento. |
| MySQL | 3306 | Bases `persona` y `rutina`, versionadas con Flyway. |

```
navegador ──> frontend ──> api-gateway :9000 ──> persona :8080 ──┐
                                        └──────> rutina  :8081 ──┴──> MySQL
```

Rutas del gateway:

- `/personas/**` → `microservicio-persona`
- `/rutinas`, `/rutinas/**`, `/ejercicios`, `/ejercicios/**`, `/registros`, `/registros/**` → `microservicio-rutina`

## Requisitos

- Java 17
- Node `^20.19` o `>=22.12` (lo exige Vite 8)
- MySQL 8 local, o Docker para el stack completo

## Puesta en marcha local

1. Crear el usuario de MySQL y darle permisos (las bases se crean solas con `createDatabaseIfNotExist=true`):

   ```sql
   CREATE USER IF NOT EXISTS 'gim'@'%' IDENTIFIED BY 'gim123';
   GRANT ALL PRIVILEGES ON persona.* TO 'gim'@'%';
   GRANT ALL PRIVILEGES ON rutina.*  TO 'gim'@'%';
   GRANT CREATE ON *.* TO 'gim'@'%'; -- solo si la base todavía no existe
   FLUSH PRIVILEGES;
   ```

2. Levantar los servicios, cada uno en su terminal. Los dos `mvnw` del root y los servicios están sin permiso de ejecución: invocarlos con `bash`.

   ```bash
   bash ./mvnw -pl microservicio-persona spring-boot:run   # 8080
   bash ./mvnw -pl microservicio-rutina  spring-boot:run   # 8081
   (cd api-gateway && ./mvnw spring-boot:run)              # 9000
   ```

   El gateway **no** es un módulo del POM raíz: se compila y ejecuta desde su propio directorio.

3. Iniciar el frontend:

   ```bash
   cd frontend
   npm ci
   npm run dev        # http://localhost:5173
   ```

   El CORS del gateway admite en desarrollo únicamente `http://localhost:5173`.

Al primer arranque Flyway crea el esquema (`V1`) y siembra el catálogo de ejercicios (`V2`, 25 ejercicios idempotentes). `spring.jpa.hibernate.ddl-auto=validate`, así que Hibernate ya no modifica el esquema.

> `microservicio-rutina/src/main/resources/data.sql` quedó deshabilitado a propósito: el seed ahora vive en Flyway. No hace falta activar `spring.sql.init.mode`.

## Variables de entorno

En desarrollo todo tiene valores por defecto. En producción usar los perfiles `prod` (`SPRING_PROFILES_ACTIVE=prod`), donde las variables obligatorias no tienen fallback: si falta una, el arranque falla. Ver `.env.example`.

| Variable | Obligatoria en `prod` | Descripción |
| --- | --- | --- |
| `PERSONA_DB_URL` | sí | JDBC de la base `persona`. |
| `RUTINA_DB_URL` | sí | JDBC de la base `rutina`. |
| `DB_USERNAME` / `DB_PASSWORD` | sí | Credenciales de MySQL. |
| `JWT_SECRET` | sí | Secreto HS256 compartido por persona, rutina y gateway (mínimo 32 caracteres). |
| `JWT_EXPIRATION_MS` | no (1 h) | Vigencia del token. |
| `TRAINER_INVITE_CODE` | no | Código opcional para registrarse como profesor (`TRAINER`) desde `/register`. Vacío = el alta de profesores solo se hace por SQL. |
| `PERSONA_SERVICE_URL` | sí | URL de persona vista por rutina y gateway. |
| `RUTINA_SERVICE_URL` | sí | URL de rutina vista por el gateway. |
| `FRONTEND_ORIGIN` | sí | Origen(es) permitidos por CORS, separados por coma. |
| `RATE_LIMIT_PER_MINUTE` | no (300) | Máximo de peticiones por IP por minuto en el gateway. |
| `RATE_LIMIT_AUTH_PER_MINUTE` | no (10) | Límite por IP para login y registro. |
| `VITE_API_URL` | build-time | URL pública del gateway que se compila dentro del bundle. |
| `JPA_SHOW_SQL` | no | Logging SQL; dejar `false` en producción. |

Generar un secreto:

```bash
openssl rand -base64 48
```

> `.env` y `.env.*` están ignorados por git. No commitear secretos.

## Docker Compose

El stack completo (MySQL + persona + rutina + gateway + frontend) se puede levantar con:

```bash
cp .env.example .env    # completar JWT_SECRET
docker compose up --build
```

- Frontend: <http://localhost:8088>
- Gateway: <http://localhost:9000> (publicado solo en `127.0.0.1` del host)
- MySQL no se publica al host; solo es accesible dentro de la red de Compose.
- Los puertos se cambian con `GATEWAY_PORT`, `GATEWAY_BIND` y `FRONTEND_PORT`.
- `VITE_API_URL` se hornea en build: en Compose vale `/api` por defecto (mismo origen vía Nginx); si el frontend pega directo al gateway, hay que reconstruir con su URL pública. **Para acceder desde otros equipos de la red local usá `/api`**, no `http://localhost:9000`.
- Todos los servicios tienen healthcheck contra `/actuator/health` y `restart: unless-stopped`.

> Para la instalación completa en la PC del gimnasio (generar `.env` seguro, backups, actualización y acceso por LAN) usá `bash deploy/local/install.sh` y seguí [`deploy/local/README.md`](deploy/local/README.md).

Bajar el stack y borrar datos:

```bash
docker compose down -v
```

## Deploy

### Frontend en Vercel (gratis)

1. Importá el repo en Vercel y configurá:
   - **Root Directory**: `frontend`
   - **Framework Preset**: Vite
   - **Environment Variable** (opcional): `VITE_API_URL=https://<url-publica-del-backend>`. Si no se define, producción usa el backend configurado en `frontend/src/services/api.js`.
2. `frontend/vercel.json` ya incluye el rewrite SPA (refrescar `/rutinas` no da 404).
3. `VITE_API_URL` apunta al backend (un solo origen: el backend resuelve CORS).
4. Cada cambio de `VITE_API_URL` requiere redeploy (se hornea en el bundle).

> GitHub Pages también puede servir el frontend, pero necesita `base` en Vite y un `404.html` copia de `index.html` para el routing. Vercel es más simple para una SPA.

### Backend en Render free (gratis, sin tarjeta)

El backend completo corre en **un solo servicio** de 512 MB con H2 en memoria. `deploy/render/` arma un contenedor con persona (8080), rutina (8081) y nginx como router: `/personas/**` va a persona, el resto a rutina. nginx también responde el preflight y refleja el `Origin`, así que los microservicios no necesitan configuración de CORS.

Por qué un solo servicio:

- Los *free web services* de Render pueden **enviar** tráfico privado pero no **recibirlo**, por eso el gateway no puede alcanzar a persona/rutina (502).
- Las 750 horas gratis por mes alcanzan para un único servicio encendido 24/7.
- Los tres JVM juntos piden ~810 MB; persona + rutina afinados entran en ~390 MB.

Pasos:

1. Render → **New > Web Service** → elegir el repo → **Branch**: `main` → **Root Directory**: vacío → **Language: Docker** → **Dockerfile Path**: `deploy/render/Dockerfile` → **Instance Type: Free**.
2. **Environment**: `JWT_SECRET` = `openssl rand -base64 48` y, si querés probar el rol profesor en la demo, `TRAINER_INVITE_CODE` con un código corto (por ejemplo `profe-demo`).
3. **Health Check Path**: `/actuator/health`.
4. Deploy. Queda en `https://<nombre>.onrender.com`.
5. En Vercel: `VITE_API_URL=https://<nombre>.onrender.com` y Redeploy.
   Si la variable no está definida, el build de producción usa la URL configurada en
   `frontend/src/services/api.js`; en local sigue cayendo a `localhost:9000`.
6. Un ping cada 5 minutos a `/actuator/health` (cron-job.org o UptimeRobot) evita que se duerma a los 15 minutos sin tráfico.

Notas:

- Los datos viven en H2 en memoria: se reinician en cada deploy o reinicio. Es una demo, no producción.
- El primer arranque tarda un par de minutos; con el ping activo no hay cold start.
- Para datos persistentes, la opción es un VPS con `docker compose` (MySQL incluido).

### VPS (datos persistentes)

Clonar el repo y usar `docker compose` como en la sección anterior, con un proxy TLS (Caddy, Nginx + Certbot o Cloudflare) delante. Definir las variables de la tabla y `SPRING_PROFILES_ACTIVE=prod`.

## Roles y gestión de alumnos

- **Alumno (`USER`)**: se registra o lo crea su profesor. Ve y entrena sus propias rutinas, registra peso y series.
- **Profesor (`TRAINER`)**: se registra con `TRAINER_INVITE_CODE` o se promueve por SQL (`UPDATE personas SET rol = 'TRAINER' WHERE email = '...'`). Gestiona solo sus alumnos.
- **Relación**: cada alumno tiene un solo profesor (`entrenador_id` nullable en `personas`, migración `V3`). El profesor no puede cambiar contraseñas ni borrar cuentas de alumnos.
- **Flujo**: el profesor crea al alumno en `/alumnos`, le asigna rutinas desde `/alumnos/:id` (mismo modal de rutina) y sigue su peso, entrenamientos y racha. El alumno entra con el email y la contraseña temporal que le dio el profesor.
- Al eliminar un profesor, sus alumnos quedan con `entrenador_id = NULL`.

## Seguridad

- JWT HS256 con claims `id` y `rol`. Persona lo emite; persona, rutina y gateway lo validan (defensa en profundidad).
- Rutas públicas: `/personas/login`, `/personas/register` y `/error`. El resto exige `Authorization: Bearer <token>`.
- El acceso a perfiles, peso y rutinas se permite al dueño o a su profesor. Para validar la relación profesor-alumno, `microservicio-rutina` consulta a `microservicio-persona` reenviando el token del profesor; si no es su alumno, responde `403`.
- El dueño de rutinas y registros se deriva del token: `POST /rutinas` acepta `idUsuario` solo si es el propio usuario o un alumno del profesor; los accesos ajenos devuelven `403`. El profesor puede ver estadísticas de sus alumnos, pero no iniciar entrenamientos ni registrar series por ellos.
- El catálogo de ejercicios es de solo lectura para los usuarios comunes. Crear, editar o borrar ejercicios requiere el rol `ADMIN`, que viaja en el claim `rol` del JWT. Para promover una cuenta en desarrollo:

  ```sql
  UPDATE persona.personas SET rol = 'ADMIN' WHERE email = 'admin@ejemplo.com';
  ```

  El usuario debe volver a iniciar sesión para recibir un token con el rol nuevo.
- El gateway limita las peticiones por IP (ventana fija de un minuto) y responde `429` con `Retry-After`; login y registro tienen un límite más bajo.
- `401`/`403` se responden en JSON, también desde los filtros de Spring Security.
- Todos los errores usan el mismo formato:

  ```json
  { "timestamp": "...", "status": 400, "error": "BAD_REQUEST", "mensaje": "..." }
  ```

  El frontend muestra `data.mensaje`.
- `/actuator/health` e `/actuator/info` son públicos; el resto de Actuator no se expone.

## Tests y verificación

```bash
# Backend: contexto Spring contra MySQL efímero (Testcontainers, requiere Docker)
bash ./mvnw -pl microservicio-persona,microservicio-rutina test

# Empaquetado
bash ./mvnw -pl microservicio-persona,microservicio-rutina -DskipTests package
(cd api-gateway && ./mvnw -DskipTests package)

# Frontend
cd frontend
npm run lint
npm run build
```

Notas:

- Los tests de backend son cargas de contexto (`@SpringBootTest`) con Testcontainers y MySQL 8.4; no usan la base local.
- El gateway no tiene tests propios; se verifica con `-DskipTests package`.
- No hay tests de frontend ni typecheck; la verificación es `npm run lint` y `npm run build`.

## CI

`.github/workflows/ci.yml` corre en cada push a `main`/`master` y en pull requests:

- **Backend**: tests de persona + rutina (Testcontainers), empaquetado de ambos servicios y del gateway.
- **Frontend**: `npm ci` y `npm run build` con Node 22.

## Endpoints principales

**Persona**

| Método | Ruta |
| --- | --- |
| `POST` | `/personas/register` |
| `POST` | `/personas/login` |
| `GET` | `/personas/alumnos` (solo `TRAINER`) |
| `POST` | `/personas/alumnos` (solo `TRAINER`) |
| `GET` | `/personas/{id}` (dueño o su profesor) |
| `PUT` | `/personas/{id}` (dueño o su profesor) |
| `PUT` | `/personas/{id}/password` (solo dueño) |
| `DELETE` | `/personas/{id}` (solo dueño) |
| `GET` | `/personas/{id}/historial-peso` (dueño o su profesor) |

**Rutina**

| Método | Ruta |
| --- | --- |
| `GET/POST` | `/ejercicios` |
| `GET/PUT/DELETE` | `/ejercicios/{id}` |
| `GET/POST` | `/rutinas` |
| `GET/PUT/DELETE` | `/rutinas/{id}` |
| `GET` | `/rutinas/usuario/{idUsuario}` |
| `PUT` | `/rutinas/{id}/activar` |
| `GET` | `/rutinas/usuario/{idUsuario}/activa` |
| `POST` | `/registros/usuario/{usuarioId}/rutina/{rutinaId}/comenzar/{diaRutinaId}` |
| `PUT` | `/registros/{registroId}/finalizar` |
| `GET/POST` | `/registros/{registroId}/series` |
| `GET` | `/registros/usuario/{idUsuario}/diasEntrenados` |
| `GET` | `/registros/usuario/{idUsuario}/racha` |

## Estructura del repositorio

```
.
├── frontend/                 # React 19 + Vite (JSX, sin TypeScript)
├── microservicio-persona/    # identidad, perfiles y JWT
├── microservicio-rutina/     # catálogo, rutinas y registros
├── api-gateway/              # Spring Cloud Gateway MVC
├── deploy/render/            # demo pública: contenedor único para Render free
├── deploy/local/             # instalación en PC del gimnasio: install/backup/update + guía
├── docker/mysql/init/        # creación de la base rutina en Compose
├── docker-compose.yml
├── .env.example
└── .github/workflows/ci.yml
```

## Problemas comunes

- **`./mvnw: Permission denied`**: usar `bash ./mvnw ...`.
- **El gateway no compila desde el root**: no es un módulo del POM raíz; entrar a `api-gateway/`.
- **Flyway falla al validar el esquema**: una base vieja modificada a mano no coincide con las migraciones. Revisar `flyway_schema_history` y alinear el esquema, o recrear la base en desarrollo.
- **401 después de actualizar**: los tokens viejos sin claim `id` quedan inválidos; volver a iniciar sesión.
- **El frontend pega a la URL equivocada**: `VITE_API_URL` se resuelve en build; en Docker hay que reconstruir la imagen.
