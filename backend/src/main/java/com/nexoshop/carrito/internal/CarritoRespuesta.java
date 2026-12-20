package com.nexoshop.carrito.internal;

import java.math.BigDecimal;
import java.util.List;

// El tiquete de la caja. Dice "subtotal" y no "total": impuestos y descuentos esperan a P8
record CarritoRespuesta(List<Linea> productos, BigDecimal subtotal) {

    record Linea(Long productoId, String nombre, int cantidad, BigDecimal precioUnitario, BigDecimal subtotal) {
    }
}
