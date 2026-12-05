package com.nexoshop.pedidos;

import com.nexoshop.catalogo.CatalogoServicio;
import org.springframework.stereotype.Service;

// HU-06: antes de confirmar un pedido de WhatsApp, revisar si alcanzan las unidades.
// Pide la respuesta por la puerta del catálogo; no entra a catalogo.internal.
@Service
public class PedidosServicio {

    private final CatalogoServicio catalogo;

    PedidosServicio(CatalogoServicio catalogo) {
        this.catalogo = catalogo;
    }

    public boolean alcanzanLasUnidades(long productoId, int cantidad) {
        return catalogo.hayUnidades(productoId, cantidad);
    }
}
