package com.nexoshop.catalogo.internal;

import java.math.BigDecimal;

// Crear o reemplazar un producto. Sin id ni unidades: el id lo pone la base y las unidades son del inventario.
record ProductoSolicitud(String nombre, BigDecimal precio, Long categoriaId) {
}
