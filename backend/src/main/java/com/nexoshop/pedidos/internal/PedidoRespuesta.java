package com.nexoshop.pedidos.internal;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

// El pedido con el precio de ese día en cada línea. "subtotal": impuestos y descuentos esperan a P8 (lección 36)
record PedidoRespuesta(Long id, String canal, String estado, String motivoCancelacion, Instant creadoEn, List<Linea> productos,
                       BigDecimal subtotal) {

    record Linea(Long productoId, String nombre, int cantidad, BigDecimal precioUnitario, BigDecimal subtotal) {
    }

    // El nombre no se copia al pedido: se consulta al catálogo por producto_id (modelo de datos)
    static PedidoRespuesta de(Pedido p, Map<Long, String> nombres) {
        var lineas = p.getLineas().stream()
                .map(l -> new Linea(l.getProductoId(), nombres.get(l.getProductoId()), l.getCantidad(),
                        l.getPrecioUnitario(), l.subtotal()))
                .toList();
        var subtotal = lineas.stream().map(Linea::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PedidoRespuesta(p.getId(), p.getCanal().valor, p.getEstado().valor, p.getMotivoCancelacion(),
                p.getCreadoEn(), lineas, subtotal);
    }
}
