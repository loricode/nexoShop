package com.nexoshop.pedidos.internal;

import java.util.Arrays;
import java.util.Set;

// La orden de trabajo: cada estado dice a cuáles puede pasar. Lo que no está aquí, no se puede
// (docs/arquitectura/estados-pedido.md). "completado" espera P10. Pagado no se cancela (P12, respondida en la lección 38).
enum EstadoPedido {
    PENDIENTE_PAGO("pendiente_pago"),   // RF-06: confirmado, con sus unidades apartadas
    PAGADO("pagado"),                   // RF-08
    CANCELADO("cancelado");             // RF-11, RF-12: no vuelve atrás

    final String valor;

    EstadoPedido(String valor) {
        this.valor = valor;
    }

    Set<EstadoPedido> siguientes() {
        return switch (this) {
            case PENDIENTE_PAGO -> Set.of(PAGADO, CANCELADO);
            case PAGADO, CANCELADO -> Set.of();
        };
    }

    boolean puedePasarA(EstadoPedido otro) {
        return siguientes().contains(otro);
    }

    static EstadoPedido de(String valor) {
        return Arrays.stream(values()).filter(e -> e.valor.equals(valor)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Estado desconocido: " + valor));
    }
}
