# Visión y objetivos · NexoShop

> Caso ficticio del curso: Tienda Aurora. En tu repositorio, guarda este archivo como `docs/producto/vision.md`.
>
> **Estado:** propuesta. Falta que la revisen la dueña, la vendedora y el encargado de bodega.

Parte de la [ficha del problema](problema.md) (lección 10).

## Visión

**Para** los clientes y el equipo de Tienda Aurora,
**que** necesitan saber qué productos están disponibles,
**NexoShop es** una tienda virtual con un registro de existencias compartido
**que** permite comprar y vender con información actualizada.
**A diferencia de** la hoja de cálculo que se actualiza al cierre,
NexoShop actualiza las existencias con cada venta registrada, **también las del mostrador**.

## Evidencia, decisión y apuesta

- **Evidencia:** 18 de 120 pedidos de WhatsApp se cancelaron por falta de existencias. En 14, la última unidad
  se vendió ese mismo día en el mostrador. [CSV de la lección 10]
- **Decisión:** construir una tienda virtual. El diagnóstico no demuestra que sea la única solución.
- **Apuesta:** si las ventas de todos los canales actualizan el mismo registro, habrá menos cancelaciones.
- **Consecuencia:** una página web que no incluya las ventas del mostrador **no resolvería** esos 14 casos.

## Usuarios objetivo

| Usuario | Qué necesita | Fuente |
|---|---|---|
| Cliente | Saber si el producto está disponible antes de comprar | **SUPUESTO:** falta entrevistar clientes |
| Vendedora (operadora) | Confirmar con información actualizada | E2.2, E2.3 |
| Bodega (operador) | Dejar de juntar las ventas a mano | E3.2, E3.3 |
| Dueña (administradora) | Reducir las cancelaciones y comprobar si funciona | E1.3; medirlo es **SUPUESTO** |

## Objetivo 1: menos cancelaciones por falta de existencias

Reducir los pedidos de WhatsApp cancelados por falta de existencias **del 15 % al 5 % o menos**,
en el **tercer mes completo** de uso de NexoShop.

| Letra | Pregunta | Respuesta |
|---|---|---|
| **S** · Específico | ¿Qué cambia y dónde? | Cancelaciones por falta de existencias en pedidos de WhatsApp |
| **M** · Medible | ¿Cómo se mide? | Cancelados por falta de existencias ÷ pedidos recibidos × 100 |
| **A** · Alcanzable | ¿Los datos lo permiten? | Con un volumen igual (120), exige evitar 12 de los 14 casos; no está garantizado |
| **R** · Relevante | ¿Qué problema atiende? | El motivo principal de cancelación: 18 de 30 |
| **T** · Con plazo | ¿Cuándo se revisa? | Al terminar el tercer mes completo de uso |

- **Línea base:** 18 de 120 (15 %), del 5 al 31 de octubre de 2026.
- **Fuente:** registro de pedidos de WhatsApp, con el motivo de cada cancelación.
- **Responsable:** la dueña (por confirmar). Revisión mensual.
- **Si el volumen cambia:** se compara el porcentaje y se muestran también las cantidades.

### Por qué no 0 %

Aunque se evitaran los 14 casos que apoyan la hipótesis, quedarían 4 de 120 (3,3 %) sin explicar.
Se puede comprobar con `node calcular-meta.mjs`.

## Indicadores de control

Evitan cumplir el objetivo **perjudicando otra cosa**, por ejemplo, confirmando menos pedidos.

| Indicador | Línea base | Límite |
|---|---|---|
| Pedidos de WhatsApp completados | 90 de 120 (75 %) | No baja del 75 % |
| Cancelados por respuesta tardía | 6 de 120 (5 %) | No sube del 5 % |

## Objetivo 2: pendiente de medir

Registrar a tiempo las ventas del mostrador es necesario para que la apuesta funcione, pero **no tenemos línea base**.
Primero mediremos cuánto tarda hoy en registrarse cada venta. Después definiremos la meta.

## Límites

- La línea base cubre unas cuatro semanas y no sabemos si octubre fue un mes normal.
- Comparar antes y después **no demuestra por sí solo** que NexoShop causó el cambio: pueden influir la temporada o el volumen.
- No prometemos eliminar todas las cancelaciones: 4 casos siguen sin explicación.

## Criterios de aceptación de este documento

- **Dado** un objetivo, **cuando** alguien pregunta cómo se mide, **entonces** encuentra la línea base, la meta, el plazo, la fuente y el responsable.
- **Dada** una meta, **cuando** se compara con los datos, **entonces** se puede comprobar si son compatibles.
- **Dada** una necesidad de usuario, **cuando** no tiene una fuente, **entonces** aparece como SUPUESTO.

## Próximo paso

Entrevistar a clientes, revisar este documento con el equipo de la tienda y definir el alcance en el PRD (lección 12).
