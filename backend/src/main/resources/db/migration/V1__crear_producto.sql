-- D5: buscar sin distinguir mayúsculas ni tildes
CREATE EXTENSION IF NOT EXISTS unaccent;

-- D4: producto con sus existencias (nunca negativas)
CREATE TABLE producto (
    id          BIGSERIAL    PRIMARY KEY,
    nombre      VARCHAR(200) NOT NULL,
    existencias INTEGER      NOT NULL CHECK (existencias >= 0)
);
