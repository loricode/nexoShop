-- Lección 30 · modelo de datos 0.1 (docs/arquitectura/modelo-datos.md): RF-16, RF-17, RNF-02
CREATE TABLE usuario (
    id              BIGSERIAL    PRIMARY KEY,
    usuario         VARCHAR(100) NOT NULL UNIQUE,
    hash_contrasena VARCHAR(100) NOT NULL,              -- nunca la contraseña (RNF-02)
    rol             VARCHAR(20)  NOT NULL
                    CHECK (rol IN ('cliente', 'operador', 'administrador'))   -- RF-17, roles del PRD
);
