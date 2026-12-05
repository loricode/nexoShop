-- Lección 25: las existencias pasan al módulo inventario, su dueño (RF-07, RF-13, RNF-05).
-- V1 ya se aplicó: no se edita; se crea V2.
CREATE TABLE existencia (
    producto_id BIGINT  PRIMARY KEY REFERENCES producto (id),
    unidades    INTEGER NOT NULL CHECK (unidades >= 0)
);

INSERT INTO existencia (producto_id, unidades)
SELECT id, existencias FROM producto;

ALTER TABLE producto DROP COLUMN existencias;
