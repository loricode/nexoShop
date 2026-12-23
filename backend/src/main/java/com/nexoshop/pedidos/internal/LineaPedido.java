package com.nexoshop.pedidos.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

// Una fila por producto (llave pedido_id + producto_id). El precio se copia: es el de ese día, no el de hoy.
@Embeddable
class LineaPedido {

    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @Column(nullable = false)
    private int cantidad;

    @Column(name = "precio_unitario", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioUnitario;

    protected LineaPedido() {
    }

    LineaPedido(Long productoId, int cantidad, BigDecimal precioUnitario) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    BigDecimal subtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    Long getProductoId() { return productoId; }
    int getCantidad() { return cantidad; }
    BigDecimal getPrecioUnitario() { return precioUnitario; }
}
