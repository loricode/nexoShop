-- Lección 38 · RF-08, P5. Cada intento de pago, con su clave de idempotencia. Nunca el número de tarjeta.
CREATE TABLE pago (
    id         BIGSERIAL     PRIMARY KEY,
    pedido_id  BIGINT        NOT NULL REFERENCES pedido (id),
    clave      VARCHAR(100)  NOT NULL UNIQUE,             -- Idempotency-Key: la misma clave no cobra dos veces
    resultado  VARCHAR(20)   NOT NULL CHECK (resultado IN ('aprobado', 'rechazado')),
    monto      NUMERIC(12,2) NOT NULL CHECK (monto >= 0),
    creado_en  TIMESTAMPTZ   NOT NULL DEFAULT now()
);

-- Un pedido se paga una sola vez: la base lo garantiza aunque el código se equivoque
CREATE UNIQUE INDEX pago_aprobado_por_pedido ON pago (pedido_id) WHERE resultado = 'aprobado';

-- P4: los pedidos pendientes más viejos que el tiempo de apartado
CREATE INDEX pedido_pendiente_creado_idx ON pedido (creado_en) WHERE estado = 'pendiente_pago';
