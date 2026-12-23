package com.nexoshop.pedidos.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

// P4: cada minuto, los pedidos en línea sin pagar después del tiempo de apartado se cancelan y liberan sus unidades.
// Usa la misma cancelación que la vendedora: si el pago llega al mismo tiempo, gana uno solo.
@Configuration
@EnableScheduling
class Vencimientos {

    private static final Logger log = LoggerFactory.getLogger(Vencimientos.class);

    private final PedidoServicio servicio;

    Vencimientos(PedidoServicio servicio) {
        this.servicio = servicio;
    }

    @Scheduled(initialDelayString = "${nexoshop.pedidos.revisar-vencidos}", fixedDelayString = "${nexoshop.pedidos.revisar-vencidos}")
    void revisar() {
        int vencidos = servicio.vencerApartados();
        if (vencidos > 0) log.info("Pedidos vencidos y cancelados: {}", vencidos);
    }
}
