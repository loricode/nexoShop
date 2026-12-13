package com.nexoshop.catalogo.internal;

import java.util.List;
import org.springframework.data.domain.Page;

// Una página de resultados, con lo justo para pedir la siguiente
record Pagina<T>(List<T> contenido, int pagina, int tamano, long totalElementos, int totalPaginas) {

    static <T> Pagina<T> de(Page<T> p) {
        return new Pagina<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
    }
}
