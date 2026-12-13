package com.nexoshop.catalogo.internal;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// La cocina: recibe la solicitud, trabaja con la despensa y entrega la respuesta servida
@Service
class CategoriaServicio {

    private final CategoriaRepositorio categorias;

    CategoriaServicio(CategoriaRepositorio categorias) {
        this.categorias = categorias;
    }

    @Transactional(readOnly = true)
    List<CategoriaRespuesta> listar() {
        return categorias.findAll(Sort.by("nombre")).stream().map(CategoriaRespuesta::de).toList();
    }

    @Transactional(readOnly = true)
    Optional<CategoriaRespuesta> obtener(long id) {
        return categorias.findById(id).map(CategoriaRespuesta::de);
    }

    @Transactional
    CategoriaRespuesta crear(CategoriaSolicitud solicitud) {
        return CategoriaRespuesta.de(categorias.save(new Categoria(solicitud.nombre())));
    }

    @Transactional
    Optional<CategoriaRespuesta> renombrar(long id, CategoriaSolicitud solicitud) {
        return categorias.findById(id).map(c -> {
            c.renombrar(solicitud.nombre());
            return CategoriaRespuesta.de(c);
        });
    }

    @Transactional
    boolean eliminar(long id) {
        if (!categorias.existsById(id)) return false;
        categorias.deleteById(id);
        return true;
    }
}
