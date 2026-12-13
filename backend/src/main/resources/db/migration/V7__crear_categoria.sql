-- Lección 32 · RF-19 (P9 respondida): cada producto en una categoría como máximo.
CREATE TABLE categoria (
    id     BIGSERIAL    PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE CHECK (btrim(nombre) <> '')
);

-- Opcional: los productos que ya existen no tienen categoría.
ALTER TABLE producto ADD COLUMN categoria_id BIGINT REFERENCES categoria (id);   -- sin CASCADE

-- RF-19: los productos de una categoría
CREATE INDEX producto_categoria_idx ON producto (categoria_id);
