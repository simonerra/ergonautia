# ADR-002: Stack y arquitectura

- **Estado:** aceptada. La base de datos la reemplaza [ADR-004](004-postgresql-con-docker.md) y el acceso a datos, [ADR-005](005-spring-data-jpa-y-lombok.md)
- **Fecha:** 2026-12-08

## Contexto

Antes del walking skeleton hay que decidir con qué se construye Ergonautia y cómo se organiza el código. La decisión debe cumplir:

| # | Requisito | Origen |
|---|---|---|
| Q1 | Los datos quedan en el computador de la persona, sin servidor externo | [Visión](../01-producto/vision.md), principio 1 |
| Q2 | Lo esencial funciona sin internet; solo la IA lo necesita | Visión, principio 3 |
| Q3 | Un solo usuario, en Windows primero, sin cerrar macOS y Linux | Visión, fuera de alcance |
| Q4 | Interfaz rica: board con arrastrar y soltar, listas, filtros, textos largos | [Read models](../02-dominio/04-postulaciones.md) |
| Q5 | El modelo de dominio (aggregates, invariants) se prueba sin base de datos ni framework | DDD y TDD ([metodología](../03-proceso/metodologia.md)) |
| Q6 | Cada bounded context crece sin enredarse con los demás, y eso se puede verificar | [Bounded contexts](../02-dominio/03-bounded-contexts.md) |
| Q7 | No cerrar la puerta a un producto con cuentas en la nube | Visión |
| Q8 | La energía de aprendizaje va al proceso (XP, SDD, DDD), no a aprender un stack nuevo | [Metodología](../03-proceso/metodologia.md) |

## Opciones

| Opción | A favor | En contra |
|---|---|---|
| **A. Spring Boot + Angular + SQLite** | Es el stack que mejor domina el autor (Q8). Spring Modulith verifica los límites entre módulos y trae domain events entre ellos (Q6). Spring Data JDBC está pensado para aggregates de DDD. Angular CDK trae drag and drop para el board (Q4). Camino directo a la nube con PostgreSQL y Spring Security (Q7) | Dos lenguajes (Java y TypeScript) sin tipos compartidos; más memoria y arranque más lento que Node para una herramienta personal |
| B. NestJS + React + SQLite | Un solo lenguaje con tipos compartidos; liviano; usado en el prototipo anterior | Stack menos dominado: parte del aprendizaje se iría al stack. Los límites entre módulos no se verifican solos |
| C. Tauri + React + SQLite | Programa de escritorio liviano | Backend en Rust: poco espacio para el modelo de dominio y difícil pasar a la nube |

## Decisión

**Opción A.**

| Capa | Tecnología |
|---|---|
| Backend | Java LTS, Spring Boot, API REST |
| Módulos | Spring Modulith: un módulo por bounded context, verificado con tests |
| Base de datos | ~~SQLite, en un archivo dentro de la carpeta de datos de la persona~~ PostgreSQL en Docker ([ADR-004](004-postgresql-con-docker.md)) |
| Acceso a datos | ~~Spring Data JDBC~~ Spring Data JPA ([ADR-005](005-spring-data-jpa-y-lombok.md)), solo dentro de los adapters de persistencia; migraciones con Flyway |
| API | OpenAPI (springdoc); el cliente TypeScript del frontend se genera desde ahí |
| Frontend | Angular, Angular CDK (drag and drop) |
| Tests | JUnit 5 y AssertJ (unit), Spring Boot Test (integración), ArchUnit y Spring Modulith (reglas de arquitectura), Playwright (end-to-end) |
| Build | Maven (backend) y npm (frontend), en un repositorio: `backend/` y `frontend/` |
| Especificación | OpenSpec |

Las versiones exactas se fijan con el walking skeleton.

**Arquitectura:** monolito modular local-first, con **un módulo por bounded context** y **arquitectura hexagonal** (ports and adapters) dentro de cada módulo. El detalle está en [`04-arquitectura/`](../04-arquitectura/README.md).

## Consecuencias

- ✅ El dominio es Java puro y se prueba con tests unitarios, sin Spring ni base de datos (Q5).
- ✅ Si un módulo importa el domain de otro, un test falla (Q6).
- ✅ Pasar a la nube: cambiar SQLite por PostgreSQL y agregar cuentas, sin tocar el dominio (Q7).
- ✅ Con `jpackage` se puede entregar con Java incluido, sin que la persona lo instale.
- ⚠️ Los tipos del frontend dependen de regenerar el cliente cuando cambia la API.
- ⚠️ Mapear entre el modelo de dominio y el de persistencia agrega código en cada repository. Es el precio de un dominio independiente.
- ⚠️ Se usa desde el navegador. Si más adelante se quiere un programa con ícono, se puede empaquetar sin cambiar el núcleo.
