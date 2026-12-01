# PRD · NexoShop, primera versión

> Caso ficticio del curso: Tienda Aurora. En tu repositorio, guarda este archivo como `docs/producto/prd.md`.
>
> **Estado:** propuesta 0.1. Falta que la revisen la dueña, la vendedora, bodega y quienes venden en el mostrador.
> **Responsable del documento:** la dueña (por confirmar).

PRD significa *Product Requirements Document*: documento de requisitos del producto. Explica **por qué**, **para quién**
y **qué** se construirá. El **cómo** (tecnología, base de datos y arquitectura) se define después.

## Contexto

En Tienda Aurora, los pedidos de WhatsApp se confirman con una hoja que se actualiza al cierre. Del 5 al 31 de octubre de 2026
se cancelaron por falta de existencias **18 de 120** (15 %). En **14** de esos 18 casos, la última unidad se vendió ese mismo día
en el **mostrador**. Los otros 4 tuvieron una diferencia de conteo sin explicar.

Fuentes: [problema.md](problema.md) (lección 10) y [vision.md](vision.md) (lección 11).

## Usuarios

| Usuario | Rol en NexoShop | Necesidad | Fuente |
|---|---|---|---|
| Cliente | Cliente | Saber si un producto está disponible | **SUPUESTO:** falta entrevistar clientes |
| Vendedora de WhatsApp | Operadora | Confirmar con información actualizada | E2.2, E2.3 |
| Quien vende en el mostrador | Operador | Registrar cada venta sin demorar al cliente | **SUPUESTO:** falta entrevistar |
| Bodega | Operador | Dejar de juntar las ventas a mano | E3.2, E3.3 |
| Dueña | Administradora | Reducir las cancelaciones y comprobar si funciona | E1.3; comprobarlo es **SUPUESTO** |

## Objetivo y métricas

| ID | Objetivo, control o decisión |
|---|---|
| O1 | Reducir los pedidos de WhatsApp cancelados por falta de existencias del 15 % al 5 % o menos, en el tercer mes completo de uso |
| C1 | Control: los pedidos de WhatsApp completados no bajan del 75 % |
| C2 | Control: los pedidos de WhatsApp cancelados por respuesta tardía no suben del 5 % |
| D1 | Decisión: construir una tienda virtual. El diagnóstico no demuestra que sea la única solución |
| D2 | Decisión: cada persona accede solo a lo que necesita para su trabajo |

## Alcance

Cada función indica **por qué existe**: un objetivo (O), un control (C), una decisión (D) o una pregunta abierta (P).

| ID | Función | Usuario | Relación |
|---|---|---|---|
| F-01 | Buscar productos por nombre y ver si están disponibles | Cliente, operadores | O1, D1 |
| F-02 | Registrar cada venta del mostrador y descontar las existencias al confirmarla | Operador | O1 |
| F-03 | Registrar los pedidos de WhatsApp y apartar las unidades al confirmarlos | Operadora | O1 |
| F-04 | Comprar en línea con carrito y pago simulado, y apartar las unidades al confirmar el pedido | Cliente | D1 |
| F-05 | Cancelar un pedido, registrar el motivo y liberar las unidades apartadas | Operadora | O1, C1, C2 |
| F-06 | Corregir las existencias después de un conteo y registrar el motivo | Operador de bodega | P1 |
| F-07 | Ver los pedidos completados y los cancelados por motivo, en un periodo | Administradora | O1, C1, C2 |
| F-08 | Iniciar sesión y acceder según el rol | Todos, menos quien solo consulta el catálogo | D2 |

## Fuera de alcance

Se refiere a la **primera versión**. Cada punto se puede volver a evaluar.

| No se incluye | Por qué |
|---|---|
| Programa de puntos y recomendaciones con IA | No se relacionan con el objetivo |
| Pagos reales | La primera versión usa pagos simulados |
| Aplicación móvil nativa | No hay evidencia de que haga falta |
| Conexión automática con la caja | Las ventas se registran en NexoShop (F-02); se evaluará si hace falta |
| Facturación, contabilidad y empresas de envío | No atienden la causa principal |

## Flujos

### Flujo principal: queda una unidad

1. Una persona confirma la venta del mostrador en NexoShop (F-02).
2. NexoShop descuenta la unidad de las existencias.
3. La vendedora consulta el producto antes de confirmar un pedido de WhatsApp (F-01).
4. NexoShop indica que no está disponible y no permite confirmar ese pedido (F-03).
5. La vendedora se lo informa al cliente **antes** de prometerle el producto.

### Flujo alternativo: dos canales a la vez

Si dos personas intentan confirmar la última unidad al mismo tiempo, **solo una** lo logra. La otra recibe un aviso.

### Flujo alternativo: la venta no se registra

Si una venta del mostrador no se registra, NexoShop no puede saber que la unidad ya no está. Ver R1 y P2.

### Criterios de aceptación principales

- **Dado** que queda una unidad, **cuando** se registra su venta en el mostrador,
  **entonces** NexoShop no permite confirmar otro pedido de esa unidad.
- **Dado** que queda una unidad, **cuando** dos canales intentan confirmarla al mismo tiempo,
  **entonces** solo uno lo logra y el otro recibe un aviso.
- **Dado** un pedido confirmado con unidades apartadas, **cuando** se cancela,
  **entonces** se registra el motivo y esas unidades vuelven a estar disponibles.

Las historias de usuario tendrán criterios más detallados (lección 13).

## Riesgos

| Riesgo | Qué puede pasar | Qué haremos | Señal de alerta |
|---|---|---|---|
| R1 | Las ventas del mostrador no se registran a tiempo | Entrevistar a quienes venden allí y probar el registro con ellos antes de construirlo | Diferencias entre la caja y NexoShop |
| R2 | Los clientes no necesitan o no usan la tienda en línea | Entrevistar a clientes antes de construir F-04 | Los entrevistados prefieren otro canal |
| R3 | Las existencias no coinciden con el conteo físico | Usar F-06 para registrar y revisar los motivos | Se repiten las correcciones sin explicación |
| R4 | Dos canales confirman la última unidad | Probar confirmaciones simultáneas | Más unidades confirmadas que disponibles |

## Preguntas abiertas

| ID | Pregunta | Responsable |
|---|---|---|
| P1 | ¿Por qué no coincidió el conteo en 4 casos? | Bodega (por confirmar) |
| P2 | ¿Cómo se registrarán las ventas del mostrador si falla internet? | Dueña (por confirmar) |
| P3 | ¿Qué necesitan los clientes antes de comprar? | Dueña (por confirmar) |
| P4 | ¿Cuánto tiempo deben permanecer apartadas las unidades? | Vendedora (por confirmar) |

## Historial

| Versión | Fecha | Cambio |
|---|---|---|
| 0.1 | 2026-11-29 | Primera propuesta para revisar |
