package com.nexoshop;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

// La carta del restaurante: /v3/api-docs (OpenAPI 3.1) y /swagger-ui.html, generadas desde el código
@Configuration
@OpenAPIDefinition(info = @Info(title = "API de NexoShop", version = "0.3",
        description = "Catálogo y categorías (RF-18, RF-19). Errores en formato ProblemDetail (RFC 9457)"))
class DocumentacionApi {
}
