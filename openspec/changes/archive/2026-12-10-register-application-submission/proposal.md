# Proposal

Issue: [#17 Registrar el envío de una postulación](https://github.com/simonerra/ergonautia/issues/17) · Épica [#15 Registrar y seguir postulaciones](https://github.com/simonerra/ergonautia/issues/15)

## Why

Hoy toda postulación se queda en *Interesado*: no hay forma de decir que la persona ya postuló. Esta story agrega el siguiente paso del flujo: registrar el envío, con su fecha y su canal, para saber cuándo y por dónde postuló. Además deja postulaciones en un segundo estado, que necesitan #18 (ver por estado) y #21 (cerrar).

## What Changes

- **Postulaciones:** el command `RegisterSubmission` registra el **Envío** (fecha y canal) de una postulación en *Interesado*, y la postulación pasa a *Enviada*. El envío se registra una sola vez y solo desde *Interesado* (R2).
- **API:** `POST /api/applications/{id}/submission`.
- **Interfaz:** cada postulación en *Interesado* de la lista tiene un enlace «Registrar envío» que abre un formulario con fecha (hoy por defecto) y canal.

## Capabilities

### New Capabilities

- `applications/application-submission`: registrar el envío de una postulación y su paso a *Enviada*.

### Modified Capabilities

Ninguna.

## Bounded contexts y aggregates

| Bounded context | Aggregate | Qué cambia |
|---|---|---|
| Postulaciones (`applications`) | Postulación (`Application`) | Gana el value object **Envío** (`Submission`) y la transición *Interesado* → *Enviada* |

## Fuera de alcance

- El CV enviado (`AttachResume`, épica Documentos) y la expectativa de sueldo (#20).
- Corregir o borrar un envío ya registrado.
- Mostrar la fecha y el canal en la lista o en el detalle (#19).
- Publicar el domain event `ApplicationSubmitted` a otros módulos: todavía nadie lo escucha.
- Una lista cerrada de canales.

## Impact

- **Backend:** `Submission` y el método `submit` en `Application`; caso de uso `RegisterSubmission`; migración `V5`; endpoint nuevo.
- **API:** se actualizan `api/openapi.yaml` y la colección de Postman.
- **Frontend:** página `RegisterSubmissionPage` y enlace en la lista.
- **Tests:** acceptance IT del flujo, unitarios de domain y caso de uso, tests del frontend y un e2e.
