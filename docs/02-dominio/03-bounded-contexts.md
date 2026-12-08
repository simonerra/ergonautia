# Bounded contexts

Un **bounded context** es una parte del dominio donde cada palabra tiene un solo significado. Se nota la frontera cuando un mismo concepto cambia de nombre o de datos: la persona es *buscador* en su búsqueda y *postulante* en una postulación.

| Bounded context | En código | Subdomain | Conceptos | Fases |
|---|---|---|---|---|
| **Postulaciones** | `applications` | **Core** | Postulante, Postulación, Etapa, Entrevista, Prueba técnica, Seguimiento, Feedback, Adjunto, Carta oferta, Contrapropuesta | 3, 4 y 5 |
| **Navegación** | `navigation` | Supporting | Aviso, Portal, Compatibilidad, Invitación | 2 |
| **Búsqueda** | `job-search` | Supporting | Buscador, Búsqueda, Preferencias | 1 y 6 |
| **Documentos** | `documents` | Supporting | CV base, CV adaptado, Carta de presentación, Respuesta tipo | 1 y 3 |
| **Recordatorios** | `reminders` | Generic | Recordatorio, notificación | Todas |
| **IA** | `ai` | Generic (externo) | Proveedor de IA, permiso | Todas |

- **Core:** donde está el valor que se usa todos los días; aquí va el mejor diseño y las mejores pruebas.
- **Supporting:** necesario y propio del negocio, pero más simple.
- **Generic:** problema resuelto en otras partes; se integra o se hace lo mínimo.

## Context map

![Context map](../diagramas/bounded-contexts/context-map.svg)

Fuente: [`docs/diagramas/bounded-contexts/context-map.puml`](../diagramas/bounded-contexts/context-map.puml) (PlantUML).

Las flechas van del bounded context que entrega información al que la usa. La **IA** entra siempre por una *anti-corruption layer*: un adaptador que traduce lo que responde el proveedor a nuestro lenguaje, para que cambiar de proveedor no toque el dominio.
