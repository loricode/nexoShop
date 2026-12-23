package com.nexoshop.pedidos.internal;

import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

interface PedidoRepositorio extends JpaRepository<Pedido, Long> {

    // SELECT … FOR UPDATE: quien cambia el estado bloquea la fila hasta el final de su transacción.
    // Leer, comparar y guardar sin bloquear deja que dos cancelaciones liberen dos veces (lección 38)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Pedido p WHERE p.id = :id")
    Optional<Pedido> paraCambiar(long id);

    // P4: los pendientes de un canal confirmados antes del límite
    @Query("SELECT p.id FROM Pedido p WHERE p.canal = :canal AND p.estado = :estado AND p.creadoEn < :limite ORDER BY p.id")
    List<Long> pendientesDesde(Canal canal, EstadoPedido estado, Instant limite);
}
