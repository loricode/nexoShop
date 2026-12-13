# Base de datos de NexoShop

> **Estado:** entregable del módulo 6 (lecciones 28 a 31). PostgreSQL 17 con Flyway, esquema en la **versión 6**.
> El modelo está en [modelo-datos.md](arquitectura/modelo-datos.md); las decisiones, en las [ADR](adr/README.md).

## Arrancar y conectarse

```powershell
docker compose up -d --wait                                   # claves en .env (ver .env.example)
docker exec -it nexoshop-db-1 psql -U nexoshop -d nexoshop    # \dt tablas · \d producto columnas
```

- Desarrollo: `compose.yaml` (`postgres:17`, solo `127.0.0.1`, volumen `nexoshop_datos`). La app entra con el usuario
  `nexoshop`, dueño de su base; nunca como superusuario.
- Pruebas: Testcontainers con la misma imagen (`postgres:17`), una base vacía por cada ejecución.

## Migraciones

Flyway las aplica en orden al arrancar la app. **Una migración aplicada no se edita**: se crea la siguiente.

| Versión | Qué hace | Requisitos |
|---|---|---|
| V1 | `producto` (y `unaccent` para la búsqueda) | RF-01, D5 |
| V2 | `existencia`: las unidades pasan al inventario | RF-07, RNF-05, ADR 0002 |
| V3 | `usuario` | RF-16, RF-17, RNF-02 |
| V4 | `pedido` y `linea_pedido` | RF-05, RF-06, RF-08, RF-11, RF-15 |
| V5 | `correccion_existencia` | RF-13, RF-14 |
| V6 | `producto.precio` (opcional hasta P8) | HU-04 |

Antes de dar una migración por terminada, probarla también contra la base de desarrollo **con datos**: la base vacía de
las pruebas no muestra los `NOT NULL` que fallan con filas viejas (lección 30).

## Reglas en la base

- Dinero en `NUMERIC(12,2)`, nunca `FLOAT`. Fechas en `TIMESTAMPTZ`.
- Lo que el negocio prohíbe, también como restricción: `NOT NULL`, `CHECK` (con nombre cuando es una regla del negocio,
  como `pedido_cancelado_con_motivo`), `UNIQUE` y llaves foráneas **sin** `ON DELETE CASCADE`.
- Cada índice, con la consulta que lo necesita. PostgreSQL no indexa solo las llaves foráneas.

## Transacciones y concurrencia

PostgreSQL y Spring usan **READ COMMITTED**. Una transacción hace que una operación pase **completa o nada**
(`@Transactional` en Spring es `BEGIN … COMMIT`, y `ROLLBACK` si sale una excepción no controlada), pero **por sí sola
no impide** que dos personas decidan con el mismo dato viejo. Las reglas:

1. **Una operación del negocio, una transacción**, en la ventanilla del módulo que la hace:
   confirmar (pedido + líneas + apartar), cancelar (estado + liberar), corregir existencias (corrección + unidades).
2. **Nunca leer, comparar y guardar.** Revisar y cambiar en el mismo `UPDATE` condicional, y mirar cuántas filas cambió:
   - Apartar (RNF-05): `UPDATE existencia SET unidades = unidades - :n WHERE producto_id = :id AND unidades >= :n` → 0 filas = no alcanzan.
   - Cancelar (RF-12): `UPDATE pedido SET estado = 'cancelado', … WHERE id = :id AND estado <> 'cancelado'` → 0 filas =
     "El pedido ya está cancelado", y **no se liberan** las unidades.
3. Si hay que leer antes de escribir (por ejemplo, guardar la cantidad anterior de una corrección), leer con
   **`SELECT … FOR UPDATE`**: las demás esperan a que termine.
4. **No subir el nivel de aislamiento para "arreglar" una carrera**. Con `REPEATABLE READ` o `SERIALIZABLE`, la segunda
   transacción falla (`could not serialize access`) y el código tiene que reintentarla.
5. Un pedido con varios productos aparta **en orden de `producto_id`**. En orden distinto, dos pedidos se bloquean entre
   sí y PostgreSQL cancela uno (`deadlock detected`).
6. **Transacciones cortas**: nunca esperar al pago ni a una persona dentro de una transacción (cuánto quedan apartadas
   las unidades es P4).

## Cómo comprobarlo

Dos sesiones de `psql` reales, intercaladas paso a paso (con la base arriba, desde la raíz del repositorio):

```powershell
node scripts/dos-sesiones.mjs db/pruebas/carrera-leer-y-guardar.txt
```

| Guion (`db/pruebas/`) | Resultado esperado |
|---|---|
| `atomicidad.txt` | Sin transacción queda un pedido de 2 con la unidad sin apartar; con `BEGIN … ROLLBACK`, nada |
| `carrera-leer-y-guardar.txt` | La última unidad, **vendida dos veces** (vendidas 2, unidades 0) |
| `carrera-repeatable-read.txt` | La segunda falla: `could not serialize access due to concurrent update` |
| `carrera-for-update.txt` | La segunda espera, lee 0 y no vende |
| `carrera-update-condicional.txt` | La segunda espera el candado (`Lock · transactionid`) y cambia 0 filas |
| `interbloqueo.txt` · `interbloqueo-mismo-orden.txt` | `deadlock detected` · en el mismo orden, sin interbloqueo |
| `cancelar-dos-veces.txt` · `cancelar-una-vez.txt` | RF-12: 5 unidades (liberadas dos veces) · 3 unidades y "ya está cancelado" |

Los guiones usan los productos 101 y 102, que crea `db/pruebas/preparar.sql`; `db/pruebas/limpiar.sql` los borra.
La prueba automática de RNF-05 es `ApartarConcurrenteTest` (20 confirmaciones a la vez, 100 repeticiones).
Pasar estas pruebas aumenta la confianza, pero no demuestra que el error sea imposible.
