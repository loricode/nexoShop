package com.nexoshop.inventario.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

// Sin setUnidades: las unidades solo cambian con los UPDATE de ExistenciaRepositorio (RNF-05)
@Entity
public class Existencia {

    @Id
    @Column(name = "producto_id")
    private Long productoId;

    @Column(nullable = false)
    private int unidades;

    protected Existencia() {
    }

    public Existencia(Long productoId, int unidades) {
        this.productoId = productoId;
        this.unidades = unidades;
    }

    public Long getProductoId() { return productoId; }
    public int getUnidades() { return unidades; }
}
