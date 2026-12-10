# Proposal

Issue: [#20 Registrar la expectativa de sueldo](https://github.com/simonerra/ergonautia/issues/20) · Épica [#15 Registrar y seguir postulaciones](https://github.com/simonerra/ergonautia/issues/15)

## Why

Al postular, casi siempre hay que decir cuánto se pide, y semanas después, en la entrevista, cuesta recordar qué cifra se dio y si era bruta o líquida. Esta story guarda la expectativa de sueldo en cada postulación. En la línea de tiempo del event storming, *Expectativa de sueldo definida* va antes de *Postulación enviada*: es el primer paso de la fase Postulación.

## What Changes

- **Postulaciones:** el command `SetSalaryExpectation` define la **Expectativa de sueldo** de una postulación: monto mensual, moneda (CLP o USD) y si es bruto o líquido. Si ya tenía una, la nueva la reemplaza. No se acepta en una postulación en estado final (R1).
- **API:** `PUT /api/applications/{id}/salary-expectation`.
- **Interfaz:** cada postulación de la lista tiene un enlace «Expectativa de sueldo» que abre un formulario, y la lista muestra la expectativa cuando existe.

## Capabilities

### New Capabilities

- `applications/salary-expectation`: definir y cambiar la expectativa de sueldo de una postulación.

### Modified Capabilities

Ninguna.

## Bounded contexts y aggregates

| Bounded context | Aggregate | Qué cambia |
|---|---|---|
| Postulaciones (`applications`) | Postulación (`Application`) | Gana el value object **Expectativa de sueldo** (`SalaryExpectation`) y deja de ser inmutable |

## Fuera de alcance

- Rangos («entre 2 y 2,5 millones»), otros períodos (anual, por hora) y otras monedas.
- Historial de las expectativas anteriores (#19).
- Comparar la expectativa con el sueldo mínimo de las Preferencias o con una carta oferta.
- Borrar la expectativa (dejarla vacía otra vez).

## Impact

- **Backend:** `SalaryExpectation`, `Currency`, `SalaryBasis` y el método `setSalaryExpectation` en `Application`; caso de uso `SetSalaryExpectation`; `findById` en el repositorio; migración `V4`; endpoint nuevo y `ApplicationsErrorHandler`.
- **API:** se actualizan `api/openapi.yaml` y la colección de Postman; `GET /api/applications` agrega `salaryExpectation`.
- **Documentación:** se actualiza el diagrama del aggregate (`aggregate-postulacion.puml` y su `.svg`), `docs/02-dominio/04-postulaciones.md` y el árbol de módulos de `docs/04-arquitectura/README.md`.
- **Frontend:** página `SalaryExpectationPage` y cambios en la lista.
- **Tests:** acceptance IT del flujo, unitarios de domain y caso de uso, tests del frontend y un e2e.
