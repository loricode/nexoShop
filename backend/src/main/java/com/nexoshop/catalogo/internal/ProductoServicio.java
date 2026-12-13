package com.nexoshop.catalogo.internal;

import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    boolean eliminar(long id) {
        if (!productos.existsById(id)) return false;
        productos.deleteById(id);
        return true;
    }

    // Lección 33: esto será un 400 con un mensaje claro
    private Categoria categoria(Long id) {
        if (id == null) return null;
        return categorias.findById(id).orElseThrow(() -> new IllegalArgumentException("La categoría " + id + " no existe"));
    }
}
