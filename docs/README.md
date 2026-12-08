# Documentación de Ergonautia

| Carpeta | Qué tiene |
|---|---|
| [`01-producto/`](01-producto/) | Qué es Ergonautia y para quién: [visión](01-producto/vision.md) |
| [`02-dominio/`](02-dominio/README.md) | El dominio con DDD: glosario, big picture, bounded contexts y design level de Postulaciones |
| [`03-proceso/`](03-proceso/metodologia.md) | Cómo trabajamos: [metodología](03-proceso/metodologia.md), Definition of Ready y Definition of Done |
| `04-arquitectura/` | *(próximamente)* Arquitectura del sistema |
| [`05-decisiones/`](05-decisiones/) | Decisiones importantes (ADR), una por archivo |
| [`diagramas/`](diagramas/) | Todo lo visual, por tema: `event-storming/` (pizarras Excalidraw), `bounded-contexts/` y `postulaciones/` (PlantUML con su imagen) |

## Convenciones

- Las carpetas y los archivos llevan un prefijo numérico con el orden de lectura. El número 04 está reservado.
- Los textos van en español; el código y los commits, en inglés ([ADR-001](05-decisiones/001-idioma.md)).
- Los diagramas viven en `diagramas/` y los documentos los enlazan. PlantUML: el `.puml` es la fuente y el `.svg` la imagen que se muestra.
- El trabajo en curso se gestiona en GitHub Projects («Ergonautia»), no en estos archivos.
