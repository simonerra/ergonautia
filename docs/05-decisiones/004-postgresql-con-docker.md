# ADR-004: PostgreSQL con Docker en vez de SQLite

- **Estado:** aceptada
- **Fecha:** 2026-12-08
- **Reemplaza:** la base de datos elegida en [ADR-002](002-stack-y-arquitectura.md)

## Contexto

[ADR-002](002-stack-y-arquitectura.md) eligió SQLite, en un archivo dentro de la carpeta de datos de la persona. Al armar el walking skeleton aparecieron dos costos:

- Spring Data JDBC no trae soporte para SQLite: habría que escribir y mantener un dialect propio.
- SQLite tiene pocos tipos (no tiene UUID, fechas con zona horaria ni JSON) y no se parece a la base de datos que usaría un producto en la nube (Q7).

## Decisión

**PostgreSQL 18 en Docker**, en el computador de la persona (Q1 se mantiene).

| Uso | Cómo |
|---|---|
| Desarrollo | `backend/compose.yaml`. `./mvnw spring-boot:run` levanta el container y se conecta solo, con el soporte de Docker Compose de Spring Boot. Los datos quedan en el volumen `ergonautia-data` |
| Tests | Testcontainers: cada ejecución usa un PostgreSQL desechable |
| End-to-end | `./mvnw spring-boot:test-run`: la app con el PostgreSQL de Testcontainers, sin tocar la base de desarrollo |

## Consecuencias

- ✅ Spring Data JDBC funciona sin configuración extra.
- ✅ Tipos reales: UUID, fechas con zona horaria y JSONB.
- ✅ Desarrollo, tests y un futuro servicio en la nube usan la misma base de datos (Q7).
- ✅ Los tests nunca tocan los datos reales: cada ejecución tiene su base desechable.
- ⚠️ Hay que tener Docker Desktop abierto para ejecutar la app y los tests.
- ⚠️ Para entregar Ergonautia a otras personas como herramienta local, Docker es un requisito pesado. Se revisa cuando llegue ese momento.
