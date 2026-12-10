# Retrospectiva de la iteración 03

- **Fecha:** AAAA-MM-DD
- **Stories trabajadas:** #20 Registrar la expectativa de sueldo

> Borrador: las notas se anotan durante la iteración y se ordenan en las secciones de abajo durante la retro. La iteración 2 no tuvo retro porque fue muy corta; sus temas quedan aquí.

## Notas para la retro

- **Tipos primitivos en las capas de afuera:** al ir de afuera hacia adentro, el controller y el caso de uso deberían usar primitivos hasta que el domain pida los tipos. Se crearon los enums `Currency` y `SalaryBasis` antes de tiempo, en la tarea 2.1.
- **Duración de la iteración:** las iterations duran un día. La #20 se pasó de la iteración 2 a la 3 y la 2 quedó sin retro. ¿Un día calza con el tamaño de una story (backend, frontend y e2e)?
- **Commits por grupo de tasks:** cuando varias tareas tocan los mismos archivos (mover clases, imports), es difícil separar los commits; una parte quedó mezclada en un solo commit.
- **Orden estándar de `tasks.md`:** gestión previa → test de aceptación del backend (rojo) → migración (solo esquema) → backend de afuera hacia adentro (web, caso de uso, domain y, al final, el adapter de persistencia, donde el test de aceptación pasa a verde) → documentación del backend (OpenAPI, Postman, glosario, diagrama) → frontend → e2e → gestión final (verify, PR, merge, archive). En la #20 la base de datos quedó después del domain; evaluar si la migración va antes.
- **e2e al final:** en las stories con frontend, el e2e va al final, porque depende de selectores y textos que aún no existen. Alternativa: escribirlo al principio como pendiente (`skip`/`fixme`).
- **Mensajes de error de `Application` en español:** *draft item* pendiente de crear en el backlog (acuerdo de la retro de la iteración 1).

## Seguimiento de la retro anterior

¿Se aplicaron los cambios acordados? ¿Sirvieron?

## ¿Qué funcionó?

-

## ¿Qué no?

-

## ¿Qué cambio?

| Cambio | Dónde queda |
|---|---|
| | Issue, *draft item* o documento que se ajusta |
