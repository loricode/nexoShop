package com.nexoshop.pedidos.internal;

import org.springframework.data.jpa.repository.JpaRepository;

interface PedidoRepositorio extends JpaRepository<Pedido, Long> {
}
