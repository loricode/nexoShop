package com.nexoshop.usuarios.internal;

import jakarta.validation.constraints.NotBlank;

record LoginSolicitud(@NotBlank(message = "es obligatorio") String usuario,
                      @NotBlank(message = "es obligatoria") String contrasena) {

    @Override
    public String toString() {
        return "LoginSolicitud[usuario=" + usuario + ", contrasena=***]";
    }
}
