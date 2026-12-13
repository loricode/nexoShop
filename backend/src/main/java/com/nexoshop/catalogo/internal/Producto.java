package com.nexoshop.catalogo.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;

// El catálogo es dueño de qué se vende. Cuántas unidades hay es del inventario.
// Sin setId: el id lo pone la base, nunca el cliente.
@Entity
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String nombre;

    @Column(precision = 12, scale = 2)   // opcional hasta P8
    private BigDecimal precio;

    @ManyToOne(fetch = FetchType.LAZY)   // RF-19: una categoría como máximo
    private Categoria categoria;

    protected Producto() {
    }

    public Producto(String nombre) {
        this.nombre = nombre;
    }

    Producto(String nombre, BigDecimal precio, Categoria categoria) {
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
    }

    void actualizar(String nombre, BigDecimal precio, Categoria categoria) {
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public BigDecimal getPrecio() { return precio; }
    public Categoria getCategoria() { return categoria; }
}
