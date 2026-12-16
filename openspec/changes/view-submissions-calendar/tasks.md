# Tasks

Cada tarea es un ciclo de TDD: **red** (el test falla), **green** (código mínimo para que pase), **refactor**. Marcamos cada tarea al terminarla. Outside-in: el e2e y el test de flujo del backend son el loop de afuera, y se baja capa por capa. Las pausas ⏸ son las que revisa la persona, con su commit.

## Antes de empezar

- [ ] Gestión en GitHub: la #43 en la iteration 6 y en *En curso* (WIP limit de 1); branch `43-calendario-envios` creada desde `main`.
- [x] Documentación: el glosario no necesita términos nuevos (ver `design.md`).
- [ ] OpenSpec: este change aprobado y enlazado desde la #43.
- [x] ⏸ **Pausa 1 (Spec):** `proposal.md`, `specs/`, `design.md` y `tasks.md` revisados y aprobados. Commit: `docs: propose the submissions calendar change`.

## 1. Acceptance test en rojo

- [x] 1.1 Red (pendiente): el e2e `view-submissions-calendar.spec.ts` se escribe como `fixme`: crea una postulación, registra su envío con la fecha de hoy, abre `/` y ve la empresa en el día de hoy; elige el día y el panel muestra «Envío de la postulación» con el cargo y el canal; la entrada lleva al detalle.
- [x] 1.2 Red: el test de flujo `ViewSubmissionsCalendarFlowIT`: una postulación enviada aparece en `GET /api/applications` con `submission` (fecha y canal), y una sin enviar, con `submission` nulo. Falla porque el listado no trae el envío.

## 2. Base de datos

- Sin migración: el envío ya se guarda (V5). Se omite este bloque.

## 3. Backend outside-in

- [x] 3.1 Red/green (web): `ApplicationsControllerTest` espera `submission` en cada elemento del listado (con datos y nulo).
- [x] 3.2 Red/green (caso de uso y read model): `ListApplicationsTest` espera que `ApplicationSummary` traiga el envío de la postulación; `ApplicationSummary` suma `SubmissionSummary(submittedOn, channel)`, nulo si no hay envío. Aquí 1.2 pasa a verde.
- Domain y adapter de persistencia: sin cambios (`Application` ya expone el envío y el adapter ya lo mapea).

## 4. Documentación del backend

- [x] 4.1 OpenAPI: `ApplicationsApi` documenta `submission` en el listado, con un ejemplo con envío y otro sin él; revisar en Swagger UI.
- [x] 4.2 Postman: la petición del listado de `api/ergonautia.postman_collection.json` muestra `submission` en su ejemplo.
- Glosario y diagramas: sin cambios.
- [x] ⏸ **Pausa 2 (Backend y API):** tests del backend, Swagger UI y Postman. Commit: `feat: include the submission in the applications list`.

## 5. Frontend

- [x] 5.1 Red/green: `ApplicationSummary` en `applications.service.ts` suma `submission: Submission | null`; verifica `applications.service.spec.ts`.
- [x] 5.2 Red/green: `shared/company-color.ts` devuelve una pareja de colores de la paleta de 16 a partir del nombre; mismo nombre (sin importar mayúsculas, tildes ni espacios) da el mismo color; verifica `company-color.spec.ts`.
- [x] 5.3 Red/green: `calendar-month.ts` arma las semanas de un mes de lunes a domingo, con celdas vacías de relleno (diciembre de 2026 empieza en martes); verifica `calendar-month.spec.ts`.
- [x] 5.4 Red/green: `calendar-month.ts` reparte los envíos por día; las postulaciones sin envío y las de otro mes no aparecen; la fecha `yyyy-MM-dd` no cambia de día por el huso horario; verifica `calendar-month.spec.ts`.
- [x] 5.5 Red/green: `ApplicationsCalendarPage` muestra el mes de hoy con hoy destacado y seleccionado, y los chips de empresa con su color (máximo 3 y «+N»); el «hoy» se inyecta para fijarlo en el test; verifica `applications-calendar-page.spec.ts`.
- [x] 5.6 Red/green: «Mes anterior», «Mes siguiente» y «Hoy»; al cambiar de mes el panel dice «Elige un día del calendario»; verifica `applications-calendar-page.spec.ts`.
- [x] 5.7 Red/green: el panel del día agrupa por empresa, cada entrada con «Envío de la postulación», cargo y canal, y enlaza a `/postulaciones/:id`; un día vacío dice «No hay nada para este día.»; verifica `applications-calendar-page.spec.ts`.
- [x] 5.8 Red/green: rutas: `''` es el calendario y `postulaciones` la lista; `AppHeader` suma «Calendario» y el logo lleva a `/`; verifica `app-header.spec.ts` y `app.spec.ts`.
- [x] 5.9 Refactor: las páginas que volvían a `/` después de guardar (registrar aviso, expectativa de sueldo, envío y cierre) vuelven a `/postulaciones`; sus tests se ajustan y quedan en verde.
- [x] 5.10 Documentación: `docs/04-arquitectura/` menciona las rutas del frontend (calendario como inicio) y `shared/company-color.ts`.
- [ ] ⏸ **Pausa 3 (Frontend):** tests del frontend y el calendario en el navegador. Commit: `feat: add the submissions calendar`.

## 6. e2e y verificación final

- [ ] 6.1 Green: quitar el `fixme` de 1.1 y completar `view-submissions-calendar.spec.ts`.
- [ ] 6.2 Ajustar los e2e existentes que abren `/` para ver la lista (`goto('/postulaciones')`) y `app-shell.spec.ts` (enlace «Calendario» y logo); verifica `npm test` en `e2e/`.
- [ ] 6.3 Verificación final: `./mvnw verify` en `backend/`, `npm test -- --watch=false` en `frontend/` y `npm test` en `e2e/` pasan.

## Al terminar

- [ ] ⏸ **Pausa 4 (Cierre):** `/openspec-verify-change` para revisar que lo implementado calza con la spec; ajustar `design.md` a la estructura final; archivar el change con `/openspec-archive`. Commit: `docs: archive the submissions calendar change`.

Después de archivar, van como lista numerada, sin casillas:

1. Hacer push de `43-calendario-envios`.
2. Abrir el PR a `main` con `Closes #43`.
3. En GitHub Projects, la #43 pasa a *En revisión*.
