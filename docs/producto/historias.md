# Historias de usuario · NexoShop, primera versión

> Caso ficticio del curso: Tienda Aurora. En tu repositorio, guarda este archivo como `docs/producto/historias.md`.
>
> **Estado:** propuesta 0.1. Falta conversarla con la dueña, la vendedora, bodega, quienes venden en el mostrador y clientes.
> Las necesidades de los clientes y de quienes venden en el mostrador siguen siendo **SUPUESTO**: falta entrevistarlos.

Parte del [PRD](prd.md) (lección 12). Cada historia indica la función (F) de la que sale.
Cada criterio (CA) usa *Dado / Cuando / Entonces*. Las cantidades y los mensajes son ejemplos por confirmar.

## Resumen

| Historia | Función | Nombre | Estado |
|---|---|---|---|
| HU-01 | F-01 | Consultar la disponibilidad | Por conversar · P3 |
| HU-02 | F-04 | Agregar productos al carrito | Por conversar · P3 |
| HU-03 | F-04 | Confirmar un pedido en línea | Por conversar · P3, P4 |
| HU-04 | F-04 | Pagar con el pago simulado | Lista (P5 respondida, lección 38) · P3 |
| HU-05 | F-02 | Registrar una venta del mostrador | Por conversar · P2 |
| HU-06 | F-03 | Confirmar un pedido de WhatsApp | Por conversar · P4 |
| HU-07 | F-05 | Cancelar un pedido | Por conversar |
| HU-08 | F-06 | Corregir las existencias | Por conversar · P1 |
| HU-09 | F-07 | Ver los pedidos completados y cancelados | Por conversar |
| HU-10 | F-08 | Acceder según el rol | Por conversar |

F-04 se divide en tres historias. Cada una permite comprobar un comportamiento, no una capa técnica.

## Catálogo

### HU-01 · Consultar la disponibilidad

**Como** cliente, **quiero** ver si un producto está disponible **para** decidir si lo compro.

- **CA-1 · Dado** que hay 3 camisetas azules disponibles, **cuando** busco "camiseta azul",
  **entonces** la veo como disponible.
- **CA-2 · Dado** que hay 0 camisetas azules disponibles, **cuando** busco "camiseta azul",
  **entonces** la veo como no disponible.
- **CA-3 · Dado** que ningún producto contiene "xyz" en el nombre, **cuando** busco "xyz",
  **entonces** veo el aviso "No encontramos productos".

## Carrito

### HU-02 · Agregar productos al carrito

**Como** cliente, **quiero** agregar productos al carrito **para** comprarlos juntos.

Regla propuesta, por confirmar con la dueña: la cantidad **total** de un producto en el carrito no supera las unidades
disponibles. Agregar al carrito **no aparta** unidades: se apartan al confirmar el pedido (F-04).

En estos criterios, "unidades" se refiere al mismo producto.

- **CA-1 · Dado** que hay 3 unidades disponibles y mi carrito está vacío, **cuando** agrego 1,
  **entonces** mi carrito tiene 1.
- **CA-2 · Dado** que hay 3 unidades disponibles y mi carrito está vacío, **cuando** intento agregar 4,
  **entonces** mi carrito sigue vacío y veo "Disponibles: 3".
- **CA-3 · Dado** que hay 3 unidades disponibles y mi carrito tiene 2, **cuando** intento agregar otras 2,
  **entonces** mi carrito sigue con 2 y veo "Disponibles: 3".
- **CA-4 · Dado** que hay 3 unidades disponibles y mi carrito tiene 2, **cuando** agrego 1,
  **entonces** mi carrito tiene 3.

El CA-5 es el **reto de la lección**: escríbelo tú. Después, compáralo con `solucion-reto.md`, en los recursos de la lección.

## Pedidos

### HU-03 · Confirmar un pedido en línea

**Como** cliente, **quiero** confirmar mi pedido **para** apartar los productos que voy a comprar.

El pedido confirmado queda pendiente de pago (propuesta). Falta definir cuánto tiempo permanecen apartadas las unidades (P4).

- **CA-1 · Dado** que hay 3 unidades disponibles y mi carrito tiene 2, **cuando** confirmo el pedido,
  **entonces** el pedido queda pendiente de pago, se apartan 2 unidades y queda 1 disponible.
- **CA-2 · Dado** que mi carrito tiene la última unidad y después se registra su venta en el mostrador,
  **cuando** intento confirmar, **entonces** no se confirma el pedido y veo "Este producto ya no está disponible".
- **CA-3 · Dado** que queda 1 unidad y dos clientes la tienen en su carrito, **cuando** ambos confirman al mismo tiempo,
  **entonces** solo uno lo logra y el otro ve "Este producto ya no está disponible".

### HU-04 · Pagar con el pago simulado

**Como** cliente, **quiero** pagar mi pedido **para** completar la compra.

P5 respondida (dueña, 2026-12-23): si el pago se rechaza, el pedido sigue pendiente y las unidades, apartadas.

- **CA-1 · Dado** que mi pedido está pendiente de pago, **cuando** el pago simulado se aprueba,
  **entonces** el pedido queda pagado.
- **CA-2 · Dado** que mi pedido está pendiente de pago, **cuando** el pago simulado se rechaza,
  **entonces** veo "El pago fue rechazado", el pedido sigue pendiente y puedo intentar con otra tarjeta.
- **CA-3 · Dado** que pagué mi pedido, **cuando** el mismo pago llega otra vez (doble clic o reintento),
  **entonces** se cobra una sola vez y veo el pedido pagado.

### HU-05 · Registrar una venta del mostrador

**Como** persona que vende en el mostrador, **quiero** registrar cada venta
**para** que las existencias estén actualizadas en todos los canales.

Falta definir cómo se registran las ventas si falla internet (P2).

- **CA-1 · Dado** que hay 3 unidades disponibles, **cuando** confirmo la venta de 1,
  **entonces** quedan 2 disponibles.
- **CA-2 · Dado** que queda 1 unidad disponible, **cuando** confirmo su venta,
  **entonces** quedan 0 y NexoShop no permite confirmar otro pedido de esa unidad.
- **CA-3 · Dado** que hay 1 unidad disponible, **cuando** intento confirmar la venta de 2,
  **entonces** la venta no se registra y veo "Disponibles: 1".

### HU-06 · Confirmar un pedido de WhatsApp

**Como** vendedora de WhatsApp, **quiero** confirmar un pedido y apartar sus unidades
**para** no prometer productos que ya no están disponibles.

- **CA-1 · Dado** que hay 3 unidades disponibles, **cuando** confirmo un pedido de 2,
  **entonces** se apartan 2 unidades y queda 1 disponible.
- **CA-2 · Dado** que ya se registró en el mostrador la venta de la última unidad, **cuando** intento confirmar un pedido de 1,
  **entonces** el pedido no se confirma y veo "Este producto ya no está disponible".
- **CA-3 · Dado** que queda 1 unidad, **cuando** confirmo un pedido de WhatsApp al mismo tiempo que otra persona
  confirma su venta en el mostrador, **entonces** solo una operación se completa y la persona que hizo la otra ve
  "Este producto ya no está disponible".

### HU-07 · Cancelar un pedido

**Como** vendedora, **quiero** cancelar un pedido y registrar el motivo
**para** liberar las unidades apartadas y saber por qué se canceló.

- **CA-1 · Dado** un pedido confirmado con 2 unidades apartadas y 1 disponible, **cuando** lo cancelo con el motivo
  "respuesta tardía", **entonces** el motivo queda registrado y hay 3 unidades disponibles.
- **CA-2 · Dado** un pedido confirmado, **cuando** intento cancelarlo sin indicar el motivo,
  **entonces** el pedido sigue confirmado, las unidades siguen apartadas y veo "Indica el motivo".
- **CA-3 · Dado** un pedido ya cancelado y 3 unidades disponibles, **cuando** intento cancelarlo otra vez,
  **entonces** siguen disponibles 3 unidades y veo "El pedido ya está cancelado".

## Administración

### HU-08 · Corregir las existencias

**Como** persona encargada de bodega, **quiero** corregir las existencias después de un conteo y registrar el motivo
**para** poder revisar las diferencias.

Falta saber por qué no coincidió el conteo en 4 casos (P1). En estos ejemplos no hay unidades apartadas.

- **CA-1 · Dado** que NexoShop indica 5 unidades y el conteo da 4, **cuando** registro 4 con el motivo "conteo físico",
  **entonces** quedan 4 disponibles y se guardan la cantidad anterior, la nueva, el motivo y quién hizo el cambio.
- **CA-2 · Dado** que NexoShop indica 5 unidades, **cuando** intento registrar 4 sin motivo,
  **entonces** siguen las 5 unidades y veo "Indica el motivo".

### HU-09 · Ver los pedidos completados y cancelados

**Como** dueña, **quiero** ver los pedidos de WhatsApp completados y los cancelados por motivo
**para** comprobar el objetivo O1 y los controles C1 y C2.

- **CA-1 · Dado** un periodo con 120 pedidos de WhatsApp, 90 completados y 30 cancelados (18 de ellos por falta
  de existencias y 6 por respuesta tardía), **cuando** consulto ese periodo, **entonces** veo 90 completados (75 %),
  18 cancelados por falta de existencias (15 %) y 6 por respuesta tardía (5 %), con el 100 % igual a los 120 pedidos.
- **CA-2 · Dado** un periodo sin pedidos, **cuando** lo consulto,
  **entonces** veo "No hay pedidos en este periodo".

### HU-10 · Acceder según el rol

**Como** dueña, **quiero** que cada persona acceda solo a lo que necesita **para** proteger la información de la tienda.

- **CA-1 · Dado** que inicié sesión como administradora, **cuando** abro las cancelaciones por motivo,
  **entonces** veo la información.
- **CA-2 · Dado** que una persona inició sesión como cliente, **cuando** intenta abrir las cancelaciones por motivo,
  **entonces** ve "No tienes permiso" y no se muestra la información.
- **CA-3 · Dado** que una persona no ha iniciado sesión, **cuando** consulta el catálogo,
  **entonces** puede ver los productos.

## Preguntas abiertas

P1 a P4 vienen del PRD. **P5 es nueva**: agrégala también al PRD.

| ID | Pregunta | Historia | Responsable |
|---|---|---|---|
| P1 | ¿Por qué no coincidió el conteo en 4 casos? | HU-08 | Bodega (por confirmar) |
| P2 | ¿Cómo se registrarán las ventas del mostrador si falla internet? | HU-05 | Dueña (por confirmar) |
| P3 | ¿Qué necesitan los clientes antes de comprar? | HU-01 a HU-04 | Dueña (por confirmar) |
| P4 | ¿Cuánto tiempo deben permanecer apartadas las unidades? | HU-03, HU-06 | **Respondida** (vendedora, 2026-12-23): en línea, 30 minutos; WhatsApp, la vendedora cancela a mano (P14) |
| P5 | ¿Qué pasa con el pedido y las unidades si el pago se rechaza? | HU-04 | **Respondida** (dueña, 2026-12-23): sigue pendiente, con sus unidades apartadas |
| P11 | ¿Solo la dueña cambia el catálogo, o también los operadores? (P6 a P10 están en otros documentos) | HU-10 | Dueña (por confirmar) |

## Historial

| Versión | Fecha | Cambio |
|---|---|---|
| 0.1 | 2026-11-30 | Primera propuesta para conversar |
| 0.2 | 2026-12-23 | HU-04 lista: P4 y P5 respondidas (lección 38) |
