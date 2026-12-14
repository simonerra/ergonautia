# Prototipo del frontend

Prototipo navegable de Ergonautia en su estado ideal (issue #38). Lo que muestra y lo que se decidió está en [`../frontend.md`](../frontend.md).

**Para verlo:** abre [`index.html`](index.html) en el navegador. No necesita instalar nada ni levantar un servidor; solo carga las tipografías desde Google Fonts.

| Archivo | Pantalla |
|---|---|
| `index.html` | Índice de pantallas |
| `calendario.html` | Calendario |
| `postulaciones.html` | Postulaciones: lista y tablero |
| `detalle.html` | Detalle de una postulación, con pestañas |
| `avisos.html` | Avisos |
| `documentos.html` | Documentos: CV principal, CV por postulación y documentos de respaldo |
| `configuracion.html` | Configuración (engranaje) |
| `runtime.js` | Motor mínimo que dibuja cada pantalla |

## Cómo está hecho

Cada pantalla tiene dos partes:

- Una plantilla HTML (`<template id="screen">`) con huecos `{{valor}}`, condiciones (`<template data-sc-if value="{{…}}">`) y repeticiones (`<template data-sc-for list="{{…}}" as="x">`).
- Una clase `Component` (`<script id="screen-logic">`) con el estado de la pantalla y un `renderVals()` que entrega los valores para la plantilla.

`runtime.js` vuelve a dibujar la pantalla cada vez que cambia el estado. Es solo para el prototipo: la aplicación real se construye en Angular.

Los datos del prototipo son inventados: no hay datos personales. Todo se pierde al recargar la página.
