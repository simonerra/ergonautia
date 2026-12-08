# Panorama general

![Event Storming: panorama general](../diagramas/event-storming/panorama-general.excalidraw.svg)

El tablero se edita en VS Code con la extensión Excalidraw (`docs/diagramas/event-storming/panorama-general.excalidraw.svg`). Los post-its están en la biblioteca `docs/diagramas/event-storming/event-storming.excalidrawlib`.

**Cómo leerlo:** de izquierda a derecha es el tiempo. Los carriles, de arriba abajo, son: actores y sistemas, camino principal, variantes y ciclos, cierres sin éxito, problemas y oportunidades. El borde grueso marca un **evento bisagra**, que abre una fase.

## Fases de una búsqueda

| # | Fase | Empieza con | Qué pasa |
|---|---|---|---|
| 1 | Configuración de la búsqueda | Búsqueda iniciada | La persona define qué busca y prepara su CV base |
| 2 | Navegación | Aviso encontrado | Encuentra avisos (o recibe invitaciones), evalúa la compatibilidad y descarta los que no sirven. Termina cuando marca un aviso de interés |
| 3 | Postulación | Postulación enviada | Prepara y envía la postulación; espera respuesta y hace seguimiento |
| 4 | Proceso de selección | Reclutador contactó | Entrevistas y pruebas por etapas, hasta quedar seleccionada o no |
| 5 | Negociación | Carta oferta recibida | Recibe la carta oferta, negocia y decide |
| 6 | Cierre | Contrato firmado | Termina la búsqueda |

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
| | Postulación creada | `ApplicationCreated` |
| | CV asociado | `TailoredResumeAttached` |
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
