package com.nexoshop.catalogo;

// D3: la respuesta dice si está disponible, no cuántas unidades hay
public record ProductoEncontrado(Long id, String nombre, boolean disponible) {
}
