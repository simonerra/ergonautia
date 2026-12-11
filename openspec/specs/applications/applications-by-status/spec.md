# applications/applications-by-status Specification

## Purpose

TBD - created by archiving change view-applications-by-status. Update Purpose after archive.

## Requirements

### Requirement: Postulaciones agrupadas por estado
La lista de postulaciones SHALL agrupar las postulaciones por estado, con un título por grupo que dice el estado en español y cuántas postulaciones tiene.

#### Scenario: Ver un grupo por estado
- **GIVEN** hay dos postulaciones en *Interesado* («Backend Developer · Acme» y «QA · Initech») y una en *Enviada* («Frontend Developer · Globex»)
- **WHEN** la persona abre la lista de postulaciones
- **THEN** ve el grupo «Interesado (2)» con «Backend Developer · Acme» y «QA · Initech»
- **AND** ve el grupo «Enviada (1)» con «Frontend Developer · Globex»

### Requirement: Los grupos siguen el ciclo de vida
Los grupos SHALL aparecer en el orden del ciclo de vida de una postulación: *Interesado*, *Invitado*, *Enviada*, *En proceso*, *Con carta oferta*, *Aceptada*, y después los estados finales: *Contratada*, *Rechazada*, *Cancelada*, *Retirada*, *Declinada* y *Cerrada*.

#### Scenario: Los abiertos antes que los terminados
- **GIVEN** hay postulaciones en *Cerrada*, en *Enviada* y en *Interesado*
- **WHEN** la persona abre la lista de postulaciones
- **THEN** los grupos aparecen en este orden: «Interesado», «Enviada», «Cerrada»

### Requirement: Solo los estados con postulaciones
La lista SHALL mostrar solo los grupos de los estados que tienen al menos una postulación.

#### Scenario: Sin grupos vacíos
- **GIVEN** todas las postulaciones están en *Interesado*
- **WHEN** la persona abre la lista de postulaciones
- **THEN** ve solo el grupo «Interesado»
- **AND** no ve grupos de otros estados

#### Scenario: Sin postulaciones
- **GIVEN** no hay postulaciones
- **WHEN** la persona abre la lista de postulaciones
- **THEN** ve «Aún no hay postulaciones.» y ningún grupo

### Requirement: Cada fila se ve igual que antes
Dentro de un grupo, las postulaciones SHALL mantener el orden de la API (la más nueva primero), y cada fila SHALL mostrar lo mismo que antes: cargo, empresa, estado, expectativa de sueldo y enlaces.

#### Scenario: Una postulación cambia de grupo al cambiar de estado
- **GIVEN** la lista muestra «Backend Developer · Acme» en el grupo «Interesado»
- **WHEN** la persona registra su envío
- **THEN** la lista muestra «Backend Developer · Acme» en el grupo «Enviada», con el estado «Enviada»
