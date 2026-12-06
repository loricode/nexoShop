-- Lección 30 · RF-05, RF-06, RF-08, RF-11, RF-15. El estado "completado" espera P10.
CREATE TABLE pedido (
    id                 BIGSERIAL    PRIMARY KEY,
    canal              VARCHAR(20)  NOT NULL CHECK (canal IN ('web', 'whatsapp', 'mostrador')),
    estado             VARCHAR(20)  NOT NULL DEFAULT 'pendiente_pago'
                       CHECK (estado IN ('pendiente_pago', 'pagado', 'cancelado')),
    motivo_cancelacion VARCHAR(200),
    creado_en          TIMESTAMPTZ  NOT NULL DEFAULT now(),
    usuario_id         BIGINT       REFERENCES usuario (id),
    -- RF-11: no hay cancelación sin motivo
    CONSTRAINT pedido_cancelado_con_motivo
        CHECK (estado <> 'cancelado' OR btrim(motivo_cancelacion) <> '')
);

CREATE TABLE linea_pedido (
    pedido_id       BIGINT        NOT NULL REFERENCES pedido (id),
    producto_id     BIGINT        NOT NULL REFERENCES producto (id),   -- sin CASCADE: la historia no se borra
    cantidad        INTEGER       NOT NULL CHECK (cantidad >= 1),      -- RF-05
    precio_unitario NUMERIC(12,2) NOT NULL CHECK (precio_unitario >= 0),  -- el de ese día
    PRIMARY KEY (pedido_id, producto_id)                               -- un producto, una vez por pedido
);

-- PostgreSQL no indexa solo las llaves foráneas. Cada índice, con la consulta que lo necesita:
CREATE INDEX linea_pedido_producto_idx ON linea_pedido (producto_id);   -- ¿en qué pedidos está este producto?
CREATE INDEX pedido_canal_creado_idx   ON pedido (canal, creado_en);    -- RF-15: un canal en un periodo
