# Proposal

Issue: [#19 Ver el detalle de una postulación](https://github.com/simonerra/ergonautia/issues/19) · Épica [#15 Registrar y seguir postulaciones](https://github.com/simonerra/ergonautia/issues/15)

## Why

Hoy la lista muestra una postulación por línea, pero la persona no puede ver junto lo que registró (envío, expectativa de sueldo, motivo de cierre) sin entrar a otros formularios. Esta story agrega una pantalla de **detalle** de solo lectura. El **historial** («todo lo que pasó, en orden») se separa en otra story, porque requiere guardar eventos y no cabe en una iteración de un día.

## What Changes

- **Postulaciones:** una consulta (`GetApplicationDetail`) devuelve los datos actuales de una postulación: empresa, puesto, estado, envío, expectativa de sueldo y motivo de cierre.
- **API:** `GET /api/applications/{id}`.
- **Interfaz:** cada postulación de la lista enlaza a una página de detalle de solo lectura. Donde falta un dato opcional se ve «Sin registrar». Con esto queda resuelto dónde mostrar el motivo de cierre (pendiente de la #21).

## Capabilities

### New Capabilities

- `applications/application-detail`: ver los datos actuales de una postulación.

### Modified Capabilities

- `applications/application-closing`: la fila de una postulación cerrada deja de estar «sin enlaces»: conserva «Detalle», que es el camino para ver el motivo de cierre.

## Bounded contexts y aggregates

| Bounded context | Aggregate | Qué cambia |
|---|---|---|
| Postulaciones (`applications`) | Postulación (`Application`) | Nada: solo se lee. El detalle es un read model nuevo, `ApplicationDetail` |

## Fuera de alcance

- El historial de la postulación: va en una story aparte.
- Entrevistas, seguimientos y reprogramaciones: todavía no existen.
- Editar datos desde el detalle: lo hacen las acciones que ya existen.
- Mostrar la fecha de cierre: hoy no se guarda.

## Impact

- **Backend:** caso de uso `GetApplicationDetail`, read model `ApplicationDetail` y endpoint nuevo. Sin migración.
- **API:** se actualizan `api/openapi.yaml` y la colección de Postman.
- **Frontend:** página `ApplicationDetailPage` y enlace en la lista.
- **Docs:** el glosario no cambia; no hay términos nuevos.
- **Tests:** acceptance IT del flujo, unitarios del caso de uso, IT del adapter, tests del frontend y un e2e.
