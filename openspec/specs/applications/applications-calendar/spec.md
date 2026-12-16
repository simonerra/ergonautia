# applications/applications-calendar Specification

## Purpose

TBD - created by archiving change view-submissions-calendar. Update Purpose after archive.

## Requirements

### Requirement: Calendario mensual como página de inicio
El sistema SHALL mostrar en la ruta de inicio un calendario del mes, con las semanas de lunes a domingo, el día de hoy destacado y el nombre del mes y del año.

#### Scenario: Abrir la aplicación
- **GIVEN** hoy es el 13 de diciembre de 2026
- **WHEN** la persona abre la aplicación
- **THEN** ve el calendario de «Diciembre 2026»
- **AND** el día 13 está destacado como hoy y seleccionado

#### Scenario: El mes empieza en su día de la semana
- **GIVEN** el 1 de diciembre de 2026 cae martes
- **WHEN** la persona ve el calendario de diciembre de 2026
- **THEN** el día 1 está en la columna «MAR»
- **AND** la celda del lunes antes del día 1 está vacía

### Requirement: Navegar entre meses
El sistema SHALL permitir ir al mes anterior, al mes siguiente y volver al mes de hoy.

#### Scenario: Ir al mes siguiente
- **GIVEN** la persona ve «Diciembre 2026»
- **WHEN** hace clic en «Mes siguiente»
- **THEN** ve «Enero 2027»
- **AND** el panel del día dice «Elige un día del calendario»

#### Scenario: Volver a hoy
- **GIVEN** la persona ve «Enero 2027» y hoy es el 13 de diciembre de 2026
- **WHEN** hace clic en «Hoy»
- **THEN** ve «Diciembre 2026» con el día 13 seleccionado

### Requirement: Los envíos aparecen el día en que se enviaron
El sistema SHALL mostrar, en cada día del calendario, el nombre de la empresa de cada postulación cuya fecha de envío es ese día, hasta tres; si hay más, SHALL mostrar «+N» con cuántos faltan. Las postulaciones sin envío no aparecen.

#### Scenario: Un envío en su día
- **GIVEN** la postulación «Backend Developer · Acme» se envió el 7 de diciembre de 2026
- **WHEN** la persona ve el calendario de diciembre de 2026
- **THEN** el día 7 muestra «Acme»

#### Scenario: Una postulación sin envío no aparece
- **GIVEN** la postulación «QA · Initech» está en *Interesado*
- **WHEN** la persona ve cualquier mes del calendario
- **THEN** ningún día muestra «Initech»

#### Scenario: Un envío de otro mes
- **GIVEN** la postulación «Backend Developer · Acme» se envió el 7 de noviembre de 2026
- **WHEN** la persona ve el calendario de diciembre de 2026
- **THEN** ningún día muestra «Acme»

#### Scenario: Dos envíos el mismo día
- **GIVEN** «Backend Developer · Acme» y «QA · Initech» se enviaron el 7 de diciembre de 2026
- **WHEN** la persona ve el calendario de diciembre de 2026
- **THEN** el día 7 muestra «Acme» e «Initech»

#### Scenario: Más de tres envíos el mismo día
- **GIVEN** cinco postulaciones de empresas distintas se enviaron el 7 de diciembre de 2026
- **WHEN** la persona ve el calendario de diciembre de 2026
- **THEN** el día 7 muestra tres empresas y «+2»
- **AND** al elegir el día 7, el panel muestra las cinco

### Requirement: Panel del día
El sistema SHALL mostrar, al elegir un día, un panel con los envíos de ese día, agrupados por empresa: cada entrada dice «Envío de la postulación», el cargo y el canal, y enlaza al detalle de la postulación.

#### Scenario: Elegir un día con envíos
- **GIVEN** «Backend Developer · Acme» se envió el 7 de diciembre de 2026 por «LinkedIn»
- **WHEN** la persona elige el día 7
- **THEN** el panel muestra el grupo «Acme» con «Envío de la postulación», «Backend Developer» y «LinkedIn»

#### Scenario: Ir al detalle desde el panel
- **GIVEN** el panel del día 7 muestra el envío de «Backend Developer · Acme»
- **WHEN** la persona hace clic en esa entrada
- **THEN** va al detalle de la postulación

#### Scenario: Elegir un día sin envíos
- **WHEN** la persona elige un día sin envíos
- **THEN** el panel dice «No hay nada para este día.»

### Requirement: Color por empresa derivado del nombre
El sistema SHALL asignar a cada empresa un color de una paleta fija de 16, calculado a partir de su nombre, sin guardarlo. La misma empresa SHALL tener siempre el mismo color, sin importar mayúsculas, tildes ni espacios sobrantes en su nombre.

#### Scenario: Mismo nombre, mismo color
- **GIVEN** dos postulaciones de «Acme»
- **WHEN** se ven en el calendario
- **THEN** sus entradas tienen el mismo color

#### Scenario: Mayúsculas y espacios no cambian el color
- **GIVEN** las empresas «Acme» y « acme »
- **WHEN** se calcula su color
- **THEN** es el mismo

#### Scenario: Cada empresa usa la paleta de 16
- **GIVEN** cualquier nombre de empresa
- **WHEN** se calcula su color
- **THEN** es uno de los 16 colores de la paleta

### Requirement: El listado de postulaciones trae el envío
El listado de postulaciones (`GET /api/applications`) SHALL incluir, en cada postulación, su envío con la fecha y el canal; si la postulación no se ha enviado, el envío es nulo.

#### Scenario: Una postulación enviada en el listado
- **GIVEN** «Backend Developer · Acme» se envió el 7 de diciembre de 2026 por «LinkedIn»
- **WHEN** se pide el listado
- **THEN** su entrada tiene `submission` con fecha `2026-12-07` y canal «LinkedIn»

#### Scenario: Una postulación sin enviar en el listado
- **GIVEN** «QA · Initech» está en *Interesado*
- **WHEN** se pide el listado
- **THEN** su entrada tiene `submission` nulo
