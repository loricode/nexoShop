package com.nexoshop.pedidos.internal;

import java.util.Arrays;

// Tres canales, una sola regla para apartar (RF-07). El canal lo dicen la ruta y el rol, nunca el cuerpo del pedido.
enum Canal {
    WEB("web", EstadoPedido.PENDIENTE_PAGO),              // RF-06, HU-03: el cliente paga después
    WHATSAPP("whatsapp", EstadoPedido.PENDIENTE_PAGO),    // RF-10, HU-06
    MOSTRADOR("mostrador", EstadoPedido.PAGADO);          // RF-09, HU-05: se cobra en el acto (propuesta: confirmar con la dueña)

    final String valor;
    final EstadoPedido estadoInicial;

    Canal(String valor, EstadoPedido estadoInicial) {
        this.valor = valor;
        this.estadoInicial = estadoInicial;
    }

    static Canal de(String valor) {
        return Arrays.stream(values()).filter(c -> c.valor.equals(valor)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Canal desconocido: " + valor));
    }
}
