package com.nexoshop.catalogo;

import com.nexoshop.catalogo.internal.Producto;
import com.nexoshop.catalogo.internal.ProductoRepositorio;
import com.nexoshop.inventario.Inventario;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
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

    // Para el carrito y los pedidos: el precio de hoy. Un producto que no existe no aparece en la respuesta.
    @Transactional(readOnly = true)
    public Map<Long, ProductoEnVenta> enVenta(Collection<Long> ids) {
        return repositorio.findAllById(ids).stream()
                .collect(Collectors.toMap(Producto::getId, p -> new ProductoEnVenta(p.getId(), p.getNombre(), p.getPrecio())));
    }

    // D3: el catálogo pregunta "¿disponible?" por la puerta del inventario; no ve las unidades
    ProductoEncontrado aRespuesta(Producto p) {
        return new ProductoEncontrado(p.getId(), p.getNombre(), inventario.disponible(p.getId()));
    }
}
