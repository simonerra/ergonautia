# Glosario

Cada término tiene **una sola traducción fija** para el código ([ADR-001](../05-decisiones/001-idioma.md)).

Los términos están agrupados por [bounded context](03-bounded-contexts.md), en el orden en que aparecen en la búsqueda de trabajo. Recordatorios e IA todavía no tienen términos propios.

## Búsqueda (`job-search`)

| Término | En código | Qué significa |
|---|---|---|
| **Buscador** | `JobSeeker` | La persona, vista desde su búsqueda: qué busca, su CV base, sus preferencias |
| **Búsqueda** | `JobSearch` | Un período en que la persona busca trabajo, con sus preferencias. Se crea sola la primera vez (la «búsqueda actual») y termina al firmar contrato |
| **Preferencias** | `SearchPreferences` | Lo que busca en esa búsqueda: cargos, modalidad, ubicación, sueldo mínimo |

## Avisos (`job-postings`)

| Término | En código | Qué significa |
|---|---|---|
| **Aviso** | `JobPosting` | La publicación de un empleo en un portal o en el sitio de una empresa |
| **Portal** | `JobBoard` | Sitio donde se publican avisos (LinkedIn, Get on Board, etc.) |
| **Compatibilidad** | `Fit` | Qué tan compatible es un aviso con la persona (alta, media, baja) y por qué |

### Acciones

| Acción | En código | Qué significa |
|---|---|---|
| **Marcar de interés** | `ofInterest`, `MarkJobPostingOfInterest`, `JobPostingMarkedOfInterest` | La persona decide que un aviso le interesa. El aviso queda *de interés* (`of interest`) y nace su postulación en estado *Interesado* (`interested`): el aviso es de interés; la persona está interesada |
| **Descartar** | `discard`, `JobPostingDiscarded` | La persona decide que un aviso no le sirve |

## Documentos (`documents`)

| Término | En código | Qué significa |
|---|---|---|
| **CV base** | `BaseResume` | El CV completo de la persona, del que salen los CV adaptados |
| **CV adaptado** | `TailoredResume` | El CV ajustado para una postulación, a partir del CV base |
| **Carta de presentación** | `CoverLetter` | Texto que acompaña una postulación |
| **Respuesta tipo** | `AnswerTemplate` | Respuesta reutilizable a preguntas frecuentes de postulación (por ejemplo, «¿por qué quieres trabajar aquí?») |

## Postulaciones (`applications`)

### La postulación

| Término | En código | Qué significa |
|---|---|---|
| **Postulante** | `Applicant` | La misma persona que el buscador, vista desde una postulación concreta |
| **Postulación** | `Application` | La candidatura de la persona a un empleo, desde que nace hasta que se cierra. Nace de un aviso o de una invitación |
| **Origen** | `Origin` | De dónde nace una postulación: un aviso (del contexto Avisos) o una invitación (que vive dentro de la postulación) |
| **Invitación** | `RecruiterInvitation` | Un reclutador contacta a la persona para sumarla a un proceso, sin que ella haya postulado. Crea una postulación en estado *Invitado* |
| **Envío** | `Submission` | Cuándo y por qué canal se envió una postulación |
| **Canal** | `channel` | Por dónde se envió una postulación: el portal, el sitio de la empresa, un correo al reclutador, etc. Es parte del envío |
| **CV enviado** | `SubmittedResume` | El CV que se envió en una postulación: el CV base o uno adaptado, en la versión exacta que se envió |
| **Expectativa de sueldo** | `SalaryExpectation` | El sueldo mensual que la persona pide en una postulación: monto, moneda y si es bruto o líquido |
| **Moneda** | `Currency` | En qué moneda está un monto de sueldo: por ahora CLP (peso chileno) o USD (dólar) |
| **Bruto / líquido** | `SalaryBasis` (`GROSS` / `NET`) | Si el monto de una expectativa de sueldo es antes (bruto) o después (líquido) de descuentos legales |
| **Adjunto** | `Attachment` | Un archivo o nota que pertenece a una postulación: la prueba técnica entregada, pantallazos de conversaciones, las respuestas enviadas en el formulario |
| **Motivo de cierre** | `ClosingReason` (`NO_RESPONSE` / `NOT_INTERESTED`) | Por qué la persona cerró una postulación: «Sin respuesta» o «Ya no me interesa» |

### Acciones

| Acción | En código | Qué significa |
|---|---|---|
| **Definir expectativa de sueldo** | `setSalaryExpectation`, `SetSalaryExpectation`, `SalaryExpectationSet` | La persona define o cambia lo que pide de sueldo en una postulación. La nueva reemplaza a la anterior |
| **Registrar envío** | `submit`, `RegisterSubmission`, `ApplicationSubmitted` | La persona registra que envió una postulación, con su fecha y canal. La postulación pasa de *Interesado* a *Enviada* (`submitted`) |
| **Cerrar postulación** | `close`, `CloseApplication`, `ApplicationClosed` | La persona cierra una postulación que ya no le interesa o que no tuvo respuesta, con su motivo de cierre. Solo desde *Interesado* o *Enviada*; la postulación pasa a *Cerrada* (`closed`), un estado final |

### Proceso de selección

| Término | En código | Qué significa |
|---|---|---|
| **Etapa** | `HiringStage` | Un paso del proceso de selección de una empresa (entrevista con RR. HH., técnica, etc.). Cada postulación tiene las suyas. No confundir con las *fases* del [big picture](02-big-picture.md) |
| **Entrevista** | `Interview` | Una reunión del proceso de selección |
| **Prueba técnica** | `TechnicalAssessment` | Un ejercicio que la empresa pide resolver |
| **Seguimiento** | `FollowUp` | Un mensaje de la persona a la empresa para saber cómo va su postulación |
| **Feedback** | `Feedback` | La opinión de la empresa sobre la persona al terminar el proceso |

### Negociación

| Término | En código | Qué significa |
|---|---|---|
| **Carta oferta** | `JobOffer` | La propuesta formal de trabajo que recibe la persona al quedar seleccionada |
| **Contrapropuesta** | `CounterOffer` | La respuesta de la persona a una carta oferta, pidiendo otras condiciones |
