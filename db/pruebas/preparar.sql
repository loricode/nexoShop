-- Datos de las pruebas de concurrencia (lección 31): Camiseta Azul (101) con 1 unidad y Café de Huila (102) con 5.
-- Solo para la base de desarrollo. Borra los pedidos que quedan sin líneas: ahí no hay pedidos de verdad.
\set QUIET on
DELETE FROM linea_pedido WHERE producto_id IN (101, 102);
DELETE FROM pedido WHERE id NOT IN (SELECT pedido_id FROM linea_pedido);
DELETE FROM correccion_existencia WHERE producto_id IN (101, 102);
DELETE FROM existencia WHERE producto_id IN (101, 102);
DELETE FROM producto WHERE id IN (101, 102);
INSERT INTO producto (id, nombre, precio) VALUES (101, 'Camiseta Azul', 45000.00), (102, 'Café de Huila 250 g', 21450.10);
INSERT INTO existencia (producto_id, unidades) VALUES (101, 1), (102, 5);
\set QUIET off
