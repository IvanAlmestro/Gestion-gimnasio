-- El contenedor de MySQL crea "persona" y el usuario configurado.
-- Acá creamos la segunda base y le damos permisos a ese mismo usuario.
CREATE DATABASE IF NOT EXISTS rutina
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

GRANT ALL PRIVILEGES ON rutina.* TO 'gim'@'%';
FLUSH PRIVILEGES;
