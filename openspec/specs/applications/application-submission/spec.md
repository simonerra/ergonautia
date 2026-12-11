# applications/application-submission Specification

## Purpose

TBD - created by archiving change register-application-submission. Update Purpose after archive.

## Requirements

### Requirement: Registrar el envío de una postulación interesada
El sistema SHALL registrar el Envío de una postulación en *Interesado*, con su fecha y su canal, y la postulación SHALL pasar a *Enviada*.

#### Scenario: Registrar el envío
- **GIVEN** la postulación a «Backend Developer» en «Acme» está en *Interesado*
- **WHEN** se registra su envío el 2026-12-09 por «LinkedIn»
- **THEN** la postulación queda en *Enviada*
- **AND** su Envío tiene fecha 2026-12-09 y canal «LinkedIn»

### Requirement: El envío se registra una sola vez y solo desde Interesado
El sistema MUST rechazar el registro de un envío si la postulación no está en *Interesado* (R2), y la postulación MUST quedar sin cambios.

#### Scenario: Registrar el envío dos veces
- **GIVEN** la postulación ya está en *Enviada*, enviada el 2026-12-09 por «LinkedIn»
- **WHEN** se registra otro envío el 2026-12-10 por «Correo»
- **THEN** se rechaza con el mensaje «La postulación ya fue enviada»
- **AND** su Envío sigue siendo el del 2026-12-09 por «LinkedIn»

### Requirement: Fecha y canal válidos
El sistema MUST rechazar un envío sin canal, sin fecha o con una fecha futura, con un mensaje en español.

#### Scenario: Envío sin canal
- **GIVEN** una postulación en *Interesado*
- **WHEN** se registra su envío con el canal vacío
- **THEN** se rechaza con el mensaje «El canal es obligatorio»
- **AND** la postulación sigue en *Interesado*

#### Scenario: Envío con fecha futura
- **GIVEN** hoy es 2026-12-09 y una postulación en *Interesado*
- **WHEN** se registra su envío el 2026-12-10
- **THEN** se rechaza con el mensaje «La fecha de envío no puede ser futura»

#### Scenario: Envío con fecha pasada
- **GIVEN** hoy es 2026-12-09 y una postulación en *Interesado*
- **WHEN** se registra su envío el 2026-12-01 por «Get on Board»
- **THEN** la postulación queda en *Enviada* con fecha 2026-12-01

### Requirement: Postulación inexistente
El sistema MUST responder que no existe cuando se registra el envío de una postulación que no existe.

#### Scenario: Id desconocido
- **WHEN** se registra el envío de una postulación con un id que no existe
- **THEN** la API responde `404`

### Requirement: Registrar el envío desde la interfaz
La lista de postulaciones SHALL ofrecer «Registrar envío» solo en las postulaciones en *Interesado*, y al guardar SHALL mostrar la postulación como «Enviada».

#### Scenario: Registrar el envío y verlo en la lista
- **GIVEN** la lista muestra «Backend Developer · Acme» con el estado «Interesado»
- **WHEN** la persona elige «Registrar envío», deja la fecha de hoy, escribe el canal «LinkedIn» y guarda
- **THEN** la lista muestra «Backend Developer · Acme» con el estado «Enviada»
- **AND** esa fila ya no ofrece «Registrar envío»
