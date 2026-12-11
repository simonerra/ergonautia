# Proposal

Issue: [#18 Ver postulaciones por estado](https://github.com/simonerra/ergonautia/issues/18) · Épica [#15 Registrar y seguir postulaciones](https://github.com/simonerra/ergonautia/issues/15)

## Why

Hoy la lista de postulaciones muestra todas mezcladas, de la más nueva a la más antigua. Con postulaciones en *Interesado*, *Enviada* y *Cerrada* (después de la #17 y la #21), ya no se ve de un vistazo en qué va cada una. Esta story ordena la lista en un **tablero por estado**: un grupo por estado, en el orden del ciclo de vida, con cuántas postulaciones tiene cada uno.

## What Changes

- **Interfaz:** la página de postulaciones agrupa las postulaciones por estado. Cada grupo tiene un título con el estado en español y la cantidad (por ejemplo, «Interesado (3)»), y los grupos siguen el orden del ciclo de vida: primero los estados abiertos y después los finales. Solo se muestran los estados que tienen postulaciones.
- Dentro de cada grupo, las postulaciones mantienen el orden de hoy (la más nueva primero) y cada fila se ve igual que hoy, con su estado y sus enlaces.
- **Backend y API:** sin cambios. `GET /api/applications` ya devuelve el estado de cada postulación (el read model `ApplicationSummary` ya es el «tablero de postulaciones por estado» del dominio).
- **Base de datos:** sin cambios.

## Capabilities

### New Capabilities

- `applications/applications-by-status`: ver las postulaciones agrupadas por estado.

### Modified Capabilities

Ninguna. Los requirements que dicen «la lista muestra … con el estado …» (#16, #17, #20, #21) se siguen cumpliendo: cada fila mantiene su estado.

## Bounded contexts y aggregates

| Bounded context | Aggregate / read model | Qué cambia |
|---|---|---|
| Postulaciones (`applications`) | Read model «Tablero de postulaciones por estado» (`ApplicationSummary`) | Nada en el backend; la interfaz lo agrupa por estado |

## Fuera de alcance

- Esconder, plegar o mover a otra página las postulaciones terminadas.
- Filtros, búsqueda u otro orden dentro de un grupo.
- Un tablero tipo kanban con columnas o arrastrar entre estados.
- El diseño visual definitivo de la página (las vistas no son definitivas).
- Mostrar el motivo o la fecha de cierre.

## Impact

- **Frontend:** el orden de los estados junto a sus nombres en español (`application-status-labels.ts`) y la agrupación en `ApplicationsPage`.
- **Tests:** unitarios del orden y de la página, y un e2e.
- **Backend, API y base de datos:** sin cambios.
