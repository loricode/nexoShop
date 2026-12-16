# NexoShop

## Cómo empezar

1. Prepara tu entorno: [docs/entorno.md](docs/entorno.md)
2. Verifícalo: `.\scripts\verificar-entorno.ps1`
3. Levanta la base y la API: `docker compose up -d` y, en `backend/`, `./mvnw spring-boot:run`
4. La API, documentada y para probar: http://localhost:8080/swagger-ui.html (OpenAPI en `/v3/api-docs`)
