# ADR 0001 · NexoShop es un monolito modular

- **Estado:** Aceptada
- **Fecha:** 2026-12-05
- **Decidieron:** equipo de NexoShop, con la revisión de la lección 27
- **Relacionada con:** RNF-05, RNF-01, [vista general](../arquitectura/vista-general.md), [módulos](../arquitectura/modulos.md)

## Contexto

- El problema que dio origen a NexoShop es la **última unidad vendida dos veces** (R4). Por eso RNF-05 es el atributo
  que más pesa: tres canales (web, WhatsApp y mostrador) comparten **un solo registro** de existencias.
- La carga es pequeña: RNF-01 pide 1.000 productos y 20 personas buscando a la vez.
- Lo construye un equipo pequeño, que despliega todo junto.
- Medido en la lección 23 (modelo): una copia de las existencias por canal, sincronizada con eventos de 50 ms,
  vendió hasta 3 veces la última unidad y falló en 100 de 100 repeticiones. Con un solo registro: 0.

## Decisión

NexoShop es **una sola aplicación Spring Boot**, organizada en **módulos**: cada paquete directo de `com.nexoshop`
(`catalogo`, `inventario`, `pedidos`).

- El paquete raíz de cada módulo es su **puerta**; `internal/` es privado.
- Un módulo usa solo la puerta de otro, y **no hay ciclos**.
- Las reglas que comparten varios canales se cumplen **dentro de una transacción** de la base de datos.

## Alternativas descartadas

| Alternativa | Por qué no |
|---|---|
| Monolito sin módulos | Todo toca todo: la lección 24 mostró pedidos usando el `internal` del catálogo y compilando sin problema |
| Microservicios (un servicio por módulo) | La última unidad quedaría repartida entre servicios: hace falta otro diseño (reservas, compensaciones). Además: red que falla, despliegues separados y más cosas que operar, sin un equipo ni una carga que lo pidan |
| Una copia de las existencias por canal, con eventos | Falla RNF-05 en el modelo de la lección 23 (100 de 100 repeticiones) |

## Consecuencias

**A favor**

- Una transacción protege la última unidad (RNF-05).
- Un solo despliegue y una sola base de datos.
- Un módulo con fronteras claras se puede mudar a un servicio el día que haga falta.

**En contra**

- El compilador de Java no cuida las fronteras: las cuida una prueba (`ModularidadTest`), y hay que correrla.
- Todo escala junto: no se puede dar más capacidad solo a la búsqueda.
- Un error grave puede detener toda la tienda, no solo un módulo.

## Cómo se comprueba

```powershell
./mvnw test -Dtest=ModularidadTest   # desde backend/: sin violaciones ni ciclos
```

## Cuándo revisarla

- Si hace falta desplegar una parte por separado (por ejemplo, otro equipo a cargo).
- Si una parte tiene una carga muy distinta de las demás y hay mediciones que lo muestren.
- Si el mostrador debe vender sin internet (P2): necesitaría su propia copia de las existencias.

Para cambiarla, se escribe una ADR nueva que **reemplace** a esta. Esta no se reescribe.
