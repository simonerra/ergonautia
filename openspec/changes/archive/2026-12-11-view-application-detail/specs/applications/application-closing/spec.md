## MODIFIED Requirements

### Requirement: Cerrar desde la interfaz
La lista de postulaciones SHALL ofrecer «Cerrar» solo en las postulaciones en *Interesado* o *Enviada*, y al guardar SHALL mostrar la postulación como «Cerrada», sin enlaces de acción y solo con el enlace «Detalle».

#### Scenario: Cerrar y verlo en la lista
- **GIVEN** la lista muestra «Backend Developer · Acme» con el estado «Interesado»
- **WHEN** la persona elige «Cerrar», elige el motivo «Ya no me interesa» y guarda
- **THEN** la lista muestra «Backend Developer · Acme» con el estado «Cerrada»
- **AND** esa fila ya no ofrece «Cerrar», «Registrar envío» ni «Expectativa de sueldo»
- **AND** esa fila sigue ofreciendo «Detalle»
