package com.nexoshop.catalogo;

import com.nexoshop.catalogo.internal.Producto;
import com.nexoshop.catalogo.internal.ProductoRepositorio;
import com.nexoshop.inventario.Inventario;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogoServicio {

    private final ProductoRepositorio repositorio;
    private final Inventario inventario;

    CatalogoServicio(ProductoRepositorio repositorio, Inventario inventario) {
        this.repositorio = repositorio;
        this.inventario = inventario;
    }

    @Transactional(readOnly = true)
    public List<ProductoEncontrado> buscar(String texto) {
        return repositorio.buscarPorNombre(texto).stream().map(this::aRespuesta).toList();
    }

    // D3: el catálogo pregunta "¿disponible?" por la puerta del inventario; no ve las unidades
    ProductoEncontrado aRespuesta(Producto p) {
        return new ProductoEncontrado(p.getId(), p.getNombre(), inventario.disponible(p.getId()));
    }
}
