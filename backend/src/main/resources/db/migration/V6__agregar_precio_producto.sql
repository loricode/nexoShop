-- Lección 30 · el precio que se copia a linea_pedido.precio_unitario.
-- Opcional por ahora: los productos que ya existen no tienen precio y nadie lo ha fijado (P8).
-- Cuando P8 tenga respuesta, otra migración lo vuelve obligatorio.
ALTER TABLE producto ADD COLUMN precio NUMERIC(12,2) CHECK (precio >= 0);
