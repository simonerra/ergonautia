# job-postings/job-postings Specification

## Purpose

Permite que la persona registre los avisos de empleo que le interesan y conserve su información, aunque el portal los borre.

## Requirements

### Requirement: Registrar un aviso de interés
El sistema SHALL permitir registrar un aviso de interés con empresa, cargo, enlace y texto. Empresa y cargo son obligatorios; enlace y texto son opcionales. Al registrarlo, el aviso queda marcado de interés y el sistema MUST responder con su identificador.

#### Scenario: Aviso con todos sus datos
- **WHEN** la persona registra un aviso con empresa «Acme», cargo «Backend Developer», enlace «https://acme.com/empleos/42» y un texto
- **THEN** el sistema guarda el aviso con esos cuatro datos
- **AND** responde con el identificador del aviso

#### Scenario: Aviso sin enlace ni texto
- **WHEN** la persona registra un aviso solo con empresa «Acme» y cargo «Backend Developer»
- **THEN** el sistema guarda el aviso

#### Scenario: Espacios sobrantes
- **WHEN** la persona registra un aviso con empresa «  Acme  »
- **THEN** el sistema guarda la empresa como «Acme»

### Requirement: Datos obligatorios del aviso
El sistema MUST rechazar un aviso sin empresa o sin cargo, y no guardar nada.

#### Scenario: Falta la empresa
- **WHEN** la persona registra un aviso con la empresa vacía o solo con espacios
- **THEN** el sistema rechaza el registro e indica que falta la empresa
- **AND** no se guarda ningún aviso

#### Scenario: Falta el cargo
- **WHEN** la persona registra un aviso sin cargo
- **THEN** el sistema rechaza el registro e indica que falta el cargo

### Requirement: Enlace válido
Si el aviso trae enlace, el sistema MUST aceptar solo direcciones web que empiecen con `http://` o `https://`.

#### Scenario: Enlace inválido
- **WHEN** la persona registra un aviso con el enlace «acme empleos»
- **THEN** el sistema rechaza el registro e indica que el enlace no es válido

### Requirement: Avisar que hay un aviso de interés
Al registrar un aviso de interés, el sistema SHALL avisar a los demás contextos con el domain event «Aviso marcado de interés», que lleva el identificador del aviso, la empresa y el cargo.

#### Scenario: Se publica el domain event
- **WHEN** la persona registra un aviso de interés
- **THEN** se publica «Aviso marcado de interés» con el identificador, la empresa y el cargo del aviso
