package com.nexoshop.usuarios.internal;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Cuenta", description = "RF-16: registro e inicio de sesión")
@RestController
@RequestMapping("/api/auth")
class AuthControlador {

    private final AuthServicio servicio;

    AuthControlador(AuthServicio servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Crear una cuenta de cliente")
    @ApiResponse(responseCode = "201", description = "Creada; el rol siempre es cliente")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "409", description = "Ese usuario ya existe")
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    UsuarioRespuesta registro(@Valid @RequestBody RegistroSolicitud solicitud) {
        return servicio.registrar(solicitud);
    }

    @Operation(summary = "Iniciar sesión y recibir un token")
    @ApiResponse(responseCode = "200", description = "El token, de tipo Bearer, y en cuántos segundos vence")
    @ApiResponse(responseCode = "401", description = "Usuario o contraseña incorrectos")
    @PostMapping("/login")
    TokenRespuesta login(@Valid @RequestBody LoginSolicitud solicitud) {
        return servicio.iniciarSesion(solicitud);
    }
}
