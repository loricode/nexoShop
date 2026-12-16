package com.nexoshop.catalogo.internal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

// Crear o reemplazar un producto. Sin id ni unidades: el id lo pone la base y las unidades son del inventario.
// Las reglas son las mismas de la tabla (V1, V6): aquí se responden con un mensaje claro, allá son la última defensa.
record ProductoSolicitud(
        @Schema(example = "Café de Huila 250 g")
        @NotBlank(message = "es obligatorio")
        @Size(max = 200, message = "admite hasta 200 caracteres")
        String nombre,

        @Schema(example = "21450.10", description = "En pesos. Opcional hasta P8")
        @PositiveOrZero(message = "no puede ser negativo")
        @Digits(integer = 10, fraction = 2, message = "admite hasta 10 enteros y 2 decimales")
        BigDecimal precio,

        @Schema(example = "1", description = "RF-19: opcional")
        @Positive(message = "debe ser un id válido")
        Long categoriaId) {
}
