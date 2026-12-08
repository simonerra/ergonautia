# Glosario

Cada término tiene **una sola traducción fija** para el código ([ADR-001](../05-decisiones/001-idioma.md)).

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
| **Origen** | `Origin` | De dónde nace una postulación: un aviso o una invitación |
| **Envío** | `Submission` | Cuándo y por qué canal se envió una postulación |
| **Invitación** | `RecruiterInvitation` | Un reclutador contacta a la persona para sumarla a un proceso, sin que ella haya postulado |
| **CV adaptado** | `TailoredResume` | El CV ajustado para una postulación, a partir del CV base |
| **CV enviado** | `SubmittedResume` | El CV que se envió en una postulación: el CV base o uno adaptado, en la versión exacta que se envió |
| **Carta de presentación** | `CoverLetter` | Texto que acompaña una postulación |
| **Respuesta tipo** | `AnswerTemplate` | Respuesta reutilizable a preguntas frecuentes de postulación (por ejemplo, «¿por qué quieres trabajar aquí?») |
| **Adjunto** | `Attachment` | Un archivo o nota que pertenece a una postulación: la prueba técnica entregada, pantallazos de conversaciones, las respuestas enviadas en el formulario |
| **Expectativa de sueldo** | `SalaryExpectation` | El sueldo que la persona pide en una postulación |
| **Seguimiento** | `FollowUp` | Un mensaje de la persona a la empresa para saber cómo va su postulación |
| **Etapa** | `HiringStage` | Un paso del proceso de selección de una empresa (entrevista con RR. HH., técnica, etc.). Cada postulación tiene las suyas. No confundir con las *fases* de este documento |
| **Entrevista** | `Interview` | Una reunión del proceso de selección |
| **Prueba técnica** | `TechnicalAssessment` | Un ejercicio que la empresa pide resolver |
| **Feedback** | `Feedback` | La opinión de la empresa sobre la persona al terminar el proceso |
| **Carta oferta** | `JobOffer` | La propuesta formal de trabajo que recibe la persona al quedar seleccionada |
| **Contrapropuesta** | `CounterOffer` | La respuesta de la persona a una carta oferta, pidiendo otras condiciones |
