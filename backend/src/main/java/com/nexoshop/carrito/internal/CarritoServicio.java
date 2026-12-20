package com.nexoshop.carrito.internal;

import com.nexoshop.carrito.internal.CarritoPorRevisar.Aviso;
import com.nexoshop.catalogo.CatalogoServicio;
import com.nexoshop.catalogo.ProductoEnVenta;
import com.nexoshop.inventario.Inventario;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// La caja registradora: lee el precio de hoy y las unidades, y calcula. No guarda el carrito ni aparta nada (RF-03).
@Service
class CarritoServicio {

    private final CatalogoServicio catalogo;
    private final Inventario inventario;

    CarritoServicio(CatalogoServicio catalogo, Inventario inventario) {
        this.catalogo = catalogo;
        this.inventario = inventario;
    }

    @Transactional(readOnly = true)
    CarritoRespuesta calcular(CarritoSolicitud carrito) {
        // RF-04 habla del total de cada producto: el que viene repetido se suma antes de revisar.
        // En long: dos int muy grandes sumados dan un número negativo, que siempre "alcanza".
        Map<Long, Long> cantidades = new LinkedHashMap<>();
        carrito.productos().forEach(l -> cantidades.merge(l.productoId(), (long) l.cantidad(), Long::sum));

        Map<Long, ProductoEnVenta> productos = catalogo.enVenta(cantidades.keySet());
        Map<Long, Integer> unidades = inventario.unidades(cantidades.keySet());

        var lineas = new ArrayList<CarritoRespuesta.Linea>();
        var avisos = new ArrayList<Aviso>();
        cantidades.forEach((id, cantidad) -> {
            var producto = productos.get(id);
            int hay = unidades.getOrDefault(id, 0);
            if (producto == null) avisos.add(new Aviso(id, null, "Este producto ya no está disponible"));
            else if (producto.precio() == null) avisos.add(new Aviso(id, producto.nombre(), "Todavía no tiene precio"));
            else if (cantidad > hay) avisos.add(new Aviso(id, producto.nombre(), "Disponibles: " + hay));   // HU-02: CA-2, CA-3
            else lineas.add(linea(producto, cantidad.intValue()));
        });
        if (!avisos.isEmpty()) throw new CarritoPorRevisar(avisos);

        var subtotal = lineas.stream().map(CarritoRespuesta.Linea::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CarritoRespuesta(lineas, subtotal);
    }

    // Precio con 2 decimales por una cantidad entera: exacto, no hay nada que redondear
    private static CarritoRespuesta.Linea linea(ProductoEnVenta p, int cantidad) {
        return new CarritoRespuesta.Linea(p.id(), p.nombre(), cantidad, p.precio(),
                p.precio().multiply(BigDecimal.valueOf(cantidad)));
    }
}
