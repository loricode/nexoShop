package com.nexoshop.pedidos.internal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

// Lo mismo que el carrito: qué producto y cuántos. Sin precio, sin canal y sin estado: los pone el servidor.
record PedidoSolicitud(
        @NotNull(message = "es obligatorio")
        @Size(min = 1, max = 100, message = "debe tener entre 1 y 100 productos")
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
