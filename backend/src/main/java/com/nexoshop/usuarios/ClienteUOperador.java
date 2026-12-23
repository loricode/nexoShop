package com.nexoshop.usuarios;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.prepost.PreAuthorize;

// Cliente u operador (RF-17). El guardia solo mira el rol: que un cliente vea solo lo suyo lo revisa el servicio.
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@PreAuthorize("hasAnyRole('cliente', 'operador')")
@SecurityRequirement(name = "bearer")
@ApiResponse(responseCode = "401", description = "Falta iniciar sesión, o el token no es válido",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "Tu rol no tiene permiso",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
public @interface ClienteUOperador {
}
