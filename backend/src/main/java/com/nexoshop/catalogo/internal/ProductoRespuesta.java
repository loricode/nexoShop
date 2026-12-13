package com.nexoshop.catalogo.internal;

import java.math.BigDecimal;

// Lo que la API muestra de un producto: un plato servido, no la entidad de la despensa
record ProductoRespuesta(Long id, String nombre, BigDecimal precio, CategoriaRespuesta categoria) {

    static ProductoRespuesta de(Producto p) {
        return new ProductoRespuesta(p.getId(), p.getNombre(), p.getPrecio(), CategoriaRespuesta.de(p.getCategoria()));
    }
}
