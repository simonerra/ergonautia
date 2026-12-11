# Tasks

Cada tarea es un ciclo de TDD: **red** (el test falla), **green** (código mínimo para que pase), **refactor**. Marcamos cada tarea al terminarla. Vamos **outside-in**: primero el acceptance test que falla y después bajamos *infrastructure → application → domain*. Las pausas ⏸ son las que revisa la persona, con su commit.

## Antes de empezar

- [ ] Gestión en GitHub: la #19 en la iteration 4 y en *En curso* (WIP limit de 1); branch `19-detalle-postulacion` creada desde `main`.
- [ ] Documentación: el glosario no necesita términos nuevos (ver `design.md`).
- [ ] OpenSpec: este change aprobado y enlazado desde la #19.
- [ ] ⏸ **Pausa 1 (Spec):** `proposal.md`, `specs/`, `design.md` y `tasks.md` revisados y aprobados. Commit: `docs: propose the application detail view change`.

## 1. Acceptance test en rojo

- [ ] 1.1 Red: `ViewApplicationDetailFlowIT` registra un aviso, define una expectativa de 2500000 CLP `NET`, hace `GET /api/applications/{id}` y espera `200` con esos datos. Queda en rojo hasta la tarea 3.1.
- [ ] 1.2 Red (pendiente): el e2e «ver el detalle desde la lista» se escribe como `fixme`, para que el frontend tenga un objetivo desde el principio.

## 2. Base de datos

- Sin migración: se omite este bloque. Los datos ya existen en la tabla `application`.

## 3. Backend outside-in

- [ ] 3.1 Red/green (web): `ApplicationsController` expone `GET /{id}` y llama a `GetApplicationDetail`; verifica `ApplicationsControllerTest` (`@WebMvcTest` con el caso de uso simulado: `200` y el cuerpo esperado).
- [ ] 3.2 Red/green (web): un id desconocido responde `404` con `ProblemDetail` en español; verifica `ApplicationsControllerTest`.
- [ ] 3.3 Red/green (caso de uso): `GetApplicationDetail` busca la postulación y devuelve `ApplicationDetail`; verifica `GetApplicationDetailTest` con un repository en memoria.
- [ ] 3.4 Red/green (caso de uso): un id desconocido lanza `ApplicationNotFoundException`; verifica `GetApplicationDetailTest`.
- [ ] 3.5 Red/green (caso de uso): el detalle muestra envío, expectativa y motivo de cierre, o `null` si no existen; verifica `GetApplicationDetailTest`.
- [ ] 3.6 Domain: sin cambios en el agregado. Verifica que `ApplicationTest` y `ArchitectureTest` siguen en verde.
- [ ] 3.7 Adapter de persistencia: el adapter lee las postulaciones existentes con el detalle completo; verifica `ApplicationPersistenceAdapterIT` y que `ViewApplicationDetailFlowIT` (1.1) pasa a verde.

## 4. Documentación del backend

- [ ] 4.1 OpenAPI: anota el endpoint con `@Operation` y `@ApiResponse` (`200`, `404`) y regenera `api/openapi.yaml`; verifica con `git diff api/openapi.yaml`.
- [ ] 4.2 Postman: agrega «Ver detalle de una postulación» (`200`) y «Postulación inexistente» (`404`); verifica que responden lo esperado con la API arriba.
- [ ] 4.3 Diagramas: no cambian (no hay agregado nuevo). Se revisa que `docs/diagramas/` siga al día.
- [ ] ⏸ **Pausa 2 (Backend y API):** Swagger UI, Postman y tests del backend. Commit: `feat: add the application detail endpoint`.

## 5. Frontend

- [ ] 5.1 Red/green: `ApplicationsService.getDetail()` hace `GET /api/applications/{id}`; verifica `applications.service.spec.ts`.
- [ ] 5.2 Red/green: la lista enlaza cada postulación a `/postulaciones/:id`; verifica `applications-page.spec.ts`.
- [ ] 5.3 Red/green: `ApplicationDetailPage` muestra empresa, puesto, estado, envío, expectativa y motivo de cierre, y «Sin registrar» donde falte un dato; verifica `application-detail-page.spec.ts`.
- [ ] ⏸ **Pausa 3 (Frontend):** tests del frontend y la página en el navegador. Commit: `feat: show the application detail page`.

## 6. e2e y verificación final

- [ ] 6.1 Green: quitar el `fixme` de 1.2 y completar el e2e: registrar un aviso, abrir su detalle y ver su estado; verifica `npm test` en `e2e/`.
- [ ] 6.2 Verificación final: `./mvnw verify`, los tests del frontend y el e2e pasan.

## Al terminar

- [ ] ⏸ **Pausa 4 (Cierre):** `/openspec-verify-change` para revisar que lo implementado calza con la spec (OpenSpec); ajustar `design.md` a la estructura final; archivar el change con `/openspec-archive`. Commit: `docs: archive the application detail view change`.

Después de archivar, van como lista numerada, sin casillas:

1. Hacer push de `19-detalle-postulacion`.
2. Abrir el PR a `main` con `Closes #19`, y en la #19 dejar solo la frase de la story y el enlace al change archivado.
3. En GitHub Projects, la #19 pasa a *En revisión*.
