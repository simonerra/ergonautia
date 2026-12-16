# Arquitectura

Cómo se organiza el sistema. La decisión de stack y su porqué están en [ADR-002](../05-decisiones/002-stack-y-arquitectura.md).

## Containers (C4)

![Containers de Ergonautia](../diagramas/architecture/c4-containers.svg)

Fuente: [`c4-containers.puml`](../diagramas/architecture/c4-containers.puml).

Todo corre en el computador de la persona (**local-first**). La única conexión externa es el proveedor de IA, y solo cuando la persona lo permite.

| Container | Qué hace |
|---|---|
| **Web** (`frontend/`) | La interfaz en Angular. Habla solo con la API, con un cliente generado desde OpenAPI |
| **API** (`backend/`) | Spring Boot. Contiene los bounded contexts y escucha solo en `127.0.0.1` |
| **Base de datos** | PostgreSQL en Docker, con los datos en un volumen, nunca en el repositorio ([ADR-004](../05-decisiones/004-postgresql-con-docker.md)) |

## Un módulo por bounded context

La API es un **monolito modular** con Spring Modulith: cada [bounded context](../02-dominio/03-bounded-contexts.md) es un paquete directo bajo `ergonautia`, con el nombre de su código (sin guiones, porque Java no los permite).

```
backend/src/main/java/ergonautia/
├── ErgonautiaApplication.java
├── applications/      Postulaciones (core)
├── jobpostings/       Avisos
├── jobsearch/         Búsqueda
├── documents/         Documentos
├── reminders/         Recordatorios
├── ai/                IA: anti-corruption layer hacia el proveedor
└── shared/            Lo técnico común: configuración, base de datos
```

Los módulos se crean recién cuando una user story los necesita, empezando por `applications`.

## Hexagonal dentro de cada módulo

![Arquitectura hexagonal de un módulo](../diagramas/architecture/hexagonal-module.svg)

Fuente: [`hexagonal-module.puml`](../diagramas/architecture/hexagonal-module.puml).

```
applications/
├── events/                   Domain events que otros módulos escuchan: API pública (@NamedInterface)
├── domain/                   Aggregate, entities y value objects; un paquete por concepto (origin/, salary/, submission/, closing/)
├── application/
│   ├── usecase/              Un caso de uso por command o query (clases concretas)
│   ├── readmodel/            Lo que devuelven las queries (por ejemplo, ApplicationSummary)
│   ├── exception/            Errores de la aplicación (por ejemplo, ApplicationNotFoundException)
│   └── port/out/             Outbound ports: lo que la aplicación necesita de afuera (repository)
└── infrastructure/
    ├── in/web/               Inbound adapters: controllers HTTP y el manejo de errores (ProblemDetail en español)
    │   ├── api/              Contrato OpenAPI de cada controller (interfaz con las anotaciones)
    │   └── dto/              Cuerpos de las peticiones
    ├── in/events/            Inbound adapters: escuchan domain events de otros módulos
    ├── out/persistence/      Outbound adapters: Spring Data JPA y entidades JPA
    ├── out/messaging/        Outbound adapters: publican los domain events con Spring
    └── config/               Registra los casos de uso como beans
```

| Capa | Depende de | Ejemplo |
|---|---|---|
| **Domain** | Nada: ni Spring, ni la base de datos, ni otros módulos | `Application.registerSubmission()` hace cumplir R2 |
| **Application** | Domain | El caso de uso `ListApplications` usa el outbound port `ApplicationRepository` |
| **Infrastructure** | Application y domain | `ApplicationsController` llama al caso de uso; `ApplicationPersistenceAdapter` implementa el outbound port con Spring Data JPA |

Solo hay **outbound ports**, en `application/port/out`: invierten la dependencia para que application no dependa de la base de datos. No hay inbound ports: el controller ya depende hacia adentro, así que llama directo a la clase del caso de uso. El domain queda como modelo puro.

Domain y application son Java plano, sin anotaciones de Spring. Lombok sí se permite, porque desaparece al compilar. Los casos de uso se registran como beans en `infrastructure/config`, con una clase `@Configuration` por módulo (por ejemplo, `ApplicationsConfiguration`). El test `ArchitectureTest` (ArchUnit) hace fallar el build si domain o application importan Spring, `java.sql` o `jakarta`, si application depende de infrastructure o si domain depende de las capas de afuera. La persistencia sigue [ADR-005](../05-decisiones/005-spring-data-jpa-y-lombok.md).

## Reglas entre módulos

Se verifican con tests de Spring Modulith y ArchUnit: si una regla se rompe, el build falla.

- **Un módulo no importa el domain de otro.** Se referencia por id (por ejemplo, el `Origin` guarda el id del aviso).
- **Las policies entre contextos van por domain events.** Ejemplo: Avisos publica `JobPostingMarkedOfInterest`, y Postulaciones lo escucha y ejecuta `CreateApplication`. Los events viajan en memoria, dentro de la misma API, con los application events de Spring Modulith.
- **La IA entra solo por el módulo `ai`**, que traduce las respuestas del proveedor a nuestro lenguaje (anti-corruption layer). Cambiar de proveedor no toca otros módulos. Los modos de uso (manual, integrado y administrado) están en [ADR-003](../05-decisiones/003-ia-en-el-producto.md).

## Datos

- La base de datos es un PostgreSQL en Docker (`backend/compose.yaml`). Sus datos viven en el volumen `ergonautia-data`, fuera del repositorio.
- Los archivos (CV, adjuntos) vivirán en una carpeta de datos de la persona, también fuera del repositorio.
- Los tests y los end-to-end usan siempre un PostgreSQL desechable de Testcontainers, nunca los datos reales.

## Frontend

- Una carpeta por bounded context en `frontend/src/app/`, con las pantallas de sus read models.
- Lo que no es de un contexto va en dos carpetas propias:
  - `shell/`: la estructura de la aplicación, como el encabezado (`AppHeader`).
  - `shared/`: lo que usan varias páginas, como `StatusBadge`, `FormActions`, el prefijo de la API (`apiUrl`), el color de cada empresa (`companyColor`, derivado de su nombre) y el día de hoy (`TODAY`, que los tests reemplazan por un día fijo).
- Una carpeta por componente, con su `.ts`, su `.html` (y `.css` si tiene estilos) y su `.spec.ts`. Los servicios y las funciones de un contexto quedan en la raíz de su carpeta.

```
frontend/src/app/
├── app.ts, app.html       Layout: el encabezado sobre la página de la ruta
├── shell/app-header/
├── shared/                status-badge/, form-actions/, api.ts, company-color.ts, today.ts
├── applications/          applications-calendar-page/, applications-page/, … y applications.service.ts
└── job-postings/          register-job-posting-page/ y job-postings.service.ts
```

- **Rutas:** el inicio (`/`) es el calendario; la lista de postulaciones está en `/postulaciones` y el detalle en `/postulaciones/:id`.
- **Estilos:** el CSS de Bootstrap 5.3, sin su JavaScript. `styles.css` define el tema del prototipo con variables CSS y sobrescribe las de Bootstrap. Las tipografías se sirven con la aplicación (`@fontsource`).
- Los textos salen de archivos de traducción por clave ([ADR-001](../05-decisiones/001-idioma.md)).
