# Design

## Context

- El walking skeleton tiene un solo módulo, `applications`, con la estructura de [arquitectura](../../../docs/04-arquitectura/README.md): `domain`, `application/usecase`, `application/port/out` e `infrastructure/{in,out,config}`.
- Hoy `Application` tiene `id`, `company`, `role` y `status`, y nace con `Application.interestedIn(company, role)`. No tiene Origen.
- Persistencia con Spring Data JPA ([ADR-005](../../../docs/05-decisiones/005-spring-data-jpa-y-lombok.md)) y esquema con Flyway (`V1__create_application.sql`).
- `ArchitectureTest` verifica los módulos con Spring Modulith y que domain y application no dependan de Spring ni de JPA.

## Goals / Non-Goals

**Goals:**
- Crear el módulo `jobpostings` con la misma estructura hexagonal que `applications`.
- Comunicar los dos módulos solo con un domain event, sin que uno importe el domain del otro.

**Non-Goals:**
- Garantizar la entrega del event si la app se cae a mitad de camino (Event Publication Registry). Ver Decisión 3.
- Un read model separado (CQRS) para la lista de postulaciones.

## Decisions

### 1. El event vive en la API pública de Avisos

`JobPostingMarkedOfInterest(UUID jobPostingId, String company, String role)` es un `record` en `ergonautia.jobpostings.events`. Para Spring Modulith, los subpaquetes de un módulo son internos, salvo los que se declaran públicos como *named interface*: `events` lo hace con `@NamedInterface("events")` en su `package-info.java`.

- Los events se nombran en pasado y sin sufijo: la carpeta `events` ya dice qué son.
- Todos los events de Avisos implementan la `sealed interface JobPostingEvent`, que lista los permitidos. El port `DomainEventPublisher` recibe `JobPostingEvent`, no `Object`: el compilador impide publicar algo que no sea un event del módulo.
- *Alternativa descartada:* dejarlo en el paquete raíz, que es público por defecto. Funciona, pero la raíz se llena de archivos y no dice qué son.

- Postulaciones importa solo ese record. `ArchitectureTest` falla si importa algo de `jobpostings.domain` o de `jobpostings.infrastructure`.
- *Alternativa descartada:* un paquete `shared` con todos los events. Mezcla contextos y nadie es dueño del contrato.

### 2. El caso de uso publica el event a través de un port

`MarkJobPostingOfInterest` (en `jobpostings/application/usecase`) guarda el aviso con el port `JobPostingRepository` y publica el event con el port `DomainEventPublisher` (los dos en `jobpostings/application/port/out`). El adapter `SpringDomainEventPublisher` (en `infrastructure/out/messaging`) usa el `ApplicationEventPublisher` de Spring.

- Así application sigue en Java plano, y en los tests unitarios el publisher es un fake que guarda los events.
- *Alternativa descartada:* que el aggregate registre sus events (`AbstractAggregateRoot` de Spring Data). Acopla el domain a Spring.

### 3. Listener síncrono, en la misma transacción

En Postulaciones, `JobPostingMarkedOfInterestListener` (en `applications/infrastructure/in/events`) escucha con `@EventListener` y llama al caso de uso `CreateApplication`. Todo corre dentro de la transacción de `MarkJobPostingOfInterest`.

- Cuando `POST /api/job-postings` responde, la postulación ya existe. La interfaz puede volver a la lista sin esperas, y el e2e es determinista.
- Si crear la postulación falla, el aviso tampoco se guarda: no quedan avisos de interés sin postulación.
- *Alternativa:* `@ApplicationModuleListener` (asíncrono, después del commit, con Event Publication Registry). Desacopla más, pero obliga a manejar que la postulación aparezca unos milisegundos después y agrega la tabla `event_publication`. Se adopta cuando un listener haga algo lento o externo (por ejemplo, la IA). Cambiarlo es reemplazar una anotación.

### 4. Origen como value object

`Origin(OriginType type, UUID id)` en `applications/domain`, con `OriginType { JOB_POSTING, INVITATION }`. Nace con `Origin.jobPosting(id)`. `Application.fromJobPosting(jobPostingId, company, role)` reemplaza a la factory actual `interestedIn`: el nombre dice de dónde nace la postulación, y por eso recibe solo el id del aviso y arma el Origen por dentro (no se puede pasar un Origen de otro tipo). Más adelante tendrá su par `fromInvitation(...)`.

- En la base: columnas `origin_type` y `origin_id` en `application`, con `UNIQUE (origin_type, origin_id)`.

### 5. Una postulación por aviso (R9): en el caso de uso y en la base

`CreateApplication` primero busca con `ApplicationRepository.existsByOrigin(origin)`; si existe, no hace nada. La restricción `UNIQUE` en la base es la red de seguridad.

- *Alternativa descartada:* solo la restricción de la base. Funciona, pero la regla del dominio quedaría escondida en SQL y sin test unitario.

### 6. Empresa y cargo se copian a la postulación

La postulación guarda la empresa y el cargo que trae el event; el enlace y el texto quedan solo en Avisos.

- La lista de postulaciones los necesita, y así no hay que consultar a Avisos por cada fila.
- Es una copia para mostrar, no un dato del que dependan reglas. Si el aviso cambia (no hay edición en esta story), la postulación conserva lo que la persona vio al marcarlo.
- *Alternativa descartada:* un read model que junte los dos contextos. Es más correcto, pero es demasiado para la primera story.

### 7. API y validación

- `POST /api/job-postings` con `{ company, role, url, description }` → `201 Created`, header `Location` y `{ "id": "..." }`.
- Las reglas viven en el aggregate `JobPosting` (lanza `IllegalArgumentException`). Un `@RestControllerAdvice` en `jobpostings/infrastructure/in/web` lo traduce a `400` con `ProblemDetail` y el mensaje en español.
- *Alternativa descartada:* Bean Validation (`@NotBlank`) en el request. Duplicaría las reglas fuera del dominio.

### 8. Frontend

- `src/app/job-postings/`: `JobPostingsService` (`POST /api/job-postings`) y `RegisterJobPostingPage` en la ruta `/avisos/nuevo`, con Reactive Forms.
- La lista de postulaciones gana un botón «Registrar aviso» y muestra el estado en español con un mapa `ApplicationStatus → etiqueta` en `src/app/applications/`.
- Tras guardar, la interfaz vuelve a `/`, que vuelve a pedir la lista.

### 9. Migraciones

- `V2__create_job_posting.sql`: tabla `job_posting` (`id UUID`, `company`, `role`, `url`, `description`, `created_at`).
- `V3__add_origin_to_application.sql`: agrega `origin_type` y `origin_id` (`NOT NULL`) y la restricción `UNIQUE`.
- Si la base de desarrollo tiene postulaciones de prueba sin Origen, V3 falla: se borran con `docker compose down -v`.

## Risks / Trade-offs

- [Listener síncrono acopla las dos transacciones] → Es aceptable con un solo usuario local; la Decisión 3 explica cómo pasar a asíncrono.
- [Empresa y cargo duplicados en dos contextos] → Solo para mostrar; ninguna regla depende de la copia.
- [V3 falla si hay datos de prueba sin Origen] → Base de desarrollo desechable; no hay datos reales todavía.
