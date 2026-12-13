-- Rol de la persona. Los usuarios existentes quedan como USER y el catálogo
-- de ejercicios solo puede modificarse con una cuenta ADMIN.
ALTER TABLE personas
    ADD COLUMN rol VARCHAR(20) NOT NULL DEFAULT 'USER';
