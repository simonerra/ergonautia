# applications/application-creation Specification

## Purpose

Define cómo nace una postulación a partir de un aviso de interés y cómo aparece en la lista de postulaciones.

## Requirements

### Requirement: Nace una postulación por cada aviso de interés
Cuando un aviso se marca de interés, el sistema SHALL crear su postulación en estado *Interesado*, con el aviso como Origen y con la empresa y el cargo del aviso.

#### Scenario: Aviso de interés crea su postulación
- **GIVEN** no hay postulaciones
- **WHEN** se marca de interés el aviso de «Acme» para «Backend Developer»
- **THEN** existe una postulación en estado *Interesado* para «Backend Developer» en «Acme»
- **AND** su Origen es ese aviso

### Requirement: Una postulación por aviso
El sistema MUST crear como máximo una postulación por aviso (R9). Si el mismo aviso se marca de interés otra vez, no se crea otra postulación.

#### Scenario: El mismo aviso llega dos veces
- **GIVEN** ya existe la postulación nacida del aviso A
- **WHEN** el aviso A se marca de interés otra vez
- **THEN** sigue existiendo una sola postulación con Origen en el aviso A

### Requirement: La postulación nueva aparece en la lista
La lista de postulaciones SHALL mostrar la postulación recién creada, con el estado en español.

#### Scenario: Registrar un aviso y verlo en la lista
- **WHEN** la persona registra en la interfaz el aviso de «Acme» para «Backend Developer»
- **THEN** la lista de postulaciones muestra «Backend Developer · Acme» con el estado «Interesado»
