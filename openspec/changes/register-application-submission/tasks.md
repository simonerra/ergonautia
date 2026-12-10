# Tasks

Cada tarea es un ciclo de TDD: **red** (el test falla), **green** (código mínimo para que pase), **refactor**. Rotamos driver y navigator en cada ciclo (ping-pong). Marcamos cada tarea de este archivo al terminarla y hacemos un commit por grupo de tareas. Vamos **outside-in**: primero el acceptance test que falla y después bajamos *infrastructure → application → domain*.

## Antes de empezar

- [x] Gestión: la #17 en la iteración actual y en *En curso* (WIP limit de 1) en GitHub Projects, y trabajar en la branch `17-registrar-envio`.

## 1. Acceptance test (loop de afuera)

- [x] 1.1 Red: `RegisterSubmissionFlowIT` registra un aviso, hace `POST /api/applications/{id}/submission` con fecha y canal, y espera `204` y que `GET /api/applications` muestre la postulación en `SUBMITTED`. Queda en rojo hasta la tarea 5.1.

## 2. Backend: web (infrastructure)

- [ ] 2.1 Red/green: `ApplicationsController` expone `POST /{id}/submission` (body `SubmissionRequest` en `dto`) y llama a `RegisterSubmission`; verifica `ApplicationsControllerTest` (`204` y la llamada con los datos)
- [ ] 2.2 Red/green: el body inválido (sin fecha o sin canal) responde `400`, y `IllegalStateException` → `409` y `ApplicationNotFoundException` → `404` ya funcionan para este endpoint; verifica `ApplicationsControllerTest`

## 3. Backend: caso de uso (application)

- [ ] 3.1 Red/green: `RegisterSubmission` busca la postulación, registra el envío con la fecha de un `Clock` y la guarda; verifica `RegisterSubmissionTest` con un repository en memoria y `Clock.fixed`
- [ ] 3.2 Red/green: un id desconocido lanza `ApplicationNotFoundException` y no guarda nada; verifica `RegisterSubmissionTest`

## 4. Backend: domain

- [ ] 4.1 Red/green: `Submission` (en `domain/submission`) valida fecha no nula y canal no vacío (mensajes en español) y guarda el canal sin espacios sobrantes; verifica `SubmissionTest`
- [ ] 4.2 Red/green: `Application.submit(submission, today)` pasa de *Interesado* a *Enviada*; rechaza fecha futura; verifica `ApplicationTest`
- [ ] 4.3 Red/green: un segundo envío se rechaza (R2) y la postulación queda igual; verifica `ApplicationTest`

## 5. Base de datos y persistencia

- [ ] 5.1 Migración `V5__add_submission_to_application.sql` (columnas nullable, con un `CHECK` de que las dos son nulas o las dos tienen valor); `ApplicationJpaEntity` y adapter con el envío (`restore(...)` con `submission`); `Clock` como bean y `RegisterSubmission` en `ApplicationsConfiguration`; verifica que `RegisterSubmissionFlowIT` (1.1) pasa a verde y que `ArchitectureTest` pasa
- [ ] 5.2 Filas existentes: la app arranca sobre la base de desarrollo que ya tiene postulaciones, sin borrarla, y ellas quedan con el envío en `NULL`; verifica a mano con `./mvnw spring-boot:run` y `GET /api/applications`

## 6. Contrato de la API y documentación

- [ ] 6.1 Contrato de la API: anota el endpoint en `ApplicationsApi` con `@Operation` y `@ApiResponse` (`204`, `400`, `404`, `409`); regenera `api/openapi.yaml`; verifica con `git diff api/openapi.yaml`
- [ ] 6.2 Postman: agrega «Registrar envío» (`204`) y «Envío con fecha futura» (`400`), con sus tests básicos; verifica con la API arriba
- [ ] 6.3 Documentación, diagramas y glosario: en `docs/02-dominio/01-glosario.md` quedan **Canal** y **Registrar envío** (primero, antes de aprobar la spec); en `docs/diagramas/postulaciones/aggregate-postulacion.puml` el Envío (fecha y canal) y su `.svg` regenerado; en `docs/02-dominio/04-postulaciones.md` queda dicho que el envío se registra una sola vez; en `docs/04-arquitectura/README.md` se agrega `domain/submission` al árbol; verifica que cada archivo se ve bien en la vista previa

## 7. Frontend

- [ ] 7.1 Red/green: `ApplicationsService.registerSubmission()` hace `POST /api/applications/{id}/submission`; verifica `applications.service.spec.ts`
- [ ] 7.2 Red/green: la lista muestra «Registrar envío» solo en filas `INTERESTED`, con enlace a `/postulaciones/:id/envio`; verifica `applications-page.spec.ts`
- [ ] 7.3 Red/green: `RegisterSubmissionPage` trae la fecha de hoy, no envía sin canal, al guardar vuelve a `/` y si la API responde error muestra el `detail`; verifica `register-submission-page.spec.ts`

## 8. End-to-end y cierre

- [ ] 8.1 Red/green: e2e «registrar el envío y verlo en la lista»: registrar un aviso (nombre de empresa único), registrar su envío por «LinkedIn» y ver «Enviada» sin el enlace «Registrar envío»; verifica `npm test` en `e2e/`
- [ ] 8.2 Verificación final: `./mvnw verify`, los tests del frontend y el e2e pasan

## Al terminar

En el orden en que ocurre. El archivo va **antes** del PR.

- [ ] `/openspec-verify-change` para revisar que lo implementado calza con la spec (OpenSpec).
- [ ] Ajustar `design.md` a la estructura final del código.
- [ ] Archivar el change con `/openspec-archive` (OpenSpec).
- [ ] Hacer el commit del archivo y el push de `17-registrar-envio` (Git).
- [ ] Abrir el PR a `main` con `Closes #17` y enlazar el change archivado en la issue #17. En GitHub Projects, la #17 pasa a *En revisión*.
- [ ] Revisar el diff y los checks, y hacer el merge. La issue se cierra sola y pasa a *Terminado*; si no, moverla.
- [ ] Si no terminó en la iteración: pasa a la siguiente y se anota en la retro.
