# Dominio de Ergonautia

Lo que sabemos del negocio de buscar trabajo, sacado del Event Storming. Es la referencia del **lenguaje ubicuo**: las palabras de este documento son las que se usan en las conversaciones, en las historias y (con su traducción fija) en el código.

> Estado: **panorama general cerrado**, con contextos delimitados validados (7 de diciembre de 2026).

## Event Storming

![Event Storming: panorama general](dominio/event-storming.excalidraw.svg)

El tablero se edita en VS Code con la extensión Excalidraw (`dominio/event-storming.excalidraw.svg`). Los post-its están en la biblioteca `dominio/event-storming.excalidrawlib`.

**Cómo leerlo:** de izquierda a derecha es el tiempo. Los carriles, de arriba abajo, son: actores y sistemas, camino principal, variantes y ciclos, cierres sin éxito, problemas y oportunidades. El borde grueso marca un **evento bisagra**, que abre una fase.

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

## Actores y sistemas externos

| Actor | Rol |
|---|---|
| **Buscador / Postulante** | La persona que busca trabajo (ver glosario) |
| **Reclutador** | Contacta, invita y coordina el proceso por parte de la empresa |
| **Empresa** | Entrevista, evalúa, rechaza o envía la carta oferta |

| Sistema externo | Para qué |
|---|---|
| **Portal de empleo** | Donde se publican los avisos y, a veces, se postula |
| **ATS** | El sistema donde la empresa recibe y filtra postulaciones |
| **Correo** | Confirmaciones, contactos y seguimientos |
| **IA** | Evaluar la compatibilidad y adaptar el CV |

## Problemas y oportunidades

Los problemas que hoy tiene quien busca trabajo, y cómo podría resolverlos Ergonautia. Son la fuente del backlog.

| Fase | Problema | Oportunidad |
|---|---|---|
| Navegación | El aviso se borra del portal y se pierde la información | Guardar una copia completa del aviso |
| Navegación | Evaluar si se es compatible con cada aviso toma tiempo | La IA evalúa la compatibilidad con el CV |
| Postulación | Adaptar el CV para cada postulación es manual y repetitivo | La IA propone el CV adaptado |
| Postulación | No se recuerda qué CV ni qué sueldo se envió | Guardar lo enviado en cada postulación |
| Postulación | La información queda repartida entre portales, correo y notas | Todo el historial de la postulación en un solo lugar |
| Postulación | Se olvida hacer seguimiento | Recordatorios de seguimiento |
| Proceso de selección | No se sabe de un vistazo en qué etapa va cada proceso | Tablero de postulaciones por etapa |
| Proceso de selección | Se cruzan o se olvidan las entrevistas | Calendario de entrevistas |
| Proceso de selección | Casi nunca hay feedback: no se sabe qué mejorar | Estadísticas de qué funciona en la búsqueda |
| Negociación | Comparar cartas oferta es difícil | Comparador de cartas oferta |

## Fases de una búsqueda

| # | Fase | Empieza con | Qué pasa |
|---|---|---|---|
| 1 | Configuración de la búsqueda | Búsqueda iniciada | La persona define qué busca y prepara su CV base |
| 2 | Navegación | Aviso encontrado | Encuentra avisos (o recibe invitaciones), evalúa la compatibilidad y descarta los que no sirven. Termina cuando marca un aviso de interés |
| 3 | Postulación | Postulación enviada | Prepara y envía la postulación; espera respuesta y hace seguimiento |
| 4 | Proceso de selección | Reclutador contactó | Entrevistas y pruebas por etapas, hasta quedar seleccionada o no |
| 5 | Negociación | Carta oferta recibida | Recibe la carta oferta, negocia y decide |
| 6 | Cierre | Contrato firmado | Termina la búsqueda |

## Glosario

Cada término tiene **una sola traducción fija** para el código ([ADR-001](decisiones/001-idioma.md)).

| Término | En código | Qué significa |
|---|---|---|
| **Buscador** | `JobSeeker` | La persona, vista desde su búsqueda: qué busca, su CV base, sus preferencias |
| **Postulante** | `Applicant` | La misma persona, vista desde una postulación concreta |
| **Búsqueda** | `JobSearch` | Un período en que la persona busca trabajo, con sus preferencias. Se crea sola la primera vez (la «búsqueda actual») y termina al firmar contrato |
| **Preferencias** | `SearchPreferences` | Lo que busca en esa búsqueda: cargos, modalidad, ubicación, sueldo mínimo |
| **CV base** | `BaseResume` | El CV completo de la persona, del que salen los CV adaptados |
| **Aviso** | `JobPosting` | La publicación de un empleo en un portal o en el sitio de una empresa |
| **Portal** | `JobBoard` | Sitio donde se publican avisos (LinkedIn, Get on Board, etc.) |
| **Compatibilidad** | `Fit` | Qué tan compatible es un aviso con la persona (alta, media, baja) y por qué |
| **Postulación** | `Application` | La candidatura de la persona a un empleo, desde que nace hasta que se cierra. Nace de un aviso o de una invitación |
| **Invitación** | `RecruiterInvitation` | Un reclutador contacta a la persona para sumarla a un proceso, sin que ella haya postulado |
| **CV adaptado** | `TailoredResume` | El CV ajustado para una postulación; queda guardado tal como se envió |
| **Carta de presentación** | `CoverLetter` | Texto que acompaña una postulación |
| **Respuesta tipo** | `AnswerTemplate` | Respuesta reutilizable a preguntas frecuentes de postulación (por ejemplo, «¿por qué quieres trabajar aquí?») |
| **Adjunto** | `Attachment` | Un archivo o nota que pertenece a una postulación: la prueba técnica entregada, pantallazos de conversaciones, las respuestas enviadas en el formulario |
| **Expectativa de sueldo** | `SalaryExpectation` | El sueldo que la persona pide en una postulación |
| **Seguimiento** | `FollowUp` | Un contacto de la persona para saber cómo va su postulación |
| **Etapa** | `HiringStage` | Un paso del proceso de selección de una empresa (entrevista con RR. HH., técnica, etc.). Cada postulación tiene las suyas. No confundir con las *fases* de este documento |
| **Entrevista** | `Interview` | Una reunión del proceso de selección |
| **Prueba técnica** | `TechnicalAssessment` | Un ejercicio que la empresa pide resolver |
| **Feedback** | `Feedback` | La opinión de la empresa sobre la persona al terminar el proceso |
| **Carta oferta** | `JobOffer` | La propuesta formal de trabajo que recibe la persona al quedar seleccionada |
| **Contrapropuesta** | `CounterOffer` | La respuesta de la persona a una carta oferta, pidiendo otras condiciones |

## Eventos

| Fase | Evento | En código |
|---|---|---|
| Configuración de la búsqueda | Búsqueda iniciada | `JobSearchStarted` |
| | Preferencias definidas | `SearchPreferencesDefined` |
| | CV base cargado | `BaseResumeUploaded` |
| Navegación | Aviso encontrado | `JobPostingFound` |
| | Compatibilidad evaluada | `FitEvaluated` |
| | Aviso descartado | `JobPostingDiscarded` |
| | Aviso marcado de interés | `JobPostingShortlisted` |
| | Invitación de reclutador recibida | `RecruiterInvitationReceived` |
| | Invitación aceptada | `RecruiterInvitationAccepted` |
| | Invitación declinada | `RecruiterInvitationDeclined` |
| Postulación | CV adaptado | `ResumeTailored` |
| | Carta de presentación redactada | `CoverLetterWritten` |
| | Expectativa de sueldo definida | `SalaryExpectationSet` |
| | Postulación enviada | `ApplicationSubmitted` |
| | Postulación confirmada por el portal | `ApplicationAcknowledged` |
| | Seguimiento enviado ↺ | `FollowUpSent` |
| | Postulación marcada sin respuesta | `ApplicationMarkedUnanswered` |
| | Postulación cerrada por la persona | `ApplicationClosed` |
| Proceso de selección | Reclutador contactó | `RecruiterContacted` |
| | Etapa del proceso agregada ↺ | `HiringStageAdded` |
| | Entrevista agendada ↺ | `InterviewScheduled` |
| | Entrevista reprogramada | `InterviewRescheduled` |
| | Entrevista realizada ↺ | `InterviewHeld` |
| | Prueba técnica recibida ↺ | `TechnicalAssessmentReceived` |
| | Prueba técnica entregada ↺ | `TechnicalAssessmentSubmitted` |
| | Etapa del proceso superada ↺ | `HiringStagePassed` |
| | Referencias solicitadas | `ReferencesRequested` |
| | Postulación rechazada por la empresa | `ApplicationRejected` |
| | Proceso cancelado por la empresa | `HiringProcessCancelled` |
| | Postulación retirada | `ApplicationWithdrawn` |
| | Feedback recibido | `FeedbackReceived` |
| Negociación | Carta oferta recibida | `JobOfferReceived` |
| | Contrapropuesta enviada | `CounterOfferSent` |
| | Carta oferta aceptada | `JobOfferAccepted` |
| | Carta oferta declinada | `JobOfferDeclined` |
| Cierre | Contrato firmado | `ContractSigned` |
| | Búsqueda finalizada | `JobSearchEnded` |

↺ = se puede repetir.

## Políticas

| Cuando… | Entonces… |
|---|---|
| Un aviso se marca de interés | Se crea su postulación, en estado «interesado» |
| Una postulación lleva 3 meses sin novedades | Se marca «sin respuesta». **No se cierra sola**: la persona la cierra cuando quiera |
| Se firma un contrato | La búsqueda termina y se pregunta qué hacer con las postulaciones abiertas (retirarlas o cerrarlas) |

## Decisiones

- **Aviso y carta oferta son cosas distintas.** «Oferta» a secas no se usa, porque es ambiguo.
- **La búsqueda es parte del dominio**, pero implícita: se crea sola y solo tendrá pantalla propia cuando haga falta.
- **El feedback llega al terminar el proceso**, no después de cada entrevista.
- **La persona se llama según el contexto:** «buscador» en su búsqueda y «postulante» en una postulación. Es una pista de que hay al menos dos contextos delimitados.
- **Una postulación nace de un aviso o de una invitación.** Si nace de una invitación, puede no tener aviso y entra directo al proceso de selección.
- **Las etapas del proceso no son una lista fija:** cada postulación tiene las suyas, y se agregan a medida que aparecen. Se pueden **sugerir nombres** (RR. HH., técnica, final), pero la persona los cambia libremente.
- **Una invitación y un aviso del mismo empleo son una sola postulación:** si llega una invitación para un aviso ya guardado, se unen.
- **«Compatibilidad» reemplaza a «calce»**, que no era claro.
- **El contexto y la fase 2 se llaman «Navegación»** (`navigation`), igual en la interfaz y en el código, para que el lenguaje ubicuo sea uno solo y acompañe la marca. Para evitar confusiones, en el frontend el ruteo y los menús nunca se llaman *navigation*: se usan `routes` y `menu`.
- **La navegación termina cuando un aviso se marca de interés:** ahí nace la postulación.
- **Documentos tiene lo que la persona crea y reutiliza** (CV, cartas, respuestas tipo). Lo que solo existe dentro de una postulación (prueba técnica entregada, pantallazos, respuestas enviadas) es un **adjunto** y vive en Postulaciones. Prueba: si tiene sentido sin la postulación, va a Documentos.
- **Postulaciones es el dominio principal** y **la negociación vive dentro de Postulaciones**: la carta oferta es parte del ciclo de vida de una postulación. Se separaría solo si crece mucho (por ejemplo, un comparador de cartas oferta).

## Preguntas abiertas

Ninguna por ahora.

## Pendientes para después

- **Estado de la postulación** (interesado, enviada, en proceso, cerrada…): se define en el diseño de Postulaciones (paso 3), junto con su diagrama de estados.
- **Cómo se registra un aviso** (pegando el texto a mano o con IA): son dos comandos distintos para el mismo evento «Aviso encontrado». Se ve en el nivel de proceso (paso 2).
- **Primer uso:** pedir preferencias y CV al empezar, que se pueda omitir y qué funciones quedan bloqueadas sin ellos. Va al backlog como historias de interfaz.
- **Crear el CV dentro de Ergonautia con plantillas y formatos.** Va al backlog del contexto Documentos.
- **Pausar una búsqueda** (la persona ya tiene trabajo, pero no quiere cerrar todo). Se decide cuando se construya el contexto Búsqueda.
- **Más vocabulario de marca en la interfaz** (además de «Navegación»). Se define con el diseño de la interfaz y, si un término entra al dominio, pasa primero por el glosario.

## Contextos delimitados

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

### Mapa de contextos

```mermaid
flowchart LR
    subgraph Principal
        APP[Postulaciones]
    end
    SRC[Navegación] -- "Aviso marcado de interés / Invitación aceptada → crea postulación" --> APP
    JS[Búsqueda] -- "búsqueda actual" --> APP
    APP -- "Contrato firmado → termina la búsqueda" --> JS
    DOC[Documentos] -- "CV adaptado de la postulación" --> APP
    JS -- "preferencias" --> SRC
    DOC -- "CV base" --> SRC
    APP -- "fechas próximas" --> REM[Recordatorios]
    AI[IA externa] -. "capa anticorrupción" .-> SRC
    AI -. "capa anticorrupción" .-> DOC
```

Las flechas van del contexto que entrega información al que la usa. La **IA** entra siempre por una *capa anticorrupción*: un adaptador que traduce lo que responde el proveedor a nuestro lenguaje, para que cambiar de proveedor no toque el dominio.

## Próximos pasos

1. **Nivel de proceso** del núcleo (registrar y seguir una postulación): comandos, políticas y modelos de lectura.
