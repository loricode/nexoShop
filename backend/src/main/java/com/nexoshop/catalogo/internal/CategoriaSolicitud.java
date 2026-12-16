package com.nexoshop.catalogo.internal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Lo que el cliente puede enviar: solo el nombre (el id lo pone la base)
record CategoriaSolicitud(
        @Schema(example = "Café")
        @NotBlank(message = "es obligatorio")
        @Size(max = 100, message = "admite hasta 100 caracteres")
        String nombre) {
}
