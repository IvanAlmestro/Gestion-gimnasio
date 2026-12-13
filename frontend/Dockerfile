# Imagen del frontend: compila con Vite y sirve estáticos con Nginx.
FROM node:22-alpine AS build
WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci

COPY . .

# La URL del gateway se hornea en el bundle en tiempo de build.
# "/api" = mismo origen: Nginx quita el prefijo y proxea al gateway.
ARG VITE_API_URL=/api
ENV VITE_API_URL=$VITE_API_URL

RUN npm run build

FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 80
