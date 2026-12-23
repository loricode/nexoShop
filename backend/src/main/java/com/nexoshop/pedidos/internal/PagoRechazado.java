package com.nexoshop.pedidos.internal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

// 402: la terminal rechazó el pago. P5 (dueña, 2026-12-23): el pedido sigue pendiente y sus unidades, apartadas,
// para intentar otra vez mientras no venza el tiempo (P4). No se cancela.
class PagoRechazado extends ErrorResponseException {

    PagoRechazado() {
        super(HttpStatus.PAYMENT_REQUIRED, problema(), null);
    }

    private static ProblemDetail problema() {
        var problema = ProblemDetail.forStatusAndDetail(HttpStatus.PAYMENT_REQUIRED,
                "El pedido sigue pendiente de pago: puedes intentar con otra tarjeta");
        problema.setTitle("El pago fue rechazado");
        return problema;
    }
}
