package com.nexoshop.pagos;

import com.nexoshop.pagos.internal.PasarelaSimulada;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// La puerta de pagos (RF-08). Idempotente: cada intento llega con su clave (Idempotency-Key) y la misma clave
// nunca cobra dos veces: responde lo que respondió la primera vez. El número de tarjeta no se guarda ni se registra.
@Service
public class Pagos {

    private final JdbcClient db;
    private final PasarelaSimulada pasarela;

    Pagos(JdbcClient db, PasarelaSimulada pasarela) {
        this.db = db;
        this.pasarela = pasarela;
    }

    record Intento(long pedidoId, String resultado) {
    }

    // ¿Esta clave ya se usó? Con este pedido: su resultado. Con otro pedido: 409.
    @Transactional(readOnly = true)
    public Optional<ResultadoPago> anterior(long pedidoId, String clave) {
        return db.sql("SELECT pedido_id, resultado FROM pago WHERE clave = ?").param(clave).query(Intento.class).optional()
                .map(i -> {
                    if (i.pedidoId() != pedidoId)
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta clave de pago ya se usó con otro pedido");
                    return i.resultado().equals(ResultadoPago.APROBADO.valor) ? ResultadoPago.APROBADO : ResultadoPago.RECHAZADO;
                });
    }

    // Cobra una vez y guarda el intento con su clave. Quien llama ya revisó anterior() con el pedido bloqueado.
    @Transactional
    public ResultadoPago cobrar(long pedidoId, BigDecimal monto, String tarjeta, String clave) {
        var resultado = pasarela.cobrar(monto, tarjeta);
        db.sql("INSERT INTO pago (pedido_id, clave, resultado, monto) VALUES (?, ?, ?, ?)")
                .params(pedidoId, clave, resultado.valor, monto).update();
        return resultado;
    }
}
