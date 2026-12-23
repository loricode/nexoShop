package com.nexoshop.usuarios;

import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// La puerta de usuarios para otros módulos: de quién es el token. Solo el id: nunca la entidad ni la contraseña.
@Service
public class Usuarios {

    private final JdbcClient db;

    Usuarios(JdbcClient db) {
        this.db = db;
    }

    // El token trae el nombre de usuario (sub); los pedidos guardan el id (usuario_id)
    @Transactional(readOnly = true)
    public Optional<Long> id(String usuario) {
        return db.sql("SELECT id FROM usuario WHERE usuario = ?").param(usuario).query(Long.class).optional();
    }
}
