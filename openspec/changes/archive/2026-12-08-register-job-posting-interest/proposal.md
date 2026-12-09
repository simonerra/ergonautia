# Proposal

Issue: [#16 Registrar un aviso de interés](https://github.com/simonerra/ergonautia/issues/16) · Épica [#15 Registrar y seguir postulaciones](https://github.com/simonerra/ergonautia/issues/15)

## Why

Hoy Ergonautia solo muestra una lista vacía: no hay forma de que nazca una postulación. Esta story crea la puerta de entrada al flujo: la persona registra un aviso que le interesa y su postulación queda creada en *Interesado*. Todas las demás stories de la épica la necesitan.

## What Changes

- **Avisos (nuevo módulo):** la persona registra un aviso de interés con empresa, cargo, enlace y texto. El aviso se guarda completo, para no perderlo si el portal lo borra.
- **Avisos → Postulaciones:** al marcar un aviso de interés se publica el domain event `JobPostingMarkedOfInterest`. Es la policy del big picture: «un aviso se marca de interés → se crea su postulación».
- **Postulaciones:** escucha `JobPostingMarkedOfInterest` y crea la postulación en *Interesado*, con su **Origen** apuntando al aviso. Un mismo aviso nunca genera dos postulaciones (R9).
- **API:** `POST /api/job-postings`.
- **Interfaz:** una pantalla para registrar el aviso, y la lista de postulaciones muestra los estados en español.

## Capabilities

### New Capabilities

- `job-postings/job-postings`: registrar avisos de interés y conservar su información.
- `applications/application-creation`: el nacimiento de una postulación desde un aviso de interés y su aparición en la lista.

### Modified Capabilities

Ninguna.

## Bounded contexts y aggregates

| Bounded context | Aggregate | Qué cambia |
|---|---|---|
| Avisos (`job-postings`) | Aviso (`JobPosting`) | Nuevo: se crea el módulo y el aggregate |
| Postulaciones (`applications`) | Postulación (`Application`) | Nace con un **Origen** (`Origin`) |

## Fuera de alcance

- Descartar avisos, evaluar la compatibilidad y registrar el portal.
- Postulaciones que nacen de una invitación (`CreateApplicationFromInvitation`).
- Ver o editar el detalle de un aviso o de una postulación (#19).
- Detectar que el mismo aviso se registró dos veces con distinto id (por ejemplo, por su enlace).

## Impact

- **Backend:** nuevo módulo `ergonautia.jobpostings`; cambios en `ergonautia.applications`; dos migraciones de Flyway.
- **API:** nuevo endpoint `POST /api/job-postings`; se actualizan `api/openapi.yaml` y la colección de Postman.
- **Frontend:** nueva carpeta `src/app/job-postings/` con el formulario; nombres de estado en español en la lista.
- **Tests:** unitarios de los dos aggregates y casos de uso, integración con PostgreSQL y un e2e del flujo completo.
