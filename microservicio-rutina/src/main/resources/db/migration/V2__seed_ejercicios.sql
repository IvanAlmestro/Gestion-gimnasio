-- Catálogo inicial de ejercicios. Las inserciones son idempotentes para que
-- las bases que ya tenían el catálogo (creado con data.sql o por la API) no
-- dupliquen filas al aplicar la migración.
INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Press de Banca Inclinado con Mancuernas', 4, 10, '90s', 2, 'Pecho' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Press de Banca Inclinado con Mancuernas');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Aperturas en Máquina (Pec Deck)', 3, 15, '60s', 1, 'Pecho' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Aperturas en Máquina (Pec Deck)');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Cruces de Polea Alta', 4, 12, '60s', 1, 'Pecho' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Cruces de Polea Alta');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Fondos', 3, 10, '120s', 2, 'Pecho' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Fondos');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Dominadas', 4, 8, '120s', 2, 'Espalda' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Dominadas');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Jalón al Pecho', 4, 12, '90s', 1, 'Espalda' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Jalón al Pecho');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Remo Bajo', 3, 12, '90s', 1, 'Espalda' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Remo Bajo');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Remo a una Mano', 3, 10, '90s', 2, 'Espalda' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Remo a una Mano');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Pullover en Polea Alta', 3, 15, '60s', 1, 'Espalda' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Pullover en Polea Alta');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Sentadilla', 4, 8, '120s', 2, 'Piernas' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Sentadilla');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Peso Muerto Rumano', 4, 10, '120s', 2, 'Piernas' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Peso Muerto Rumano');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Prensa a 45 Grados', 4, 12, '120s', 1, 'Piernas' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Prensa a 45 Grados');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Sillón de Cuádriceps', 4, 15, '60s', 1, 'Piernas' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Sillón de Cuádriceps');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Curl de Isquios', 3, 12, '60s', 1, 'Piernas' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Curl de Isquios');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Hip Thrust', 4, 10, '120s', 2, 'Piernas' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Hip Thrust');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Elevación de Talones en Máquina', 4, 15, '60s', 1, 'Piernas' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Elevación de Talones en Máquina');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Press Militar', 4, 10, '90s', 2, 'Hombros' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Press Militar');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Elevaciones Laterales', 4, 15, '60s', 1, 'Hombros' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Elevaciones Laterales');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Vuelos Frontales con Polea', 3, 12, '60s', 1, 'Hombros' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Vuelos Frontales con Polea');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Face Pull', 3, 15, '60s', 1, 'Hombros' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Face Pull');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Pájaros en Máquina', 3, 15, '60s', 1, 'Hombros' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Pájaros en Máquina');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Curl Martillo', 3, 12, '60s', 1, 'Biceps' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Curl Martillo');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Curl Predicador', 3, 12, '60s', 1, 'Biceps' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Curl Predicador');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Extensión de Tríceps', 4, 15, '60s', 1, 'Triceps' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Extensión de Tríceps');

INSERT INTO ejercicios (nombre, series, repeticiones, descanso, rir, grupo_muscular)
SELECT 'Press Francés', 3, 10, '90s', 2, 'Triceps' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM ejercicios WHERE nombre = 'Press Francés');
