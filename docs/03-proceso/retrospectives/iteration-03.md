# Retrospectiva de la iteración 03

- **Fecha:** 2026-12-11 (la iteración fue el 2026-12-10; la retro se hizo a primera hora del día siguiente, antes del planning de la iteración 4)
- **Stories trabajadas:** #20 Registrar la expectativa de sueldo, #17 Registrar el envío de una postulación, #21 Cerrar una postulación, #18 Ver postulaciones por estado

> La iteración 2 no tuvo retro porque fue muy corta; sus temas quedan aquí.

## Notas para la retro

Anotadas durante la iteración, antes de la retro:

- **Tipos primitivos en las capas de afuera:** al ir de afuera hacia adentro, el controller y el caso de uso deberían usar primitivos hasta que el domain pida los tipos. Se crearon los enums `Currency` y `SalaryBasis` antes de tiempo, en la tarea 2.1.
- **Duración de la iteración:** las iterations duran un día. La #20 se pasó de la iteración 2 a la 3 y la 2 quedó sin retro. ¿Un día calza con el tamaño de una story (backend, frontend y e2e)?
- **Commits por grupo de tasks:** cuando varias tareas tocan los mismos archivos (mover clases, imports), es difícil separar los commits; una parte quedó mezclada en un solo commit.
- **Orden estándar de `tasks.md`:** gestión previa → test de aceptación del backend (rojo) → migración (solo esquema) → backend de afuera hacia adentro (web, caso de uso, domain y, al final, el adapter de persistencia, donde el test de aceptación pasa a verde) → documentación del backend (OpenAPI, Postman, glosario, diagrama) → frontend → e2e → gestión final (verify, PR, merge, archive). En la #20 la base de datos quedó después del domain; evaluar si la migración va antes.
- **e2e al final:** en las stories con frontend, el e2e va al final, porque depende de selectores y textos que aún no existen. Alternativa: escribirlo al principio como pendiente (`skip`/`fixme`).
- **Mensajes de error de `Application` en español:** *draft item* pendiente de crear en el backlog (acuerdo de la retro de la iteración 1).

## Seguimiento de la retro anterior

De la retro de la [iteración 1](iteration-01.md):

- **Outside-in TDD:** se aplicó en la #20, la #17 y la #21.
- **Glosario antes de aprobar:** se aplicó; en la #21 entraron «Motivo de cierre» y «Cerrar postulación».
- **Filas que ya existen al migrar:** se aplicó en la migración V6 de la #21 y se verificó a mano.
- **Mensajes de error de `Application` en español:** el *draft item* no se había creado; se crea en esta retro.

## ¿Qué funcionó?

- **Cuatro pausas y un commit por pausa** (#21 y #18): la IA es driver todo el tiempo y el trabajo se detiene en pausas fijas (spec, backend y API, frontend y cierre) para revisar y hacer el commit. La #18 salió completa en poco tiempo, con revisión en cada pausa.
- **Revisar en Swagger, Postman y el navegador mientras avanza la implementación:** permitió seguir el avance y validar el comportamiento sin escribir todo el código.
- **Los tests atraparon problemas reales:** el e2e frágil porque Playwright llenaba el formulario antes de que Angular lo enlazara, el mapeo de la entidad (test del adapter con base real) y los nombres de empresa repetidos entre e2e en paralelo.
- **Acceptance test primero:** en la #18, el e2e escrito al principio falló por la razón correcta y guió el frontend.

## ¿Qué no?

- **Avanzar sin esperar el commit:** en la #21 se escribió código antes del commit de la spec y se mezclaron dos pausas.
- **La base de datos primero quedó en `tasks.md`, pero no en el código** (#20 y #21): la migración se escribió después del domain.
- **Tipos antes de tiempo** al ir outside-in (#20).
- **Iteración de un día vs tamaño de story:** la #20 se pasó a la iteración siguiente y la iteración 2 quedó sin retro.
- **Escribir en la carpeta antes de estar en la rama nueva.**
- **Herramientas:** el CLI de `openspec` no está disponible en la sesión de la IA (verify y archive se hacen a mano); PlantUML en Git Bash necesita `MSYS_NO_PATHCONV=1` y `$(pwd -W)`.

## ¿Qué cambio?

| Cambio | Dónde queda |
|---|---|
| La forma de trabajo con pausas (IA driver, cuatro pausas fijas, un commit por pausa, no se avanza sin el commit de la pausa anterior). | [`metodologia.md`](../metodologia.md) (Ciclo de cada user story y Pair programming con la IA) |
| Plantilla de `tasks.md`: acceptance test en rojo → base de datos primero (si hay migración) → backend outside-in → documentación del backend → frontend → e2e → «Al terminar»; «Antes de empezar» en tres bloques (Gestión en GitHub, Documentación, OpenSpec). | [`metodologia.md`](../metodologia.md) y regla `tasks` de `openspec/config.yaml` |
| Las iterations siguen durando un día; lo que no se termina pasa a la siguiente y la retro se hace igual, aunque la iteración haya sido corta. Si no se alcanza al final del día, es lo primero del día siguiente, antes del planning. | [`metodologia.md`](../metodologia.md) (Iterations) |
| Mensajes de error de `Application` en español. | *Draft item* en el backlog |
| Decidir dónde mostrar el motivo de cierre (lista, detalle u otra story). | *Draft item* en el backlog |
| Estilo del frontend. | *Draft item* en el backlog |
| Reorganizar las carpetas del frontend. | *Draft item* en el backlog |
| Mover las anotaciones OpenAPI de `JobPostingsController` a una interfaz. | *Draft item* en el backlog |
