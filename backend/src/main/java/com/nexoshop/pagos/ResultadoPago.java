package com.nexoshop.pagos;

// Lo que responde la terminal: aprobado o rechazado. Nada más sale del módulo de pagos.
public enum ResultadoPago {
    APROBADO("aprobado"),
    RECHAZADO("rechazado");

    public final String valor;

    ResultadoPago(String valor) {
        this.valor = valor;
    }
}
