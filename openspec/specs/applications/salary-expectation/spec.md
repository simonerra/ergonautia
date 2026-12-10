# applications/salary-expectation Specification

## Purpose

TBD - created by archiving change set-salary-expectation. Update Purpose after archive.

## Requirements

### Requirement: Definir la expectativa de sueldo
El sistema SHALL guardar en una postulación su Expectativa de sueldo: un monto mensual entero mayor que cero, una moneda (CLP o USD) y si es bruto o líquido.

#### Scenario: Definir la expectativa en una postulación interesada
- **GIVEN** la postulación a «Backend Developer» en «Acme» está en *Interesado* y no tiene expectativa de sueldo
- **WHEN** se define su expectativa en 2.500.000 CLP líquido
- **THEN** su expectativa de sueldo es 2.500.000 CLP líquido
- **AND** sigue en *Interesado*

### Requirement: La nueva expectativa reemplaza a la anterior
El sistema SHALL reemplazar la expectativa anterior cuando se define una nueva.

#### Scenario: Cambiar la expectativa
- **GIVEN** la postulación tiene una expectativa de 2.500.000 CLP líquido
- **WHEN** se define su expectativa en 3.200.000 CLP bruto
- **THEN** su expectativa de sueldo es 3.200.000 CLP bruto

### Requirement: No se define en una postulación terminada
El sistema MUST rechazar la expectativa de sueldo de una postulación en estado final (R1), y la postulación MUST quedar sin cambios.

#### Scenario: Postulación cerrada
- **GIVEN** una postulación en *Cerrada* con una expectativa de 2.500.000 CLP líquido
- **WHEN** se define su expectativa en 3.000.000 CLP líquido
- **THEN** se rechaza con el mensaje «La postulación está terminada»
- **AND** su expectativa sigue siendo 2.500.000 CLP líquido

### Requirement: Datos válidos
El sistema MUST rechazar una expectativa sin monto, con monto cero o negativo, sin moneda o sin indicar si es bruto o líquido, con un mensaje en español.

#### Scenario: Monto cero
- **GIVEN** una postulación en *Interesado*
- **WHEN** se define su expectativa en 0 CLP líquido
- **THEN** se rechaza con el mensaje «El monto debe ser mayor que cero»

#### Scenario: Sin bruto o líquido
- **GIVEN** una postulación en *Interesado*
- **WHEN** se define su expectativa en 2.500.000 CLP sin indicar si es bruto o líquido
- **THEN** se rechaza con el mensaje «Indica si el monto es bruto o líquido»

### Requirement: Postulación inexistente
El sistema MUST responder que no existe cuando se define la expectativa de una postulación que no existe.

#### Scenario: Id desconocido
- **WHEN** se define la expectativa de una postulación con un id que no existe
- **THEN** la API responde `404`

### Requirement: Definir la expectativa desde la interfaz
La lista de postulaciones SHALL ofrecer «Expectativa de sueldo» en cada postulación que no esté en un estado final, y SHALL mostrar la expectativa cuando exista.

#### Scenario: Definir la expectativa y verla en la lista
- **GIVEN** la lista muestra «Backend Developer · Acme» con el estado «Interesado»
- **WHEN** la persona elige «Expectativa de sueldo», escribe 2500000, elige «CLP» y «Líquido» y guarda
- **THEN** la lista muestra en esa fila «Pide $2.500.000 CLP líquido»
