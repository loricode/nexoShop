package com.nexoshop.pagos.internal;

import com.nexoshop.pagos.ResultadoPago;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

// La terminal de práctica (F-04): no mueve dinero. Decide por la tarjeta de prueba, nunca por lo que diga el cliente.
// Una pasarela real se conectaría aquí, detrás de la misma puerta (Pagos).
@Component
public class PasarelaSimulada {

    static final String APRUEBA = "4242424242424242";
    static final String RECHAZA = "4000000000000002";

    private static final Logger log = LoggerFactory.getLogger(PasarelaSimulada.class);

    private final AtomicInteger cobros = new AtomicInteger();

    public ResultadoPago cobrar(BigDecimal monto, String tarjeta) {
        String numero = tarjeta.replace(" ", "");
        ResultadoPago resultado = switch (numero) {
            case APRUEBA -> ResultadoPago.APROBADO;
            case RECHAZA -> ResultadoPago.RECHAZADO;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Usa una tarjeta de prueba: 4242 4242 4242 4242 aprueba, 4000 0000 0000 0002 rechaza");
        };
        // Solo los 4 últimos dígitos: el número completo nunca va al registro
        log.info("Cobro simulado #{}: ${}, tarjeta terminada en {}, {}", cobros.incrementAndGet(), monto,
                numero.substring(numero.length() - 4), resultado.valor);
        return resultado;
    }

    // Para las pruebas: cuántas veces se cobró
    public int cobros() {
        return cobros.get();
    }
}
