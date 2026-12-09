# Tasks

Cada tarea es un ciclo de TDD: **red** (el test falla), **green** (código mínimo para que pase), **refactor**. Rotamos driver y navigator en cada ciclo (ping-pong).

## 1. Avisos: domain

- [x] 1.1 Red/green: `JobPosting.ofInterest(company, role, url, description)` crea un aviso con los cuatro datos y un id nuevo; verifica `JobPostingTest` (escenario «Aviso con todos sus datos»)
- [x] 1.2 Red/green: enlace y texto son opcionales, y empresa y cargo se guardan sin espacios sobrantes; verifica `JobPostingTest`
- [x] 1.3 Red/green: empresa o cargo vacíos lanzan `IllegalArgumentException` con el mensaje en español; verifica `JobPostingTest`
- [x] 1.4 Red/green: un enlace que no empieza con `http://` o `https://` se rechaza; verifica `JobPostingTest`

## 2. Avisos: caso de uso

- [x] 2.1 Crear los outbound ports `JobPostingRepository` y `DomainEventPublisher`, y el record `JobPostingMarkedOfInterest` en `ergonautia.jobpostings.events` (named interface); verifica que compila y que `ArchitectureTest` pasa
- [x] 2.2 Red/green: `MarkJobPostingOfInterest` guarda el aviso, publica `JobPostingMarkedOfInterest` con id, empresa y cargo, y devuelve el id; verifica `MarkJobPostingOfInterestTest` con fakes en memoria
- [x] 2.3 Red/green: si el aviso es inválido, no guarda ni publica nada; verifica `MarkJobPostingOfInterestTest`

## 3. Avisos: infrastructure

- [x] 3.1 Migración `V2__create_job_posting.sql`, `JobPostingJpaEntity`, repository de Spring Data y `JobPostingPersistenceAdapter`; verifica que la app arranca con `ddl-auto: validate`
- [x] 3.2 `SpringDomainEventPublisher` y `JobPostingsConfiguration` (registra `MarkJobPostingOfInterest` como bean); verifica que `ArchitectureTest` pasa
- [x] 3.3 Red/green: `POST /api/job-postings` responde `201` con `Location` y el id; verifica `JobPostingsApiIT`
- [x] 3.4 Red/green: datos inválidos responden `400` con `ProblemDetail` y el mensaje en español; verifica `JobPostingsApiIT`

## 4. Postulaciones: domain

- [x] 4.1 Red/green: value object `Origin` con `Origin.jobPosting(id)`; dos orígenes con el mismo tipo e id son iguales; verifica `OriginTest`
- [x] 4.2 Red/green: `Application.fromJobPosting(jobPostingId, company, role)` nace en *Interesado* con su Origen; reemplaza la factory `interestedIn` y ajusta `ApplicationTest`

## 5. Postulaciones: caso de uso

- [x] 5.1 Red/green: `CreateApplication` crea la postulación en *Interesado* con su Origen; verifica `CreateApplicationTest` con un repository en memoria
- [x] 5.2 Red/green: si ya existe una postulación con ese Origen, no crea otra (R9); verifica `CreateApplicationTest`

## 6. Postulaciones: infrastructure

- [x] 6.1 Migración `V3__add_origin_to_application.sql` con `UNIQUE (origin_type, origin_id)`; actualiza `ApplicationJpaEntity` y el adapter con `save` y `existsByOrigin`; verifica que la app arranca con `ddl-auto: validate`
- [x] 6.2 `JobPostingMarkedOfInterestListener` (`@EventListener`) llama a `CreateApplication`, y se registra en `ApplicationsConfiguration`; verifica que `ArchitectureTest` pasa
- [x] 6.3 Red/green: registrar un aviso por la API deja su postulación en `GET /api/applications` en estado `INTERESTED`; verifica `RegisterJobPostingFlowIT`
- [x] 6.4 Actualiza `api/openapi.yaml` y agrega «Registrar aviso» a la colección de Postman; verifica que la petición de Postman responde `201`

## 7. Frontend

- [x] 7.1 Red/green: `JobPostingsService.register()` hace `POST /api/job-postings`; verifica `job-postings.service.spec.ts` con `HttpTestingController`
- [x] 7.2 Red/green: `RegisterJobPostingPage` en `/avisos/nuevo` no envía sin empresa o cargo, y al guardar vuelve a `/`; verifica `register-job-posting-page.spec.ts`
- [x] 7.3 Red/green: la lista muestra el estado en español («Interesado») y un botón «Registrar aviso»; verifica `applications-page.spec.ts`
- [x] 7.4 Red/green: si la API rechaza el aviso (`400`), el formulario muestra el motivo (`detail` del `ProblemDetail`) bajo el formulario y no navega; verifica `register-job-posting-page.spec.ts`

## 8. End-to-end y cierre

- [ ] 8.1 Red/green: e2e «registrar un aviso y verlo en la lista»: llenar el formulario y ver «Backend Developer · Acme» con «Interesado»; verifica `npm test` en `e2e/`
- [ ] 8.2 Actualiza el árbol de módulos en `docs/04-arquitectura/README.md` (ya existe `jobpostings`); verifica que `./mvnw verify` y todos los tests del frontend y e2e pasan

## Workflow follow-up

- Abrir el PR con `Closes #16` y revisar que cumple la Definition of Done.
- Archivar el change con `/openspec-archive` después del merge.
