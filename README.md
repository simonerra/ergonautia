# Ergonautia

Aplicación para **gestionar postulaciones a empleos y mejorar su calidad**: muestra en qué etapa va cada postulación y qué hay que hacer después. Funciona en el computador de la persona: los datos son suyos.

> Estado: walking skeleton. La primera funcionalidad en construcción es *Registrar y seguir postulaciones*.

## Cómo se construye

Es también un proyecto de aprendizaje: **Extreme Programming**, **Spec-Driven Development con IA** (OpenSpec) y **Domain-Driven Design**, con Event Storming y diagramas como código.

| | |
|---|---|
| Visión | [`docs/01-producto/vision.md`](docs/01-producto/vision.md) |
| Dominio (DDD) | [`docs/02-dominio/`](docs/02-dominio/README.md) |
| Metodología | [`docs/03-proceso/metodologia.md`](docs/03-proceso/metodologia.md) |
| Arquitectura | [`docs/04-arquitectura/`](docs/04-arquitectura/README.md) |
| Decisiones (ADR) | [`docs/05-decisiones/`](docs/05-decisiones/) |

## Stack

Spring Boot 4 (Java 25) · Spring Modulith · PostgreSQL · Angular 22 · Playwright. Monolito modular con un módulo por bounded context y arquitectura hexagonal ([ADR-002](docs/05-decisiones/002-stack-y-arquitectura.md)).

```
backend/    API en Spring Boot
frontend/   Interfaz en Angular
e2e/        Tests end-to-end con Playwright
api/        OpenAPI y colección de Postman
docs/       Documentación
```

## Requisitos

- JDK 25
- Node.js 22 o superior
- Docker Desktop, abierto mientras corren la API y los tests

Maven no hace falta: el backend trae su wrapper (`mvnw`).

## Ejecutar

En dos terminales:

```bash
cd backend && ./mvnw spring-boot:run      # API en http://127.0.0.1:8080
cd frontend && npm install && npm start   # Interfaz en http://localhost:4200
```

La API levanta sola el PostgreSQL de `backend/compose.yaml`. Los datos quedan en el volumen de Docker `ergonautia-data`, nunca dentro del repositorio.

## Tests

```bash
cd backend && ./mvnw test                    # Rápidos: dominio y arquitectura, sin Docker
cd backend && ./mvnw verify                  # Todos: además, integración con PostgreSQL
cd frontend && npm test -- --watch=false     # Componentes
cd e2e && npm install && npx playwright install chromium && npm test   # End-to-end
```

Los tests usan siempre un PostgreSQL desechable (Testcontainers), nunca los datos reales.
