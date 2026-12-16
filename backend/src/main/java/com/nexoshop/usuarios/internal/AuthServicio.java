package com.nexoshop.usuarios.internal;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class AuthServicio {

    private final UsuarioRepositorio usuarios;
    private final PasswordEncoder contrasenas;
    private final AuthenticationManager autenticador;
    private final Tokens tokens;

    AuthServicio(UsuarioRepositorio usuarios, PasswordEncoder contrasenas, AuthenticationManager autenticador, Tokens tokens) {
        this.usuarios = usuarios;
        this.contrasenas = contrasenas;
        this.autenticador = autenticador;
        this.tokens = tokens;
    }

    // RNF-02: se guarda el hash con sal (bcrypt), nunca la contraseña. El UNIQUE de la tabla decide si ya existe.
    @Transactional
    UsuarioRespuesta registrar(RegistroSolicitud s) {
        try {
            var nuevo = usuarios.saveAndFlush(Usuario.cliente(s.usuario(), contrasenas.encode(s.contrasena())));
            return UsuarioRespuesta.de(nuevo);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese usuario ya existe");
        }
    }

    // RF-16. Usuario que no existe o contraseña equivocada: la misma respuesta, para no revelar quién tiene cuenta
    TokenRespuesta iniciarSesion(LoginSolicitud s) {
        try {
            var quien = autenticador.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(s.usuario(), s.contrasena()));
            return tokens.emitir(quien);
        } catch (BadCredentialsException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos");
        } catch (AuthenticationException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No se pudo iniciar sesión");
        }
    }
}
