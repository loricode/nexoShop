-- Borra los datos de las pruebas de concurrencia
\set QUIET on
DELETE FROM linea_pedido WHERE producto_id IN (101, 102);
DELETE FROM pedido WHERE id NOT IN (SELECT pedido_id FROM linea_pedido);
DELETE FROM correccion_existencia WHERE producto_id IN (101, 102);
DELETE FROM existencia WHERE producto_id IN (101, 102);
DELETE FROM producto WHERE id IN (101, 102);
DELETE FROM usuario WHERE id = 901;
\set QUIET off
