# Design

## Context

- `App` es hoy el componente raíz: un `<h1>` y un `<router-outlet />`. Cada página (`*-page.ts`) lleva su plantilla en línea, sin estilos.
- `styles.css` está vacío. Los servicios (`applications.service.ts`, `job-postings.service.ts`) escriben `/api/...` a mano en cada llamada; el `proxy.conf.json` lo redirige al backend.
- El diseño de referencia es `docs/01-producto/frontend.md` y su prototipo (azul `#2F4B8C`, fondo `#F6F7F9`, Inter y Plus Jakarta Sans, tarjetas de 14 px, píldoras).
- Arquitectura: una carpeta por bounded context en `frontend/src/app/` ([`04-arquitectura`](../../../docs/04-arquitectura/README.md)). Lo que no es de un contexto necesita su propio lugar.

## Goals / Non-Goals

**Goals:**
- Un encabezado y un tema que compartan todas las páginas.
- Un lugar para lo común, para que cada story solo agregue su página y su servicio.
- Pasar todas las páginas actuales al layout sin cambiar su comportamiento.

**Non-Goals:**
- Pantallas nuevas, cambios al dominio o a la API.
- Cliente generado desde OpenAPI y archivos de traducción: van aparte.
- Un sistema de diseño completo: solo lo que el prototipo repite hoy.
- AG Grid: entra con la story «Ordenar y filtrar la lista».

## Commands y domain events

Ninguno: es solo interfaz. No hay términos nuevos para el glosario; «Postulaciones» y «+ Nueva» son textos de la interfaz.

## Decisions

### 1. Dos carpetas nuevas: `shell/` y `shared/`

- `frontend/src/app/shell/`: el encabezado (`AppHeader`). Es la estructura de la aplicación, no de un contexto.
- `frontend/src/app/shared/`: lo que usan varias páginas (`StatusBadge`, `FormActions`, la constante de la API).
- **Una carpeta por componente**, con su `.ts`, su `.html` (y `.css` si tiene estilos) y su `.spec.ts`: por ejemplo `applications/applications-page/`. Los servicios, formatos y etiquetas de un contexto quedan en la raíz de su carpeta. Las plantillas van en su propio `.html`, salvo las de una línea (`StatusBadge`).

*Alternativa:* poner todo en `app/`. Se descarta: mezclaría lo común con las carpetas de los contextos.

### 2. El layout vive en `App`

`app.html` pasa a ser `<app-header />` y, debajo, `<main><router-outlet /></main>`. Las páginas no saben que existe el encabezado. `AppHeader` usa `RouterLink` para los enlaces y `RouterLinkActive` para marcar el activo.

### 3. Menú «+ Nueva»

Un botón que abre y cierra una lista, con una señal (`signal`) que guarda si está abierto. Hoy tiene una sola acción, «Registrar aviso». Se cierra al elegirla.

### 4. Bootstrap, solo su CSS, ajustado al prototipo

Se usa el CSS de Bootstrap 5.3 (`bootstrap/dist/css/bootstrap.min.css`, agregado en `angular.json`) para tablas (`table`), formularios (`form-label`, `form-control`, `form-select`), botones (`btn`) y badges (`badge`). No se usan sus componentes con JavaScript ni librerías como `ng-bootstrap`: el menú «+ Nueva» es Angular puro (decisión 3).

El tema va en `styles.css`, después de Bootstrap, y sobrescribe sus variables CSS (`--bs-primary`, `--bs-body-bg`, `--bs-body-font-family`, `--bs-border-radius`...) con los valores del prototipo: azul `#2F4B8C`, fondo `#F6F7F9`, tarjetas de 14 px y píldoras.

- *Alternativa:* CSS propio. Se descarta: obliga a escribir y mantener estilos de tablas y formularios que Bootstrap ya resuelve.
- *Alternativa:* Angular Material. Se descarta: trae la estética de Google y cuesta más acercarlo al prototipo.
- *Alternativa:* Tailwind. Se descarta por ahora: no ahorra trabajo y es otra forma de pensar el CSS que aprender.

- **Tipografías:** se instalan como paquetes (`@fontsource/inter`, `@fontsource/plus-jakarta-sans`) y se sirven con la aplicación. *Alternativa:* cargarlas desde Google Fonts. Se descarta: la plataforma es local-first y no debería pedir recursos a internet para verse bien.

### 5. Badge como componente; tabla y formularios con clases de Bootstrap

- `StatusBadge` es un componente (recibe el estado y muestra su nombre en español, con `applicationStatusLabel`, como una píldora `badge rounded-pill`), porque tiene lógica y se usa en la lista y en el detalle.
- Las tablas y los formularios usan directamente las clases de Bootstrap en cada página, más una clase propia `.form-card` para la tarjeta del formulario.
- `FormActions` es el único componente de formulario: los botones «Guardar» (con su texto y si está deshabilitado) y «Cancelar», que se repiten igual en los cuatro formularios.
- La lista de postulaciones pasa a una tabla de Bootstrap por cada grupo de estado, con las mismas columnas y enlaces de hoy. Ordenar y filtrar (AG Grid) es otra story.

### 6. Prefijo de la API en un solo lugar

`shared/api.ts` exporta `API_BASE = '/api'` y la función `apiUrl(path)`, que antepone el prefijo. Los dos servicios usan `apiUrl`. Es un cambio mecánico.

### 7. Migración página por página

Las seis páginas se migran una a una, con sus tests en verde después de cada una. El comportamiento no cambia; solo la estructura y las clases. Un solo cambio visible: el enlace «Registrar aviso» sale de la lista y queda solo en el menú «+ Nueva», para no tener dos enlaces iguales. La lista pasa de una lista con viñetas a una tabla por estado, así que los tests (unitarios y e2e) buscan filas en vez de elementos de lista.

## Risks / Trade-offs

- **Tests existentes que buscan texto o estructura:** al cambiar la plantilla pueden romperse sin que haya un error real. Se ajustan solo en lo estructural.
- **Dependencias nuevas:** Bootstrap y dos paquetes de fuentes. Bootstrap trae más CSS del que se usa; se acepta por ahora.
- **Pelea entre Bootstrap y el tema:** si una regla de Bootstrap gana a una del tema, se corrige en `styles.css` con sus variables, no con `!important`.
- **Base demasiado grande:** si el tema crece más de lo que usan las páginas, se recorta. Solo entra lo que ya aparece en el prototipo.
