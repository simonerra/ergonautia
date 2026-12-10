# Design

## Context

- `Application` hoy es **inmutable**: `id`, `origin`, `company`, `role` y `status` son `final`, y solo nace con `fromJobPosting(...)` o se reconstruye con `restore(...)`.
- `ApplicationRepository` tiene `save`, `existsByOrigin` y la lista; no tiene búsqueda por id.
- `ApplicationSummary` es la fila de la lista: `id`, `company`, `role` y `status`.
- Los errores de dominio de Avisos se traducen a `400` con un `@RestControllerAdvice` por módulo (`JobPostingsErrorHandler`). Postulaciones todavía no tiene uno.
- Los mensajes de error de `Application` están en inglés (hay un *draft item*). Los mensajes **nuevos** de esta story van en español.

## Goals / Non-Goals

**Goals:**
- Primer command sobre una postulación que ya existe: cargarla, cambiarla y guardarla.
- Dejar el patrón (caso de uso, `findById`, error handler, página de formulario por postulación) para #17 y #21.

**Non-Goals:**
- Publicar `SalaryExpectationSet` (nadie lo escucha todavía).
- Historial de expectativas (#19).

## Commands y domain events

| Command | Domain event | ¿En el glosario? |
|---|---|---|
| `SetSalaryExpectation` (Definir expectativa de sueldo) | `SalaryExpectationSet` (Expectativa de sueldo definida) | Sí, agregado en este change junto con **Bruto / líquido** (`GROSS` / `NET`) |

`SalaryExpectationSet` se nombra pero no se implementa como clase: no hay listener.

## Decisions

### 1. Expectativa de sueldo como value object

`SalaryExpectation(long amount, Currency currency, SalaryBasis basis)` es un `record` en `applications/domain/salary`, con `enum Currency { CLP, USD }` y `enum SalaryBasis { GROSS, NET }`. Valida que el monto sea mayor que cero y que la moneda y la base no sean nulas.

- Es un value object: para cambiarlo se reemplaza entero, como dice el [diseño del aggregate](../../../docs/02-dominio/04-postulaciones.md).
- **Monto entero (`long`)** en la unidad de la moneda (pesos o dólares), sin decimales: nadie pide sueldo con centavos. *Alternativa:* `BigDecimal` o `javax.money`; más correcto para cálculos, pero aquí solo se guarda y se muestra.
- **Siempre mensual:** el período no se guarda. Se agrega si aparece un caso anual o por hora.

### 2. `Application` pasa a ser mutable

`status` y el nuevo campo `salaryExpectation` (nullable) dejan de ser `final`. `setSalaryExpectation(expectation)` revisa R1 y reemplaza el valor.

- Un aggregate root es una entity: tiene identidad y cambia con el tiempo. Mantener todo `final` obliga a copiar la postulación entera en cada cambio, y vienen muchos (#17, #21, la fase de selección).
- *Alternativa:* inmutable, con métodos que devuelven una `Application` nueva («wither»). Más seguro, pero más código por cada command.
- `restore(...)` gana el parámetro `salaryExpectation`.

### 3. R1 en el domain

Si la postulación está en un estado final (`status.isFinal()`), `setSalaryExpectation` lanza `IllegalStateException("La postulación está terminada")`. Los datos inválidos lanzan `IllegalArgumentException`.

- Hoy ninguna postulación llega a un estado final por la app; el escenario se prueba en el domain con `restore(..., CLOSED, ...)`.

### 4. Caso de uso y port

`SetSalaryExpectation.execute(UUID applicationId, long amount, Currency currency, SalaryBasis basis)`: busca con el nuevo `ApplicationRepository.findById`, llama a `setSalaryExpectation` y guarda. Si no existe, lanza `ApplicationNotFoundException` (en `application/exception`).

### 5. API

`PUT /api/applications/{id}/salary-expectation` con `{ "amount": 2500000, "currency": "CLP", "basis": "NET" }` → `204 No Content`.

- `PUT` porque reemplaza un recurso completo y es idempotente: mandarlo dos veces deja lo mismo.
- El cuerpo de la petición vive en `in/web/dto` y la documentación OpenAPI, en la interfaz `in/web/api/ApplicationsApi`. Errores con `ProblemDetail` en un nuevo `ApplicationsErrorHandler`: `IllegalArgumentException` → `400`, `IllegalStateException` → `409`, `ApplicationNotFoundException` → `404`. Una moneda o base desconocida (no deserializa) → `400`.
- `ApplicationSummary` (en `application/readmodel`) agrega `salaryExpectation` (`{ amount, currency, basis }` o `null`), para que la lista la muestre.

### 6. Frontend

- Ruta `/postulaciones/:id/expectativa-sueldo` con `SalaryExpectationPage` (Reactive Forms): monto numérico, moneda (CLP o USD) y bruto/líquido, los tres obligatorios. Al guardar vuelve a `/`. Si la API responde con error, muestra el `detail`, como en el formulario de avisos.
- `ApplicationsService.setSalaryExpectation(id, expectation)`.
- La lista muestra «Expectativa de sueldo» en las filas que no están en estado final, y «Pide $2.500.000 CLP líquido» cuando existe. El formato usa `Intl.NumberFormat('es-CL')`.
- Si ya había una expectativa, el formulario no la carga (eso necesita `GET` de una postulación, que llega con #19); se escribe de nuevo.

### 7. Migración

`V4__add_salary_expectation_to_application.sql` agrega `salary_amount BIGINT`, `salary_currency TEXT` y `salary_basis TEXT`, **nullable**, con un `CHECK` de que los tres son nulos o los tres tienen valor.

- **Filas existentes:** no tienen expectativa, así que quedan con las tres columnas en `NULL`, que es su valor correcto. No hay que borrar la base (lección de la iteración 1).

## Risks / Trade-offs

- **Mutabilidad:** un `Application` modificado fuera de un caso de uso podría quedar sin guardar. Mitigación: solo los casos de uso lo modifican y siempre guardan.
- **El formulario no muestra la expectativa actual:** se acepta hasta #19.

## Pendientes para después

- Cargar la expectativa actual en el formulario cuando exista el detalle (#19).
- Dar formato (estilos) a las páginas del frontend: hoy no tienen diseño.
- Ordenar las carpetas del frontend: `applications/` mezcla servicio, páginas y funciones auxiliares; separar por cohesión, como en el backend.
- Mover las anotaciones de OpenAPI de `JobPostingsController` a una interfaz, como en `ApplicationsApi`.
- Mensajes de error de `Application` en español (acuerdo de la retro de la iteración 1).
