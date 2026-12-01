# Ficha del problema · NexoShop

> Caso ficticio del curso: Tienda Aurora. En tu repositorio, guarda este archivo como `docs/producto/problema.md`.

## Problema

Quienes venden por WhatsApp en Tienda Aurora confirman productos que ya no están disponibles,
porque consultan existencias desactualizadas. Del 5 al 31 de octubre de 2026 se cancelaron por esta razón
18 de 120 pedidos de WhatsApp (15 %).

## A quién afecta

- **Clientes:** reciben una confirmación y después una cancelación. [E1.3, E2.1]
- **Vendedora:** confirma sin información actualizada. [E2.2, E2.3]
- **Bodega:** reúne a mano las ventas de los dos canales. [E3.2]
- **Negocio:** se cancelaron pedidos por $2.070.000 COP. [CSV]

## Impacto medido

| Dato | Valor | Fuente |
|---|---|---|
| Pedidos de WhatsApp | 120 | CSV |
| Pedidos cancelados | 30 (25 %) | CSV |
| Cancelados sin existencias | 18 (15 % del total; 60 % de los cancelados) | CSV |
| Valor de esos 18 pedidos | $2.070.000 COP | CSV |

El valor de los pedidos cancelados **no es lo mismo que la utilidad perdida**: no descuenta costos y
algunos clientes pudieron comprar después.

## Los porqués

| Nº | ¿Por qué…? | Respuesta | Evidencia |
|---|---|---|---|
| 1 | ¿…se cancelan más pedidos? | No hay existencias al prepararlos | CSV: 18 de 30 |
| 2 | ¿…se confirman sin existencias? | Se confirma mirando una hoja desactualizada | E2.2, E2.3 |
| 3 | ¿…está desactualizada la hoja? | Se actualiza una vez al día, al cierre | E3.1 |
| 4 | ¿…se actualiza solo al cierre? | Las ventas se anotan por separado y se juntan a mano | E3.2 |
| 5 | ¿…se anotan por separado? | No hay un registro compartido que se actualice con cada venta | E3.3 |

## Causa principal probable

No hay un registro de existencias compartido que se actualice con cada venta.

- **A favor:** en 14 de los 18 casos, la última unidad se vendió ese mismo día en el mostrador, antes de confirmar. [CSV]
- **No lo explica todo:** en 4 de los 18 casos hubo una diferencia de conteo sin explicación. [CSV, E3.4]

## Lo que todavía no sabemos

- ¿Por qué no coincidió el conteo en esos 4 casos?
- ¿Cuántos clientes compraron después y cuántos no volvieron?
- ¿Octubre fue un mes normal? Solo tenemos datos de unas cuatro semanas.
- ¿Cuántas personas preguntaron y nunca hicieron un pedido? ¿Influyó el precio?

## Supuestos descartados o sin comprobar

- **"Se van por el precio":** no es el motivo principal de cancelación (3 de 30). No sabemos si influye en quienes nunca
  hicieron un pedido. [CSV, E1.2]
- **"Necesitamos una app":** es una posible solución, no el problema. Se evalúa después. [E1.1]

## Criterios de aceptación de esta ficha

- **Dado** que alguien lee una cifra, **cuando** busca de dónde sale, **entonces** encuentra su fuente y puede volver a calcularla.
- **Dado** que alguien lee la causa, **cuando** revisa la evidencia, **entonces** distingue qué está comprobado y qué falta por saber.
- **Dado** que alguien lee el problema, **cuando** busca una solución técnica en el enunciado, **entonces** no encuentra ninguna.

## Próximo paso

Revisar esta ficha con la dueña, la vendedora y el encargado de bodega antes de definir la visión del producto.
