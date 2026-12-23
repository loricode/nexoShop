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

// El guardia de las puertas del equipo (RF-17): WhatsApp y mostrador los atiende el operador (PRD F-02 y F-03).
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@PreAuthorize("hasRole('operador')")
@SecurityRequirement(name = "bearer")
@ApiResponse(responseCode = "401", description = "Falta iniciar sesión, o el token no es válido",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "Tu rol no tiene permiso",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
public @interface SoloOperador {
}
