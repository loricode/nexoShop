package com.nexoshop.carrito.internal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

// El carrito completo, como lo tiene el navegador: qué producto y cuántos. Sin precios: los pone el servidor.
record CarritoSolicitud(
        @NotNull(message = "es obligatorio")
        @Size(max = 100, message = "admite hasta 100 productos")
        List<@NotNull(message = "es obligatorio") @Valid Linea> productos) {

    record Linea(
            @Schema(example = "1")
            @NotNull(message = "es obligatorio")
            Long productoId,

            @Schema(example = "2", description = "RF-05: entera, desde 1")
            @NotNull(message = "es obligatoria")
            @Min(value = 1, message = "debe ser 1 o más")
            Integer cantidad) {
    }
}
