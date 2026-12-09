# Tasks

Cada tarea es un ciclo de TDD: **red** (el test falla), **green** (código mínimo para que pase), **refactor**. Rotamos driver y navigator en cada ciclo (ping-pong). Vamos **outside-in**: primero el acceptance test que falla y después bajamos *infrastructure → application → domain*.

## 1. Acceptance test (loop de afuera)

- [ ] 1.1 Red: `SetSalaryExpectationFlowIT` registra un aviso, hace `PUT /api/applications/{id}/salary-expectation` con 2500000 CLP `NET`, y espera `204` y que `GET /api/applications` muestre esa expectativa. Queda en rojo hasta la tarea 4.4.

## 2. Infrastructure: web

- [ ] 2.1 Red/green: `ApplicationsController` expone `PUT /{id}/salary-expectation` y llama a `SetSalaryExpectation`; verifica `ApplicationsApiIT` (`204`)
- [ ] 2.2 Red/green: `ApplicationsErrorHandler` traduce `IllegalArgumentException` y un body inválido → `400`, `IllegalStateException` → `409` y `ApplicationNotFoundException` → `404`, con `ProblemDetail` en español; verifica `ApplicationsApiIT`

## 3. Application: caso de uso

- [ ] 3.1 Red/green: `SetSalaryExpectation` busca la postulación, define la expectativa y la guarda; verifica `SetSalaryExpectationTest` con un repository en memoria
- [ ] 3.2 Red/green: un id desconocido lanza `ApplicationNotFoundException` y no guarda nada; verifica `SetSalaryExpectationTest`
- [ ] 3.3 Red/green: `ApplicationSummary` incluye la expectativa (o `null`); verifica `ListApplicationsTest`

## 4. Domain e infrastructure de persistencia

- [ ] 4.1 Red/green: `SalaryExpectation` rechaza monto cero o negativo y moneda o base nulas, con mensajes en español; verifica `SalaryExpectationTest`
- [ ] 4.2 Red/green: `Application.setSalaryExpectation` la define en *Interesado* sin cambiar el estado, y una nueva reemplaza a la anterior; verifica `ApplicationTest`
- [ ] 4.3 Red/green: en un estado final se rechaza (R1) y la expectativa queda igual; verifica `ApplicationTest`
- [ ] 4.4 Migración `V4__add_salary_expectation_to_application.sql`; `ApplicationJpaEntity`, adapter y `findById`; `SetSalaryExpectation` en `ApplicationsConfiguration`; verifica que `SetSalaryExpectationFlowIT` (1.1) pasa a verde, que la app arranca sobre la base de desarrollo existente y que `ArchitectureTest` pasa
- [ ] 4.5 Actualiza `api/openapi.yaml` y agrega «Definir expectativa de sueldo» a la colección de Postman; verifica que la petición responde `204`

## 5. Frontend

- [ ] 5.1 Red/green: `ApplicationsService.setSalaryExpectation()` hace `PUT /api/applications/{id}/salary-expectation`; verifica `applications.service.spec.ts`
- [ ] 5.2 Red/green: la lista muestra «Expectativa de sueldo» solo en filas que no están en estado final, y «Pide $2.500.000 CLP líquido» cuando existe; verifica `applications-page.spec.ts`
- [ ] 5.3 Red/green: `SalaryExpectationPage` no envía sin monto, moneda o base; al guardar vuelve a `/`; si la API responde error muestra el `detail`; verifica `salary-expectation-page.spec.ts`

## 6. End-to-end y cierre

- [ ] 6.1 Red/green: e2e «definir la expectativa y verla en la lista»: registrar un aviso, definir 2500000 CLP líquido y ver «Pide $2.500.000 CLP líquido»; verifica `npm test` en `e2e/`
- [ ] 6.2 Actualiza la documentación afectada (glosario ya actualizado; `04-postulaciones.md` si cambia algo); verifica que `./mvnw verify`, los tests del frontend y el e2e pasan

## Workflow follow-up

- Abrir el PR con `Closes #20` y revisar que cumple la Definition of Done.
- Archivar el change con `/openspec-archive` después del merge.
