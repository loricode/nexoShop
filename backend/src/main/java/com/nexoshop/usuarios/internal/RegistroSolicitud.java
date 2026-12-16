package com.nexoshop.usuarios.internal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Sin rol: quien se registra es cliente. Un "rol" en el cuerpo se ignora.
record RegistroSolicitud(
        @Schema(example = "ana")
        @NotBlank(message = "es obligatorio")
        @Size(max = 100, message = "admite hasta 100 caracteres")
        String usuario,

        @Schema(example = "Cafe-de-Huila-2026")
        @NotBlank(message = "es obligatoria")
        @Size(min = 12, max = 64, message = "debe tener de 12 a 64 caracteres")
        @HastaBytes(value = 72, message = "es demasiado larga para bcrypt: usa menos tildes o eñes")
        String contrasena) {

    // Un record imprime todos sus campos: sin esto, la contraseña llega a cualquier log que lo muestre
    @Override
    public String toString() {
        return "RegistroSolicitud[usuario=" + usuario + ", contrasena=***]";
    }
}
