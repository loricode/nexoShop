# Design

## Context

- NexoShop todavía no tiene código del backend: este cambio crea su primer módulo. La motivación está en `proposal.md` (Why)
  y el comportamiento, en `specs/catalogo/spec.md`.
- Restricciones: monolito modular (CLAUDE.md), Java 21 con Spring Boot y PostgreSQL.
- H-01 (carga inicial) es otro cambio: hasta entonces, las pruebas usan datos de ejemplo.

## Goals / Non-Goals

**Goals:**

- Una consulta pública, de solo lectura, para buscar productos por nombre y saber si están disponibles.
- Responder "disponible" o "no disponible" sin exponer cuántas unidades hay.

**Non-Goals:**

- Paginación, caché e índices de búsqueda de texto: se revisan al comprobar RNF-01.
- Unidades apartadas: no existen todavía (HU-06).

## Decisions

### D1 · Un módulo `catalogo` dentro del monolito

Capas: controlador (HTTP) → servicio (reglas) → repositorio (datos). Otros módulos solo usarán su servicio, nunca su tabla.
**Alternativa:** un microservicio de catálogo. **Descartada:** agrega red, despliegue y datos separados sin un problema que lo justifique.

### D2 · `GET /api/catalogo/productos?nombre={texto}`

- `200` con `[{ "id": 1, "nombre": "Camiseta Azul", "disponible": true }]`.
- `200` con `[]` si no hay coincidencias. El aviso "No encontramos productos" lo muestra la interfaz.
- Sin autenticación (RF-18).

**Alternativa:** `404` cuando no hay resultados. **Descartada:** no encontrar productos no es un error.

### D3 · La respuesta devuelve `disponible`, no `existencias`

`disponible = existencias >= 1` se calcula en el servicio.
**Alternativa:** devolver el número y que el frontend decida. **Descartada:** la propuesta deja fuera mostrar cuántas unidades quedan
y cualquiera podría leer las existencias en la respuesta.

### D4 · Tabla `producto (id, nombre, existencias)`

`existencias` es un entero mayor o igual que 0. Se crea con una migración.
**Alternativa:** una tabla de inventario separada desde ahora. **Descartada por ahora:** la necesitaremos con las unidades apartadas (HU-06);
ese cambio revisará D3 y D4.

### D5 · Buscar sin distinguir mayúsculas: `ILIKE`

`WHERE nombre ILIKE '%' || :texto || '%'`, con el texto como parámetro (nunca concatenado en la consulta).
La dueña decidió que las mayúsculas no importen (P11, caso ficticio). Por eso la especificación tiene un escenario nuevo:
"Buscar sin distinguir mayúsculas".
**Alternativa:** `LIKE`. **Descartada:** buscar "camiseta azul" no encuentra "Camiseta Azul" (prueba: `probar-busqueda.mjs`).

## Risks / Trade-offs

- [Muchos productos] La búsqueda con `%texto%` no aprovecha los índices normales → medir con RNF-01; si no cumple, evaluar un índice trigram.
- [Unidades apartadas] Con HU-06, "disponible" dejará de ser `existencias >= 1` → ese cambio revisa D3 y D4.
