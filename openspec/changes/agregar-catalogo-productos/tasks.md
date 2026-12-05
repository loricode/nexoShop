# Tasks

## 1. Preparación

- [x] 1.1 Crear el proyecto Spring Boot en `backend/` (Java 21, Web, Data JPA, Flyway, PostgreSQL) con el paquete `catalogo` (D1); verificar que `./mvnw test` termina con BUILD SUCCESS
- [x] 1.2 Configurar las pruebas con PostgreSQL real (Testcontainers), no H2, porque `ILIKE` y `unaccent` son de PostgreSQL; verificar que una prueba con `SELECT 1` pasa

## 2. Tabla de productos

- [x] 2.1 Crear la migración `V1__crear_producto.sql` con la extensión `unaccent` y la tabla `producto (id, nombre, existencias)` (D4, D5); verificar con una prueba que Flyway la aplica en una base vacía y que `existencias = -1` se rechaza

## 3. Búsqueda por nombre

- [x] 3.1 Buscar con `unaccent(nombre) ILIKE`, con el texto como parámetro (D5); verificar con pruebas del repositorio los escenarios "Encontrar un producto por su nombre", "Buscar sin distinguir mayúsculas" y "Buscar sin tildes"
- [x] 3.2 Verificar con una prueba del repositorio que buscar `' OR 1=1 --` devuelve una lista vacía, no todos los productos ni un error (el texto va como parámetro, D5)

## 4. Disponibilidad

- [x] 4.1 Calcular `disponible = existencias >= 1` en el servicio (D3); verificar con pruebas unitarias los escenarios "Producto disponible" y "Producto agotado"

## 5. Endpoint público

- [x] 5.1 Crear `GET /api/catalogo/productos?nombre=` (D2); verificar con una prueba web que "xyz" responde `200` con `[]` (escenario "Ningún producto coincide")
- [x] 5.2 Verificar con una prueba web que la respuesta trae `id`, `nombre` y `disponible`, y que **no** trae `existencias` (D3)
- [x] 5.3 Permitir la consulta sin iniciar sesión (RF-18); verificar con una prueba web el escenario "Búsqueda sin sesión"

## 6. Interfaz de búsqueda

- [x] 6.1 Crear la página de búsqueda que muestra cada producto como disponible o no disponible; verificar con una prueba del componente que una respuesta `[]` muestra "No encontramos productos" (escenario "Ningún producto coincide")
