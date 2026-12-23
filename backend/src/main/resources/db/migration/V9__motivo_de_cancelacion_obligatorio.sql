-- Lección 38 · RF-11. La regla de V4 tenía un hueco: btrim(NULL) <> '' da NULL, y un CHECK solo rechaza lo que da false.
-- Un pedido cancelado sin motivo (motivo_cancelacion NULL) pasaba. Probado con el borrador de la lección 38.
-- V4 ya está aplicada: no se edita. Si hay filas que no cumplen, esta migración falla y hay que revisarlas antes.
ALTER TABLE pedido DROP CONSTRAINT pedido_cancelado_con_motivo;
ALTER TABLE pedido ADD CONSTRAINT pedido_cancelado_con_motivo
    CHECK (estado <> 'cancelado' OR (motivo_cancelacion IS NOT NULL AND btrim(motivo_cancelacion) <> ''));
