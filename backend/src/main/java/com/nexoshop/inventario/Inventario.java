package com.nexoshop.inventario;

import com.nexoshop.inventario.internal.ExistenciaRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// La ventanilla del inventario: el único que cambia las unidades (RF-07, RNF-05)
@Service
public class Inventario {

    private final ExistenciaRepositorio existencias;

    Inventario(ExistenciaRepositorio existencias) {
        this.existencias = existencias;
    }

    // D3: disponible = al menos 1 unidad
    @Transactional(readOnly = true)
    public boolean disponible(long productoId) {
        return hayUnidades(productoId, 1);
    }

    @Transactional(readOnly = true)
    public boolean hayUnidades(long productoId, int cantidad) {
        return existencias.findById(productoId).map(e -> e.getUnidades() >= cantidad).orElse(false);
    }

    // RF-06, RF-10: aparta las unidades de un pedido confirmado, solo si alcanzan.
    // RNF-05: revisa y descuenta en un solo UPDATE; leer, comparar y guardar en Java deja pasar a varios a la vez.
    @Transactional
    public boolean apartar(long productoId, int cantidad) {
        return existencias.descontarSiAlcanza(productoId, cantidad) == 1;
    }

    // RF-11: devuelve las unidades de un pedido cancelado
    @Transactional
    public void liberar(long productoId, int cantidad) {
        existencias.devolver(productoId, cantidad);
    }
}
