package com.nexoshop.catalogo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.nexoshop.catalogo.internal.Producto;
import com.nexoshop.catalogo.internal.ProductoRepositorio;
import com.nexoshop.inventario.Inventario;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

// Tarea 4.1 (D3): el catálogo responde "disponible" con lo que dice el inventario
class CatalogoServicioTest {

    Inventario inventario = mock(Inventario.class);
    CatalogoServicio servicio = new CatalogoServicio(mock(ProductoRepositorio.class), inventario);

    Producto camiseta() {
        Producto p = new Producto("Camiseta Azul");
        ReflectionTestUtils.setField(p, "id", 1L);
        return p;
    }

    // Escenario "Producto disponible"
    @Test
    void productoDisponible() {
        when(inventario.disponible(1L)).thenReturn(true);
        assertThat(servicio.aRespuesta(camiseta()).disponible()).isTrue();
    }

    // Escenario "Producto agotado"
    @Test
    void productoAgotado() {
        when(inventario.disponible(1L)).thenReturn(false);
        assertThat(servicio.aRespuesta(camiseta()).disponible()).isFalse();
    }
}
