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
