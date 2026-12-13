package com.nexoshop.catalogo.internal;

// Lo que la API muestra de una categoría
record CategoriaRespuesta(Long id, String nombre) {

    static CategoriaRespuesta de(Categoria c) {
        return c == null ? null : new CategoriaRespuesta(c.getId(), c.getNombre());
    }
}
