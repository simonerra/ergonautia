# Contextos delimitados

Un **contexto delimitado** es una parte del dominio donde cada palabra tiene un solo significado. Se nota la frontera cuando un mismo concepto cambia de nombre o de datos: la persona es *buscador* en su búsqueda y *postulante* en una postulación.

| Contexto | En código | Tipo de subdominio | Conceptos | Fases |
|---|---|---|---|---|
| **Postulaciones** | `applications` | **Principal** | Postulante, Postulación, Etapa, Entrevista, Prueba técnica, Seguimiento, Feedback, Adjunto, Carta oferta, Contrapropuesta | 3, 4 y 5 |
| **Navegación** | `navigation` | Apoyo | Aviso, Portal, Compatibilidad, Invitación | 2 |
| **Búsqueda** | `job-search` | Apoyo | Buscador, Búsqueda, Preferencias | 1 y 6 |
| **Documentos** | `documents` | Apoyo | CV base, CV adaptado, Carta de presentación, Respuesta tipo | 1 y 3 |
| **Recordatorios** | `reminders` | Genérico | Recordatorio, notificación | Todas |
| **IA** | `ai` | Genérico (externo) | Proveedor de IA, permiso | Todas |

- **Principal:** donde está el valor que se usa todos los días; aquí va el mejor diseño y las mejores pruebas.
- **Apoyo:** necesario y propio del negocio, pero más simple.
- **Genérico:** problema resuelto en otras partes; se integra o se hace lo mínimo.

## Mapa de contextos

![Mapa de contextos](../diagramas/contextos/mapa-contextos.svg)

Fuente: [`docs/diagramas/contextos/mapa-contextos.puml`](../diagramas/contextos/mapa-contextos.puml) (PlantUML).

Las flechas van del contexto que entrega información al que la usa. La **IA** entra siempre por una *capa anticorrupción*: un adaptador que traduce lo que responde el proveedor a nuestro lenguaje, para que cambiar de proveedor no toque el dominio.
