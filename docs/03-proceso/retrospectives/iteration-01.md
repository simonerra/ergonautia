# Retrospectiva de la iteración 1

- **Fecha:** 2026-12-08
- **Stories trabajadas:** #16 Registrar un aviso de interés

## Seguimiento de la retro anterior

Es la primera retrospectiva.

## ¿Qué funcionó?

- La propuesta de OpenSpec aprobada antes de programar dio un orden claro: un commit por grupo de tasks, cada uno con sus tests en verde.
- Revisar el código como navigator detectó mejoras de diseño a tiempo: `fromJobPosting(jobPostingId, ...)` en vez de recibir un `Origin`, la carpeta `events/` con una *sealed interface* en vez de `Object`, y `out/messaging/` en vez de `out/events/`.
- El test del flujo completo (`RegisterJobPostingFlowIT`) y el e2e prueban que los dos módulos conversan por el domain event; al apagar el listener, el IT falla.
- Probar a mano con Postman y Swagger UI encontró un hueco de UX que la spec no tenía: los errores de la API no se veían en el formulario (task 7.4).

## ¿Qué no?

- Los nombres de commands y events no estaban en el glosario al aprobar la spec (*shortlist*), y el cambio a «de interés» llegó a mitad de la implementación, con retrabajo en código, docs y diagramas.
- La migración `V3` agregó columnas `NOT NULL` y rompió la base de desarrollo que ya tenía datos; hubo que borrarla con `docker compose down -v`.
- Los mensajes de error de `Application` quedaron en inglés (`company must not be blank`), distintos de los de `JobPosting` en español.

## ¿Qué cambio?

| Cambio | Dónde queda |
|---|---|
| **Outside-in TDD:** partir por el acceptance test que falla (el IT del flujo) y bajar *infrastructure → application → domain*, porque partir por lo que se ve da contexto para entender las capas de adentro. Se adopta desde la próxima story. | [`metodologia.md`](../metodologia.md) (TDD ping-pong) y regla `tasks` de `openspec/config.yaml` |
| Al especificar, revisar que cada command y domain event nuevo esté en el glosario antes de aprobar. | [`metodologia.md`](../metodologia.md) (Specify) y regla `design` de `openspec/config.yaml` |
| Al escribir una migración, pensar qué pasa con las filas que ya existen. | Regla `design` de `openspec/config.yaml` |
| Mensajes de error de `Application` en español. | *Draft item* en el backlog |
