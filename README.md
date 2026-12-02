# PathMind MVP

Plataforma web de orientación vocacional para estudiantes de grados 10° y 11° de instituciones educativas oficiales de Santiago de Cali. Usa el modelo RIASEC de Holland y un motor de recomendación explicable basado en reglas ponderadas.

## Módulos
1. Usuarios y Seguridad
2. Perfil Vocacional
3. Motor de Recomendación Explicable
4. Catálogo Académico

## Stack
Java 21 · Spring Boot 3 · PostgreSQL 16 · Thymeleaf + Bootstrap 5 · Maven · Flyway · JUnit 5 y Mockito

## Estructura
`backend/` código Spring Boot · `database/` scripts SQL · `docs/` documentación · `diagrams/` UML y C4 · `jira/` exportaciones del tablero · `ui-mockups/` diseños · `docker/` contenedores

## Flujo de trabajo
GitFlow: `main`, `develop`, `feature/*`, `release/*`, `hotfix/*`. Todo cambio entra por Pull Request.
Commits: `feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `chore:`.

## Equipo
Kevin Alexander Lucumi Preciado (Product Owner) · Juan López Botero (Scrum Master)

## Ejecutar y probar
Ver [docs/ejecutar.md](docs/ejecutar.md). Plan de pruebas del motor de recomendación en el informe final (Anexo D).

## Pendiente
Despliegue con HTTPS (Docker y Nginx), envío real de correo y límite de intentos de inicio de sesión.
