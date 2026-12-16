package com.nexoshop.catalogo.internal;

import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// La cocina de los productos. Convierte a DTO aquí, dentro de la transacción: la categoría se carga a pedido (LAZY)
@Service
class ProductoServicio {

    private final ProductoRepositorio productos;
    private final CategoriaRepositorio categorias;

    ProductoServicio(ProductoRepositorio productos, CategoriaRepositorio categorias) {
        this.productos = productos;
        this.categorias = categorias;
    }

    @Transactional(readOnly = true)
    Pagina<ProductoRespuesta> listar(Long categoriaId, Pageable pagina) {
        var resultado = categoriaId == null ? productos.findAll(pagina) : productos.findByCategoriaId(categoriaId, pagina);
        return Pagina.de(resultado.map(ProductoRespuesta::de));
    }

    @Transactional(readOnly = true)
    Optional<ProductoRespuesta> obtener(long id) {
        return productos.findById(id).map(ProductoRespuesta::de);
    }

    @Transactional
    ProductoRespuesta crear(ProductoSolicitud s) {
        var nuevo = new Producto(s.nombre(), s.precio(), categoria(s.categoriaId()));
        return ProductoRespuesta.de(productos.save(nuevo));
    }

    @Transactional
    Optional<ProductoRespuesta> reemplazar(long id, ProductoSolicitud s) {
        return productos.findById(id).map(p -> {
            p.actualizar(s.nombre(), s.precio(), categoria(s.categoriaId()));
            return ProductoRespuesta.de(p);
        });
    }

    // La llave foránea decide si se puede borrar (no se pregunta antes: eso sería leer, comparar y guardar).
    // flush() envía el DELETE aquí, dentro del try, y no al confirmar la transacción.
    @Transactional
    boolean eliminar(long id) {
        if (!productos.existsById(id)) return false;
        try {
            productos.deleteById(id);
            productos.flush();
        } catch (DataIntegrityViolationException e) {
            throw new Conflicto("El producto " + id + " tiene existencias o pedidos: no se puede eliminar");
        }
        return true;
    }

    // Una categoría que no existe es un dato mal enviado: 400, no 404 (la ruta sí existe)
    private Categoria categoria(Long id) {
        if (id == null) return null;
        return categorias.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría " + id + " no existe"));
    }
}
