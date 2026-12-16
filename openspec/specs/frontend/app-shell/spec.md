# frontend/app-shell Specification

## Purpose

TBD - created by archiving change build-frontend-foundation. Update Purpose after archive.

## Requirements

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

### Requirement: Menú «+ Nueva»
El sistema SHALL ofrecer, en el botón «+ Nueva», las acciones de crear que existen hoy.

#### Scenario: Registrar un aviso desde el menú
- **GIVEN** la persona está en cualquier página
- **WHEN** abre «+ Nueva» y elige «Registrar aviso»
- **THEN** va al formulario de registrar un aviso

### Requirement: Tema visual único
El sistema SHALL tomar los colores y las tipografías de variables CSS globales, y no de valores repetidos en cada página.

#### Scenario: El color principal sale del tema
- **GIVEN** el tema define el azul marino `#2F4B8C` como color principal
- **WHEN** se ve el encabezado
- **THEN** usa el color principal del tema

### Requirement: Badge de estado
El sistema SHALL mostrar el estado de una postulación como un badge con su nombre en español.

#### Scenario: Estado en la lista y en el detalle
- **GIVEN** una postulación en *Interesado*
- **WHEN** se ve en la lista y en su detalle
- **THEN** en ambos lugares se muestra un badge con «Interesado»

### Requirement: Las páginas actuales no cambian de comportamiento
El sistema MUST conservar todo lo que hacen hoy las páginas existentes al pasar al layout y a los componentes comunes.

#### Scenario: Registrar una expectativa de sueldo sigue funcionando
- **GIVEN** una postulación en *Interesado*
- **WHEN** la persona registra su expectativa de sueldo desde su página
- **THEN** la expectativa queda registrada y se ve en la lista y en el detalle

### Requirement: Cliente HTTP común
El sistema SHALL definir en un solo lugar el prefijo `/api` que usan los servicios para hablar con la API.

#### Scenario: Los servicios usan el prefijo común
- **GIVEN** un servicio que pide la lista de postulaciones
- **WHEN** hace la petición
- **THEN** la petición va a `/api/applications`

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
