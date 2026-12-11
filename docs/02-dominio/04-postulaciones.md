# Postulaciones (core domain)

## Process level

![Process level de Postulaciones](../diagramas/event-storming/process-level-postulaciones.excalidraw.svg)

Se lee: 🟩 lo que el postulante mira → 🟨 quién actúa → 🟦 command → 🟧 event → 🟪 policy.

**Casi todos los commands son «Registrar…»:** Ergonautia no actúa en el mundo (no envía postulaciones ni contacta a nadie). Registra hechos que ocurren afuera y ayuda a no perderlos.

### Commands

| Flujo | Command | En código | Produce |
|---|---|---|---|
| Nace la postulación | Crear postulación | `CreateApplication` | Postulación creada (interesado) |
| | Crear postulación desde invitación | `CreateApplicationFromInvitation` | Postulación creada (invitado) |
| | Aceptar invitación | `AcceptRecruiterInvitation` | Invitación aceptada |
| | Declinar invitación | `DeclineRecruiterInvitation` | Invitación declinada |
| Preparar y registrar el envío | Definir expectativa de sueldo | `SetSalaryExpectation` | Expectativa de sueldo definida |
| | Asociar CV | `AttachResume` | CV asociado |
| | Registrar envío | `RegisterSubmission` | Postulación enviada |
| | Registrar confirmación | `RegisterAcknowledgement` | Postulación confirmada por el portal |
| Esperar y hacer seguimiento | Registrar seguimiento | `RegisterFollowUp` | Seguimiento enviado |
| | Marcar sin respuesta | `MarkAsUnanswered` | Postulación marcada sin respuesta |
| | Cerrar postulación | `CloseApplication` | Postulación cerrada por la persona |
| Proceso de selección | Registrar contacto del reclutador | `RegisterRecruiterContact` | Reclutador contactó |
| | Agregar etapa | `AddHiringStage` | Etapa del proceso agregada |
| | Agendar entrevista | `ScheduleInterview` | Entrevista agendada |
| | Reprogramar entrevista | `RescheduleInterview` | Entrevista reprogramada |
| | Registrar entrevista realizada | `RegisterInterviewHeld` | Entrevista realizada |
| | Registrar prueba técnica recibida | `RegisterAssessmentReceived` | Prueba técnica recibida |
| | Registrar prueba técnica entregada | `RegisterAssessmentSubmitted` | Prueba técnica entregada |
| | Marcar etapa superada | `MarkHiringStagePassed` | Etapa del proceso superada |
| | Registrar referencias solicitadas | `RegisterReferencesRequested` | Referencias solicitadas |
| | Registrar rechazo | `RegisterRejection` | Postulación rechazada por la empresa |
| | Registrar cancelación | `RegisterCancellation` | Proceso cancelado por la empresa |
| | Retirar postulación | `WithdrawApplication` | Postulación retirada |
| | Registrar feedback | `RegisterFeedback` | Feedback recibido |
| Negociación y cierre | Registrar carta oferta | `RegisterJobOffer` | Carta oferta recibida |
| | Registrar contrapropuesta | `RegisterCounterOffer` | Contrapropuesta enviada |
| | Aceptar carta oferta | `AcceptJobOffer` | Carta oferta aceptada |
| | Declinar carta oferta | `DeclineJobOffer` | Carta oferta declinada |
| | Registrar contrato firmado | `RegisterContractSigned` | Contrato firmado |

### Read models

| Modelo | Para qué |
|---|---|
| Tablero de postulaciones por estado | Ver de un vistazo en qué va cada postulación |
| Detalle de la postulación con su historial | Todo lo que pasó en una postulación, en orden |
| Pendientes de hoy | Seguimientos, entrevistas y pruebas que tocan hoy |
| Calendario de entrevistas | Las entrevistas agendadas |
| Postulaciones sin novedades | Las que conviene seguir |
| Cartas oferta recibidas | Comparar y decidir |

## Design level

### Aggregate

![Aggregate Postulación](../diagramas/postulaciones/aggregate-postulacion.svg)

Fuente: [`aggregate-postulacion.puml`](../diagramas/postulaciones/aggregate-postulacion.puml).

**Postulación** es el **aggregate root**: todo cambio entra por ella, y ella hace cumplir las reglas. Las etapas, entrevistas, pruebas, seguimientos, cartas oferta y adjuntos viven **dentro** de la postulación y no se modifican por fuera.

- **Este diseño es un punto de partida, no un contrato.** Se ajusta cuando el código y los tests muestren algo distinto.
- **Un solo aggregate**, porque casi todas las reglas cruzan sus partes (por ejemplo, no se agenda una entrevista en una postulación cerrada). Si con el uso alguna parte crece mucho (por ejemplo, las entrevistas), se puede separar después.
- **Las referencias a otros contextos son solo identificadores**, guardados como value objects: el **Origen** cuando es un aviso (de Avisos) y el **CV enviado** (Documentos). La invitación, en cambio, vive dentro de la postulación con lo que informa el reclutador. La postulación no copia sus datos ni sus reglas.
- **CV enviado** puede ser el CV base o uno adaptado. Su id apunta a una versión exacta: en Documentos, cada versión guardada de un CV tiene su propio id, así que si después se edita el CV, la postulación sigue mostrando lo que realmente se mandó.
- **Envío** (fecha y canal) es un value object que aparece al registrar el envío. La fecha no puede ser futura y el canal es texto libre, obligatorio. El envío se registra **una sola vez** (R2): una segunda vez se rechaza. El aviso no va ahí sino en el **Origen**, porque la postulación ya lo conoce desde *Interesado*, antes de enviarse.
- **Motivo de cierre** («Sin respuesta» o «Ya no me interesa») se guarda al cerrar la postulación, y solo existe si está *Cerrada*. Cerrar solo se puede desde *Interesado* o *Enviada* (R11); de *En proceso* en adelante, la persona se retira (*Retirar postulación*).
- **Expectativa de sueldo** es un value object: monto mensual entero, moneda (CLP o USD) y si es bruto o líquido. Se puede definir mientras la postulación no esté en un estado final, y una nueva **reemplaza** a la anterior (R1 la rechaza en un estado final).
- **Value object:** se define por sus datos y no cambia; para cambiarlo se reemplaza (la expectativa de sueldo, el feedback). **Entity:** tiene identidad propia y cambia con el tiempo (una entrevista que se reprograma).

### Estados

![Estados de una postulación](../diagramas/postulaciones/states-postulacion.svg)

Fuente: [`states-postulacion.puml`](../diagramas/postulaciones/states-postulacion.puml).

| Estado | En código | Significa |
|---|---|---|
| Interesado | `Interested` | El postulante marcó el aviso de interés; todavía no postula |
| Invitado | `Invited` | Un reclutador invitó al postulante; todavía no decide si sigue |
| Enviada | `Submitted` | El postulante registró que postuló |
| En proceso | `InProgress` | La empresa respondió: hay contacto, entrevistas o pruebas |
| Con carta oferta | `OfferReceived` | Hay una carta oferta abierta |
| Aceptada | `OfferAccepted` | El postulante aceptó la carta oferta |
| Contratada | `Hired` | Se firmó el contrato. **Final** |
| Rechazada | `Rejected` | La empresa rechazó la postulación. **Final** |
| Cancelada | `Cancelled` | La empresa canceló el proceso o retiró la carta oferta. **Final** |
| Retirada | `Withdrawn` | El postulante se retiró del proceso. **Final** |
| Declinada | `OfferDeclined` | El postulante declinó la carta oferta. **Final** |
| Cerrada | `Closed` | El postulante la cerró (sin respuesta o ya no le interesa). **Final** |

### Invariants

Lo que el aggregate nunca permite. Cada regla será al menos un test automatizado.

| # | Regla |
|---|---|
| R1 | Una postulación en un estado final no acepta más comandos, salvo **Registrar feedback** |
| R2 | El envío se registra **una sola vez** y solo desde *Interesado* |
| R3 | Entrevistas, pruebas técnicas y etapas solo se registran en *Enviada* o *En proceso*. Si se registran en *Enviada*, la postulación pasa a *En proceso* |
| R4 | Reprogramar una entrevista guarda la fecha anterior en el historial |
| R5 | Hay **a lo más una carta oferta abierta** a la vez; las contrapropuestas cuelgan de ella |
| R6 | Los nombres de las etapas son libres; una etapa se marca superada una sola vez |
| R7 | La marca **«sin respuesta»** se pone tras 3 meses sin novedades en *Enviada*, se quita con cualquier novedad y **nunca** cambia el estado |
| R8 | El **feedback** solo se registra en un estado final |
| R9 | **Una postulación por empleo:** si llega una invitación para un empleo que ya tiene postulación, se registra en ella en vez de crear otra (se verifica al crear) |
| R10 | Al pasar a un **estado final**, la etapa abierta se **cierra sola** (sin quedar superada): una postulación terminada no tiene etapas abiertas |
| R11 | **Cerrar postulación** solo se puede desde *Interesado* o *Enviada*; de *En proceso* en adelante, la persona se retira (*Retirar postulación*) |
