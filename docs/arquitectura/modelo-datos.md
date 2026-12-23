# Modelo de datos de NexoShop · entidad-relación 0.1

> **Estado:** propuesta 0.1 (lección 29). Sale de los requisitos (`docs/producto/requisitos.md`) y respeta las ADR 0001 y
> 0002. Tablas creadas: `producto` y `existencia` (V1, V2); `usuario`, `pedido`, `linea_pedido`, `correccion_existencia`
> y `producto.precio` (V3 a V6, lección 30). `categoria` y `producto.categoria_id` (V7, lección 32, P9 respondida); `precio` es opcional hasta P8.
> `pago` (V8, lección 38). V9 cierra un hueco de V4: un cancelado con motivo `NULL` pasaba el `CHECK`.

```mermaid
erDiagram
  PRODUCTO ||--|| EXISTENCIA : "tiene"
  CATEGORIA |o--o{ PRODUCTO : "agrupa (RF-19)"
  PEDIDO ||--|{ LINEA_PEDIDO : "contiene"
  PRODUCTO ||--o{ LINEA_PEDIDO : "aparece en"
  USUARIO |o--o{ PEDIDO : "registra"
  PEDIDO ||--o{ PAGO : "se intenta pagar con"
  PRODUCTO ||--o{ CORRECCION_EXISTENCIA : "se corrige con"
  USUARIO ||--o{ CORRECCION_EXISTENCIA : "hace"
  PRODUCTO {
    bigint id PK
    varchar nombre "RF-01"
    numeric precio "SUPUESTO, P8"
    bigint categoria_id FK "RF-19"
  }
  EXISTENCIA {
    bigint producto_id PK, FK
    int unidades "mayor o igual a 0"
  }
  CATEGORIA {
    bigint id PK
    varchar nombre UK
  }
  PEDIDO {
    bigint id PK
    varchar canal "web, whatsapp, mostrador"
    varchar estado "ver estados-pedido.md"
    varchar motivo_cancelacion "RF-11"
    timestamptz creado_en "RF-15"
    bigint usuario_id FK
  }
  LINEA_PEDIDO {
    bigint pedido_id PK, FK
    bigint producto_id PK, FK
    int cantidad "1 o mas, RF-05"
    numeric precio_unitario "el de ese dia"
  }
  PAGO {
    bigint id PK
    bigint pedido_id FK
    varchar clave UK "Idempotency-Key"
    varchar resultado "aprobado, rechazado"
    numeric monto
    timestamptz creado_en
  }
  USUARIO {
    bigint id PK
    varchar usuario UK
    varchar hash_contrasena "RNF-02"
    varchar rol "RF-17"
  }
  CORRECCION_EXISTENCIA {
    bigint id PK
    bigint producto_id FK
    int anterior "RF-14"
    int nueva "RF-14"
    varchar motivo "RF-13"
    bigint usuario_id FK "quien, RF-14"
    timestamptz hecha_en
  }
```

## De dónde sale cada entidad

| Entidad | Sale de | Módulo (ADR 0001) |
|---|---|---|
| `PRODUCTO` | RF-01, RF-02 | catalogo |
| `EXISTENCIA` | RF-07, RF-13 · ADR 0002 (ya existe) | inventario |
| `PEDIDO` | RF-06, RF-08 a RF-12, RF-15 | pedidos |
| `LINEA_PEDIDO` | Un pedido tiene varios productos y un producto está en varios pedidos (N:M) | pedidos |
| `USUARIO` | RF-16, RF-17, RNF-02 | (módulo 8, seguridad) |
| `CORRECCION_EXISTENCIA` | RF-13, RF-14 | inventario |
| `PAGO` | RF-08, P5 · un intento por clave de idempotencia; un solo aprobado por pedido (índice único parcial) | pagos |
| `CATEGORIA` | RF-19 (P9 respondida) | catalogo |

## Relaciones

| Relación | Cardinalidad | Por qué |
|---|---|---|
| Producto · existencia | 1 a 1 | Cada producto tiene un solo registro de unidades (RNF-05, ADR 0002) |
| Pedido · producto | N a M, con `LINEA_PEDIDO` | La línea guarda lo que es de los dos: cantidad y precio de ese día |
| Producto · corrección | 1 a N | Cada conteo que no coincide deja una corrección (RF-14) |
| Usuario · corrección | 1 a N | RF-14 pide guardar quién la hizo |
| Usuario · pedido | 0 o 1 a N | Un pedido de WhatsApp o del mostrador lo registra una persona del equipo; uno en línea, el cliente |
| Categoría · producto | 0 o 1 a N | RF-19: cada producto en una categoría como máximo; los productos que ya existían no tienen |

## Decisiones

- **Una fila por producto en cada pedido** (primera forma normal). Una lista dentro de una columna
  (`'Café x2, Panela x1'`) no se puede sumar ni relacionar: probado en la lección 29, respondió 2 cuando eran 4 cafés.
- **El nombre del producto no se copia** al pedido: se consulta por `producto_id`.
- **El precio sí se copia** a `LINEA_PEDIDO.precio_unitario`: es el precio de ese día, no el de hoy. Probado: el mismo
  pedido daba 36.000 con el precio de ese día y 42.000 con el de hoy.
- **El total del pedido no se guarda**: se calcula con las líneas.
- **Las ventas del mostrador son pedidos** con `canal = 'mostrador'`: así RF-07 se cumple igual para los tres canales.
- **El carrito no va en la base** por ahora: RF-03 no aparta unidades ni pide guardarlo entre sesiones (revisar con P3).
  Lo guarda el navegador y `POST /api/carrito` lo calcula (lección 36).

## Fuera del modelo, a propósito

| Entidad | Por qué no |
|---|---|
| Cupón, reseña | Ningún requisito las pide |
| Envío | El PRD deja las empresas de envío fuera de la primera versión |
| Número de tarjeta | Nunca se guarda ni se registra: la terminal de práctica decide con él y lo olvida |
| Cliente con dirección | RF-16 pide iniciar sesión; no hay requisito de direcciones |

## Preguntas nuevas

| ID | Pregunta | Afecta | Responsable |
|---|---|---|---|
| P8 | ¿Quién fija los precios, cuándo cambian y si incluyen impuestos? Ningún requisito habla de precio | `PRODUCTO.precio`, HU-04 | Dueña (por confirmar) |
| P9 | ¿Cómo agrupan los productos (categorías, marcas)? ¿Se busca o se navega por grupo? | `CATEGORIA` | **Respondida** (2026-12-12): ver RF-19 |
| P10 | ¿Cuándo un pedido de WhatsApp está "completado" (pagado, entregado)? RF-15 lo cuenta, pero ningún estado lo define | `PEDIDO.estado`, RF-15 | Vendedora (por confirmar) |
