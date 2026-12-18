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

// El guardia de una puerta (RF-17): solo pasa quien tiene el rol administrador, escrito igual que en la tabla usuario.
// También lo cuenta la carta de OpenAPI: candado, 401 (no sé quién eres) y 403 (sé quién eres, pero no puedes).
// Los permisos de cada rol están en docs/seguridad/permisos.md, y PermisosTest los compara con la API.
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@PreAuthorize("hasRole('administrador')")
@SecurityRequirement(name = "bearer")
@ApiResponse(responseCode = "401", description = "Falta iniciar sesión, o el token no es válido",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "403", description = "Tu rol no tiene permiso",
        content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
public @interface SoloAdministrador {
}
