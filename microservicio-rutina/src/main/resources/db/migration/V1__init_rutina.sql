-- Esquema inicial del microservicio de rutinas.
-- Para bases creadas previamente por Hibernate, Flyway las marca como
-- baseline en la versión 1 y no re-ejecuta este script.

CREATE TABLE ejercicios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(255),
    series INT,
    repeticiones INT,
    descanso VARCHAR(255),
    rir INT,
    grupo_muscular VARCHAR(255),
    descripcion TEXT,
    imagen_url VARCHAR(255),
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE rutinas (
    id_rutina BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(255),
    descripcion VARCHAR(255),
    objetivo ENUM ('ADAPTACION', 'DEFINICION', 'FUERZA', 'HIPERTROFIA', 'MOVILIDAD', 'REHABILITACION', 'RESISTENCIA'),
    fecha_creacion DATE,
    id_usuario BIGINT,
    activa BIT(1) NOT NULL DEFAULT b'0',
    PRIMARY KEY (id_rutina)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE dias_rutina (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(255) NOT NULL,
    rutina_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_dias_rutina_rutina
        FOREIGN KEY (rutina_id) REFERENCES rutinas (id_rutina)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE ejercicios_dia (
    id BIGINT NOT NULL AUTO_INCREMENT,
    dia_rutina_id BIGINT,
    ejercicio_id BIGINT,
    series INT,
    repeticiones INT,
    notas VARCHAR(255),
    PRIMARY KEY (id),
    CONSTRAINT fk_ejercicios_dia_dia
        FOREIGN KEY (dia_rutina_id) REFERENCES dias_rutina (id),
    CONSTRAINT fk_ejercicios_dia_ejercicio
        FOREIGN KEY (ejercicio_id) REFERENCES ejercicios (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE registro_entrenamiento (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    rutina_id BIGINT NOT NULL,
    dia_rutina_id BIGINT NOT NULL,
    fecha_completado DATETIME(6) NOT NULL,
    completado TINYINT(1) NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT fk_registro_rutina
        FOREIGN KEY (rutina_id) REFERENCES rutinas (id_rutina),
    CONSTRAINT fk_registro_dia
        FOREIGN KEY (dia_rutina_id) REFERENCES dias_rutina (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

CREATE TABLE series_realizadas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    registro_id BIGINT NOT NULL,
    ejercicio_dia_id BIGINT NOT NULL,
    numero_serie INT NOT NULL,
    peso DOUBLE NOT NULL,
    reps INT NOT NULL,
    rir INT,
    fecha_registro DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_serie_registro_ejercicio_numero
        UNIQUE (registro_id, ejercicio_dia_id, numero_serie),
    CONSTRAINT fk_serie_registro
        FOREIGN KEY (registro_id) REFERENCES registro_entrenamiento (id),
    CONSTRAINT fk_serie_ejercicio_dia
        FOREIGN KEY (ejercicio_dia_id) REFERENCES ejercicios_dia (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;
