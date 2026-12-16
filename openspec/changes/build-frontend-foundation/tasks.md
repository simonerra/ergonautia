# Tasks

Cada tarea es un ciclo de TDD: **red** (el test falla), **green** (código mínimo para que pase), **refactor**. Marcamos cada tarea al terminarla. Esta story es solo de frontend: el acceptance test es el e2e, y se baja a los tests de los componentes. Las pausas ⏸ son las que revisa la persona, con su commit.

## Antes de empezar

- [x] Gestión en GitHub: la #40 en la iteration 6 y en *En curso* (WIP limit de 1); branch `40-base-comun-frontend` creada desde `main`.
- [x] Documentación: el glosario no necesita términos nuevos (ver `design.md`).
- [ ] OpenSpec: este change aprobado y enlazado desde la #40.
- [x] ⏸ **Pausa 1 (Spec):** `proposal.md`, `specs/`, `design.md` y `tasks.md` revisados y aprobados. Commit: `docs: propose the frontend foundation change`.

## 1. Acceptance test en rojo

- [x] 1.1 Red (pendiente): el e2e `app-shell.spec.ts` se escribe como `fixme`: desde el detalle de una postulación, el logo lleva a la lista, «Postulaciones» también, y «+ Nueva» → «Registrar aviso» abre el formulario. Cubre los scenarios de layout, navegación y menú.

## 2. Base de datos

- Sin migración: se omite este bloque.

## 3. Backend

- Sin cambios: se omite este bloque (outside-in no aplica a una story solo de frontend).

## 4. Documentación del backend

- OpenAPI, Postman, glosario y diagramas no cambian.
- ⏸ **Pausa 2 (Backend y API):** no aplica; se salta.

## 5. Frontend

- [x] 5.1 Instalar `bootstrap`, `@fontsource/inter` y `@fontsource/plus-jakarta-sans`, y agregar el CSS de Bootstrap en `angular.json`; verifica que `npm test -- --watch=false` sigue en verde.
- [x] 5.2 Tema: en `styles.css`, las tipografías y las variables de Bootstrap con los valores del prototipo (color principal, fondo, radios); verifica en el navegador que el fondo, los botones y la tipografía cambian.
- [x] 5.3 Red/green: `API_BASE` en `shared/api.ts` y los dos servicios lo usan; verifica `applications.service.spec.ts` y `job-postings.service.spec.ts` (las rutas no cambian).
- [x] 5.4 Red/green: `StatusBadge` muestra el nombre en español de un estado como píldora; verifica `status-badge.spec.ts`.
- [x] 5.5 Red/green: `AppHeader` muestra el logo, el enlace «Postulaciones» y el botón «+ Nueva»; el logo y «Postulaciones» llevan a la lista; verifica `app-header.spec.ts`.
- [x] 5.6 Red/green: el menú «+ Nueva» se abre y se cierra, y «Registrar aviso» lleva al formulario; verifica `app-header.spec.ts`.
- [x] 5.7 Red/green: `App` pone el encabezado sobre el `router-outlet`; verifica `app.spec.ts`.
- [x] 5.8 Refactor: migrar las páginas una por una, con sus tests en verde después de cada una: lista (`applications-page`), detalle (`application-detail-page`), registrar aviso (`register-job-posting-page`), expectativa de sueldo (`salary-expectation-page`), envío (`register-submission-page`) y cierre (`close-application-page`). Usan las clases de Bootstrap para tablas y formularios; la lista, una tabla por grupo de estado. Las que muestran un estado usan `StatusBadge`.
- [x] 5.9 Documentación: `docs/04-arquitectura/` explica las carpetas `shell/` y `shared/` y el uso de Bootstrap.
- [ ] ⏸ **Pausa 3 (Frontend):** tests del frontend y las páginas en el navegador. Commit: `feat: add the frontend foundation`.

## 6. e2e y verificación final

- [ ] 6.1 Green: quitar el `fixme` de 1.1 y completar `app-shell.spec.ts`; ajustar los e2e existentes si cambió algún texto o estructura; verifica `npm test` en `e2e/`.
- [ ] 6.2 Verificación final: `npm test -- --watch=false` en `frontend/` y `npm test` en `e2e/` pasan. El backend no cambia.

## Al terminar

- [ ] ⏸ **Pausa 4 (Cierre):** `/openspec-verify-change` para revisar que lo implementado calza con la spec; ajustar `design.md` a la estructura final; archivar el change con `/openspec-archive`. Commit: `docs: archive the frontend foundation change`.

Después de archivar, van como lista numerada, sin casillas:

1. Hacer push de `40-base-comun-frontend`.
2. Abrir el PR a `main` con `Closes #40`.
3. En GitHub Projects, la #40 pasa a *En revisión*.
