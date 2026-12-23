package com.nexoshop.pedidos.internal;

import com.nexoshop.catalogo.CatalogoServicio;
import com.nexoshop.catalogo.ProductoEnVenta;
import com.nexoshop.inventario.Inventario;
import com.nexoshop.pagos.Pagos;
import com.nexoshop.pagos.ResultadoPago;
import com.nexoshop.pedidos.internal.PedidoPorRevisar.Aviso;
import com.nexoshop.usuarios.Usuarios;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// Confirmar es apartar en la tienda: todo el pedido o nada (RF-06, RF-07, RF-09, RF-10).
@Service
class PedidoServicio {

    private final PedidoRepositorio pedidos;
    private final CatalogoServicio catalogo;
    private final Inventario inventario;
    private final Usuarios usuarios;
    private final Pagos pagos;
    private final Duration apartadoEnLinea;

    PedidoServicio(PedidoRepositorio pedidos, CatalogoServicio catalogo, Inventario inventario, Usuarios usuarios, Pagos pagos,
                   @Value("${nexoshop.pedidos.apartado-en-linea}") Duration apartadoEnLinea) {
        this.pedidos = pedidos;
        this.catalogo = catalogo;
        this.inventario = inventario;
        this.usuarios = usuarios;
        this.pagos = pagos;
        this.apartadoEnLinea = apartadoEnLinea;
    }

    // Una operación del negocio, una transacción: si un producto no alcanza, se devuelve lo ya apartado
    @Transactional
    PedidoRespuesta confirmar(Canal canal, String quien, PedidoSolicitud solicitud) {
        Long usuario = usuarios.id(quien).orElseThrow(() -> new AuthenticationCredentialsNotFoundException(quien));

        // El total de cada producto, en long (lección 36). TreeMap: en orden de producto_id, siempre.
        // Dos pedidos que apartan los mismos productos en orden distinto se bloquean el uno al otro (CLAUDE.md, lección 31)
        Map<Long, Long> cantidades = new TreeMap<>();
        solicitud.productos().forEach(l -> cantidades.merge(l.productoId(), (long) l.cantidad(), Long::sum));

        // El precio de este momento: queda copiado en la línea
        Map<Long, ProductoEnVenta> productos = catalogo.enVenta(cantidades.keySet());
        var avisos = new ArrayList<Aviso>();
        cantidades.keySet().forEach(id -> {
            var p = productos.get(id);
            if (p == null) avisos.add(new Aviso(id, null, "Este producto ya no está disponible"));
            else if (p.precio() == null) avisos.add(new Aviso(id, p.nombre(), "Todavía no tiene precio"));
        });
        if (!avisos.isEmpty()) throw new PedidoPorRevisar(avisos);

        // RF-07: apartar revisa y descuenta en un solo UPDATE. Se intentan todos, para avisar de todos
        var faltan = new ArrayList<Long>();
        cantidades.forEach((id, cantidad) -> {
            if (cantidad > Integer.MAX_VALUE || !inventario.apartar(id, cantidad.intValue())) faltan.add(id);
        });
        if (!faltan.isEmpty()) {
            Map<Long, Integer> hay = inventario.unidades(faltan);
            faltan.forEach(id -> {
                int n = hay.getOrDefault(id, 0);
                avisos.add(new Aviso(id, productos.get(id).nombre(),
                        n == 0 ? "Este producto ya no está disponible" : "Disponibles: " + n));   // HU-03 CA-2, HU-05 CA-3
            });
            throw new PedidoPorRevisar(avisos);   // RuntimeException: la transacción se deshace
        }

        var lineas = cantidades.entrySet().stream()
                .map(e -> new LineaPedido(e.getKey(), e.getValue().intValue(), productos.get(e.getKey()).precio()))
                .toList();
        var pedido = pedidos.save(new Pedido(canal, usuario, lineas));
        return PedidoRespuesta.de(pedido, nombres(productos));
    }

    // Un cliente ve solo sus pedidos; el de otro "no existe" (404), para no confirmar que existe. El operador ve todos.
    @Transactional(readOnly = true)
    PedidoRespuesta ver(long id, String quien, boolean esOperador) {
        var pedido = pedidos.findById(id)
                .filter(p -> esOperador || esDe(p, quien))
                .orElseThrow(PedidoServicio::noExiste);
        return respuesta(pedido);
    }

    // RF-11, RF-12, HU-07. Con la fila bloqueada: si llegan dos cancelaciones a la vez, la segunda espera
    // y encuentra el pedido ya cancelado. Así las unidades se liberan una sola vez.
    @Transactional
    PedidoRespuesta cancelar(long id, String motivo) {
        var pedido = pedidos.paraCambiar(id).orElseThrow(PedidoServicio::noExiste);
        switch (pedido.getEstado()) {
            case CANCELADO -> throw conflicto("El pedido ya está cancelado");     // HU-07 CA-3
            case PAGADO -> throw conflicto("Un pedido pagado no se cancela");     // P12 (dueña, 2026-12-23)
            case PENDIENTE_PAGO -> cancelarYLiberar(pedido, motivo);
        }
        return respuesta(pedido);
    }

    // RF-08 con la terminal de práctica. Idempotente: la misma clave responde lo mismo y no cobra otra vez.
    // El rechazo no deshace la transacción: el intento queda guardado con su clave (P5: el pedido sigue pendiente).
    @Transactional(noRollbackFor = PagoRechazado.class)
    PedidoRespuesta pagar(long id, String quien, String tarjeta, String clave) {
        var pedido = pedidos.paraCambiar(id).filter(p -> esDe(p, quien)).orElseThrow(PedidoServicio::noExiste);
        var anterior = pagos.anterior(id, clave);
        if (anterior.isPresent()) {                       // un reintento (doble clic, la red se cortó): la misma respuesta
            if (anterior.get() == ResultadoPago.RECHAZADO) throw new PagoRechazado();
            return respuesta(pedido);
        }
        switch (pedido.getEstado()) {
            case CANCELADO -> throw conflicto("El pedido está cancelado: sus unidades ya se liberaron");
            case PAGADO -> throw conflicto("El pedido ya está pagado");
            case PENDIENTE_PAGO -> {
                if (pagos.cobrar(id, total(pedido), tarjeta, clave) == ResultadoPago.RECHAZADO) throw new PagoRechazado();
                pedido.pagar();
            }
        }
        return respuesta(pedido);
    }

    // P4 (vendedora, 2026-12-23): un pedido en línea sin pagar libera sus unidades a los 30 minutos.
    // WhatsApp no vence solo: la vendedora lo cancela a mano mientras P14 no tenga respuesta.
    @Transactional
    int vencerApartados() {
        var limite = Instant.now().minus(apartadoEnLinea);
        int vencidos = 0;
        for (long id : pedidos.pendientesDesde(Canal.WEB, EstadoPedido.PENDIENTE_PAGO, limite)) {
            var pedido = pedidos.paraCambiar(id).orElseThrow();
            if (pedido.getEstado() != EstadoPedido.PENDIENTE_PAGO) continue;   // lo pagaron mientras tanto
            cancelarYLiberar(pedido, "Venció el tiempo de apartado (" + apartadoEnLinea.toMinutes() + " min)");
            vencidos++;
        }
        return vencidos;
    }

    private void cancelarYLiberar(Pedido pedido, String motivo) {
        pedido.cancelar(motivo);
        // En orden de producto_id, como al apartar (lección 37)
        pedido.getLineas().stream().sorted(Comparator.comparing(LineaPedido::getProductoId))
                .forEach(l -> inventario.liberar(l.getProductoId(), l.getCantidad()));
    }

    private boolean esDe(Pedido pedido, String quien) {
        return usuarios.id(quien).map(pedido.getUsuarioId()::equals).orElse(false);
    }

    private static BigDecimal total(Pedido pedido) {
        return pedido.getLineas().stream().map(LineaPedido::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static ResponseStatusException noExiste() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "El pedido no existe");
    }

    private static ResponseStatusException conflicto(String detalle) {
        return new ResponseStatusException(HttpStatus.CONFLICT, detalle);
    }

    private PedidoRespuesta respuesta(Pedido pedido) {
        var ids = pedido.getLineas().stream().map(LineaPedido::getProductoId).toList();
        return PedidoRespuesta.de(pedido, nombres(catalogo.enVenta(ids)));
    }

    private static Map<Long, String> nombres(Map<Long, ProductoEnVenta> productos) {
        return productos.values().stream().collect(Collectors.toMap(ProductoEnVenta::id, ProductoEnVenta::nombre));
    }
}
