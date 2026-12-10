# Tasks

Cada tarea es un ciclo de TDD: **red** (el test falla), **green** (código mínimo para que pase), **refactor**. Rotamos driver y navigator en cada ciclo (ping-pong). Marcamos cada tarea de este archivo al terminarla y hacemos un commit por grupo de tareas. Vamos **outside-in**: primero el acceptance test que falla y después bajamos *infrastructure → application → domain*.

## Antes de empezar

- [ ] Gestión: la #20 en la iteración actual y en *En curso* (WIP limit de 1) en GitHub Projects, y trabajar en la branch `20-expectativa-de-sueldo`.

## 1. Acceptance test (loop de afuera)

- [x] 1.1 Red: `SetSalaryExpectationFlowIT` registra un aviso, hace `PUT /api/applications/{id}/salary-expectation` con 2500000 CLP `NET`, y espera `204` y que `GET /api/applications` muestre esa expectativa. Queda en rojo hasta la tarea 5.1.

## 2. Backend: web (infrastructure)

- [x] 2.1 Red/green: `ApplicationsController` expone `PUT /{id}/salary-expectation` y llama a `SetSalaryExpectation`; verifica `ApplicationsControllerTest` (`@WebMvcTest` con el caso de uso simulado: `204` y la llamada con los datos)
- [x] 2.2 Red/green: `ApplicationsErrorHandler` traduce `IllegalArgumentException` y un body inválido → `400`, `IllegalStateException` → `409` y `ApplicationNotFoundException` → `404`, con `ProblemDetail` en español; verifica `ApplicationsControllerTest`

## 3. Backend: caso de uso (application)

- [x] 3.1 Red/green: `SetSalaryExpectation` busca la postulación, define la expectativa y la guarda; verifica `SetSalaryExpectationTest` con un repository en memoria
- [x] 3.2 Red/green: un id desconocido lanza `ApplicationNotFoundException` y no guarda nada; verifica `SetSalaryExpectationTest`
- [x] 3.3 Red/green: `ApplicationSummary` incluye la expectativa (o `null`); verifica `ListApplicationsTest`

## 4. Backend: domain

- [x] 4.1 Red/green: `SalaryExpectation` rechaza monto cero o negativo y moneda o base nulas, con mensajes en español; verifica `SalaryExpectationTest`
- [x] 4.2 Red/green: `Application.setSalaryExpectation` la define en *Interesado* sin cambiar el estado, y una nueva reemplaza a la anterior; verifica `ApplicationTest`
- [x] 4.3 Red/green: en un estado final se rechaza (R1) y la expectativa queda igual; verifica `ApplicationTest`

## 5. Base de datos y persistencia

- [x] 5.1 Migración `V4__add_salary_expectation_to_application.sql` (columnas nullable, con un `CHECK` de que las tres son nulas o las tres tienen valor); `ApplicationJpaEntity` y adapter con `findById` y la expectativa; verifica que `SetSalaryExpectationFlowIT` (1.1) pasa a verde y que `ArchitectureTest` pasa
- [x] 5.2 Filas existentes: la app arranca sobre la base de desarrollo que ya tiene postulaciones, sin borrarla, y ellas quedan con la expectativa en `NULL`; verifica a mano con `./mvnw spring-boot:run` y `GET /api/applications`

## 6. Contrato de la API y documentación

- [x] 6.1 Contrato de la API: anota el endpoint en `ApplicationsController` con `@Operation` y `@ApiResponse` (`204`, `400`, `404`, `409`), como en Avisos; regenera `api/openapi.yaml` (el `PUT`, los errores y `salaryExpectation` en la lista); verifica con `git diff api/openapi.yaml`
- [x] 6.2 Postman: agrega a la colección «Definir expectativa de sueldo» (`204`) y «Expectativa inválida» (`400`), con sus tests básicos; verifica que las dos peticiones responden lo esperado con la API arriba
- [x] 6.3 Documentación, diagramas y glosario: en `docs/02-dominio/01-glosario.md` quedan **Moneda** (`Currency`), **Bruto / líquido** (`SalaryBasis`) y **Definir expectativa de sueldo**, y se revisa que no falte ningún término nuevo del código; en `docs/diagramas/postulaciones/aggregate-postulacion.puml` la expectativa pasa a «monto mensual entero, moneda CLP | USD, tipo bruto | líquido» y se regenera su `.svg`; en `docs/02-dominio/04-postulaciones.md` queda dicho que la expectativa se reemplaza mientras la postulación no esté en un estado final; en `docs/04-arquitectura/README.md` el árbol del módulo agrega `application/exception/`, `application/readmodel/`, `domain/<concepto>/` (origin, salary), `in/web/dto/` y el error handler; verifica que cada archivo se ve bien en la vista previa

## 7. Frontend

- [x] 7.1 Red/green: `ApplicationsService.setSalaryExpectation()` hace `PUT /api/applications/{id}/salary-expectation`; verifica `applications.service.spec.ts`
- [x] 7.2 Red/green: la lista muestra «Expectativa de sueldo» solo en filas que no están en estado final, y «Pide $2.500.000 CLP líquido» cuando existe; verifica `applications-page.spec.ts`
- [x] 7.3 Red/green: `SalaryExpectationPage` no envía sin monto, moneda o base; al guardar vuelve a `/`; si la API responde error muestra el `detail`; verifica `salary-expectation-page.spec.ts`

## 8. End-to-end y cierre

- [x] 8.1 Red/green: e2e «definir la expectativa y verla en la lista»: registrar un aviso, definir 2500000 CLP líquido y ver «Pide $2.500.000 CLP líquido»; verifica `npm test` en `e2e/`
- [x] 8.2 Verificación final: `./mvnw verify`, los tests del frontend y el e2e pasan

## Al terminar

En el orden en que ocurre. El archivo va **antes** del PR: así el cambio en `openspec/specs/` se revisa junto con el código, y al hacer el merge la spec vigente ya está al día.

- [x] `/openspec-verify-change` para revisar que lo implementado calza con la spec (OpenSpec).
- [x] Ajustar `design.md` a la estructura final del código (carpetas `domain/salary`, `readmodel`, `exception`, `dto` y `api`).
- [ ] Archivar el change con `/openspec-archive`: sus requirements pasan a `openspec/specs/` y el change a `openspec/changes/archive/` (OpenSpec).
- [ ] Hacer el commit del archivo y el push de `20-expectativa-de-sueldo` (Git).
- [ ] Abrir el PR a `main` con `Closes #20` y enlazar el change archivado en la issue #20 (la issue lleva solo la frase de la story y el enlace). En GitHub Projects, la #20 pasa a *En revisión*.
- [ ] Revisar el diff y los checks, y hacer el merge (borra la branch). La issue se cierra sola y pasa a *Terminado*; si no, moverla.
- [ ] Si no terminó en la iteración: pasa a la siguiente y se anota en la retro.
