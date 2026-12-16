## ADDED Requirements

### Requirement: Encabezado común
El sistema SHALL mostrar en todas las páginas el mismo encabezado, con el logo «Ergonautia», la navegación y el botón «+ Nueva», y debajo de él la página de la ruta actual. El logo SHALL llevar a la página de inicio, el calendario.

#### Scenario: El encabezado está en todas las páginas
- **GIVEN** la persona está en cualquier página de la aplicación
- **WHEN** la página termina de cargar
- **THEN** se ve el encabezado con el logo «Ergonautia», los enlaces «Calendario» y «Postulaciones» y el botón «+ Nueva»
- **AND** debajo se ve el contenido de la página

#### Scenario: El logo lleva al calendario
- **GIVEN** la persona está en el detalle de una postulación
- **WHEN** hace clic en el logo «Ergonautia»
- **THEN** va al calendario

## MODIFIED Requirements

### Requirement: Navegación solo a pantallas que existen
El sistema SHALL mostrar en el encabezado únicamente enlaces a pantallas que existen hoy.

#### Scenario: Enlace a Postulaciones
- **GIVEN** la persona está en el formulario de registrar un aviso
- **WHEN** hace clic en «Postulaciones» del encabezado
- **THEN** va a la lista de postulaciones

#### Scenario: Enlace a Calendario
- **GIVEN** la persona está en la lista de postulaciones
- **WHEN** hace clic en «Calendario» del encabezado
- **THEN** va al calendario

#### Scenario: Sin enlaces a pantallas inexistentes
- **WHEN** se ve el encabezado
- **THEN** no hay enlaces a Avisos, Documentos ni Configuración

## REMOVED Requirements

### Requirement: Layout común
**Reason**: El logo deja de llevar a la lista: ahora lleva al calendario, que pasa a ser la página de inicio. Como el scenario «El logo lleva a la lista» desaparece, el requirement se reemplaza en vez de modificarse.
**Migration**: Lo reemplaza «Encabezado común», con el mismo layout y el logo hacia el calendario.
