# Proposal

Issue: [#40 Construir la base común del frontend](https://github.com/simonerra/ergonautia/issues/40)

## Why

Hoy cada página del frontend es una lista con enlaces y formularios sueltos, sin estilos ni navegación común (diseño en `docs/01-producto/frontend.md`). Si cada user story construye su propia pantalla sobre esto, cada una repite estilos y estructura, y la interfaz se fragmenta. Este change deja una **base común** pequeña, para que después cada story solo agregue su página y su servicio.

## What Changes

- **Layout y navegación:** el componente raíz muestra un encabezado con logo, navegación, engranaje de Configuración y botón «+ Nueva», alrededor de la página de la ruta.
- **Tema:** Bootstrap (solo su CSS) para tablas, formularios y botones, ajustado con variables CSS a los colores, tipografías, tarjetas y píldoras del prototipo. Las tipografías se sirven con la aplicación.
- **Componente compartido:** badge de estado, usado por la lista y el detalle.
- **Cliente HTTP común:** la URL base de la API en un solo lugar, en vez de repetirla en cada servicio.
- **Migración:** todas las páginas actuales pasan a usar el layout y los componentes, sin cambiar lo que hacen.

## Capabilities

### New Capabilities

- `frontend/app-shell`: el layout, la navegación y el tema que comparten todas las páginas.

### Modified Capabilities

Ninguna: el comportamiento de las páginas existentes no cambia.

## Bounded contexts y aggregates

Ninguno. Es solo frontend; no toca el dominio ni la API.

## Fuera de alcance

- Pantallas nuevas: Calendario, Avisos, Documentos y Configuración entran como user stories.
- Enlaces del encabezado a pantallas que aún no existen: solo se muestran los que funcionan hoy.
- Cambios al dominio o a los estados de la postulación.
- El cliente generado desde OpenAPI: va en otra issue.
- AG Grid, ordenar y filtrar la lista: van en la story «Ordenar y filtrar la lista», con su propio ADR. La lista sigue agrupada por estado.
- Textos por archivos de traducción: se decide aparte.

## Impact

- **Backend, API y base de datos:** sin cambios.
- **Frontend:** `App`, estilos globales, carpetas `shell/` y `shared/`, y todas las páginas actuales. Dependencias nuevas: `bootstrap`, `@fontsource/inter` y `@fontsource/plus-jakarta-sans`.
- **Docs:** el glosario no cambia. Se actualiza `docs/04-arquitectura/` con las carpetas `shell/` y `shared/`.
- **Tests:** tests de los componentes nuevos, ajuste de los tests de las páginas y un e2e de la navegación. La pausa 2 (backend y API) no aplica.
