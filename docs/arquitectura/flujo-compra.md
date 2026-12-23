# Flujo de compra · confirmar (HU-03) y pagar (HU-04)

> Caso ficticio del curso: Tienda Aurora. **Estado:** construido (lecciones 37 y 38).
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
```

## Pagar con la terminal de práctica (HU-04, lección 38)

```mermaid
sequenceDiagram
  autonumber
  actor C as Cliente
  participant W as Aplicación web
  participant P as pedidos
  participant G as pagos
  participant BD as PostgreSQL
  C->>W: Pagar (tarjeta de prueba)
  W->>P: POST /api/pedidos/{id}/pago + Idempotency-Key
  P->>BD: SELECT pedido … FOR UPDATE
  P->>G: anterior(pedidoId, clave)
  alt la clave ya se usó (doble clic, reintento)
    G-->>P: el mismo resultado
    P-->>W: la misma respuesta, sin cobrar
  else clave nueva y pedido pendiente
    P->>G: cobrar(pedidoId, monto, tarjeta, clave)
    G->>BD: INSERT pago (clave única)
    alt aprobado
      P->>BD: estado = pagado
      P-->>W: 200 pagado
    else rechazado
      P-->>W: 402, sigue pendiente (P5)
    end
  end
  Note over P,BD: Pagado o cancelado no se cobra: 409. A los 30 min sin pagar, se cancela solo y libera (P4)
```

## Por qué así

- **Un solo mensaje, `apartar`, revisa y descuenta** (RNF-05, HU-03 CA-3). Si el diagrama dibuja "¿hay unidades?" y después
  "descontar", dibuja el error de la lección 25: entre los dos mensajes entra otro pedido.
- **Las dos ramas** (`alt`): alcanzan o no alcanzan (HU-03 CA-1 y CA-2), con el mensaje que ve el cliente.
- **Varios productos, una transacción** (lección 37): se apartan en orden de `producto_id`; si uno no alcanza, se devuelve
  lo ya apartado y no queda ningún pedido. En otro orden, dos pedidos con los mismos productos se bloquean (*deadlock*).
- **Pagar bloquea la fila del pedido** (lección 38): si la vendedora cancela o vence el tiempo en el mismo instante, uno
  espera al otro y gana uno solo. Nunca queda pagado y cancelado, ni se cobra un pedido cancelado.
- **La clave del intento** (`Idempotency-Key`) la genera el navegador una vez por intento. Repetir la misma clave no
  vuelve a cobrar. La base lo respalda: `clave` es única y solo un pago aprobado por pedido.
- **Rechazado (P5, dueña 2026-12-23)**: el pedido sigue pendiente y las unidades apartadas, para intentar otra vez.

## Reglas para escribir el diagrama

- Los nombres de los mensajes son los métodos reales de cada puerta: `node scripts/revisar-diagramas.mjs` lo comprueba.
- En Mermaid, `;` separa instrucciones: un `;` dentro de un mensaje lo corta. Escríbelo como `#59;` o redáctalo sin `;`.
- Antes de subirlo: `npx -p @mermaid-js/mermaid-cli mmdc -i docs/arquitectura/flujo-compra.md -o tmp/flujo-compra.md`.

## Historial

| Versión | Fecha | Cambio |
|---|---|---|
| 0.1 | 2026-12-05 | Primera propuesta para revisar |
| 0.2 | 2026-12-22 | Construido: `POST /api/pedidos`, todo o nada (lección 37) |
| 0.3 | 2026-12-23 | Pagar con la terminal de práctica e idempotencia (lección 38) |
