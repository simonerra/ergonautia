# Design

## Context

- `Application` es mutable desde la #20 (`salaryExpectation` y `status` cambian). Nace con `fromJobPosting(...)` y se reconstruye con `restore(...)`; ya hay una regla R1 («La postulación está terminada») en `setSalaryExpectation`.
- `ApplicationStatus` ya tiene `SUBMITTED`, y la interfaz ya traduce `SUBMITTED` a «Enviada».
- Ya existen `ApplicationRepository.findById`, `ApplicationNotFoundException` (`application/exception`), `ApplicationsErrorHandler` (400 / 409 / 404 con `ProblemDetail` en español), `PUT /{id}/salary-expectation` y la interfaz `ApplicationsApi` con las anotaciones de OpenAPI. Esta story reutiliza todo eso.
- Estructura del módulo: `domain/<concepto>/` (origin, salary), `application/{usecase,readmodel,exception,port/out}`, `infrastructure/in/web/{dto,api}`.
- La última migración es `V4`; esta es `V5`.
- Los mensajes de error ya existentes de `Application` en inglés tienen un *draft item* aparte. Los mensajes **nuevos** van en español.

## Goals / Non-Goals

**Goals:**
- Primera transición de estado del aggregate, con su invariante (R2) dentro del domain.
- Dejar el patrón para las próximas transiciones (#21 Cerrar).

**Non-Goals:**
- Publicar `ApplicationSubmitted` (nadie lo escucha todavía).
- Historial de cambios de la postulación (#19).
- Traducir los mensajes de error que ya existen en `Application`.

## Commands y domain events

| Command | Domain event | ¿En el glosario? |
|---|---|---|
| `RegisterSubmission` (Registrar envío) | `ApplicationSubmitted` (Postulación enviada) | Sí, agregado en este change junto con **Canal** (`channel`) |

`ApplicationSubmitted` se nombra pero no se implementa como clase: no hay listener. Se crea cuando una story lo necesite (por ejemplo, recordatorios o «sin respuesta», R7).

## Decisions

### 1. Envío como value object

`Submission(LocalDate submittedOn, String channel)` es un `record` en `applications/domain/submission`. Valida que la fecha no sea nula y que el canal no esté vacío (lo guarda sin espacios sobrantes).

- *Alternativa:* dos campos sueltos en `Application`. Funciona, pero el glosario y el aggregate ya hablan de un Envío; juntos dicen «se registran juntos o ninguno».

### 2. Canal como texto libre

El canal es un `String`, obligatorio. Ejemplos: «LinkedIn», «sitio de la empresa», «correo al reclutador».

- *Alternativa:* un `enum` de canales. Da listas y filtros, pero obliga a decidir hoy qué canales existen y a migrar cuando aparezca uno nuevo. Se puede cerrar después, cuando se vea qué canales se usan.

### 3. La fecha futura se valida con un `Clock`

«No futura» depende de qué día es hoy. `Application.submit(submission, today)` recibe la fecha de hoy; el caso de uso la saca de un `java.time.Clock` inyectado. En los tests se usa `Clock.fixed(...)`.

- *Alternativa:* `LocalDate.now()` dentro del domain. Más corto, pero los tests dependen del día en que corren.

### 4. Transición: el aggregate cambia su propio estado

`Application` ya es mutable (#20). Se agrega el campo `submission` (nullable mientras está en *Interesado*) y `submit(submission, today)` revisa R2 y cambia `submission` y `status` juntos.

- `restore(...)` gana el parámetro `submission`.

### 5. R2 en el domain, con su propia excepción

Si el estado no es *Interesado*, `submit` lanza `IllegalStateException("La postulación ya fue enviada")`. Los datos inválidos lanzan `IllegalArgumentException`.

- En la API: `IllegalArgumentException` → `400`, `IllegalStateException` → `409 Conflict`, postulación inexistente → `404`. Ya lo resuelve `ApplicationsErrorHandler`; no hay que tocarlo.
- Por ahora el mensaje de R2 dice «ya fue enviada» porque *Interesado* es el único estado previo posible al envío en este momento. Cuando exista *Invitado* (que no pasa a *Enviada*), el mensaje se revisa.

### 6. Caso de uso y port

`RegisterSubmission.execute(UUID applicationId, LocalDate submittedOn, String channel)`: busca con `ApplicationRepository.findById` (ya existe), llama a `submit` con la fecha de hoy del `Clock` y guarda. Si no existe, lanza la `ApplicationNotFoundException` que ya existe.

- `Clock` (`Clock.systemDefaultZone()`) y `RegisterSubmission` se registran como beans en `infrastructure/config/ApplicationsConfiguration`.

### 7. API

`POST /api/applications/{id}/submission` (anotado en `ApplicationsApi`) con `{ "submittedOn": "2026-12-09", "channel": "LinkedIn" }` → `204 No Content`. El body es el DTO `SubmissionRequest`, en `infrastructure/in/web/dto`.

- `POST` y no `PUT`, porque no es idempotente: la segunda vez responde `409`.
- *Alternativa:* `PATCH /api/applications/{id}` con `{ "status": "SUBMITTED" }`. Es más genérico, pero esconde el command del dominio detrás de un cambio de campo.

### 8. Frontend

- Ruta `/postulaciones/:id/envio` con `RegisterSubmissionPage` (Reactive Forms): fecha con `<input type="date">`, hoy por defecto; canal de texto. Al guardar vuelve a `/`. Si la API responde con error, muestra el `detail` como en el formulario de avisos.
- `ApplicationsService.registerSubmission(id, { submittedOn, channel })`, con la interfaz `Submission`.
- «Hoy» se calcula en la zona horaria del navegador (`yyyy-MM-dd`), igual que el `Clock` del backend usa la zona del sistema. El canal no acepta solo espacios (`Validators.pattern(/\S/)`).
- La lista muestra «Registrar envío» solo en las filas en `INTERESTED`.

### 9. Migración

`V5__add_submission_to_application.sql` agrega `submitted_on DATE` y `submission_channel TEXT`, **nullable**, con un `CHECK` de que los dos son nulos o los dos tienen valor.

- **Filas existentes:** todas están en `INTERESTED`, así que quedan con las dos columnas en `NULL`, que es su valor correcto. No hay que borrar la base (lección de la iteración 1).

## Risks / Trade-offs

- **Mutabilidad:** un `Application` cargado y modificado fuera de un caso de uso podría quedar a medias. Mitigación: solo los casos de uso lo modifican y siempre guardan.
- **Texto libre en el canal:** «LinkedIn» y «linkedin» serán distintos. Se acepta hasta que haya filtros por canal.

## Pendientes para después

- Revisar el mensaje de R2 cuando exista el estado *Invitado*.
- Unificar con R1 el mensaje de «estado que no admite el comando», si empiezan a repetirse.
