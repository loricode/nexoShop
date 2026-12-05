package com.nexoshop.catalogo.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String nombre;

    @Column(nullable = false)
    private int existencias;

    protected Producto() {
    }

    public Producto(String nombre, int existencias) {
        this.nombre = nombre;
        this.existencias = existencias;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public int getExistencias() { return existencias; }
}
