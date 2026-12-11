# Design

## Context

- `Application` ya guarda todo lo que el detalle muestra: estado, envío, expectativa de sueldo y motivo de cierre. No hay migración.
- La lista usa el read model `ApplicationSummary` (`application/readmodel`) con `ListApplications`. El detalle sigue el mismo patrón.
- Ya existen `ApplicationRepository.findById`, `ApplicationNotFoundException` y `ApplicationsErrorHandler` (que traduce la excepción a `404` con `ProblemDetail` en español).
- La interfaz ya traduce los estados a texto («Cerrada», «Enviada») y formatea la expectativa de sueldo.

## Goals / Non-Goals

**Goals:**
- Una consulta de solo lectura con el detalle actual, sin tocar el aggregate.
- Dejar visible el motivo de cierre, que se guarda desde la #21.

**Non-Goals:**
- El historial y su modelo de eventos: es otra story.
- Cambiar datos desde el detalle.

## Commands y domain events

Ninguno: es una consulta (query), no cambia estado. No hay términos nuevos del dominio para el glosario; «Detalle» y «Sin registrar» son textos de la interfaz.

## Decisions

### 1. Un read model propio, `ApplicationDetail`

Va en `application/readmodel`, separado de `ApplicationSummary`. Lleva empresa, puesto, estado, envío (`SubmissionSummary`: fecha y canal), expectativa de sueldo (reutiliza `SalaryExpectationSummary` del resumen) y motivo de cierre; lo que falta viaja como `null`.

- *Alternativa:* agrandar `ApplicationSummary` y reutilizarlo. Se descarta: la lista no necesita el motivo ni el canal, y cada pantalla debería poder crecer sola.

### 2. Caso de uso `GetApplicationDetail`

`GetApplicationDetail.execute(UUID applicationId)`: busca con `findById` y arma el `ApplicationDetail`. Si no existe, lanza `ApplicationNotFoundException`. Se registra como bean en `infrastructure/config/ApplicationsConfiguration`. El aggregate no cambia; el read model se arma desde `Application`.

### 3. API

`GET /api/applications/{id}` → `200` con el detalle, o `404` con `ProblemDetail` en español (el mensaje existente «No existe la postulación <id>»). Se anota en `ApplicationsApi`. `ApplicationsErrorHandler` no cambia.

### 4. Sin migración

Los datos ya están en la tabla `application`. El adapter ya sabe leerlos, así que no hay filas existentes de las que preocuparse.

### 5. Frontend

- `ApplicationsService.getDetail(id)` hace `GET /api/applications/{id}`.
- La lista enlaza cada postulación a `/postulaciones/:id` con el enlace «Detalle», también las cerradas: es la única forma de llegar al motivo de cierre. Una fila cerrada conserva solo ese enlace (esto modifica la spec de `application-closing`: antes decía «sin enlaces»).
- `ApplicationDetailPage` muestra los datos y «Sin registrar» donde falte uno. El motivo de cierre se ve como «Sin respuesta» o «Ya no me interesa».

## Risks / Trade-offs

- **Dos read models parecidos:** `ApplicationSummary` y `ApplicationDetail` repiten algunos campos. Se acepta por ahora; si crece la duplicación se unifica.
- **Sin historial:** el detalle muestra solo el estado actual, no cómo se llegó a él.

## Pendientes para después

- La story del historial de la postulación, con su decisión de diseño (derivarlo de los datos o guardar eventos).
