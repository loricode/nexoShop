# Estados del pedido · la orden de trabajo

> Caso ficticio del curso: Tienda Aurora. **Estado:** 0.2 (lecciones 37 y 38). En el código: `EstadoPedido`, y
> `EstadoPedidoTest` prueba las 9 combinaciones. En la base: `CHECK (estado IN ('pendiente_pago', 'pagado', 'cancelado'))` (V4).

```mermaid
stateDiagram-v2
  [*] --> pendiente_pago: confirmar en línea o por WhatsApp (RF-06, RF-10)
  [*] --> pagado: venta del mostrador (RF-09, P13)
  pendiente_pago --> pagado: pago simulado aprobado (RF-08)
  pendiente_pago --> pendiente_pago: pago rechazado (P5)
  pendiente_pago --> cancelado: la vendedora, con motivo (RF-11)
  pendiente_pago --> cancelado: en línea, 30 min sin pagar (P4)
  pagado --> [*]
  cancelado --> [*]
```

## Reglas

- **Lo que no está dibujado, no se puede.** Un pedido cancelado no vuelve: sus unidades ya se liberaron (RF-12).
- **No hay "cambiar estado"**: hay acciones (confirmar, pagar, cancelar) y cada una revisa sus reglas. Un `PATCH` que acepta
  cualquier estado deja que un cliente marque su pedido como pagado: probado con el borrador de la lección 37.
- **El estado inicial lo decide el canal** (`Canal`), y el canal, la ruta y el rol. Nunca el cuerpo del pedido.
- **Cada acción bloquea la fila** (`PedidoRepositorio.paraCambiar`, `SELECT … FOR UPDATE`): pagar, cancelar y vencer pueden
  llegar en el mismo instante; el segundo espera y encuentra el estado nuevo. Un pedido nunca queda pagado y cancelado,
  y sus unidades se liberan una vez. Probado con 20 cancelaciones a la vez (`CancelarYPagarConcurrenteTest`).
- **Pagado no se cancela** (P12, dueña 2026-12-23): la devolución del dinero la hace la dueña aparte.

## Sin decidir (no se inventa)

| Pregunta | Qué cambiaría |
|---|---|
| P10 · ¿Cuándo un pedido de WhatsApp está "completado"? | Un estado nuevo, o contar los pagados |
| P13 · ¿La venta del mostrador queda pagada al registrarla? | La flecha de entrada a `pagado` |
| P14 · ¿Cómo paga un cliente de WhatsApp? ¿Vence su pedido? | Un vencimiento para WhatsApp, o un pago que registra la vendedora |

## Historial

| Versión | Fecha | Cambio |
|---|---|---|
| 0.1 | 2026-12-22 | Primera propuesta para revisar |
| 0.2 | 2026-12-23 | P4, P5 y P12 respondidas: rechazo, vencimiento y pagado sin cancelar (lección 38) |
