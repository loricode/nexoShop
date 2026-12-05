# Decisiones de arquitectura (ADR)

Cada decisión que sería cara de cambiar queda en un archivo: su contexto, la decisión, las alternativas y sus consecuencias.

- Se numeran en orden: `0001`, `0002`… El número no se reutiliza.
- Una ADR aceptada **no se reescribe**. Si la decisión cambia, se escribe una nueva que la reemplace, y en la vieja
  solo cambia el estado: "Reemplazada por ADR 00XX".
- Estados: Propuesta · Aceptada · Reemplazada · Descartada.
- Si un diseño archivado de OpenSpec contradice una ADR, manda la ADR.

| ADR | Decisión | Estado | Se comprueba con |
|---|---|---|---|
| [0001](0001-monolito-modular.md) | NexoShop es un monolito modular | Aceptada | `ModularidadTest` |
| [0002](0002-existencias-en-el-inventario.md) | Las existencias son del inventario y se apartan en un solo paso (reemplaza a D4 del catálogo) | Aceptada | `ApartarConcurrenteTest` |

## Plantilla

```markdown
# ADR 00XX · La decisión, en una frase

- **Estado:** Propuesta
- **Fecha:**
- **Decidieron:**
- **Reemplaza a:** (si aplica)
- **Relacionada con:** requisitos, historias, otras ADR

## Contexto
Qué pasa, con datos. Qué requisitos pesan.

## Decisión
Qué hacemos, en presente.

## Alternativas descartadas
| Alternativa | Por qué no |

## Consecuencias
**A favor** · **En contra**

## Cómo se comprueba
La prueba o la medición.

## Cuándo revisarla
Qué tendría que pasar para volver a decidir.
```
