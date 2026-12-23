# Requisitos · NexoShop, primera versión

> Caso ficticio del curso: Tienda Aurora. En tu repositorio, guarda este archivo como `docs/producto/requisitos.md`.
>
> **Estado:** propuesta 0.1. Falta que la revisen la dueña, la vendedora, bodega, quienes venden en el mostrador,
> clientes y quienes construirán NexoShop.

- **Requisito funcional (RF):** qué debe hacer NexoShop.
- **Requisito no funcional (RNF):** qué tan bien debe hacerlo y en qué condiciones.

Parte del [PRD](prd.md) (lección 12) y de las [historias](historias.md) (lección 13). Cada RF indica los criterios (CA) de los que sale.
Los criterios tienen los ejemplos; los requisitos reúnen las reglas.

## Requisitos funcionales

| ID | NexoShop debe… | Origen |
|---|---|---|
| RF-01 | Buscar productos por nombre y avisar si no encuentra ninguno | HU-01: CA-1, CA-2, CA-3 |
| RF-02 | Mostrar si cada producto encontrado está disponible | HU-01: CA-1, CA-2 |
| RF-03 | Permitir agregar productos al carrito, sin apartar unidades | HU-02: CA-1, CA-4 |
| RF-04 | Si el total de un producto en el carrito superaría las unidades disponibles, no cambiar el carrito y avisar (regla propuesta) | HU-02: CA-2, CA-3 |
| RF-05 | Rechazar cantidades menores que 1 o con decimales, sin cambiar el carrito, y avisar | HU-02: CA-5 (reto de la lección 13) y su solución |
| RF-06 | Confirmar un pedido en línea, dejarlo pendiente de pago (estado propuesto) y apartar sus unidades | HU-03: CA-1 |
| RF-07 | Rechazar cualquier venta o pedido que supere las unidades disponibles, sin cambiar las existencias, y avisar | HU-03: CA-2, CA-3 · HU-05: CA-2, CA-3 · HU-06: CA-2, CA-3 |
| RF-08 | Marcar un pedido como pagado cuando se aprueba el pago simulado, una sola vez por intento. Si se rechaza, el pedido sigue pendiente de pago (P5) | HU-04: CA-1, CA-2, CA-3 |
| RF-09 | Registrar una venta del mostrador y descontar sus unidades al confirmarla | HU-05: CA-1, CA-2 |
| RF-10 | Confirmar un pedido de WhatsApp y apartar sus unidades | HU-06: CA-1 |
| RF-11 | Cancelar un pedido solo si se indica el motivo, guardar el motivo y liberar sus unidades apartadas | HU-07: CA-1, CA-2 |
| RF-12 | Avisar si el pedido ya estaba cancelado y no volver a liberar sus unidades | HU-07: CA-3 |
| RF-13 | Corregir las existencias después de un conteo, solo si se indica el motivo | HU-08: CA-1, CA-2 |
| RF-14 | Guardar la cantidad anterior, la nueva, el motivo y quién hizo cada corrección | HU-08: CA-1 |
| RF-15 | Mostrar, para un periodo, la cantidad y el porcentaje de pedidos de WhatsApp completados y cancelados por motivo, o avisar si no hay pedidos | HU-09: CA-1, CA-2 |
| RF-16 | Permitir iniciar sesión | HU-10: CA-1, CA-2 |
| RF-17 | Permitir a cada persona solo las acciones de su rol y avisar cuando no tenga permiso | HU-10: CA-1, CA-2 |
| RF-18 | Permitir consultar el catálogo sin iniciar sesión | HU-10: CA-3 |
| RF-19 | Agrupar los productos en categorías (cada producto en una como máximo) y listar los productos de una categoría | P9 (respuesta del 2026-12-12) |

RF-04 revisa el carrito en ese momento. RF-07 revisa otra vez las existencias **al confirmar**, porque pueden haber cambiado.

## Requisitos no funcionales

Los valores son **propuestas** para conversar. Todavía no hay mediciones de NexoShop, porque aún no se ha construido.

### RNF-01 · Rendimiento de la búsqueda

Con 1.000 productos y 20 personas buscando a la vez, **al menos el 95 %** de las búsquedas debe responder en
**1 segundo o menos**.

- **Se mide:** desde que se envía la búsqueda hasta que llega la respuesta completa, con todos los equipos en la misma red.
  No incluye el tiempo de mostrar los resultados en pantalla.
- **Comprobación:** hacer al menos 1.000 búsquedas con una herramienta de pruebas de carga. Los errores cuentan como búsquedas que no cumplen.
- **Relacionado con:** F-01, RF-01 y P3. **SUPUESTO:** falta preguntar a los clientes cuánto esperarían
  y a la dueña, cuántos productos y personas prevé.

### RNF-02 · Seguridad de los accesos

NexoShop **nunca** debe guardar una contraseña en texto legible. Además, el **100 %** de las combinaciones no permitidas
de rol y operación debe rechazarse, **también si alguien llama directamente a la API**.

- **Comprobación de contraseñas:** registrar una contraseña de prueba y buscarla en la base de datos y en los registros
  del sistema: no debe aparecer. Además, revisar el código para confirmar que se guarda con un algoritmo de hash para contraseñas, con sal.
- **Comprobación de permisos:** preparar una tabla de roles y operaciones, y probar cada combinación no permitida.
- **Relacionado con:** F-08, D2, RF-16 y RF-17. Estas pruebas no demuestran que no haya otros problemas de seguridad.

### RNF-03 · Disponibilidad

**No está listo:** falta acordar el horario en que NexoShop debe funcionar y cuánto tiempo puede estar fuera de servicio (P6).

Para conversar: si debe funcionar las 24 horas, en un mes de 30 días hay 720 horas.

| Disponibilidad mensual | Tiempo máximo fuera de servicio |
|---|---|
| 99 % | 7 horas y 12 minutos |
| 99,9 % | 43 minutos y 12 segundos |

- **Falta acordar:** el horario, el límite, cómo se comprobará y si se cuentan los mantenimientos.
- **Relacionado con:** todas las funciones y P2. Una meta más alta suele costar más: la dueña decide si lo necesita.

### RNF-04 · Accesibilidad de la compra

Una persona debe poder buscar, agregar al carrito, confirmar y pagar (pago simulado) **usando solo el teclado**,
y siempre debe poder ver en qué elemento está. Todas las pantallas de ese recorrido deben cumplir las pautas **WCAG 2.2, nivel AA**.

- **Ejemplo de WCAG:** el contraste entre el texto normal y su fondo debe ser de al menos **4,5:1** (para el texto grande, 3:1).
- **Comprobación:** hacer el recorrido completo con el teclado y revisar las pautas con herramientas y con personas,
  incluidas personas con discapacidad. Una herramienta automática **no detecta todos los problemas**.
- **Relacionado con:** F-01, F-04 y D1. El nivel AA es una propuesta: falta revisar las normas que apliquen a la tienda.

### RNF-05 · Confirmaciones simultáneas

Si queda **1 unidad** y llegan **20 confirmaciones** al mismo tiempo (en línea, WhatsApp y mostrador),
debe completarse **exactamente 1**, las otras 19 deben rechazarse y deben quedar **0 unidades**.

- **Comprobación:** repetir la prueba 100 veces, siempre con 1 unidad al comenzar. No debe fallar **ninguna** repetición.
- **Relacionado con:** O1, R4 y RF-07. Pasar la prueba aumenta la confianza, pero no demuestra que el error sea imposible.

### RNF-06 · Respaldos

**No está listo:** falta acordar cuántos datos se podrían perder y en cuánto tiempo se deben recuperar (P7).

- **Falta acordar:** la pérdida máxima (por ejemplo, las ventas de la última hora), el tiempo de recuperación y cómo se comprobarán.
  Tener copias no basta: también hay que **restaurar una** para comprobar que sirve.
- **Relacionado con:** todos los datos de NexoShop.

## Preguntas abiertas

Las preguntas P1 a P5 vienen del PRD y de las historias. **P6 y P7 son nuevas**: agrégalas también al PRD. P8 a P10 salen del modelo de datos (`docs/arquitectura/modelo-datos.md`).

| ID | Pregunta | Requisito | Responsable |
|---|---|---|---|
| P1 | ¿Por qué no coincidió el conteo en 4 casos? | RF-13, RF-14 | Bodega (por confirmar) |
| P2 | ¿Cómo se registrarán las ventas del mostrador si falla internet? | RF-09, RNF-03 | Dueña (por confirmar) |
| P3 | ¿Qué necesitan los clientes antes de comprar? | RF-01 a RF-08, RNF-01 | Dueña (por confirmar) |
| P4 | ¿Cuánto tiempo deben permanecer apartadas las unidades? | RF-06, RF-10 | **Respondida** (vendedora, 2026-12-23): un pedido en línea sin pagar se cancela a los 30 minutos y libera sus unidades. WhatsApp no vence solo: lo cancela la vendedora (P14) |
| P5 | ¿Qué pasa con el pedido y las unidades si el pago se rechaza? | RF-08 | **Respondida** (dueña, 2026-12-23): sigue pendiente de pago, con sus unidades apartadas, y se puede intentar otra vez |
| P6 | ¿En qué horario debe funcionar NexoShop y cuánto tiempo puede estar fuera de servicio? | RNF-03 | Dueña (por confirmar) |
| P7 | ¿Cuántos datos se podrían perder y en cuánto tiempo se deben recuperar? | RNF-06 | Dueña (por confirmar) |
| P8 | ¿Quién fija los precios, cuándo cambian y si incluyen impuestos? | HU-04 · modelo de datos | Dueña (por confirmar) |
| P9 | ¿Cómo agrupan los productos (categorías, marcas)? ¿Se navega por grupo? | RF-19 · modelo de datos | **Respondida** (dueña, 2026-12-12): por categoría (Café, Panela, Ropa…), cada producto en una sola, sin marcas ni subcategorías; en la tienda se quiere ver los productos de una categoría |
| P10 | ¿Cuándo un pedido de WhatsApp está "completado"? | RF-15 | Vendedora (por confirmar) |
| P12 | ¿Se puede cancelar un pedido ya pagado? ¿Qué pasa con el dinero y con las unidades? | RF-08, RF-11 | **Respondida** (dueña, 2026-12-23): no en NexoShop por ahora; la devolución la hace ella aparte |
| P13 | ¿Una venta del mostrador queda pagada al registrarla? (propuesta de la lección 37) | RF-09 | Dueña (por confirmar) |
| P14 | ¿Cómo y cuándo paga un cliente de WhatsApp? ¿Su pedido debe vencer? (sale de la respuesta a P4) | RF-08, RF-10 | Vendedora (por confirmar) |

## Historial

| Versión | Fecha | Cambio |
|---|---|---|
| 0.1 | 2026-11-30 | Primera propuesta para revisar |
| 0.2 | 2026-12-12 | P9 respondida: RF-19 (categorías) |
| 0.3 | 2026-12-22 | P12 y P13, de la máquina de estados del pedido (lección 37) |
| 0.4 | 2026-12-23 | P4, P5 y P12 respondidas; P14 nueva; RF-08 completo (lección 38) |
