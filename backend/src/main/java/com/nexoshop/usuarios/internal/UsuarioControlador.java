package com.nexoshop.usuarios.internal;

import com.nexoshop.usuarios.SoloAdministrador;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@Tag(name = "Usuarios", description = "RF-17: los roles los asigna un administrador")
@RestController
@RequestMapping("/api/usuarios")
class UsuarioControlador {

    private final UsuarioServicio servicio;

    UsuarioControlador(UsuarioServicio servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Cambiar el rol de una cuenta")
    @ApiResponse(responseCode = "200", description = "La cuenta con su rol nuevo; vale desde el próximo inicio de sesión")
    @ApiResponse(responseCode = "400", description = "Ese rol no existe",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Esa cuenta no existe",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @SoloAdministrador
    @PutMapping("/{id}/rol")
    UsuarioRespuesta cambiarRol(@PathVariable long id, @Valid @RequestBody CambioDeRol cambio) {
        return servicio.cambiarRol(id, cambio.rol())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La cuenta " + id + " no existe"));
    }
}
