# Postulaciones (contexto principal)

## Nivel de proceso

![Nivel de proceso de Postulaciones](../diagramas/event-storming/proceso-postulaciones.excalidraw.svg)

Se lee: 🟩 lo que el postulante mira → 🟨 quién actúa → 🟦 comando → 🟧 evento → 🟪 política.

**Casi todos los comandos son «Registrar…»:** Ergonautia no actúa en el mundo (no envía postulaciones ni contacta a nadie). Registra hechos que ocurren afuera y ayuda a no perderlos.

### Comandos

| Flujo | Comando | En código | Produce |
|---|---|---|---|
| Nace la postulación | Crear postulación | `CreateApplication` | Postulación creada (interesado) |
| | Crear postulación desde invitación | `CreateApplicationFromInvitation` | Postulación creada (en proceso) |
| Preparar y registrar el envío | Definir expectativa de sueldo | `SetSalaryExpectation` | Expectativa de sueldo definida |
| | Asociar CV adaptado | `AttachTailoredResume` | CV asociado |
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

### Modelos de lectura

| Modelo | Para qué |
|---|---|
| Tablero de postulaciones por estado | Ver de un vistazo en qué va cada postulación |
| Detalle de la postulación con su historial | Todo lo que pasó en una postulación, en orden |
| Pendientes de hoy | Seguimientos, entrevistas y pruebas que tocan hoy |
| Calendario de entrevistas | Las entrevistas agendadas |
| Postulaciones sin novedades | Las que conviene seguir |
| Cartas oferta recibidas | Comparar y decidir |
