package com.nexoshop.pedidos;

import com.nexoshop.inventario.Inventario;
import org.springframework.stereotype.Service;

// HU-06: confirmar un pedido de WhatsApp aparta sus unidades (RF-10).
// Las unidades son del inventario: pedidos pregunta y pide por su puerta.
@Service
public class PedidosServicio {

    private final Inventario inventario;

    PedidosServicio(Inventario inventario) {
        this.inventario = inventario;
    }

    public boolean alcanzanLasUnidades(long productoId, int cantidad) {
        return inventario.hayUnidades(productoId, cantidad);
    }

    public boolean confirmar(long productoId, int cantidad) {
        return inventario.apartar(productoId, cantidad);
    }
}
