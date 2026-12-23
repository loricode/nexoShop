# NexoShop

Tienda virtual empresarial · monolito modular (catálogo, inventario, carrito, pedidos, pagos y usuarios; el pago es simulado).

## Stack
- Backend: Java 21 + Spring Boot, en `backend/`
- Frontend: React + TypeScript + Vite, en `frontend/`
- Base de datos: PostgreSQL 17, migraciones con Flyway
- Contenedores: Docker Compose (`compose.yaml`)

## Comandos
- Verificar el entorno: `.\scripts\verificar-entorno.ps1`
- Base de datos de desarrollo: `docker compose up -d --wait` (claves en `.env`, ver `.env.example`)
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
- Diagramas en `docs/arquitectura/` (C4 y flujos en Mermaid): usar los nombres reales de módulos y métodos;
  revisar con `node scripts/revisar-diagramas.mjs` después de `ModularidadTest`

## API REST
- Por capas dentro de cada módulo: controlador (HTTP, en `internal/`) → servicio (`@Transactional`, convierte a DTO) →
  repositorio. El controlador no usa repositorios
- Nunca devolver ni recibir entidades JPA: DTO como `record` (`ProductoSolicitud` sin id, `ProductoRespuesta`)
- Listas por páginas (`Pagina<T>`, 20 por defecto, máximo 100); `POST` → 201 + `Location`; `DELETE` → 204;
  lo que no existe → 404. No cambiar la forma de un endpoint que ya se usa (la búsqueda `?nombre=` del frontend)
- Errores (lección 33): validar la entrada en el DTO con Bean Validation y `@Valid` (`@NotBlank`, no `@NotNull`, para textos),
  con las mismas reglas de la tabla; todos los errores como `ProblemDetail` (`errores/ManejadorDeErrores`): 400 dato mal
  enviado, 404 no existe, 409 choca con los datos (la restricción de la base decide, con `flush()` dentro del `try`),
  500 solo lo inesperado. Nunca enviar al cliente SQL, nombres de tablas ni trazas: van al registro
- OpenAPI (springdoc, `/swagger-ui.html`): cada endpoint con su `@Operation` y sus códigos reales (201, 204 y los errores
  con `@Responde400`/`404`/`409`); `OpenApiTest` compara la carta con la API: si cambias un código, actualízalo ahí

## Seguridad (lección 34)
- Módulo `usuarios`: registro y `POST /api/auth/login`. Los tokens los emite `Tokens` (JwtEncoder) y los comprueba el
  resource server de Spring (`spring-boot-starter-security-oauth2-resource-server`): nunca un filtro JWT escrito a mano
- Contraseñas: `PasswordEncoder` (bcrypt con sal, `{bcrypt}…`), nunca en texto legible (RNF-02); máximo 72 bytes
  (`@HastaBytes`); ningún DTO con contraseña se imprime: `toString()` la oculta. Prueba: buscar la contraseña de prueba
  en la base y en los registros
- El rol nunca viene del cliente: quien se registra es `cliente`. El token lleva `sub`, `rol`, `iss` y `exp` (30 min)
- El secreto de los tokens solo en `.env` (`NEXOSHOP_JWT_SECRETO`, 32 bytes o más); en las pruebas,
  `src/test/resources/config/application.properties`
- Login fallido: la misma respuesta si el usuario no existe o la contraseña está mal (401 "Usuario o contraseña incorrectos")
- Sin sesión: `GET /api/catalogo/**` (RF-18), registro, login y la documentación. Lo demás pide token

## Permisos (lección 35)
- La matriz de roles y operaciones está en `docs/seguridad/permisos.md`. Operación nueva: primero su fila en la matriz,
  después el código. `PermisosTest` prueba cada combinación y falla si una operación no está en la matriz
- Mínimo privilegio: si ningún requisito dice quién puede, solo `administrador`, y pregunta
- Qué es público: `SeguridadConfig` (gana la primera regla que coincide). Qué rol: `@SoloAdministrador` sobre el método;
  los roles, en minúsculas como en la tabla. Para otro rol, una anotación igual en la puerta de `usuarios`
- 401 = no sé quién eres; 403 "No tienes permiso" = sé quién eres, pero no puedes. Los dos, como `ProblemDetail`
- Un cambio de rol vale desde el próximo inicio de sesión (el token viejo dura 30 min como máximo)

## Carrito y precios (lección 36)
- El navegador guarda el carrito y envía solo `productoId` y `cantidad`; `POST /api/carrito` pone el precio de hoy, revisa y
  calcula. Nunca usar un precio, un nombre o un total que venga del cliente
- Calcular no aparta unidades (RF-03): se apartan al confirmar el pedido
- Sumar las cantidades del mismo producto antes de comparar con las existencias (RF-04), en `long`
- Dinero: `BigDecimal` desde la base o desde texto (nunca `new BigDecimal(double)`), comparar con `compareTo`, no `equals`
- Se llama `subtotal`: descuentos, impuestos y dónde se redondea esperan a P8. No los inventes: pregunta
- Los enteros del JSON no aceptan decimales (`accept-float-as-int=false`); 409 con un aviso por producto

## Pedidos (lección 37)
- Confirmar es todo o nada: una transacción (`@Transactional` en el servicio) que aparta con `Inventario.apartar`; si un
  producto no alcanza, se lanza una excepción y se devuelve lo apartado. Nunca guardar el pedido antes de apartar
- Apartar varios productos en orden de `producto_id` (`TreeMap`): en el orden del carrito, dos pedidos se bloquean (deadlock)
- El canal lo dicen la ruta y el rol (`/api/pedidos` cliente, `/whatsapp` y `/mostrador` operador), nunca el cuerpo
- La línea copia el precio de ese momento (`precio_unitario`); el nombre se consulta al catálogo
- El estado cambia solo por pasos de `EstadoPedido` (`docs/arquitectura/estados-pedido.md`). Nunca un endpoint que
  acepte cualquier estado. P10, P12 y P13 siguen abiertas: no inventar transiciones
- Datos propios: un cliente ve solo sus pedidos; el de otro responde 404. La matriz de permisos no lo cubre: probarlo aparte
- El rol se revisa antes de leer el cuerpo (`GuardiaAntesDeLeer`): sin eso, un cuerpo inválido respondía 400 a quien no tenía permiso

## Pagos y cancelaciones (lección 38)
- Pagar, cancelar y vencer cambian el estado con la fila bloqueada (`PedidoRepositorio.paraCambiar`): nunca `findById`,
  comparar y guardar. Así un pedido no queda pagado y cancelado, y las unidades se liberan una sola vez (RF-12)
- Cancelar: solo el operador, con motivo (`@NotBlank` "Indica el motivo"). Ya cancelado → 409; pagado → 409 (P12)
- Pagar: solo el cliente dueño del pedido, con `Idempotency-Key`. La misma clave no cobra otra vez y responde lo mismo.
  El resultado lo decide la terminal (`PasarelaSimulada`), nunca el cuerpo. Rechazado → 402 y el pedido sigue pendiente (P5)
- El número de tarjeta nunca se guarda ni se registra: solo los 4 últimos en el registro (`toString` oculto, como la contraseña)
- P4: un pedido en línea sin pagar se cancela a los 30 min (`nexoshop.pedidos.apartado-en-linea`). WhatsApp no vence: P14
- Una respuesta del negocio puede abrir otra pregunta (P4 → P14): anótala en `requisitos.md`, no la resuelvas tú

## Decisiones de arquitectura
- Las decisiones vigentes están en `docs/adr/` (índice: @docs/adr/README.md)
- Antes de proponer un cambio de arquitectura, lee la ADR que corresponde
- No contradigas una ADR aceptada: propone una ADR nueva que la reemplace, y pregunta
- Si un diseño archivado de OpenSpec contradice una ADR, manda la ADR

## Reglas
- Nunca editar una migración de Flyway ya aplicada: crear una nueva
- Tablas nuevas: seguir `docs/arquitectura/modelo-datos.md`; dinero en `NUMERIC(12,2)` (nunca `FLOAT`); las reglas del
  negocio también como restricción (`NOT NULL`, `CHECK`, llaves foráneas sin `ON DELETE CASCADE`); un `CHECK` deja pasar
  `NULL` (solo rechaza lo que da false): si el dato es obligatorio, `IS NOT NULL` en la regla (V9); probar la migración
  contra la base de desarrollo con datos, no solo en las pruebas
- Concurrencia (`docs/base-de-datos.md`): una operación del negocio, una transacción; nunca leer, comparar y guardar:
  revisar y cambiar en un solo `UPDATE` condicional y mirar las filas cambiadas, o leer con `SELECT … FOR UPDATE`;
  no subir el nivel de aislamiento para arreglar una carrera; varios productos, en orden de `producto_id`;
  probar con `node scripts/dos-sesiones.mjs db/pruebas/<guion>.txt`
- Nunca guardar contraseñas ni claves en el repositorio: usar `.env`
- Antes de dar un cambio por terminado, ejecutar las pruebas

Documentación del entorno: @docs/entorno.md
Base de datos (migraciones, reglas y concurrencia): docs/base-de-datos.md
