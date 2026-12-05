# Agregar el catálogo de productos

## Why

La vendedora confirma pedidos de WhatsApp sin saber si quedan unidades: 18 de los 120 pedidos revisados (15 %)
se cancelaron por falta de existencias. Consultar la disponibilidad antes de confirmar (F-01, HU-01) es el primer paso
de la v0.1 para bajar esas cancelaciones al 5 % (O1).

## What Changes

- Buscar productos por nombre y avisar "No encontramos productos" si no hay ninguno (RF-01; HU-01: CA-1 a CA-3).
- Mostrar si cada producto encontrado está disponible o no disponible (RF-02; HU-01: CA-1 y CA-2).
- Permitir esta consulta sin iniciar sesión (RF-18).

### Fuera de este cambio

- Cargar los productos y las existencias iniciales (H-01): será otro cambio. Antes hay que responder P8.
- Mostrar cuántas unidades quedan o avisos como "Últimas unidades": RF-02 solo pide disponible o no disponible.
- Filtros, orden por precio y otros datos del producto: ningún requisito los pide.
- El carrito, los pedidos y las ventas (RF-03 a RF-15).

## Capabilities

### New Capabilities

- `catalogo`: buscar productos por nombre y ver si están disponibles.

### Modified Capabilities

Ninguna. Todavía no hay especificaciones en `openspec/specs/`.

## Impact

- Código: un módulo nuevo de catálogo. El cómo se decide en `design.md` (lección 20).
- Datos: necesita productos y existencias. Hasta que exista H-01, las pruebas usan datos de ejemplo.
- Requisitos no funcionales: RNF-01 (rendimiento de la búsqueda) se comprueba antes de que la tienda lo use.
