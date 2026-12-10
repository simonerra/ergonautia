# Tasks

Cada tarea es un ciclo de TDD: **red** (el test falla), **green** (código mínimo para que pase), **refactor**. Rotamos driver y navigator en cada ciclo (ping-pong). Vamos **outside-in**: primero el acceptance test que falla y después bajamos *infrastructure → application → domain*.

## 1. Acceptance test (loop de afuera)

- [x] 1.1 Red: `SetSalaryExpectationFlowIT` registra un aviso, hace `PUT /api/applications/{id}/salary-expectation` con 2500000 CLP `NET`, y espera `204` y que `GET /api/applications` muestre esa expectativa. Queda en rojo hasta la tarea 4.4.

## 2. Infrastructure: web

- [x] 2.1 Red/green: `ApplicationsController` expone `PUT /{id}/salary-expectation` y llama a `SetSalaryExpectation`; verifica `ApplicationsControllerTest` (`@WebMvcTest` con el caso de uso simulado: `204` y la llamada con los datos)
- [x] 2.2 Red/green: `ApplicationsErrorHandler` traduce `IllegalArgumentException` y un body inválido → `400`, `IllegalStateException` → `409` y `ApplicationNotFoundException` → `404`, con `ProblemDetail` en español; verifica `ApplicationsControllerTest`

## 3. Application: caso de uso

- [x] 3.1 Red/green: `SetSalaryExpectation` busca la postulación, define la expectativa y la guarda; verifica `SetSalaryExpectationTest` con un repository en memoria
- [x] 3.2 Red/green: un id desconocido lanza `ApplicationNotFoundException` y no guarda nada; verifica `SetSalaryExpectationTest`
- [x] 3.3 Red/green: `ApplicationSummary` incluye la expectativa (o `null`); verifica `ListApplicationsTest`

## 4. Domain e infrastructura de persistencia

- [ ] 4.1 Red/green: `SalaryExpectation` rechaza monto cero o negativo y moneda o base nulas, con mensajes en español; verifica `SalaryExpectationTest`
- [ ] 4.2 Red/green: `Application.setSalaryExpectation` la define en *Interesado* sin cambiar el estado, y una nueva reemplaza a la anterior; verifica `ApplicationTest`
- [ ] 4.3 Red/green: en un estado final se rechaza (R1) y la expectativa queda igual; verifica `ApplicationTest`
- [ ] 4.4 Migración `V4__add_salary_expectation_to_application.sql`; `ApplicationJpaEntity`, adapter y `findById`; `SetSalaryExpectation` en `ApplicationsConfiguration`; verifica que `SetSalaryExpectationFlowIT` (1.1) pasa a verde, que la app arranca sobre la base de desarrollo existente y que `ArchitectureTest` pasa
- [ ] 4.5 Contrato de la API: anota el endpoint en `ApplicationsController` con `@Operation` y `@ApiResponse` (`204`, `400`, `404`, `409`), como en Avisos; regenera `api/openapi.yaml` (el `PUT`, los errores y `salaryExpectation` en la lista); verifica con `git diff api/openapi.yaml`
- [ ] 4.6 Postman: agrega a la colección «Definir expectativa de sueldo» (`204`) y «Expectativa inválida» (`400`), con sus tests básicos; verifica que las dos peticiones responden lo esperado con la API arriba

## 5. Frontend

- [ ] 5.1 Red/green: `ApplicationsService.setSalaryExpectation()` hace `PUT /api/applications/{id}/salary-expectation`; verifica `applications.service.spec.ts`
- [ ] 5.2 Red/green: la lista muestra «Expectativa de sueldo» solo en filas que no están en estado final, y «Pide $2.500.000 CLP líquido» cuando existe; verifica `applications-page.spec.ts`
- [ ] 5.3 Red/green: `SalaryExpectationPage` no envía sin monto, moneda o base; al guardar vuelve a `/`; si la API responde error muestra el `detail`; verifica `salary-expectation-page.spec.ts`

## 6. End-to-end y cierre

- [ ] 6.1 Red/green: e2e «definir la expectativa y verla en la lista»: registrar un aviso, definir 2500000 CLP líquido y ver «Pide $2.500.000 CLP líquido»; verifica `npm test` en `e2e/`
- [ ] 6.2 Documentación y diagramas: en `docs/02-dominio/01-glosario.md` quedan **Moneda** (`Currency`), **Bruto / líquido** (`SalaryBasis`) y **Definir expectativa de sueldo**, y se revisa que no falte ningún término nuevo del código; en `docs/diagramas/postulaciones/aggregate-postulacion.puml` la expectativa pasa a «monto mensual entero, moneda CLP | USD, tipo bruto | líquido» y se regenera su `.svg`; en `docs/02-dominio/04-postulaciones.md` queda dicho que la expectativa se reemplaza mientras la postulación no esté en un estado final; en `docs/04-arquitectura/README.md` el árbol del módulo agrega `application/exception/`, `application/readmodel/`, `domain/<concepto>/` (origin, salary), `in/web/dto/` y el error handler; verifica que cada archivo se ve bien en la vista previa
- [ ] 6.3 Verificación final: `./mvnw verify`, los tests del frontend y el e2e pasan

## Workflow follow-up

- Abrir el PR con `Closes #20` y revisar que cumple la Definition of Done.
- Archivar el change con `/openspec-archive` después del merge.
