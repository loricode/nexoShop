package com.nexoshop.carrito.internal;

import com.nexoshop.usuarios.SoloCliente;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Carrito", description = "RF-03 a RF-05: el navegador guarda el carrito; la API lo revisa y le pone precios")
@RestController
@RequestMapping("/api/carrito")
class CarritoControlador {

    private final CarritoServicio servicio;

    CarritoControlador(CarritoServicio servicio) {
        this.servicio = servicio;
    }

    @Operation(summary = "Calcular el carrito", description = "No guarda nada ni aparta unidades")
    @ApiResponse(responseCode = "200", description = "Cada producto con su precio de hoy, y el subtotal")
    @ApiResponse(responseCode = "400", description = "Una cantidad menor que 1 o con decimales",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "No alcanzan las unidades o falta un precio: un aviso por producto",
            content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    @SoloCliente
    @PostMapping
    CarritoRespuesta calcular(@Valid @RequestBody CarritoSolicitud carrito) {
        return servicio.calcular(carrito);
    }
}
