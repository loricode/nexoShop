package com.nexoshop.catalogo;

import com.nexoshop.catalogo.internal.Producto;
import com.nexoshop.catalogo.internal.ProductoRepositorio;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CatalogoServicio {

    private final ProductoRepositorio repositorio;

    CatalogoServicio(ProductoRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Transactional(readOnly = true)
    public List<ProductoEncontrado> buscar(String texto) {
        return repositorio.buscarPorNombre(texto).stream().map(CatalogoServicio::aRespuesta).toList();
    }

    // Puerta para otros módulos (pedidos): responde sí o no, sin entregar la entidad ni el repositorio
    @Transactional(readOnly = true)
    public boolean hayUnidades(long productoId, int cantidad) {
        return repositorio.findById(productoId)
                .map(p -> p.getExistencias() >= cantidad)
                .orElse(false);
    }

    // D3: disponible = al menos 1 unidad
    static ProductoEncontrado aRespuesta(Producto p) {
        return new ProductoEncontrado(p.getId(), p.getNombre(), p.getExistencias() >= 1);
    }
}
