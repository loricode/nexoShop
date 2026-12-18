package com.nexoshop.usuarios.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

// RF-16, RF-17, RNF-02. La tabla es de la lección 30 (V3). Sin setters: el rol solo cambia con cambiarRol.
@Entity
class Usuario {

    static final String CLIENTE = "cliente";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String usuario;

    @Column(name = "hash_contrasena", nullable = false, length = 100)
    private String hashContrasena;   // "{bcrypt}$2a$10$…": nunca la contraseña

    @Column(nullable = false, length = 20)
    private String rol;

    protected Usuario() {
    }

    // Quien se registra solo puede ser cliente. Los demás roles los asigna un administrador
    static Usuario cliente(String usuario, String hashContrasena) {
        var u = new Usuario();
        u.usuario = usuario;
        u.hashContrasena = hashContrasena;
        u.rol = CLIENTE;
        return u;
    }

    void cambiarRol(String nuevo) {
        this.rol = nuevo;
    }

    Long getId() { return id; }
    String getUsuario() { return usuario; }
    String getHashContrasena() { return hashContrasena; }
    String getRol() { return rol; }
}
