# Design

## Context

- `GET /api/applications` devuelve todas las postulaciones, de la más nueva a la más antigua, cada una con su `status` (`ApplicationSummary`, que el código ya describe como el read model «applications by status»).
- La interfaz ya traduce cada estado al español (`applicationStatusLabels` en `application-status-labels.ts`) y sabe cuáles son finales (`isFinalStatus`).
- `ApplicationsPage` muestra una sola lista `<ul>` con una fila por postulación: «cargo · empresa (estado)», la expectativa de sueldo y los enlaces que correspondan.
- Los e2e de la #16, #17, #20 y #21 buscan la fila por el nombre de la empresa y revisan el texto «(Interesado)», «(Enviada)» o «(Cerrada)» dentro de ella.

## Goals / Non-Goals

**Goals:**
- Ver de un vistazo cuántas postulaciones hay en cada estado y cuáles son.
- No romper lo que ya funciona: las filas, sus enlaces y los e2e existentes.

**Non-Goals:**
- Cambiar el backend, la API o la base de datos.
- Esconder o plegar las terminadas, filtrar o buscar.
- El diseño visual definitivo.

## Commands y domain events

Ninguno. Es una vista (read model) sobre datos que ya existen; no hay términos nuevos para el glosario.

## Decisions

### 1. Se agrupa en el frontend

La interfaz agrupa la lista que ya devuelve `GET /api/applications`. La API no cambia.

- *Alternativa:* un endpoint que devuelva los grupos ya armados (por ejemplo, `GET /api/applications/by-status`). Sirve si hubiera muchas postulaciones o varios clientes; hoy es una persona con decenas de postulaciones, y agregarlo sería backend sin necesidad.

### 2. Un orden único de estados, junto a sus nombres

`applicationStatusOrder` (en `application-status-labels.ts`) lista los 12 estados en el orden del ciclo de vida: los abiertos (*Interesado*, *Invitado*, *Enviada*, *En proceso*, *Con carta oferta*, *Aceptada*) y después los finales (*Contratada*, *Rechazada*, *Cancelada*, *Retirada*, *Declinada*, *Cerrada*). Es el mismo orden de la tabla de estados de `04-postulaciones.md`.

- Un estado que no esté en la lista (por ejemplo, uno nuevo del backend que el frontend todavía no conoce) va al final, en su propio grupo, con su nombre tal como llega: no se pierde ninguna postulación.
- `INVITED` (*Invitado*) está en el orden porque es parte del ciclo de vida, aunque el backend todavía no lo tiene en `ApplicationStatus` (llega con las invitaciones) y la interfaz aún no tiene su nombre en español.

### 3. La agrupación es una función pura

`groupByStatus(applications)` (en `applications/applications-by-status.ts`) devuelve los grupos `{ status, label, applications }` en el orden de la decisión 2, solo los que tienen postulaciones, y respeta el orden de la API dentro de cada grupo. Se prueba sola, sin componentes.

### 4. Cada grupo es una sección con título

`ApplicationsPage` muestra un `<section>` por grupo, con un `<h3 id="status-<ESTADO>">` «Interesado (2)» y debajo la misma `<ul>` de hoy. La sección se nombra por su título (`aria-labelledby`), así el e2e (o un lector de pantalla) encuentra «el grupo Enviada» con `getByRole('region', { name: … })`.

- **Cada fila se mantiene igual**, incluido «(estado)». Es redundante con el título del grupo, pero mantiene los requirements y los e2e de las stories anteriores sin cambios. Se puede quitar cuando se diseñen las vistas definitivas.
- Sin postulaciones, se sigue viendo «Aún no hay postulaciones.» y ningún grupo.

### 5. Nombres de empresa únicos en los e2e

Los e2e comparten la base y corren en paralelo. `Acme ${Date.now()}` podía repetirse entre dos tests que empiezan en el mismo milisegundo; ahora usan `Acme ${crypto.randomUUID().slice(0, 8)}`.

## Risks / Trade-offs

- **Las terminadas ocupan espacio:** con el tiempo, *Cerrada* y *Rechazada* van a ser los grupos más largos. Se acepta por ahora; esconderlas o plegarlas puede ser otra story.
- **El estado aparece dos veces** (en el título del grupo y en la fila). Se acepta para no tocar stories anteriores.

## Pendientes para después

- Decidir si las postulaciones terminadas se esconden, se pliegan o van en otra página.
- Quitar el «(estado)» de cada fila cuando se diseñen las vistas definitivas.
