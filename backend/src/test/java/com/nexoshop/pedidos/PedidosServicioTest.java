package com.nexoshop.pedidos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.nexoshop.catalogo.CatalogoServicio;
import org.junit.jupiter.api.Test;

class PedidosServicioTest {

    CatalogoServicio catalogo = mock(CatalogoServicio.class);
    PedidosServicio servicio = new PedidosServicio(catalogo);

    @Test
    void alcanzanLasUnidades() {
        when(catalogo.hayUnidades(1L, 2)).thenReturn(true);
        assertThat(servicio.alcanzanLasUnidades(1L, 2)).isTrue();
    }

    @Test
    void noAlcanzanLasUnidades() {
        when(catalogo.hayUnidades(1L, 2)).thenReturn(false);
        assertThat(servicio.alcanzanLasUnidades(1L, 2)).isFalse();
    }
}
