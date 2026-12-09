# Dominio de Ergonautia

Lo que sabemos del negocio de buscar trabajo, descubierto con **Event Storming** y organizado con **DDD**. Estas páginas definen el **ubiquitous language**: las palabras que se usan en las conversaciones, en las user stories y (con su traducción fija) en el código.

> Estado (8 de diciembre de 2026): big picture cerrado, bounded contexts validados, y process level y design level de Postulaciones hechos.

## Contenido

| Página | Qué tiene | Para qué |
|---|---|---|
| [Glosario](01-glosario.md) | Cada término del dominio con su nombre en código | Hablar y programar con las mismas palabras |
| [Big picture](02-big-picture.md) | La pizarra completa: fases, events, actors, policies, hotspots, opportunities y decisiones | Entender toda la búsqueda de trabajo |
| [Bounded contexts](03-bounded-contexts.md) | Los bounded contexts y su context map | Saber cómo se divide el dominio y cómo se relacionan sus partes |
| [Postulaciones](04-postulaciones.md) | Process level y design level del core domain: commands, read models, aggregate, estados e invariants | Saber cómo ocurre cada event y qué reglas se cumplen; base de las user stories y las pantallas |

## Cómo leer las pizarras

Las pizarras se editan en VS Code con la extensión Excalidraw. Los sticky notes están en la biblioteca [`event-storming.excalidrawlib`](../diagramas/event-storming/event-storming.excalidrawlib), y las pizarras en [`docs/diagramas/event-storming/`](../diagramas/event-storming/).

| Color | Qué es |
|---|---|
| 🟧 Naranjo | Domain event: algo que pasó, en pasado |
| 🟪 Lila | Policy: «cuando pasa X, entonces Y» |
| 🟥 Rosado, inclinado | Hotspot: problema o duda abierta |
| Verde intenso | Opportunity: cómo Ergonautia podría resolver un problema |
| 🟨 Amarillo | Actor: quien provoca el event |
| Rosado claro | External system: algo fuera de Ergonautia que participa |
| 🟦 Azul | Command: la acción que provoca un event (process level) |
| Amarillo pálido, grande | Aggregate: el que hace cumplir las reglas (design level) |
| 🟩 Verde | Read model: lo que el actor mira para decidir (process level) |

## Preguntas abiertas

Ninguna por ahora.

## Pendientes para después

- **Cómo se registra un aviso** (a mano, pegando el texto, o con la búsqueda web de la IA según [ADR-003](../05-decisiones/003-ia-en-el-producto.md)): son commands distintos para el mismo event «Aviso encontrado». El detalle se modela cuando se construya Avisos.
- **Primer uso:** pedir preferencias y CV al empezar, que se pueda omitir y qué funciones quedan bloqueadas sin ellos. Va al backlog como user stories de interfaz.
- **Crear el CV dentro de Ergonautia con plantillas y formatos.** Va al backlog del contexto Documentos.
- **Pausar una búsqueda** (la persona ya tiene trabajo, pero no quiere cerrar todo). Se decide cuando se construya el contexto Búsqueda.
- **Declinar una invitación:** la postulación nace como *Invitado*, pero falta decidir a qué estado final pasa si se declina. Se decide con la user story de invitaciones.
- **Compatibilidad de una invitación:** hoy Compatibilidad vive en Avisos y evalúa avisos. Si también evalúa invitaciones, hay que ver dónde vive.
- **Más vocabulario de marca en la interfaz** (por ejemplo, «Navegación», que dejó de ser el nombre de un contexto). Se define con el diseño de la interfaz y, si un término entra al dominio, pasa primero por el glosario.

## Próximos pasos

El dominio queda listo como punto de partida. Los demás bounded contexts se modelan en detalle (process level y design level) recién cuando se construyan, y lo ya modelado se ajusta con lo que muestre el código.
