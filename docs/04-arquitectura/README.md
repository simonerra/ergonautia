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
| **Base de datos** | Un archivo SQLite en la carpeta de datos de la persona, nunca en el repositorio |

## Un módulo por bounded context

La API es un **monolito modular** con Spring Modulith: cada [bounded context](../02-dominio/03-bounded-contexts.md) es un paquete directo bajo `ergonautia`, con el nombre de su código (sin guiones, porque Java no los permite).

```
backend/src/main/java/ergonautia/
├── ErgonautiaApplication.java
├── applications/      Postulaciones (core)
├── navigation/        Navegación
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
├── domain/            Aggregate, entities, value objects, domain events, ports (interfaces de repository)
├── application/       Un caso de uso por command, y las queries de los read models
└── infrastructure/    Adapters: controllers HTTP, repositories con Spring Data JDBC
```

| Capa | Depende de | Ejemplo |
|---|---|---|
| **Domain** | Nada: ni Spring, ni la base de datos, ni otros módulos | `Application.registerSubmission()` hace cumplir R2 |
| **Application** | Domain | `RegisterSubmission` carga la postulación, llama al aggregate y la guarda |
| **Infrastructure** | Application y domain | `JdbcApplicationRepository` implementa el port `ApplicationRepository` |

## Reglas entre módulos

Se verifican con tests de Spring Modulith y ArchUnit: si una regla se rompe, el build falla.

- **Un módulo no importa el domain de otro.** Se referencia por id (por ejemplo, el `Origin` guarda el id del aviso).
- **Las policies entre contextos van por domain events.** Ejemplo: Navegación publica `JobPostingShortlisted`, y Postulaciones lo escucha y ejecuta `CreateApplication`. Los events viajan en memoria, dentro de la misma API, con los application events de Spring Modulith.
- **La IA entra solo por el módulo `ai`**, que traduce las respuestas del proveedor a nuestro lenguaje (anti-corruption layer). Cambiar de proveedor no toca otros módulos. Los modos de uso (manual, integrado y administrado) están en [ADR-003](../05-decisiones/003-ia-en-el-producto.md).

## Datos

- La base de datos y los archivos (CV, adjuntos) viven en una carpeta de datos de la persona, fuera del repositorio. La ruta se configura y tiene un valor por defecto por sistema operativo.
- Los tests usan siempre una carpeta temporal.

## Frontend

- Una carpeta por bounded context en `frontend/src/app/`, con las pantallas de sus read models.
- Los textos salen de archivos de traducción por clave ([ADR-001](../05-decisiones/001-idioma.md)).
- El ruteo y los menús se llaman `routes` y `menu`, nunca `navigation`, para no chocar con el bounded context Navegación.
