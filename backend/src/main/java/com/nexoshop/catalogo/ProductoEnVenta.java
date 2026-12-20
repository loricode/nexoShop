package com.nexoshop.catalogo;

import java.math.BigDecimal;

// Lo que otro módulo necesita para vender: el precio de hoy. Es null si nadie lo ha fijado todavía (P8)
public record ProductoEnVenta(Long id, String nombre, BigDecimal precio) {
}
