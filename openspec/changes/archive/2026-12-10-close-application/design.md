# Design

## Context

- Después de la #17, `Application` tiene su primera transición (`submit`) con su regla (R2) dentro del domain, y `setSalaryExpectation` ya aplica R1 con el mensaje «La postulación está terminada».
- `ApplicationStatus` ya tiene `CLOSED` y `isFinal()` ya lo cuenta como final. La interfaz ya traduce `CLOSED` a «Cerrada» y `isFinalStatus` ya esconde «Expectativa de sueldo» en los estados finales.
- El diagrama de estados (`states-postulacion.puml`) ya dice que *Cerrar postulación* va de *Interesado* y de *Enviada* a *Cerrada*. El de *En proceso* en adelante es *Retirar postulación*, que es otro command.
- Ya existen `ApplicationRepository.findById`, `ApplicationNotFoundException`, `ApplicationsErrorHandler` (400 / 409 / 404 con `ProblemDetail` en español), la interfaz `ApplicationsApi` y el `Clock` como bean.
- La última migración es `V5`; esta es `V6`.

## Goals / Non-Goals

**Goals:**
- Segunda transición del aggregate, con R1 y una regla nueva (R11) dentro del domain.
- Probar la nueva forma de trabajar (4 pausas y un commit por pausa) con un patrón conocido.

**Non-Goals:**
- Publicar `ApplicationClosed` (nadie lo escucha todavía).
- Guardar la fecha de cierre: se decide junto con dónde mostrar el cierre (ver «Pendientes para después»).
- Reabrir una postulación.

## Commands y domain events

| Command | Domain event | ¿En el glosario? |
|---|---|---|
| `CloseApplication` (Cerrar postulación) | `ApplicationClosed` (Postulación cerrada por la persona) | Sí: se agrega en este change, junto con **Motivo de cierre** (`ClosingReason`) |

`ApplicationClosed` se nombra, pero no se implementa como clase.

## Decisions

### 1. El motivo es un enum cerrado y obligatorio

`ClosingReason { NO_RESPONSE, NOT_INTERESTED }`, en `applications/domain/closing`. En la interfaz se ven como «Sin respuesta» y «Ya no me interesa», los dos motivos que nombra la issue.

- *Alternativa A:* sin motivo. Es más simple, pero se pierde por qué se cerró, y eso es lo que después sirve para ver cuántas postulaciones nunca tuvieron respuesta.
- *Alternativa B:* texto libre, como el canal. Acepta cualquier motivo, pero no sirve para contar.
- Si aparece un tercer motivo, se agrega al enum (y a la UI) sin migrar datos.

### 2. Transición: `Application.close(reason)`

Revisa en este orden y lanza la primera regla que no se cumple:

1. Motivo nulo → `IllegalArgumentException("Indica el motivo de cierre")`.
2. Estado final → `IllegalStateException("La postulación está terminada")` (R1, el mismo mensaje que la expectativa de sueldo).
3. Ni *Interesado* ni *Enviada* → `IllegalStateException("Solo se puede cerrar una postulación interesada o enviada")` (R11).

Luego guarda `closingReason` y pasa a `CLOSED`. El envío, si existe, no cambia. `restore(...)` gana el parámetro `closingReason`.

- No necesita `Clock`: no hay fecha que validar.
- En la API, `IllegalArgumentException` → `400`, `IllegalStateException` → `409` y la postulación inexistente → `404`. Ya lo resuelve `ApplicationsErrorHandler`.

### 3. R11, regla nueva

«Cerrar postulación solo se puede desde *Interesado* o *Enviada*; de *En proceso* en adelante, la persona se retira (*Retirar postulación*)». Se agrega a la tabla de invariants de `04-postulaciones.md`. Hoy solo se llega a *Interesado* y *Enviada*, así que R11 se prueba en el domain con `restore(...)` en *En proceso*.

### 4. Caso de uso

`CloseApplication.execute(UUID applicationId, ClosingReason reason)`: busca con `findById`, llama a `close` y guarda. Si no existe, lanza `ApplicationNotFoundException`. Se registra como bean en `infrastructure/config/ApplicationsConfiguration` (no necesita el `Clock`).

### 5. API

`POST /api/applications/{id}/closure` con `{ "reason": "NOT_INTERESTED" }` → `204 No Content`. El body es el DTO `ClosureRequest`, en `infrastructure/in/web/dto`, y está anotado en `ApplicationsApi`.

- `POST` y no `PUT`, porque la segunda vez responde `409`: igual que `/submission`.
- Un motivo desconocido (`"FOO"`) no se puede leer y responde `400` con el mensaje en español que ya existe para el body ilegible.
- *Alternativa:* `DELETE /api/applications/{id}`. Se descarta porque no se borra nada: la postulación sigue existiendo, cerrada.

### 6. Persistencia

`V6__add_closing_reason_to_application.sql` agrega `closing_reason TEXT`, **nullable**, con un `CHECK` de que tiene valor si y solo si `status = 'CLOSED'`.

- **Filas existentes:** ninguna está en `CLOSED` (hasta hoy no había cómo llegar ahí), así que todas quedan con `closing_reason` en `NULL` y cumplen el `CHECK`. No hay que borrar la base.
- `ApplicationJpaEntity` mapea el motivo como `@Enumerated(EnumType.STRING)` en la columna `closing_reason`. `ApplicationPersistenceAdapterIT` lo lee de vuelta, como se hizo con el envío.
- El acceptance test (`CloseApplicationFlowIT`) pasa a verde aunque el motivo no se guarde, porque solo revisa el estado: el que prueba el motivo guardado es el IT del adapter.

### 7. Frontend

- `ApplicationsService.closeApplication(id, reason)`, con el tipo `ClosingReason = 'NO_RESPONSE' | 'NOT_INTERESTED'`.
- La lista muestra «Cerrar» solo en las filas en `INTERESTED` o `SUBMITTED` (`canClose` en `ApplicationsPage`, la R11 vista desde la interfaz), con un enlace a `/postulaciones/:id/cierre`.
- `CloseApplicationPage` (Reactive Forms): un `<select>` «Motivo de cierre» sin opción elegida al entrar (es obligatorio) y el botón «Cerrar postulación». Al guardar vuelve a `/`, y si la API responde un error muestra el `detail`.

## Risks / Trade-offs

- **Cerrar es definitivo:** no hay reabrir. Si alguien cierra por error, la postulación queda cerrada. Se acepta por ahora; reabrir se puede proponer como story si pasa.
- **El motivo no se ve todavía:** se guarda, pero ninguna pantalla lo muestra aún.

## Pendientes para después

- Decidir si y dónde mostrar el motivo y la fecha de cierre (por ejemplo, el detalle de la #19, la lista u otra story); el motivo ya se guarda.
- Unificar los mensajes de «estado que no admite el command», si se siguen repitiendo (viene de la #17).
