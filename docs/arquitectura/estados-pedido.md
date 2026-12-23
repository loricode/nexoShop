# Estados del pedido · la orden de trabajo

> Caso ficticio del curso: Tienda Aurora. **Estado:** propuesta 0.1 (lección 37). En el código: `EstadoPedido`, y
> `EstadoPedidoTest` prueba las 9 combinaciones. En la base: `CHECK (estado IN ('pendiente_pago', 'pagado', 'cancelado'))` (V4).

```mermaid
stateDiagram-v2
  [*] --> pendiente_pago: confirmar en línea o por WhatsApp (RF-06, RF-10)
  [*] --> pagado: venta del mostrador (RF-09, P13)
  pendiente_pago --> pagado: pago simulado aprobado (RF-08)
  pendiente_pago --> cancelado: cancelar con motivo (RF-11)
  pagado --> [*]
  cancelado --> [*]
```

## Reglas

- **Lo que no está dibujado, no se puede.** Un pedido cancelado no vuelve: sus unidades ya se liberaron (RF-12).
- **No hay "cambiar estado"**: hay acciones (confirmar, pagar, cancelar) y cada una revisa sus reglas. Un `PATCH` que acepta
  cualquier estado deja que un cliente marque su pedido como pagado: probado con el borrador de la lección 37.
- **El estado inicial lo decide el canal** (`Canal`), y el canal, la ruta y el rol. Nunca el cuerpo del pedido.

## Sin decidir (no se inventa)

| Pregunta | Qué cambiaría |
|---|---|
| P10 · ¿Cuándo un pedido de WhatsApp está "completado"? | Un estado nuevo, o contar los pagados |
| P12 · ¿Se puede cancelar un pedido pagado? | La flecha `pagado --> cancelado`, y qué pasa con el dinero |
| P13 · ¿La venta del mostrador queda pagada al registrarla? | La flecha de entrada a `pagado` |
| P4 · ¿Cuánto tiempo quedan apartadas las unidades? | Una cancelación automática de `pendiente_pago` (lección 38) |

## Historial

| Versión | Fecha | Cambio |
|---|---|---|
| 0.1 | 2026-12-22 | Primera propuesta para revisar |
