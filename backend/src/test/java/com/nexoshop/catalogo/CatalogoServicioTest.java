package com.nexoshop.catalogo;

import com.nexoshop.catalogo.internal.Producto;
import com.nexoshop.catalogo.internal.ProductoRepositorio;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.Test;

// Tarea 4.1 (D3): disponible = existencias >= 1
class CatalogoServicioTest {

    // Escenario "Producto disponible"
    @Test
    void productoDisponible() {
        assertThat(CatalogoServicio.aRespuesta(new Producto("Camiseta Azul", 3)).disponible()).isTrue();
    }

    // Escenario "Producto agotado"
    @Test
    void productoAgotado() {
        assertThat(CatalogoServicio.aRespuesta(new Producto("Camiseta Azul", 0)).disponible()).isFalse();
    }

    // La puerta para otros módulos: hayUnidades
    @Test
    void hayUnidadesSiAlcanzan() {
        ProductoRepositorio repositorio = mock(ProductoRepositorio.class);
        when(repositorio.findById(1L)).thenReturn(Optional.of(new Producto("Camiseta Azul", 3)));
        assertThat(new CatalogoServicio(repositorio).hayUnidades(1L, 3)).isTrue();
        assertThat(new CatalogoServicio(repositorio).hayUnidades(1L, 4)).isFalse();
    }

    @Test
    void noHayUnidadesSiElProductoNoExiste() {
        ProductoRepositorio repositorio = mock(ProductoRepositorio.class);
        when(repositorio.findById(9L)).thenReturn(Optional.empty());
        assertThat(new CatalogoServicio(repositorio).hayUnidades(9L, 1)).isFalse();
    }
}
