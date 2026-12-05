# catalogo Specification

## Purpose

Permitir que clientes y vendedoras busquen productos por nombre y sepan si están disponibles antes de comprar o de confirmar un pedido.

## Requirements

### Requirement: Buscar productos por nombre

El catálogo DEBE (MUST) mostrar los productos cuyo nombre contiene el texto buscado y avisar cuando no encuentra ninguno.

#### Scenario: Encontrar un producto por su nombre

- **GIVEN** que existe el producto "camiseta azul"
- **WHEN** alguien busca "camiseta azul"
- **THEN** la ve en los resultados

#### Scenario: Buscar sin distinguir mayúsculas

- **GIVEN** que existe el producto "Camiseta Azul"
- **WHEN** alguien busca "camiseta azul"
- **THEN** la ve en los resultados

#### Scenario: Buscar sin tildes

- **GIVEN** que existe el producto "Café de Nariño"
- **WHEN** alguien busca "cafe"
- **THEN** lo ve en los resultados

#### Scenario: Ningún producto coincide

- **GIVEN** que ningún producto contiene "xyz" en el nombre
- **WHEN** alguien busca "xyz"
- **THEN** ve el aviso "No encontramos productos"

### Requirement: Mostrar la disponibilidad

El catálogo DEBE (MUST) mostrar cada producto encontrado como disponible si tiene al menos 1 unidad disponible, y como no disponible si tiene 0.

#### Scenario: Producto disponible

- **GIVEN** que hay 3 camisetas azules disponibles
- **WHEN** alguien busca "camiseta azul"
- **THEN** la ve como disponible

#### Scenario: Producto agotado

- **GIVEN** que hay 0 camisetas azules disponibles
- **WHEN** alguien busca "camiseta azul"
- **THEN** la ve como no disponible

### Requirement: Consultar sin iniciar sesión

El catálogo DEBE (MUST) permitir buscar productos y ver su disponibilidad sin iniciar sesión.

#### Scenario: Búsqueda sin sesión

- **GIVEN** que una persona no ha iniciado sesión y hay 3 camisetas azules disponibles
- **WHEN** busca "camiseta azul"
- **THEN** la ve como disponible
- **AND** no se le pide iniciar sesión
