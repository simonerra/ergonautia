# Proposal

Issue: [#43 Ver el calendario con los envíos de mis postulaciones](https://github.com/simonerra/ergonautia/issues/43)

## Why

Hoy la página de inicio es la lista de postulaciones agrupada por estado: dice en qué está cada una, pero no **cuándo** pasó cada cosa. El diseño del frontend (`docs/01-producto/frontend.md`) define el Calendario como pantalla de inicio: un mes con lo que toca cada día. Esta story es la primera del epic [#42 Calendario](https://github.com/simonerra/ergonautia/issues/42): deja el calendario funcionando con el único dato de fecha que existe hoy, el **envío** de cada postulación, y la base sobre la que las stories siguientes (pendientes, sugerencias de seguimiento, actividades) agregan sus entradas.

## What Changes

- **Calendario mensual:** una página con la grilla del mes (semana de lunes a domingo), el día de hoy destacado, y botones para ir al mes anterior, al siguiente y a «Hoy».
- **Envíos en el calendario:** cada día muestra el nombre de la empresa de las postulaciones enviadas ese día. Al elegir un día, un panel lista esos envíos (cargo, empresa y canal) con un enlace al detalle de la postulación.
- **Color por empresa:** cada empresa tiene un color de una paleta fija de 16, derivado de su nombre, sin guardarlo.
- **Página de inicio:** la ruta `/` pasa a ser el calendario. La lista de postulaciones pasa a `/postulaciones`, y el encabezado suma el enlace «Calendario».
- **API:** el listado de postulaciones (`GET /api/applications`) suma la fecha y el canal del envío de cada postulación, que hoy solo trae el detalle.

## Capabilities

### New Capabilities

- `applications/applications-calendar`: el calendario mensual con los envíos, el panel del día, el color por empresa, y el dato de envío en el listado.

### Modified Capabilities

- `frontend/app-shell`: el encabezado suma el enlace «Calendario», y el logo lleva al calendario en vez de a la lista.

## Bounded contexts y aggregates

- **Bounded context:** Postulaciones.
- **Aggregate:** `Application`, solo de lectura. No cambia su comportamiento, y no aplica ninguna invariante: el calendario no modifica nada.

## Fuera de alcance

- Pendientes calculados (por ejemplo, expectativa de sueldo sin registrar): story 2 del epic.
- Sugerencias de seguimiento y sus reglas: story 3.
- Actividades como entrevistas o pruebas técnicas: story 4. Sin ellas, el calendario solo muestra envíos.
- Color guardado por empresa y asignado al pasar a *Enviada*: cambia el dominio y queda como mejora posterior.
- Vista semanal o diaria, arrastrar entradas y crear algo desde el calendario.
- Un resumen de la postulación al hacer clic en un chip (popover): queda como draft item del backlog. Hoy el clic elige el día y el panel muestra el resumen.
- Un endpoint propio del calendario o filtrar por mes en el backend: el listado ya trae todo y la persona tiene pocas postulaciones.
- Cambiar «Enviada» por «Postulado» u otros estados del prototipo: es la propuesta de simplificar los estados.

## Impact

- **Backend y API:** `ApplicationSummary` (read model) y su respuesta en OpenAPI suman `submission`. No hay migración: el envío ya se guarda desde la #17.
- **Frontend:** carpeta nueva `applications/applications-calendar-page/`, función de color en `shared/`, rutas, encabezado y el tipo `ApplicationSummary`. Las páginas que volvían a `/` después de guardar (aviso, expectativa de sueldo, envío, cierre) pasan a volver a `/postulaciones`.
- **Docs:** la colección de Postman y `docs/04-arquitectura/` (rutas del frontend). El glosario no cambia.
- **Tests:** backend (read model, controller, flujo), frontend (calendario, color, encabezado) y e2e. Los e2e existentes que abren `/` para ver la lista abren `/postulaciones`.
