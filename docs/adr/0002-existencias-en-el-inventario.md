# ADR 0002 · Las existencias son del inventario, y se apartan en un solo paso

- **Estado:** Aceptada
- **Fecha:** 2026-12-05
- **Decidieron:** equipo de NexoShop
- **Reemplaza a:** D4 del diseño `agregar-catalogo-productos` (tabla `producto (id, nombre, existencias)`), archivado en OpenSpec
- **Relacionada con:** RNF-05, RF-07, HU-03 CA-3, [ADR 0001](0001-monolito-modular.md), [módulos](../arquitectura/modulos.md)

## Contexto

- D4 guardó las existencias en la tabla del catálogo, y avisó: "las unidades apartadas (HU-06) revisarán D4".
- Las existencias las cambian tres canales y las correcciones de bodega: su dueño natural es el inventario.
- Medido en la lección 25: leer, comparar y guardar en Java apartó hasta **10** veces 1 unidad, con 20 confirmaciones
  a la vez (falló 100 de 100 repeticiones). El `CHECK (unidades >= 0)` no lo detectó.

## Decisión

- Las existencias viven en la tabla `existencia` del módulo `inventario` (migración `V2__mover_existencias_a_inventario.sql`).
- Solo `Inventario` las cambia. `apartar` revisa y descuenta en **un solo `UPDATE … WHERE unidades >= :cantidad`**.
- `Existencia` no tiene `setUnidades`.

## Alternativas descartadas

| Alternativa | Por qué no |
|---|---|
| Dejarlas en `producto` (D4) | Dos módulos cambiarían el mismo dato |
| Leer, comparar y guardar en Java | 100 de 100 repeticiones fallan (lección 25) |

## Consecuencias

**A favor**

- Con el `UPDATE` condicional: 0 de 100 repeticiones fallan.
- El catálogo ya no puede cambiar unidades.

**En contra**

- El catálogo pregunta `disponible` al inventario en cada búsqueda.
- Los diseños archivados de OpenSpec todavía dicen D4: **manda esta ADR**.

## Cómo se comprueba

```powershell
./mvnw test -Dtest=ApartarConcurrenteTest   # desde backend/: 1 unidad, 20 a la vez, 100 repeticiones
```

## Cuándo revisarla

- Cuando se responda P4 (cuánto tiempo quedan apartadas las unidades).
