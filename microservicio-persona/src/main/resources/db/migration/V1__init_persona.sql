-- Esquema inicial del microservicio de personas.
-- Para bases creadas previamente por Hibernate, Flyway las marca como
-- baseline en la versión 1 y no re-ejecuta este script.

CREATE TABLE personas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(255),
    apellido VARCHAR(255),
    email VARCHAR(255),
    password VARCHAR(255),
    objetivo VARCHAR(255),
    foto_perfil LONGTEXT,
    peso_meta DOUBLE,
    peso_inicial DOUBLE,
    peso_actual DOUBLE,
    altura DOUBLE,
    fecha_registro DATE,
    PRIMARY KEY (id),
    CONSTRAINT uk_personas_email UNIQUE (email)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE historial_pesos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    peso DOUBLE NOT NULL,
    fecha DATE NOT NULL,
    persona_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_historial_peso_persona
        FOREIGN KEY (persona_id) REFERENCES personas (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;
