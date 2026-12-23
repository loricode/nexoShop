package com.nexoshop.pedidos.internal;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

// La máquina de estados, casilla por casilla (docs/arquitectura/estados-pedido.md). Las 9 combinaciones.
class EstadoPedidoTest {

    @ParameterizedTest(name = "{0} → {1}: {2}")
    @CsvSource({
            "PENDIENTE_PAGO, PENDIENTE_PAGO, false",
            "PENDIENTE_PAGO, PAGADO,         true",    // RF-08
            "PENDIENTE_PAGO, CANCELADO,      true",    // RF-11
            "PAGADO,         PENDIENTE_PAGO, false",   // en el borrador, cualquiera lo podía hacer
            "PAGADO,         PAGADO,         false",
            "PAGADO,         CANCELADO,      false",   // P12: ¿y el dinero?
            "CANCELADO,      PENDIENTE_PAGO, false",   // las unidades ya se liberaron
            "CANCELADO,      PAGADO,         false",
            "CANCELADO,      CANCELADO,      false",   // RF-12
    })
    void soloPasaALosEstadosPermitidos(EstadoPedido desde, EstadoPedido hacia, boolean puede) {
        assertThat(desde.puedePasarA(hacia)).isEqualTo(puede);
    }

    @ParameterizedTest
    @CsvSource({"WEB, PENDIENTE_PAGO", "WHATSAPP, PENDIENTE_PAGO", "MOSTRADOR, PAGADO"})
    void cadaCanalEmpiezaEnSuEstado(Canal canal, EstadoPedido estado) {
        assertThat(canal.estadoInicial).isEqualTo(estado);
    }
}
