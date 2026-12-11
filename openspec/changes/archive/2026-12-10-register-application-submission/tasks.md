# Tasks

Cada tarea es un ciclo de TDD: **red** (el test falla), **green** (código mínimo para que pase), **refactor**. Rotamos driver y navigator en cada ciclo (ping-pong). Marcamos cada tarea de este archivo al terminarla y hacemos un commit por grupo de tareas. Cada tarea lleva una etiqueta: `[aceptación]`, `[funcionalidad]`, `[validación]` (rechaza un dato o un estado inválido), `[datos]`, `[docs]`, `[e2e]`, `[verificación]` o `[gestión]`. Vamos **outside-in**: primero el acceptance test que falla y después bajamos *infrastructure → application → domain*.

## Antes de empezar

- [x] [gestión] Gestión: la #17 en la iteración actual y en *En curso* (WIP limit de 1) en GitHub Projects, y trabajar en la branch `17-registrar-envio`.

## 1. Acceptance test (loop de afuera)

- [x] 1.1 [aceptación] Red: `RegisterSubmissionFlowIT` registra un aviso, hace `POST /api/applications/{id}/submission` con fecha y canal, y espera `204` y que `GET /api/applications` muestre la postulación en `SUBMITTED`. Queda en rojo hasta la tarea 5.1.

## 2. Backend: web (infrastructure)

- [x] 2.1 [funcionalidad] Red/green: `ApplicationsController` expone `POST /{id}/submission` (body `SubmissionRequest` en `dto`) y llama a `RegisterSubmission`; verifica `ApplicationsControllerTest` (`204` y la llamada con los datos)
- [x] 2.2 [validación] Red/green: el body inválido (sin fecha o sin canal) responde `400`, y `IllegalStateException` → `409` y `ApplicationNotFoundException` → `404` ya funcionan para este endpoint; verifica `ApplicationsControllerTest`

## 3. Backend: caso de uso (application)

- [x] 3.1 [funcionalidad] Red/green: `RegisterSubmission` busca la postulación, registra el envío con la fecha de un `Clock` y la guarda; verifica `RegisterSubmissionTest` con un repository en memoria y `Clock.fixed`
- [x] 3.2 [validación] Red/green: un id desconocido lanza `ApplicationNotFoundException` y no guarda nada; verifica `RegisterSubmissionTest`

## 4. Backend: domain

- [x] 4.1 [validación] Red/green: `Submission` (en `domain/submission`) valida fecha no nula y canal no vacío (mensajes en español) y guarda el canal sin espacios sobrantes; verifica `SubmissionTest`
- [x] 4.2 [funcionalidad y validación] Red/green: `Application.submit(submission, today)` pasa de *Interesado* a *Enviada*; rechaza fecha futura; verifica `ApplicationTest`
- [x] 4.3 [validación] Red/green: un segundo envío se rechaza (R2) y la postulación queda igual; verifica `ApplicationTest`

## 5. Base de datos y persistencia

- [x] 5.1 [datos] Migración `V5__add_submission_to_application.sql` (columnas nullable, con un `CHECK` de que las dos son nulas o las dos tienen valor); `ApplicationJpaEntity` y adapter con el envío (`restore(...)` con `submission`); `Clock` como bean y `RegisterSubmission` en `ApplicationsConfiguration`; verifica que `RegisterSubmissionFlowIT` (1.1) pasa a verde y que `ArchitectureTest` pasa
- [x] 5.2 [datos] Filas existentes: la app arranca sobre la base de desarrollo que ya tiene postulaciones, sin borrarla, y ellas quedan con el envío en `NULL`; verifica a mano con `./mvnw spring-boot:run` y `GET /api/applications`

## 6. Contrato de la API y documentación

- [x] 6.1 [docs] Contrato de la API: anota el endpoint en `ApplicationsApi` con `@Operation` y `@ApiResponse` (`204`, `400`, `404`, `409`); regenera `api/openapi.yaml`; verifica con `git diff api/openapi.yaml`
- [x] 6.2 [docs] Postman: agrega «Registrar envío» (`204`) y «Envío con fecha futura» (`400`), con sus tests básicos; verifica con la API arriba
- [x] 6.3 [docs] Documentación, diagramas y glosario: en `docs/02-dominio/01-glosario.md` quedan **Canal** y **Registrar envío** (primero, antes de aprobar la spec); en `docs/diagramas/postulaciones/aggregate-postulacion.puml` el Envío (fecha y canal) y su `.svg` regenerado; en `docs/02-dominio/04-postulaciones.md` queda dicho que el envío se registra una sola vez; en `docs/04-arquitectura/README.md` se agrega `domain/submission` al árbol; verifica que cada archivo se ve bien en la vista previa

## 7. Frontend

- [x] 7.1 [funcionalidad] Red/green: `ApplicationsService.registerSubmission()` hace `POST /api/applications/{id}/submission`; verifica `applications.service.spec.ts`
- [x] 7.2 [funcionalidad] Red/green: la lista muestra «Registrar envío» solo en filas `INTERESTED`, con enlace a `/postulaciones/:id/envio`; verifica `applications-page.spec.ts`
- [x] 7.3 [funcionalidad y validación] Red/green: `RegisterSubmissionPage` trae la fecha de hoy, no envía sin canal, al guardar vuelve a `/` y si la API responde error muestra el `detail`; verifica `register-submission-page.spec.ts`

## 8. End-to-end y cierre

- [x] 8.1 [e2e] Red/green: e2e «registrar el envío y verlo en la lista»: registrar un aviso (nombre de empresa único), registrar su envío por «LinkedIn» y ver «Enviada» sin el enlace «Registrar envío»; verifica `npm test` en `e2e/`
- [x] 8.2 [verificación] Verificación final: `./mvnw verify`, los tests del frontend y el e2e pasan

## Al terminar

Antes de archivar (son casillas, porque ocurren mientras `tasks.md` aún está vivo):

- [x] [verificación] `/openspec-verify-change` para revisar que lo implementado calza con la spec (OpenSpec).
- [x] [docs] Ajustar `design.md` a la estructura final del código.
- [x] [gestión] Archivar el change con `/openspec-archive`: sus requirements pasan a `openspec/specs/` y el change a `openspec/changes/archive/` (OpenSpec).

Después de archivar (sin casillas: este archivo ya queda archivado; el avance se ve en el PR y en el board):

1. Commit del archivo y push de `17-registrar-envio`.
2. PR a `main` con `Closes #17`, y enlazar el change archivado en la issue. En GitHub Projects, la #17 pasa a *En revisión*.
3. Revisar el diff y los checks, y hacer el merge. La issue se cierra sola y pasa a *Terminado*; si no, moverla.
4. Si no terminó en la iteración: pasa a la siguiente y se anota en la retro.
