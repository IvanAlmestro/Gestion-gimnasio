-- Relación alumno -> profesor. Un alumno tiene un solo profesor.
-- Al eliminar al profesor, sus alumnos quedan sin profesor asignado.
ALTER TABLE personas
    ADD COLUMN entrenador_id BIGINT NULL;

ALTER TABLE personas
    ADD CONSTRAINT fk_personas_entrenador
        FOREIGN KEY (entrenador_id) REFERENCES personas (id)
        ON DELETE SET NULL;

CREATE INDEX idx_personas_entrenador ON personas (entrenador_id);
