# ADR-005: Spring Data JPA y Lombok

- **Estado:** aceptada
- **Fecha:** 2026-12-08
- **Reemplaza:** el acceso a datos elegido en [ADR-002](002-stack-y-arquitectura.md)

## Contexto

[ADR-002](002-stack-y-arquitectura.md) eligió Spring Data JDBC porque está pensado para aggregates de DDD. Al revisar el walking skeleton pesaron más otras dos cosas:

- El autor domina Spring Data JPA. La energía de aprendizaje debe ir al proceso, no al stack (Q8).
- Los constructores que solo reciben dependencias son código repetido que no aporta.

## Decisión

**Spring Data JPA** (Hibernate) para la persistencia y **Lombok** para el código repetido.

| Regla | Por qué |
|---|---|
| JPA solo en `infrastructure/out/persistence`, con su propio modelo (`ApplicationJpaEntity`) que el adapter traduce al domain | El domain no sabe de JPA. `ArchitectureTest` falla si domain o application importan `jakarta` |
| Una entidad JPA por aggregate. Entre aggregates, solo ids, sin relaciones JPA | Cada aggregate se carga y se guarda completo, sin lazy loading que cruce sus límites |
| `ddl-auto: validate` | Flyway es dueño del esquema; Hibernate solo verifica que las entidades calcen |
| `open-in-view: false` | La conexión a la base no se queda abierta durante toda la petición HTTP |
| Lombok para constructores y getters (`@RequiredArgsConstructor`, `@Getter`). Nunca `@Data` en una entidad JPA | Lombok desaparece al compilar, así que application sigue libre de frameworks. `@Data` genera `equals` y `hashCode` que rompen las entidades JPA |

## Consecuencias

- ✅ Un stack conocido y menos código repetido.
- ✅ El domain sigue siendo Java puro y se prueba sin base de datos.
- ⚠️ Cada aggregate necesita un mapeo entre la entidad JPA y el domain. Es el precio de un domain independiente.
- ⚠️ JPA trae comportamiento implícito (dirty checking, lazy loading). Las reglas de arriba lo acotan.
- ⚠️ Lombok depende del compilador: cada versión nueva de Java necesita una versión de Lombok compatible.
