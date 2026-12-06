# Entorno de desarrollo · NexoShop

Herramientas necesarias para el curso y cómo verificarlas.
Ejecuta `scripts/verificar-entorno.ps1` en PowerShell: todas deben salir en **OK**.

| Herramienta | Versión | Para qué la usamos | Verificar |
|---|---|---|---|
| Git | 2.x | Historia del proyecto (módulo 2) | `git --version` |
| Java (Temurin) | 21 LTS | Backend con Spring Boot (módulo 7) | `java -version` |
| Node.js | LTS | Frontend con React y Vite (módulo 10) | `node -v` |
| Docker Desktop | 4.x | PostgreSQL y contenedores (módulos 6 y 13) | `docker run hello-world` |
| VS Code | última | Editor + extensión de Claude Code | `code --version` |
| Claude Code | última | Agente de programación | `claude --version` |

## Notas

- Maven no se instala: el proyecto Spring Boot trae su propio `mvnw`.
- PostgreSQL no se instala en Windows: corre en un contenedor de Docker.
- Si un comando "no se reconoce", cierra y abre la terminal.
- Si `java -version` no muestra 21, revisa `JAVA_HOME` y el orden del `PATH`.

## Ejecutar la verificación

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\verificar-entorno.ps1
```

## Base de datos de desarrollo

PostgreSQL 17 en Docker (`compose.yaml`), la misma versión mayor que usan las pruebas (Testcontainers: `postgres:17`).

```powershell
Copy-Item .env.example .env        # la primera vez: cambia las dos claves
docker compose up -d --wait        # levanta la base y espera a que esté lista
docker compose exec db psql -U nexoshop -d nexoshop   # consola SQL (\q para salir)
cd backend; ./mvnw spring-boot:run # Flyway aplica las migraciones al arrancar
```

| Usuario | Para qué | Permisos |
|---|---|---|
| `postgres` | Administrar el servidor | Superusuario: solo para tareas de administración |
| `nexoshop` | La aplicación | Dueño de la base `nexoshop`, sin permisos especiales |

- El puerto 5432 solo escucha en este computador (`127.0.0.1`).
- Los datos viven en el volumen `nexoshop_datos`: `docker compose down` los conserva; `docker compose down -v` **los borra**.
- `db/init/` corre **una sola vez**, cuando el volumen está vacío. Si cambias `NEXOSHOP_DB_PASSWORD` después, actualiza
  la clave sin borrar datos:

  ```powershell
  "\getenv clave NEXOSHOP_DB_PASSWORD`nALTER ROLE nexoshop PASSWORD :'clave';" | docker compose exec -T db psql -U postgres
  ```
- Las pruebas no usan esta base: Testcontainers crea una propia y la borra al terminar.
- Cliente gráfico (opcional): `docker compose --profile herramientas up -d` y abre <http://localhost:5050>
  (usuario `admin@example.com`, clave `POSTGRES_PASSWORD`). El servidor "NexoShop (desarrollo)" ya está registrado
  (`db/pgadmin/servers.json`) y pide la clave de `nexoshop`.
