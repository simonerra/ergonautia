# Tasks

Cada tarea es un ciclo de TDD: **red** (el test falla), **green** (código mínimo para que pase), **refactor**. El orden es: acceptance test en rojo → **base de datos primero** (la migración, solo el esquema) → backend **outside-in** (*web → caso de uso → domain → adapter de persistencia*, donde el acceptance test pasa a verde) → documentación del backend → frontend → e2e. Cada tarea se marca al terminarla, solo cuando su verificación pasó de verdad. El trabajo se detiene solo en las **4 pausas** (⏸) o si algo cambiaría la spec; en cada pausa se revisa lo hecho y se hace **un commit por pausa**. Etiquetas: `[aceptación]`, `[funcionalidad]`, `[validación]`, `[datos]`, `[docs]`, `[e2e]`, `[verificación]` y `[gestión]`.

## Antes de empezar

### Gestión en GitHub

- [x] [gestión] La #21 en la iteración actual y en *En curso* (WIP limit de 1) en GitHub Projects.
- [x] [gestión] Branch `21-cerrar-postulacion` creada desde `main`, ya actualizada.

### Documentación

- [x] [docs] Glosario: **Motivo de cierre** (`ClosingReason`) y la acción **Cerrar postulación** (`close`, `CloseApplication`, `ApplicationClosed`) en `docs/02-dominio/01-glosario.md`, antes de aprobar.

### OpenSpec

- [x] [gestión] Change aprobado (`proposal.md`, `specs/`, `design.md` y `tasks.md`) y enlazado desde la issue.

⏸ **Pausa 1: spec.** Se revisan `proposal.md`, `specs/`, `design.md`, `tasks.md` y el glosario, se corrigen y se **aprueban**. Sin aprobación no hay código. Commit: `docs: propose the close application change and add its terms to the glossary`.

## 1. Tests de afuera (loop de afuera)

- [x] 1.1 [aceptación] Red: `CloseApplicationFlowIT` registra un aviso, hace `POST /api/applications/{id}/closure` con `NOT_INTERESTED` y espera `204`, y que `GET /api/applications` muestre la postulación en `CLOSED`. Queda en rojo hasta la 6.1.
- [x] 1.2 [e2e] El e2e «cerrar y verlo en la lista» en `e2e/tests/close-application.spec.ts`, como `test.fixme` (pendiente): registra un aviso con un nombre de empresa único, lo cierra con «Ya no me interesa» y ve «Cerrada» sin enlaces. Se activa en la 10.1.

## 2. Base de datos

- [x] 2.1 [datos] Migración `V6__add_closing_reason_to_application.sql`, solo el esquema: `closing_reason` nullable, con un `CHECK` de que tiene valor si y solo si `status = 'CLOSED'`; verifica que Flyway la aplica en los IT.
- [x] 2.2 [datos] Filas existentes: la app arranca sobre la base de desarrollo, sin borrarla, y las postulaciones quedan igual; verificación manual con `./mvnw spring-boot:run` y `GET /api/applications`.

## 3. Backend: web (infrastructure)

- [x] 3.1 [funcionalidad] Red/green: `ApplicationsController` expone `POST /{id}/closure` (body `ClosureRequest` en `dto`) y llama a `CloseApplication`; verifica `ApplicationsControllerTest` (`204` y la llamada con el motivo).
- [x] 3.2 [validación] Red/green: un motivo desconocido o ausente responde `400`, y para este endpoint funcionan `IllegalStateException` → `409` y `ApplicationNotFoundException` → `404`; verifica `ApplicationsControllerTest`.

## 4. Backend: caso de uso (application)

- [x] 4.1 [funcionalidad] Red/green: `CloseApplication` busca la postulación, la cierra y la guarda; verifica `CloseApplicationTest` con un repository en memoria.
- [x] 4.2 [validación] Red/green: un id desconocido lanza `ApplicationNotFoundException` y no guarda nada; verifica `CloseApplicationTest`.

## 5. Backend: domain

- [x] 5.1 [funcionalidad] Red/green: `ClosingReason` (en `domain/closing`) y `Application.close(reason)` pasan de *Interesado* y de *Enviada* a *Cerrada*, conservando el envío; verifica `ApplicationTest`.
- [x] 5.2 [validación] Red/green: sin motivo («Indica el motivo de cierre»), en un estado final (R1, «La postulación está terminada») y en *En proceso* (R11, «Solo se puede cerrar una postulación interesada o enviada») se rechaza, y la postulación queda igual; verifica `ApplicationTest`.

## 6. Backend: adapter de persistencia

- [x] 6.1 [datos] `ApplicationJpaEntity` y adapter con el motivo (`restore(...)` con `closingReason`); `CloseApplication` en `ApplicationsConfiguration`; verifica que `CloseApplicationFlowIT` (1.1) pasa a verde, que `ApplicationPersistenceAdapterIT` lee de vuelta el motivo y que `ArchitectureTest` pasa.

## 7. Contrato de la API y documentación del backend

- [x] 7.1 [docs] `ApplicationsApi` con `@Operation` y `@ApiResponse` (`204`, `400`, `404`, `409`); se regenera `api/openapi.yaml`; verifica con `git diff api/openapi.yaml`.
- [x] 7.2 [docs] Postman: «Cerrar postulación» (`204`) y «Cerrar dos veces» (`409`), con sus tests básicos; verificación manual con la API arriba.
- [x] 7.3 [docs] Dominio: R11 en la tabla de invariants y el Motivo de cierre en `docs/02-dominio/04-postulaciones.md`; el motivo en `aggregate-postulacion.puml` y su `.svg` regenerado; `domain/closing` en el árbol de `docs/04-arquitectura/README.md`; verificación manual en la vista previa.

⏸ **Pausa 2: backend y API.** Corre `./mvnw verify`. Se prueba en Swagger UI (`http://127.0.0.1:8080/swagger-ui.html`) y en Postman, se marcan la 2.2, la 7.2 y la 7.3, se revisa el diff del backend y se hace el commit: `feat: close an application with its reason in the API`.

## 8. Frontend: servicio y lista

- [x] 8.1 [funcionalidad] Red/green: `ApplicationsService.closeApplication()` hace `POST /api/applications/{id}/closure`; verifica `applications.service.spec.ts`.
- [x] 8.2 [funcionalidad] Red/green: la lista muestra «Cerrar» solo en las filas `INTERESTED` y `SUBMITTED`, con un enlace a `/postulaciones/:id/cierre`; verifica `applications-page.spec.ts`.

## 9. Frontend: formulario

- [x] 9.1 [funcionalidad y validación] Red/green: `CloseApplicationPage` no envía sin motivo, al guardar vuelve a `/` y, si la API responde un error, muestra el `detail`; verifica `close-application-page.spec.ts`.

⏸ **Pausa 3: frontend.** Corren los tests del frontend. Se prueba la pantalla en el navegador (`npm start` y la API arriba), se revisa el diff del frontend y se hace el commit: `feat: add the close application form and link it from the applications list`.

## 10. End-to-end y verificación

- [ ] 10.1 [e2e] Se quita el `fixme` del e2e de la 1.2 y pasa a verde; verifica `npm test` en `e2e/` (con los puertos 8080 y 4200 libres).
- [ ] 10.2 [verificación] Verificación final: `./mvnw verify`, los tests del frontend y el e2e pasan.

## Al terminar

Antes de archivar (son casillas, porque ocurren mientras `tasks.md` aún está vivo):

- [ ] [verificación] `/openspec-verify-change` para revisar que lo implementado calza con la spec.
- [ ] [docs] Ajustar `design.md` a la estructura final del código.
- [ ] [gestión] Archivar el change: sus requirements pasan a `openspec/specs/` y el change, a `openspec/changes/archive/`.

⏸ **Pausa 4: cierre.** Se revisa el diff completo y se hace el commit: `test: add e2e for closing an application and archive the change`.

Después de archivar (sin casillas: este archivo ya queda archivado; el avance se ve en el PR y en el board):

1. Push de `21-cerrar-postulacion`.
2. PR a `main` con `Closes #21`; en GitHub Projects, la #21 pasa a *En revisión*.
3. Revisar el diff y hacer el merge. La issue se cierra sola y pasa a *Terminado*; si no, moverla.
4. En la retro de la iteración: cómo funcionó trabajar con 4 pausas y un commit por pausa, y si se deja escrito en `metodologia.md`.
