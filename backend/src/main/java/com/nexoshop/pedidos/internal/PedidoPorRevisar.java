package com.nexoshop.pedidos.internal;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

// 409: el pedido está bien escrito, pero no se puede confirmar. Un aviso por producto (RF-07).
// Es una RuntimeException: al lanzarla, la transacción devuelve todo lo apartado.
class PedidoPorRevisar extends ErrorResponseException {

    record Aviso(Long productoId, String nombre, String aviso) {
    }

    PedidoPorRevisar(List<Aviso> avisos) {
        super(HttpStatus.CONFLICT, problema(avisos), null);
    }

    private static ProblemDetail problema(List<Aviso> avisos) {
        var problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Revisa los productos de 'avisos'");
        problema.setTitle("El pedido no se puede confirmar");
        problema.setProperty("avisos", avisos);
        return problema;
    }
}
