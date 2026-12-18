package com.nexoshop.usuarios.internal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

// Los mismos roles del CHECK de la tabla usuario (V3)
record CambioDeRol(
        @Schema(example = "operador")
        @NotNull(message = "es obligatorio")
        @Pattern(regexp = "cliente|operador|administrador", message = "debe ser cliente, operador o administrador")
        String rol) {
}
