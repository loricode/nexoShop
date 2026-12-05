package com.nexoshop.catalogo;

import com.nexoshop.catalogo.internal.Producto;

import static org.assertj.core.api.Assertions.assertThat;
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
}
