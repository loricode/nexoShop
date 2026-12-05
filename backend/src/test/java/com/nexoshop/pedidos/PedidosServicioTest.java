package com.nexoshop.pedidos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.nexoshop.inventario.Inventario;
import org.junit.jupiter.api.Test;

class PedidosServicioTest {

    Inventario inventario = mock(Inventario.class);
    PedidosServicio servicio = new PedidosServicio(inventario);

    @Test
    void alcanzanLasUnidades() {
        when(inventario.hayUnidades(1L, 2)).thenReturn(true);
        assertThat(servicio.alcanzanLasUnidades(1L, 2)).isTrue();
    }

    @Test
    void confirmarApartaPorLaPuertaDelInventario() {
        when(inventario.apartar(1L, 2)).thenReturn(true);
        assertThat(servicio.confirmar(1L, 2)).isTrue();
    }
}
