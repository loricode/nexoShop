# Flujo de compra · confirmar un pedido en línea (HU-03)

> Caso ficticio del curso: Tienda Aurora. **Estado:** propuesta 0.1, para revisar antes de construir HU-03.
> Usa las puertas que ya existen (lección 25). Lo que aún no está decidido queda marcado, no inventado.

```mermaid
sequenceDiagram
  autonumber
  actor C as Cliente
  participant W as Aplicación web
  participant P as pedidos
  participant I as inventario
  participant BD as PostgreSQL
  C->>W: Confirmar pedido (2 unidades)
  W->>P: POST /api/pedidos
  P->>I: apartar(productoId, 2)
  I->>BD: UPDATE existencia … WHERE unidades >= 2
  BD-->>I: filas cambiadas: 1 o 0
  alt alcanzan (1 fila)
    I-->>P: true
    P-->>W: pedido pendiente de pago
    W-->>C: Pedido confirmado
  else no alcanzan (0 filas)
    I-->>P: false
    P-->>W: sin unidades
    W-->>C: Este producto ya no está disponible
  end
  Note over C,BD: Pagar (HU-04) no está listo: si el pago se rechaza, ¿qué pasa con el pedido y las unidades? (P5)
```

## Por qué así

- **Un solo mensaje, `apartar`, revisa y descuenta** (RNF-05, HU-03 CA-3). Si el diagrama dibuja "¿hay unidades?" y después
  "descontar", dibuja el error de la lección 25: entre los dos mensajes entra otro pedido.
- **Las dos ramas** (`alt`): alcanzan o no alcanzan (HU-03 CA-1 y CA-2), con el mensaje que ve el cliente.
- **Varios productos, una transacción** (lección 37): se apartan en orden de `producto_id`; si uno no alcanza, se devuelve
  lo ya apartado y no queda ningún pedido. En otro orden, dos pedidos con los mismos productos se bloquean (*deadlock*).
- **El pago queda como pendiente (P5)**: el diagrama no inventa qué pasa si se rechaza.

## Reglas para escribir el diagrama

- Los nombres de los mensajes son los métodos reales de cada puerta: `node scripts/revisar-diagramas.mjs` lo comprueba.
- En Mermaid, `;` separa instrucciones: un `;` dentro de un mensaje lo corta. Escríbelo como `#59;` o redáctalo sin `;`.
- Antes de subirlo: `npx -p @mermaid-js/mermaid-cli mmdc -i docs/arquitectura/flujo-compra.md -o tmp/flujo-compra.md`.

## Historial

| Versión | Fecha | Cambio |
|---|---|---|
| 0.1 | 2026-12-05 | Primera propuesta para revisar |
| 0.2 | 2026-12-22 | Construido: `POST /api/pedidos`, todo o nada (lección 37) |
