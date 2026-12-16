package com.nexoshop.usuarios.internal;

// Lo que se muestra de un usuario: ni la contraseña ni su hash
record UsuarioRespuesta(Long id, String usuario, String rol) {

    static UsuarioRespuesta de(Usuario u) {
        return new UsuarioRespuesta(u.getId(), u.getUsuario(), u.getRol());
    }
}
