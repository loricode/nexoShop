# Módulos de NexoShop · catálogo, inventario y pedidos

> Caso ficticio del curso: Tienda Aurora. En tu repositorio, guarda este archivo como `docs/arquitectura/modulos.md`.
>
> **Estado:** propuesta 0.1. Parte de la [vista general](vista-general.md) (lección 23) y de las reglas de los módulos
> de `CLAUDE.md` (lección 24).

## Cada módulo, dueño de algo

| Módulo | Es dueño de | Datos | No hace | Requisitos |
|---|---|---|---|---|
| **catalogo** | Qué se vende y cómo se encuentra | `producto` (id, nombre) | No sabe cuántas unidades hay | RF-01, RF-02, RF-18 |
| **inventario** | Cuántas unidades hay y quién las cambia | `existencia` (producto_id, unidades) | No sabe de pedidos ni de canales | RF-07, RF-11, RF-13, RNF-05 |
| **usuarios** | Las cuentas, los roles y la seguridad de la API | `usuario` | No sabe qué se vende | RF-16, RF-17, RNF-02 |
| **carrito** | El cálculo del carrito: precio de hoy, unidades y subtotal | Ninguno: el carrito lo guarda el navegador | No aparta unidades ni decide precios | RF-03, RF-04, RF-05 |
| **pedidos** | Los pedidos de los tres canales y su estado | `pedido`, `linea_pedido` | No cambia unidades: se las pide al inventario | RF-06, RF-07, RF-09, RF-10, RF-11, RF-12 |
| **pagos** | Cobrar una sola vez por intento (idempotencia) | `pago` (sin el número de tarjeta) | No sabe de estados ni de unidades | RF-08 |

Regla para decidir: **cada dato tiene un solo dueño**, y solo el dueño lo cambia. Las existencias se mueven
del catálogo al inventario porque las cambian tres canales y las correcciones de bodega (migración `V2__mover_existencias_a_inventario.sql`).

## Las ventanillas (API interna)

| Módulo | Puerta | Qué ofrece |
|---|---|---|
| catalogo | `CatalogoServicio` | `buscar(texto)` → `ProductoEncontrado(id, nombre, disponible)`, `enVenta(ids)` → `ProductoEnVenta(id, nombre, precio)` |
| usuarios | `@SoloAdministrador`, `@SoloCliente`, `@SoloOperador`, `@ClienteUOperador`, `Usuarios` | El guardia de una operación: solo ese rol ([permisos](../seguridad/permisos.md)); `id(usuario)`: de quién es el token |
| inventario | `Inventario` | `disponible(productoId)`, `hayUnidades(productoId, cantidad)`, `unidades(productos)`, `apartar(productoId, cantidad)`, `liberar(productoId, cantidad)` |
| pagos | `Pagos` | `anterior(pedidoId, clave)` → el resultado si esa clave ya se usó; `cobrar(pedidoId, monto, tarjeta, clave)` |
| pedidos | (ninguna todavía) | Nadie usa pedidos desde otro módulo. Los reportes (HU-09) los conocerán por eventos |

La puerta responde lo necesario (sí o no) y **no entrega entidades** ni repositorios.

`Inventario.apartar` revisa y descuenta **en un solo `UPDATE`** (`… WHERE unidades >= :cantidad`). La primera versión leía,
comparaba y guardaba en Java: con 20 confirmaciones a la vez sobre 1 unidad, apartó hasta **10** y dejó 0 unidades
(falló 100 de 100 repeticiones; el `CHECK (unidades >= 0)` no lo detecta). Con el `UPDATE`: 0 de 100.

## Dependencias

```mermaid
flowchart LR
  catalogo -->|disponible| inventario
  catalogo -->|SoloAdministrador| usuarios
  carrito -->|enVenta| catalogo
  carrito -->|unidades| inventario
  carrito -->|SoloCliente| usuarios
  pedidos -->|apartar · unidades · liberar| inventario
  pedidos -->|enVenta| catalogo
  pedidos -->|id · SoloCliente · SoloOperador| usuarios
  pedidos -->|anterior · cobrar| pagos
```

Generado también por Spring Modulith (`Documenter`, en `ModularidadTest`): `target/spring-modulith-docs/components.puml`.
Sin ciclos: `./mvnw test -Dtest=ModularidadTest`.

## ¿Llamada o evento?

| Pregunta | Usa | Ejemplo |
|---|---|---|
| ¿Necesito la respuesta para seguir? | **Llamada** a la puerta | Confirmar un pedido necesita saber si se apartaron las unidades |
| ¿Debe pasar en la misma transacción? | **Llamada** | Cancelar un pedido y liberar sus unidades (RF-11) |
| ¿Solo aviso, y no sé (ni me importa) quién escucha? | **Evento** | "Pedido confirmado" → reportes (HU-09) cuenta los pedidos |

**Un evento también es una dependencia:** quien escucha conoce el tipo del evento. Si el inventario escuchara
`pedidos.PedidoCancelado`, como pedidos ya usa el inventario, habría un ciclo (probado: `Cycle detected: Slice inventario -> Slice pedidos -> Slice inventario`).

## Próximos módulos (sin construir)

| Módulo | Historia | Dependerá de |
|---|---|---|
| reportes | HU-09 | eventos de pedidos y ventas |

## Pendientes

- **P2** (mostrador sin internet): si se responde que sí, cambia cómo ventas usa el inventario.
- **P4** (cuánto tiempo quedan apartadas las unidades): afecta `apartar` y `liberar`.

## Historial

| Versión | Fecha | Cambio |
|---|---|---|
| 0.1 | 2026-12-05 | Primera propuesta para revisar |
| 0.2 | 2026-12-22 | Pedidos de los tres canales: las ventas del mostrador son pedidos, sin módulo ventas (lección 37) |
