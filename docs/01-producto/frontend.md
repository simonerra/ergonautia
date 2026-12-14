# Diseño del frontend

Cómo se ve y cómo se navega Ergonautia en su estado ideal. Sale de la issue #38 y se apoya en un prototipo navegable: abre [`prototipo/index.html`](prototipo/index.html) en el navegador.

El prototipo muestra la plataforma completa, no solo lo que existe hoy. Cada pantalla nueva entra al producto como user story, con su propuesta de OpenSpec; este documento no autoriza a construir nada.

## Estilo visual

Se mantiene el estilo del mockup anterior (Ergane):

- Azul marino `#2F4B8C` como color principal; fondo `#F6F7F9`.
- Tipografías Inter (texto) y Plus Jakarta Sans (títulos).
- Tarjetas con bordes de 14 px y etiquetas en forma de píldora.
- Encabezado blanco con el logo, la navegación al centro, el engranaje de Configuración y el botón «+ Nueva».
- Todo lo que hace la IA lleva el símbolo ✦ en morado (`#6B2FA0`).

## Mapa de pantallas

| Pantalla | Para qué sirve | Lo principal |
|---|---|---|
| Calendario | Ver qué toca cada día | Mes con el nombre de la empresa en cada día, un color único por empresa y un panel lateral con las actividades del día |
| Postulaciones | Ver y mover todas las postulaciones | Vista de lista (columnas ordenables, filtros, búsqueda, acciones con íconos) y de tablero (arrastrar entre estados) |
| Detalle | Todo sobre una postulación | Empresa como título y cargo como subtítulo; estado, interés (estrellas) y compatibilidad (1 a 100); pestañas Resumen, Actividad, ✦ Análisis IA, ✦ Preparar entrevista, Notas y Documentos |
| Avisos | Decidir qué avisos postular | Pestañas Nuevos, Guardados, Con postulación y Descartados; compatibilidad por aviso; «Me interesa» crea la postulación |
| Documentos | Preparar lo que se envía | CV principal (importar PDF o crear con plantillas, revisión ATS), CV por postulación (adaptado con IA o a mano) y documentos de respaldo con vencimiento |
| Configuración | Ajustar la plataforma | Preferencias de búsqueda, Recordatorios, ✦ IA, Datos, Estadísticas y Archivadas |

«+ Nueva» abre un menú con «Registrar aviso manualmente» y «Postulación directa».

## Decisiones de la interfaz

- **Colores por empresa:** cada postulación recibe un color libre de una paleta de 16 al pasar a Postulado; Interesado y Cerrado se muestran en gris. El mismo color se usa en el calendario y en Postulaciones.
- **Interés y compatibilidad son distintos:** las estrellas (1 a 5) son tu interés; la compatibilidad (1 a 100) la calcula la IA con tu CV y tus preferencias. Un aviso registrado a mano queda «sin evaluar» hasta que la pidas o la indiques tú.
- **Antes de enviar datos a la IA se confirma**, mostrando qué se envía (regla 3 del [ADR-003](../05-decisiones/003-ia-en-el-producto.md)).
- **«Estado» y no «Etapa» en la interfaz:** *Etapa* ya significa un paso del proceso en el [glosario](../02-dominio/01-glosario.md).
- **«Actividad» y no «Seguimiento» para la línea de tiempo:** *Seguimiento* ya significa un mensaje a la empresa. Seguimiento pasa a ser un tipo de actividad, junto a Entrevista, Prueba técnica, Llamada, Oferta y Anotación (tipo abierto, con sugerencias).
- **Archivar** saca de la vista las postulaciones cerradas; se recuperan desde Configuración, Archivadas.
- **Datos locales:** la pantalla Datos asume el modo local del [ADR-002](../05-decisiones/002-stack-y-arquitectura.md) y el [ADR-004](../05-decisiones/004-postgresql-con-docker.md), con exportar, importar y borrar todo.

## Propuestas que cambian el dominio

El prototipo usa estas ideas, pero el dominio documentado no cambia en esta issue. Cada una necesita su propia story, y actualizar el glosario, el diagrama de estados y los invariantes.

- **Estados de la postulación:** Interesado → Postulado → En proceso → Cerrado, todos en masculino. «Postulado» reemplaza a «Enviada».
- **Cerrado único, con motivo abierto:** con sugerencias (Me contrataron, Me rechazaron, La empresa canceló el proceso, Me retiré, Decliné la oferta, Sin respuesta, Ya no me interesa). Reemplaza los estados finales actuales.
- **Origen como atributo, no como estado:** Sitio, Contacto, Recomendación o Invitación. «Invitado» deja de ser un estado.
- **La oferta es una actividad dentro de En proceso**, no un estado.
- **Estados del aviso:** nuevo, guardado para después, con postulación y descartado.
- **Postulación directa:** una postulación sin aviso.
- **Texto completo del aviso:** el prototipo lo guarda completo; el ADR-003 dice «enlace y resumen». Si se mantiene, hace falta un ADR que reemplace esa regla.
- **Actividad** como término nuevo del glosario.

## Preguntas abiertas

- ¿Se puede reabrir una postulación cerrada? El prototipo no lo permite y pide confirmación al cerrar.
- ¿El color de una empresa se asigna por orden de llegada o se deriva de su nombre?
- ¿Tabla propia o AG Grid (`ag-grid-angular`) para la lista? Merece un ADR cuando llegue la story.

## Pendientes para después

Candidatos a *draft items* del backlog:

1. Simplificar el modelo de estados de la postulación (las propuestas de arriba).
2. Calendario mensual con las actividades.
3. Actividad de una postulación: agregar y editar entrevistas, pruebas, llamadas, ofertas y anotaciones.
4. Cambiar de estado desde el detalle y arrastrando en el tablero.
5. Ordenar y filtrar la lista de postulaciones.
6. Editar empresa y cargo de una postulación.
7. Registrar un aviso pegando su descripción.
8. Postulación directa, sin aviso.
9. Búsqueda de avisos con compatibilidad evaluada por IA.
10. Estados del aviso: guardar para después y descartar.
11. Preparar una entrevista con IA.
12. Confirmar los datos antes de cada envío a la IA.
13. CV principal: importar PDF, revisión ATS y plantillas.
14. CV por postulación, adaptado con IA o editado a mano.
15. Documentos de respaldo con fecha de vencimiento.
16. Preferencias de búsqueda con criterios no negociables.
17. Recordatorios configurables.
18. Estadísticas de la búsqueda.
19. Archivar postulaciones cerradas.
20. Reabrir una postulación cerrada (si se decide que sí).
