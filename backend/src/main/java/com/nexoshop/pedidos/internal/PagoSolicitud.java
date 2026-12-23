package com.nexoshop.pedidos.internal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// El pago simulado (F-04): una tarjeta de prueba. El resultado lo decide la terminal, nunca el cuerpo.
record PagoSolicitud(
        @Schema(example = "4242 4242 4242 4242", description = "4242 4242 4242 4242 aprueba; 4000 0000 0000 0002 rechaza")
        @NotBlank(message = "es obligatoria")
        @Pattern(regexp = "[0-9 ]{13,23}", message = "solo dígitos y espacios")
        String tarjeta) {

    // Como la contraseña (lección 34): el número de tarjeta no aparece en ningún registro
    @Override
    public String toString() {
        return "PagoSolicitud[tarjeta=oculta]";
    }
}
