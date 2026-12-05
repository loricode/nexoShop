# NexoShop

Tienda virtual empresarial · monolito modular (catálogo, inventario, pedidos, pagos).

## Stack
- Backend: Java 21 + Spring Boot, en `backend/`
- Frontend: React + TypeScript + Vite, en `frontend/`
- Base de datos: PostgreSQL, migraciones con Flyway
- Contenedores: Docker Compose (`compose.yaml`)

## Comandos
- Verificar el entorno: `.\scripts\verificar-entorno.ps1`
- Pruebas del backend: `./mvnw test` (desde `backend/`)
- Frontend: `npm run dev` y `npm test` (desde `frontend/`)

## Convenciones
- Nombres del dominio en español: `Producto`, `Pedido`, `precioUnitario`
- Dinero siempre con `BigDecimal`, nunca `double`
- Toda funcionalidad nueva lleva sus pruebas
- Cambios pequeños: una rama y un commit por cambio

## Módulos
- Cada paquete directo de `com.nexoshop` es un módulo: `catalogo`, `pedidos`…
- El paquete raíz del módulo es su puerta (API pública); `internal/` es privado
- Un módulo usa solo la puerta de otro, nunca su `internal/`, y no hay ciclos
- Verificar: `./mvnw test -Dtest=ModularidadTest` (desde `backend/`)

## Reglas
- Nunca editar una migración de Flyway ya aplicada: crear una nueva
- Nunca guardar contraseñas ni claves en el repositorio: usar `.env`
- Antes de dar un cambio por terminado, ejecutar las pruebas

Documentación del entorno: @docs/entorno.md
