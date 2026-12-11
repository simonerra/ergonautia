# applications/application-detail Specification

## Purpose

Mostrar los datos actuales de una postulación (empresa, puesto, estado, envío, expectativa de sueldo y motivo de cierre) en una página de solo lectura, enlazada desde la lista.

## Requirements

### Requirement: Ver el detalle de una postulación
El sistema SHALL mostrar los datos actuales de una postulación: empresa, puesto, estado, envío, expectativa de sueldo y motivo de cierre.

#### Scenario: Postulación enviada con expectativa de sueldo
- **GIVEN** la postulación a «Backend Developer» en «Acme» está en *Enviada*, enviada el 2026-12-09 por «LinkedIn», con expectativa de 2.500.000 CLP al mes
- **WHEN** se pide su detalle
- **THEN** se muestran estado *Enviada*, envío del 2026-12-09 por «LinkedIn» y expectativa de 2.500.000 CLP al mes
- **AND** no se muestra motivo de cierre

#### Scenario: Postulación cerrada
- **GIVEN** la postulación está en *Cerrada* con el motivo «Ya no me interesa»
- **WHEN** se pide su detalle
- **THEN** se muestra el motivo de cierre «Ya no me interesa»

#### Scenario: Postulación sin datos opcionales
- **GIVEN** la postulación está en *Interesado* sin envío ni expectativa de sueldo
- **WHEN** se pide su detalle
- **THEN** se muestran esos campos como «Sin registrar»

### Requirement: Postulación inexistente
El sistema MUST responder que no existe cuando se pide el detalle de un id desconocido.

#### Scenario: Id desconocido
- **WHEN** se pide el detalle de un id que no existe
- **THEN** se responde un mensaje que dice que no existe la postulación
