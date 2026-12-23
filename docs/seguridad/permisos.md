# Permisos de NexoShop · quién puede hacer qué

> Caso ficticio del curso: Tienda Aurora. RF-16 a RF-18, RNF-02 y HU-10.
>
> Esta matriz **se prueba**: `PermisosTest` lee la tabla y comprueba cada combinación contra la API. Una operación nueva
> que no esté aquí también hace fallar la prueba. Cambia primero la matriz y después el código.

## Los roles (PRD)

| Rol | Quién | Cómo se obtiene |
|---|---|---|
| cliente | Quien compra | Al registrarse: siempre |
| operador | Mostrador, WhatsApp y bodega | Lo asigna un administrador |
| administrador | La dueña | Lo asigna un administrador; el primero, en la base (abajo) |

**Mínimo privilegio:** cada rol tiene solo lo que su trabajo necesita. Si no está claro, se niega y se pregunta.

## Operaciones de hoy

| Operación | Método y ruta | Sin sesión | Cliente | Operador | Administrador |
|---|---|---|---|---|---|
| Registrarse | `POST /api/auth/registro` | ✅ | ✅ | ✅ | ✅ |
| Iniciar sesión | `POST /api/auth/login` | ✅ | ✅ | ✅ | ✅ |
| Listar y buscar productos | `GET /api/catalogo/productos` | ✅ | ✅ | ✅ | ✅ |
| Ver un producto | `GET /api/catalogo/productos/{id}` | ✅ | ✅ | ✅ | ✅ |
| Crear un producto | `POST /api/catalogo/productos` | ❌ | ❌ | ❌ | ✅ |
| Cambiar un producto | `PUT /api/catalogo/productos/{id}` | ❌ | ❌ | ❌ | ✅ |
| Eliminar un producto | `DELETE /api/catalogo/productos/{id}` | ❌ | ❌ | ❌ | ✅ |
| Listar categorías | `GET /api/catalogo/categorias` | ✅ | ✅ | ✅ | ✅ |
| Ver una categoría | `GET /api/catalogo/categorias/{id}` | ✅ | ✅ | ✅ | ✅ |
| Crear una categoría | `POST /api/catalogo/categorias` | ❌ | ❌ | ❌ | ✅ |
| Renombrar una categoría | `PUT /api/catalogo/categorias/{id}` | ❌ | ❌ | ❌ | ✅ |
| Eliminar una categoría | `DELETE /api/catalogo/categorias/{id}` | ❌ | ❌ | ❌ | ✅ |
| Calcular el carrito | `POST /api/carrito` | ❌ | ✅ | ❌ | ❌ |
| Confirmar un pedido en línea | `POST /api/pedidos` | ❌ | ✅ | ❌ | ❌ |
| Registrar un pedido de WhatsApp | `POST /api/pedidos/whatsapp` | ❌ | ❌ | ✅ | ❌ |
| Registrar una venta del mostrador | `POST /api/pedidos/mostrador` | ❌ | ❌ | ✅ | ❌ |
| Ver un pedido | `GET /api/pedidos/{id}` | ❌ | ✅ | ✅ | ❌ |
| Pagar un pedido (pago simulado) | `POST /api/pedidos/{id}/pago` | ❌ | ✅ | ❌ | ❌ |
| Cancelar un pedido | `POST /api/pedidos/{id}/cancelacion` | ❌ | ❌ | ✅ | ❌ |
| Cambiar el rol de una cuenta | `PUT /api/usuarios/{id}/rol` | ❌ | ❌ | ❌ | ✅ |

❌ sin sesión responde **401** (no sé quién eres); ❌ con sesión, **403** "No tienes permiso" (sé quién eres, pero no puedes).
La documentación (`/swagger-ui.html`, `/v3/api-docs`) se lee sin sesión en desarrollo.

El carrito y el pedido en línea son del cliente: comprar en línea es F-04 y HU-02, y F-08 solo deja sin sesión a quien
consulta el catálogo. WhatsApp y el mostrador son del operador (F-02, F-03). El canal sale de la ruta, nunca del cuerpo.

**Datos propios:** la matriz dice qué rol entra; no basta. Un cliente ve **solo sus** pedidos: el de otra persona responde
**404**, como si no existiera, para no confirmar que existe. El operador ve todos. Lo mismo al pagar: un cliente paga solo sus pedidos. Lo prueban `PedidoApiTest` y
`PagoCancelacionApiTest`, no `PermisosTest`.
Cancelar es de la vendedora (HU-07): el cliente no cancela desde la API; si lo necesita, se pregunta.
La administradora no registra ni ve pedidos sueltos: su operación es el informe (F-07). Si lo necesita, se pregunta.

## Operaciones que vienen (todavía sin construir ni probar)

| Operación | Quién | De dónde sale |
|---|---|---|
| Corregir las existencias | operador | F-06 |
| Ver los pedidos completados y cancelados por motivo | administrador | F-07, HU-10 (CA-1 y CA-2) |

## Dónde se revisa

1. **La entrada** (`SeguridadConfig`): qué rutas son públicas. Todo lo demás pide un token.
2. **Cada puerta** (`@SoloAdministrador`, `@SoloCliente`, `@SoloOperador` o `@ClienteUOperador` sobre el método): qué rol puede entrar. Necesita `@EnableMethodSecurity`.

Esconder un botón en el frontend no es un permiso: la API revisa siempre (RNF-02).

## El primer administrador

Nadie puede nombrarse a sí mismo desde la API. La dueña se registra como cualquiera y alguien con acceso a la base la nombra, una sola vez:

```sql
UPDATE usuario SET rol = 'administrador' WHERE usuario = 'duena';
```

## Un cambio de rol no es inmediato

El rol viaja en el token: si alguien deja de ser administrador, su token viejo sirve **hasta que vence (30 minutos como máximo)**.
Aceptado por ahora. En una emergencia, cambiar `NEXOSHOP_JWT_SECRETO` y reiniciar cierra todas las sesiones.

## Pregunta abierta

| # | Pregunta | Afecta | A quién |
|---|---|---|---|
| P11 | ¿Solo la dueña cambia el catálogo, o también los operadores? Ningún requisito lo dice | RF-17, RF-19 | Dueña (por confirmar) |

Mientras no responda, se aplica el mínimo privilegio: solo administrador.
