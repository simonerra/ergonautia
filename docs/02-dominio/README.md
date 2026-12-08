# Dominio de Ergonautia

Lo que sabemos del negocio de buscar trabajo, descubierto con **Event Storming** y organizado con **DDD**. Estas páginas definen el **lenguaje ubicuo**: las palabras que se usan en las conversaciones, en las historias y (con su traducción fija) en el código.

> Estado (7 de diciembre de 2026): panorama general cerrado, contextos validados y nivel de proceso de Postulaciones hecho.

## Contenido

| Página | Qué tiene | Para qué |
|---|---|---|
| [Glosario](01-glosario.md) | Cada término del dominio con su nombre en código | Hablar y programar con las mismas palabras |
| [Panorama general](02-panorama-general.md) | La pizarra completa: fases, eventos, actores, políticas, problemas, oportunidades y decisiones | Entender toda la búsqueda de trabajo |
| [Contextos](03-contextos.md) | Los contextos delimitados y su mapa | Saber cómo se divide el dominio y cómo se relacionan sus partes |
| [Postulaciones](04-postulaciones.md) | Nivel de proceso del contexto principal: comandos y modelos de lectura | Saber cómo ocurre cada evento; base de los casos de uso y las pantallas |

## Cómo leer las pizarras

Las pizarras se editan en VS Code con la extensión Excalidraw. Los post-its están en la biblioteca [`event-storming.excalidrawlib`](../diagramas/event-storming/event-storming.excalidrawlib), y las pizarras en [`docs/diagramas/event-storming/`](../diagramas/event-storming/).

| Color | Qué es |
|---|---|
| 🟧 Naranjo | Evento de dominio: algo que pasó, en pasado |
| 🟪 Lila | Política: «cuando pasa X, entonces Y» |
| 🟥 Rosado, inclinado | Punto caliente: problema o duda abierta |
| Verde intenso | Oportunidad: cómo Ergonautia podría resolver un problema |
| 🟨 Amarillo | Actor: quien provoca el evento |
| Rosado claro | Sistema externo: algo fuera de Ergonautia que participa |
| 🟦 Azul | Comando: la acción que provoca un evento (nivel de proceso) |
| Amarillo pálido, grande | Agregado: el que hace cumplir las reglas (nivel de diseño) |
| 🟩 Verde | Modelo de lectura: lo que el actor mira para decidir (nivel de proceso) |

## Preguntas abiertas

Ninguna por ahora.

## Pendientes para después

- **Estado de la postulación** (interesado, enviada, en proceso, cerrada…): se define en el diseño de Postulaciones, junto con su diagrama de estados.
- **Cómo se registra un aviso** (pegando el texto a mano o con IA): son dos comandos distintos para el mismo evento «Aviso encontrado». Se ve en el nivel de proceso (paso 2).
- **Primer uso:** pedir preferencias y CV al empezar, que se pueda omitir y qué funciones quedan bloqueadas sin ellos. Va al backlog como historias de interfaz.
- **Crear el CV dentro de Ergonautia con plantillas y formatos.** Va al backlog del contexto Documentos.
- **Pausar una búsqueda** (la persona ya tiene trabajo, pero no quiere cerrar todo). Se decide cuando se construya el contexto Búsqueda.
- **Más vocabulario de marca en la interfaz** (además de «Navegación»). Se define con el diseño de la interfaz y, si un término entra al dominio, pasa primero por el glosario.

## Próximos pasos

1. **Diseño de Postulaciones:** agregados, reglas (invariantes) y diagrama de estados de la postulación.
