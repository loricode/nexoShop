package com.nexoshop.pedidos.internal;

import com.nexoshop.catalogo.CatalogoServicio;
import com.nexoshop.catalogo.ProductoEnVenta;
import com.nexoshop.inventario.Inventario;
import com.nexoshop.pedidos.internal.PedidoPorRevisar.Aviso;
import com.nexoshop.usuarios.Usuarios;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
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

    PedidoServicio(PedidoRepositorio pedidos, CatalogoServicio catalogo, Inventario inventario, Usuarios usuarios) {
        this.pedidos = pedidos;
        this.catalogo = catalogo;
        this.inventario = inventario;
        this.usuarios = usuarios;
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
                .filter(p -> esOperador || usuarios.id(quien).map(p.getUsuarioId()::equals).orElse(false))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El pedido no existe"));
        var ids = pedido.getLineas().stream().map(LineaPedido::getProductoId).toList();
        return PedidoRespuesta.de(pedido, nombres(catalogo.enVenta(ids)));
    }

    private static Map<Long, String> nombres(Map<Long, ProductoEnVenta> productos) {
        return productos.values().stream().collect(Collectors.toMap(ProductoEnVenta::id, ProductoEnVenta::nombre));
    }
}
