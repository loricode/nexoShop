package com.nexoshop.carrito.internal;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.ErrorResponseException;

// 409: el carrito está bien escrito, pero choca con las existencias o los precios de hoy. Un aviso por producto.
class CarritoPorRevisar extends ErrorResponseException {

    record Aviso(Long productoId, String nombre, String aviso) {
    }

    CarritoPorRevisar(List<Aviso> avisos) {
        super(HttpStatus.CONFLICT, problema(avisos), null);
    }

    private static ProblemDetail problema(List<Aviso> avisos) {
        var problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Revisa los productos de 'avisos'");
        problema.setTitle("El carrito no se puede calcular");
        problema.setProperty("avisos", avisos);
        return problema;
    }
}
