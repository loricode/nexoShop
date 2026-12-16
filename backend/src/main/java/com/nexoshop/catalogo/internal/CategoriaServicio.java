package com.nexoshop.catalogo.internal;

import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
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

    // El UNIQUE de la tabla decide si el nombre está repetido; flush() hace que falle aquí, dentro del try
    @Transactional
    CategoriaRespuesta crear(CategoriaSolicitud solicitud) {
        try {
            return CategoriaRespuesta.de(categorias.saveAndFlush(new Categoria(solicitud.nombre())));
        } catch (DataIntegrityViolationException e) {
            throw new Conflicto("Ya existe la categoría " + solicitud.nombre());
        }
    }

    @Transactional
    Optional<CategoriaRespuesta> renombrar(long id, CategoriaSolicitud solicitud) {
        return categorias.findById(id).map(c -> {
            try {
                c.renombrar(solicitud.nombre());
                categorias.flush();
            } catch (DataIntegrityViolationException e) {
                throw new Conflicto("Ya existe la categoría " + solicitud.nombre());
            }
            return CategoriaRespuesta.de(c);
        });
    }

    @Transactional
    boolean eliminar(long id) {
        if (!categorias.existsById(id)) return false;
        try {
            categorias.deleteById(id);
            categorias.flush();
        } catch (DataIntegrityViolationException e) {
            throw new Conflicto("La categoría " + id + " tiene productos: muévelos antes de eliminarla");
        }
        return true;
    }
}
