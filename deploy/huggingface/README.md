---
title: Limitless
emoji: 🏋️
colorFrom: indigo
colorTo: green
sdk: docker
app_port: 7860
pinned: false
---

# Limitless - backend de demo

Contenedor único con los microservicios de persona y rutina más el API gateway.
La base de datos es H2 en memoria (perfil `demo`): los datos se reinician al
reiniciar el Space, ideal para una demo de portfolio.

El frontend se sirve desde Vercel y apunta a la URL pública de este Space.

## Variables

Configurar en *Settings > Variables and secrets*:

- `JWT_SECRET` (secret): el mismo valor que usa el frontend al iniciar sesión.
- `FRONTEND_ORIGIN` (variable): el dominio del frontend, por ejemplo
  `https://gestion-gimnasio-clhv.vercel.app`. Admite varios separados por coma.

`PORT` lo define Hugging Face (7860) y `start.sh` lo respeta.
