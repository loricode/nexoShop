package com.nexoshop.pedidos.internal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// RF-11, HU-07 CA-2: sin motivo no se cancela. El mismo límite que la columna motivo_cancelacion
record CancelacionSolicitud(
        @Schema(example = "respuesta tardía")
        @NotBlank(message = "Indica el motivo")
        @Size(max = 200, message = "máximo 200 caracteres")
        String motivo) {
}
