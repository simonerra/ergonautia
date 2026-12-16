# Design

## Context

- `ApplicationSummary` (read model del listado) trae id, empresa, cargo, estado y expectativa de sueldo. El envío (`Submission`: `submittedOn` y `channel`) ya lo guarda `Application` y lo devuelve `ApplicationDetail`, pero el listado no.
- Hoy `''` es la lista de postulaciones (`ApplicationsPage`) y varias páginas vuelven a `/` al guardar. El encabezado (`AppHeader`) solo tiene el enlace «Postulaciones».
- El prototipo (`docs/01-producto/prototipo/calendario.html`) define la grilla, el panel del día y una paleta de 16 colores (fondo suave y texto oscuro).

## Goals / Non-Goals

**Goals:**
- Un calendario mensual como inicio, con los envíos de las postulaciones.
- Una estructura donde las stories siguientes solo agreguen otro tipo de entrada.

**Non-Goals:** lo listado en «Fuera de alcance» de la propuesta.

## Commands y domain events

Ninguno. Es una consulta: no hay commands ni domain events nuevos, y el glosario no cambia. «Calendario» es el nombre de una pantalla, igual que «Postulaciones»; «envío» ya está en el glosario («Registrar envío»).

## Decisions

### 1. El listado trae el envío, anidado y con la misma forma del detalle

`ApplicationSummary` suma `submission` (`submittedOn` y `channel`, o `null` si la postulación no se ha enviado). Es la misma forma que `ApplicationDetail`, así el frontend reutiliza el tipo `Submission`. En el backend, `ApplicationSummary` reutiliza el record `ApplicationDetail.SubmissionSummary`, igual que el detalle reutiliza `ApplicationSummary.SalaryExpectationSummary`.

*Alternativas:* (a) solo `submittedOn` plano: más corto, pero el panel del día también muestra el canal y tendría que agregarse después; (b) que el frontend pida el detalle de cada postulación: N peticiones por mes, se descarta.

### 2. Sin endpoint propio ni filtro por mes

El frontend pide `GET /api/applications` una vez y arma los meses en memoria. Es una app local con pocas postulaciones; un endpoint por mes se justifica cuando haya muchas entradas o varios orígenes (actividades, sugerencias). Entonces se revisa.

### 3. El calendario nace como una página de `applications/`

`applications/applications-calendar-page/` con su `.ts`, `.html`, `.css` y `.spec.ts`. Aunque más adelante junte entradas de varios contextos, hoy todos sus datos son de Postulaciones. La lógica pura va en archivos aparte para testearla sin Angular:

- `calendar-month.ts`: dado un año, un mes y los envíos, arma las semanas de la grilla (lunes a domingo, con los días de relleno vacíos) y, por día, la lista de envíos.
- `shared/company-color.ts`: dado el nombre de una empresa, devuelve su pareja de colores.
- `shared/today.ts`: el token `TODAY`, que entrega el día de hoy. La página lo inyecta en vez de llamar a `new Date()`, y los tests lo reemplazan por un día fijo.


### 4. Sin librería de calendario

La grilla se hace a mano con CSS grid y la función pura de la decisión 3. Esta story solo pide un mes, chips y un panel; una librería (FullCalendar, angular-calendar) suma una dependencia, un estilo que hay que sobrescribir y celdas que no controlamos en los tests. El mismo enfoque ya funcionó en un proyecto anterior (un calendario de citas en React hecho a mano). Se revisa cuando una story pida vista semanal o arrastrar entradas; si entra una librería, va con su ADR.

### 5. Color por empresa derivado del nombre

Se normaliza el nombre (sin espacios sobrantes, sin distinguir mayúsculas ni tildes), se calcula un hash simple y se toma módulo 16 sobre la paleta del prototipo. Mismo nombre, mismo color, sin guardar nada. Dos empresas pueden coincidir en color (16 casillas): se acepta. Vive en `shared/` porque la lista de Postulaciones usará el mismo color. La pregunta abierta de `frontend.md` (por orden de llegada o derivado del nombre) queda respondida así para esta story, y asignarlo y guardarlo es una mejora posterior.

### 6. Rutas: el calendario es `/` y la lista pasa a `/postulaciones`

El calendario ocupa `''`. La lista pasa a `postulaciones`, sin colisión con `postulaciones/:id`. Las páginas que volvían a `/` después de guardar vuelven a `/postulaciones`, para llevar a la persona a la lista como hasta ahora. El logo lleva al inicio (el calendario).

*Alternativa:* dejar la lista en `/` y poner el calendario en `/calendario`. Se descarta: el diseño dice que el inicio es el calendario.

### 7. Comportamiento de la página

- Al abrir, muestra el mes de hoy con hoy seleccionado.
- «Mes anterior» y «Mes siguiente» cambian de mes y dejan el panel sin día elegido («Elige un día del calendario»). «Hoy» vuelve al mes de hoy y lo selecciona.
- Una postulación aparece el día de su `submittedOn`; las que no tienen envío no aparecen.
- Cada día muestra un chip (etiqueta con el nombre de la empresa, de su color) por cada envío; si una empresa tiene dos envíos el mismo día, se muestra una vez por postulación. Se ven como máximo 3 chips; si hay más, un «+N» dice cuántos faltan, y el panel del día los lista todos.
- El panel agrupa por empresa; cada entrada dice «Envío de la postulación», el cargo y el canal, y enlaza a `/postulaciones/:id`.
- Un día sin envíos muestra «No hay nada para este día.»
- Si la API no responde, la página no muestra un error propio (igual que la lista); manejarlo queda fuera de esta story.

## Risks / Trade-offs

- **Cambiar la ruta de la lista** toca varios tests (unitarios y e2e) que abren o vuelven a `/`. Es mecánico, pero un descuido deja un test pasando por la razón equivocada. Se ajustan en una sola tarea.
- **Colisión de colores** entre empresas con 16 casillas. Se acepta; el nombre de la empresa siempre acompaña al color.
- **Fechas y husos horarios:** `submittedOn` es una fecha sin hora (`yyyy-MM-dd`). Se compara como texto o con año, mes y día enteros, sin pasar por `Date` de UTC, para que un envío no «salte» de día. Hay un test para esto.
- **Todo en memoria:** si algún día hay miles de postulaciones, hay que filtrar en el backend (decisión 2).
