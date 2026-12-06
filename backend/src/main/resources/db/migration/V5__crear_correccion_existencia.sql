-- Lección 30 · RF-13, RF-14: cada corrección guarda lo anterior, lo nuevo, el motivo y quién
CREATE TABLE correccion_existencia (
    id          BIGSERIAL    PRIMARY KEY,
    producto_id BIGINT       NOT NULL REFERENCES existencia (producto_id),
    anterior    INTEGER      NOT NULL CHECK (anterior >= 0),
    nueva       INTEGER      NOT NULL CHECK (nueva >= 0),
    motivo      VARCHAR(200) NOT NULL CHECK (btrim(motivo) <> ''),   -- RF-13
    usuario_id  BIGINT       NOT NULL REFERENCES usuario (id),      -- RF-14
    hecha_en    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX correccion_existencia_producto_idx ON correccion_existencia (producto_id, hecha_en);  -- historial (HU-08)
