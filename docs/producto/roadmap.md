# Roadmap · NexoShop

> Caso ficticio del curso: Tienda Aurora. En tu repositorio, guarda este archivo como `docs/producto/roadmap.md`.
>
> **Estado:** propuesta 0.1. Falta que la revisen la dueña, la vendedora, bodega, quienes venden en el mostrador,
> clientes y quienes construirán NexoShop.

Parte del [PRD](prd.md) (lección 12), las [historias](historias.md) (lección 13) y los [requisitos](requisitos.md) (lección 14).

- **Este roadmap no es una promesa y no tiene fechas.** Muestra el orden propuesto, el resultado que buscamos y lo que falta decidir.
- **La primera versión completa del PRD es v1.0.** v0.1 y v0.2 son entregas intermedias.
- **El orden del roadmap no es el orden de las lecciones.** El curso sigue un orden para aprender; el roadmap, un orden para entregar valor.

## Qué queremos comprobar primero

**Apuesta:** si las ventas de todos los canales actualizan el mismo registro, habrá menos cancelaciones (visión, lección 11).

Hoy, los canales del problema son el **mostrador** y **WhatsApp**. Por eso, el MVP (producto mínimo viable) une primero esos dos.
**La compra en línea no es necesaria para empezar a comprobar esta apuesta.** Sigue en el plan por la decisión D1 y llega en la v0.2.

## Resumen

| Versión | Resultado que buscamos | Incluye | Puntos |
|---|---|---|---|
| **v0.1** · Ahora · MVP | El mostrador y WhatsApp usan las mismas existencias | H-01, HU-01, HU-05, HU-06, HU-07, HU-08, HU-09, HU-10 | 23 de 25 |
| **v0.2** · Después | Los clientes pueden comprar en línea con esas mismas existencias | HU-02, HU-03, HU-04 | 11 de 25 |
| **v1.0** · Más adelante | La primera versión del PRD está completa y comprobada | Lo pendiente de las versiones anteriores, las mejoras aprobadas y la comprobación de todos los requisitos | Por estimar |

Los **puntos** comparan el esfuerzo entre elementos. No son horas. Estos puntos y la capacidad de 25 puntos por versión
son **ejemplos**: debe estimarlos el equipo que construirá NexoShop.

No hace falta llenar los 25 puntos. La v0.2 puede cambiar con lo que aprendamos de la v0.1.

## v0.1 · Prioridades con MoSCoW

La prioridad se refiere **solo a la v0.1**. Algo que queda fuera de esta versión puede ser un "Debe" en la siguiente.

| Prioridad | Elemento | Puntos | Necesita | Por qué |
|---|---|---|---|---|
| **Debe** | H-01 · Cargar los productos y las existencias iniciales | 3 | — | Sin datos iniciales, no hay nada que consultar o vender |
| **Debe** | HU-10 · Acceder según el rol | 3 | — | Las operaciones internas requieren una cuenta y permisos (D2) |
| **Debe** | HU-01 · Consultar la disponibilidad | 2 | H-01 | La vendedora consulta antes de confirmar |
| **Debe** | HU-05 · Registrar una venta del mostrador | 3 | H-01, HU-10 | En 14 de 18 casos, la última unidad se vendió allí |
| **Debe** | HU-06 · Confirmar un pedido de WhatsApp | 5 | HU-01, HU-10 | Es el canal donde ocurren las cancelaciones |
| **Debe** | HU-07 · Cancelar un pedido | 2 | HU-06 | Sin ella, las unidades de los pedidos cancelados seguirían apartadas |
| **Debe** | HU-08 · Corregir las existencias | 2 | H-01, HU-10 | El conteo no coincidió en 4 de 18 casos; sin correcciones, el registro sería cada vez menos confiable |
| **Debería** | HU-09 · Ver los pedidos completados y cancelados | 3 | HU-06, HU-07 | Es importante, pero hay una alternativa temporal: seguir usando el registro actual de pedidos para calcular las métricas |
| **Podría** | Ninguno | 0 | — | No hace falta usar todas las categorías |
| **No en la v0.1** | HU-02, HU-03 y HU-04 | — | — | No son necesarias para empezar a comprobar la apuesta; están en la v0.2 |

- **Total:** los "Debe" suman 20 puntos y el "Debería", 3. En total son **23 de 25**, con un margen de 2.
- **Si falta capacidad:** HU-09 pasa a la v0.2 y las métricas se siguen calculando con el registro actual. Las historias "Debe" no se recortan sin volver a revisar el objetivo.

**H-01 es un habilitador:** un trabajo necesario para que otras historias funcionen. No estaba en el PRD ni en las historias:
apareció al preguntar de dónde saldrían los productos. Antes de construirlo, hay que agregarlo al PRD y escribir sus criterios.

Para revisar los puntos y las dependencias:

```sh
node revisar-plan.mjs puntos plan-3.json
node revisar-plan.mjs dependencias plan-3.json
```

Un orden posible: H-01 → HU-01 → HU-10 → HU-05 → HU-06 → HU-07 → HU-08 → HU-09. **No es el único**:
por ejemplo, HU-10 podría ir antes que HU-01.

## Condiciones de cada versión

### v0.1

| Momento | Qué se necesita |
|---|---|
| **Antes de construir cada parte** | Entrevistar a quienes venden en el mostrador y probar el registro con ellos (R1) · Responder P2 y P9 (HU-05 y HU-08), P4 (HU-06), P8 (H-01) y P10 (HU-06 y HU-09) |
| **Antes de que la tienda la use** | Comprobar los requisitos relacionados, incluidos RNF-01, RNF-02 y RNF-05 (por ahora, con mostrador y WhatsApp) · Responder P6 y P7, y completar y comprobar RNF-03 y RNF-06 · Hacer un conteo físico y revisar la carga inicial |
| **Durante el uso** | Comparar la caja con NexoShop (R1) y revisar las correcciones del conteo (P1, R3) |
| **Al terminar el tercer mes completo de uso** | Revisar O1, C1 y C2 con la dueña. Si el objetivo no se cumple, investigar por qué antes de ampliar el producto |

### v0.2

- **Antes de construir:** entrevistar a clientes (P3, R2), responder P5 y volver a revisar P4 para los pedidos en línea.
- **Antes de usarla:** comprobar RNF-04 y volver a comprobar los demás RNF. Para RNF-05, incluir los pedidos en línea.
- **Si las entrevistas no muestran interés:** la dueña vuelve a evaluar D1 antes de construirla.
- **No hay que esperar los tres meses** para empezarla. Esperar o construir mientras se mide la v0.1 es una decisión de la dueña:
  si la v0.2 se lanza antes de terminar la medición, será más difícil saber qué causó el cambio.

### v1.0

- Todas las funciones del PRD (F-01 a F-08) cumplen sus criterios.
- Los seis requisitos no funcionales están definidos y comprobados.
- Las preguntas abiertas están respondidas, o la dueña aprobó por escrito dejarlas para después.

## No por ahora

El programa de puntos, las recomendaciones con IA, los pagos reales, la aplicación móvil nativa, la conexión automática con la caja,
la facturación, la contabilidad y las empresas de envío siguen **fuera de la primera versión**, por los motivos del PRD.
Se pueden volver a evaluar con nueva evidencia.

## Preguntas abiertas

P1 a P7 vienen de los documentos anteriores. **P8, P9 y P10 son nuevas**: agrégalas también al PRD.
Aparecieron al recorrer paso a paso un día en la tienda.

| ID | Pregunta | Afecta | Responsable |
|---|---|---|---|
| P1 | ¿Por qué no coincidió el conteo en 4 casos? | v0.1 · HU-08 | Bodega (por confirmar) |
| P2 | ¿Cómo se registrarán las ventas del mostrador si falla internet? | v0.1 · HU-05 | Dueña (por confirmar) |
| P3 | ¿Qué necesitan los clientes antes de comprar? | v0.2 | Dueña (por confirmar) |
| P4 | ¿Cuánto tiempo deben permanecer apartadas las unidades? | v0.1 · HU-06 y v0.2 · HU-03 | Vendedora (por confirmar) |
| P5 | ¿Qué pasa con el pedido y las unidades si el pago se rechaza? | v0.2 · HU-04 | Dueña (por confirmar) |
| P6 | ¿En qué horario debe funcionar NexoShop y cuánto tiempo puede estar fuera de servicio? | v0.1 · RNF-03 | Dueña (por confirmar) |
| P7 | ¿Cuántos datos se podrían perder y en cuánto tiempo se deben recuperar? | v0.1 · RNF-06 | Dueña (por confirmar) |
| P8 | ¿Quién prepara y revisa la carga inicial de productos y existencias? | v0.1 · H-01 | Bodega (por confirmar) |
| P9 | ¿Cómo se registra la mercancía nueva que llega? | v0.1 · HU-08 o una historia nueva | Bodega (por confirmar) |
| P10 | ¿Quién marca un pedido como completado, cuándo lo hace y qué pasa con sus unidades apartadas? | v0.1 · HU-06 y HU-09, o una historia nueva | Vendedora (por confirmar) |

Las respuestas a P9 y P10 pueden agregar historias y cambiar los puntos. **Hay que volver a revisar el plan antes de empezar la v0.1**.

## Cuándo revisar este roadmap

Al terminar cada versión, al responder una pregunta que cambie el alcance o cuando aparezca nueva evidencia.
Cada cambio indica qué entra, qué sale y por qué.

## Historial

| Versión | Fecha | Cambio |
|---|---|---|
| 0.1 | 2026-11-30 | Primera propuesta para revisar |
