# applications/application-closing Specification

## Purpose

TBD - created by archiving change close-application. Update Purpose after archive.

## Requirements

### Requirement: Cerrar una postulación abierta
El sistema SHALL cerrar una postulación en *Interesado* o *Enviada* con un Motivo de cierre («Sin respuesta» o «Ya no me interesa»), y la postulación SHALL pasar a *Cerrada*.

#### Scenario: Cerrar una postulación interesada
- **GIVEN** la postulación a «Backend Developer» en «Acme» está en *Interesado*
- **WHEN** se cierra con el motivo «Ya no me interesa»
- **THEN** la postulación queda en *Cerrada*
- **AND** su Motivo de cierre es «Ya no me interesa»

#### Scenario: Cerrar una postulación enviada
- **GIVEN** la postulación está en *Enviada*, enviada el 2026-12-09 por «LinkedIn»
- **WHEN** se cierra con el motivo «Sin respuesta»
- **THEN** la postulación queda en *Cerrada* con el motivo «Sin respuesta»
- **AND** su Envío sigue siendo el del 2026-12-09 por «LinkedIn»

### Requirement: Una postulación terminada no se cierra
El sistema MUST rechazar el cierre de una postulación en un estado final (R1), y la postulación MUST quedar sin cambios.

#### Scenario: Cerrar dos veces
- **GIVEN** la postulación ya está en *Cerrada* con el motivo «Sin respuesta»
- **WHEN** se cierra con el motivo «Ya no me interesa»
- **THEN** se rechaza con el mensaje «La postulación está terminada»
- **AND** su Motivo de cierre sigue siendo «Sin respuesta»

#### Scenario: Cerrar una postulación rechazada
- **GIVEN** la postulación está en *Rechazada*
- **WHEN** se cierra con el motivo «Sin respuesta»
- **THEN** se rechaza con el mensaje «La postulación está terminada»

### Requirement: Solo se cierra desde Interesado o Enviada
El sistema MUST rechazar el cierre de una postulación abierta que no está en *Interesado* ni en *Enviada* (R11), y la postulación MUST quedar sin cambios.

#### Scenario: Cerrar una postulación en proceso
- **GIVEN** la postulación está en *En proceso*
- **WHEN** se cierra con el motivo «Ya no me interesa»
- **THEN** se rechaza con el mensaje «Solo se puede cerrar una postulación interesada o enviada»
- **AND** la postulación sigue en *En proceso*

### Requirement: Motivo obligatorio
El sistema MUST rechazar un cierre sin motivo, con un mensaje en español.

#### Scenario: Cierre sin motivo
- **GIVEN** una postulación en *Interesado*
- **WHEN** se cierra sin motivo
- **THEN** se rechaza con el mensaje «Indica el motivo de cierre»
- **AND** la postulación sigue en *Interesado*

### Requirement: Postulación inexistente
El sistema MUST responder que no existe cuando se cierra una postulación que no existe.

#### Scenario: Id desconocido
- **WHEN** se cierra una postulación con un id que no existe
- **THEN** la API responde `404`

### Requirement: Cerrar desde la interfaz
La lista de postulaciones SHALL ofrecer «Cerrar» solo en las postulaciones en *Interesado* o *Enviada*, y al guardar SHALL mostrar la postulación como «Cerrada», sin enlaces de acción y solo con el enlace «Detalle».

#### Scenario: Cerrar y verlo en la lista
- **GIVEN** la lista muestra «Backend Developer · Acme» con el estado «Interesado»
- **WHEN** la persona elige «Cerrar», elige el motivo «Ya no me interesa» y guarda
- **THEN** la lista muestra «Backend Developer · Acme» con el estado «Cerrada»
- **AND** esa fila ya no ofrece «Cerrar», «Registrar envío» ni «Expectativa de sueldo»
- **AND** esa fila sigue ofreciendo «Detalle»
