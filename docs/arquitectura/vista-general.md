# Vista general de la arquitectura · NexoShop

> Caso ficticio del curso: Tienda Aurora. En tu repositorio, guarda este archivo como `docs/arquitectura/vista-general.md`.
>
> **Estado:** propuesta 0.1. Falta que la revisen quienes construirán NexoShop y que la dueña responda P2, P6 y P7.

Parte de los [requisitos](../producto/requisitos.md) (lección 14) y del [roadmap](../producto/roadmap.md) (lección 15).
Cada componente indica el requisito, el objetivo o la decisión que lo justifica. **Lo que no tiene motivo no entra.**

## Lo que guía el diseño: los atributos de calidad

Las funciones dicen **qué partes** hacen falta. Los atributos de calidad (los RNF) dicen **cómo deben construirse**.

| Atributo | Requisito | Qué decide en la arquitectura | Cómo se comprueba |
|---|---|---|---|
| Consistencia de las existencias | RNF-05 | **Un solo registro** de existencias para todos los canales, en PostgreSQL, y la confirmación descuenta dentro de una transacción | 20 confirmaciones con 1 unidad, 100 veces (lección 32) |
| Rendimiento | RNF-01 | La búsqueda se queda en PostgreSQL (`unaccent` + `ILIKE`) | Prueba de carga con 20 personas y 1.000 búsquedas |
| Seguridad | RNF-02 | La API revisa el rol en **cada** operación, también si la llaman directamente | Tabla de roles y operaciones |
| Accesibilidad | RNF-04 | La aplicación web se construye y se prueba con teclado y WCAG 2.2 AA | Recorrido de compra solo con teclado |
| Disponibilidad | RNF-03 | **Pendiente** (P6) | — |
| Recuperación | RNF-06 | **Pendiente** (P7) | — |

RNF-05 es el problema que dio origen a NexoShop: la última unidad vendida dos veces (R4). Por eso es el atributo que más pesa.

## Los componentes

```mermaid
flowchart LR
  cliente([Cliente]) --> web
  equipo([Mostrador · WhatsApp · Bodega · Dueña]) --> web
  web["Aplicación web<br/>React"] -->|HTTP / JSON| api["API<br/>Spring Boot"]
  api -->|SQL| bd[("PostgreSQL<br/>un solo registro")]
  api --> pago["Pago simulado"]
```

| Componente | Qué hace | Motivo |
|---|---|---|
| Aplicación web (React) | La tienda para clientes y el panel interno: mostrador, WhatsApp, bodega y reportes | F-01 a F-07, RNF-04 |
| API (Spring Boot) | Una sola aplicación, organizada por módulos. Aplica las reglas y los permisos de cada rol | F-08, D2, RF-17, RNF-02 |
| PostgreSQL | Un solo registro de existencias para todos los canales | O1, RF-07, RNF-05 |
| Búsqueda en PostgreSQL | `unaccent` + `ILIKE` (lección 21) | RF-01, RNF-01 |
| Pago simulado | Detrás de una interfaz, para cambiarlo por un pago real más adelante | F-04, RF-08 |

En desarrollo, todo se levanta con Docker (curso, módulo 13). Cómo se organiza la API por dentro: lecciones 24 y 25.

## Fuera por ahora

| Qué | Por qué | Cuándo volver a evaluarlo |
|---|---|---|
| Notificaciones (correo, SMS) | Ningún requisito las pide: WhatsApp sigue siendo manual | Si aparece una historia que las necesite |
| Pagos reales | El PRD los deja fuera de la primera versión | Después de la v0.2 |
| Buscador aparte (por ejemplo, Elasticsearch) | Medido con PGlite: con 1.000 productos, p95 ≈ 5 ms por búsqueda | Si el catálogo crece mucho (con 100.000 productos, p95 ≈ 330 ms): volver a medir |
| Una copia de las existencias por canal, con eventos | En el modelo de la lección 23, con eventos de 50 ms falla RNF-05 en 100 de 100 repeticiones | Solo si hay una razón fuerte, y con su propio diseño para la última unidad |

## Pendientes que pueden cambiar la arquitectura

| ID | Pregunta | Por qué importa |
|---|---|---|
| P2 | ¿Cómo se registran las ventas del mostrador si falla internet? | Si el mostrador debe vender **sin conexión**, necesita su propia copia de las existencias, y vuelve el problema de la última unidad |
| P6 | ¿En qué horario debe funcionar NexoShop y cuánto tiempo puede estar fuera de servicio? | Decide si basta un servidor o hacen falta varios (RNF-03) |
| P7 | ¿Cuántos datos se podrían perder y en cuánto tiempo se deben recuperar? | Decide los respaldos y cómo se restauran (RNF-06) |

Responder antes de construir HU-05 (P2) y antes de que la tienda use la v0.1 (P6 y P7).

## Historial

| Versión | Fecha | Cambio |
|---|---|---|
| 0.1 | 2026-12-05 | Primera propuesta para revisar |
