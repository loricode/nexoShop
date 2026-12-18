package com.nexoshop.usuarios.internal;

import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class UsuarioServicio {

    private final UsuarioRepositorio usuarios;

    UsuarioServicio(UsuarioRepositorio usuarios) {
        this.usuarios = usuarios;
    }

    // El rol nuevo vale desde el próximo inicio de sesión: los tokens ya emitidos conservan el anterior (30 min como máximo)
    @Transactional
    Optional<UsuarioRespuesta> cambiarRol(long id, String rol) {
        return usuarios.findById(id).map(u -> {
            u.cambiarRol(rol);
            return UsuarioRespuesta.de(u);
        });
    }
}
