# Tasks

Cada tarea es un ciclo de TDD: **red** (el test falla), **green** (código mínimo para que pase), **refactor**. El orden es: acceptance test en rojo → base de datos primero (si la story tiene migración) → backend **outside-in** → documentación del backend → frontend → e2e. Esta story **no cambia la base de datos, el backend ni la API**: el acceptance test es el e2e y se trabaja solo en el frontend. Cada tarea se marca al terminarla, solo cuando su verificación pasó de verdad. El trabajo se detiene solo en las **pausas** (⏸) o si algo cambiaría la spec; en cada pausa se revisa lo hecho y se hace **un commit por pausa**. Etiquetas: `[aceptación]`, `[funcionalidad]`, `[validación]`, `[datos]`, `[docs]`, `[e2e]`, `[verificación]` y `[gestión]`.

## Antes de empezar

### Gestión en GitHub

- [x] [gestión] La #18 en la iteración actual y en *En curso* (WIP limit de 1) en GitHub Projects.
- [x] [gestión] Branch `18-ver-por-estado` creada desde `main`, ya actualizada.

### Documentación

- [x] [docs] Glosario: sin términos nuevos (no hay commands ni domain events; el «Tablero de postulaciones por estado» ya es un read model de `04-postulaciones.md`).

### OpenSpec

- [x] [gestión] Change aprobado (`proposal.md`, `specs/`, `design.md` y `tasks.md`) y enlazado desde la issue.

⏸ **Pausa 1: spec.** Se revisan `proposal.md`, `specs/`, `design.md` y `tasks.md`, se corrigen y se **aprueban**. Sin aprobación no hay código. Commit: `docs: propose the view applications by status change`.

## 1. Test de afuera (loop de afuera)

- [ ] 1.1 [aceptación] Red: e2e `e2e/tests/view-applications-by-status.spec.ts` «ver la postulación en el grupo de su estado»: registra un aviso con un nombre de empresa único y lo ve dentro del grupo «Interesado»; registra su envío y lo ve dentro del grupo «Enviada», ya no en «Interesado». Queda en rojo hasta la 2.2.

## Base de datos, backend y API

No aplican: esta story no tiene migración ni cambia el backend o la API. (⏸ La pausa 2, la del backend y la API, no aplica.)

## 2. Frontend

- [ ] 2.1 [funcionalidad] Red/green: `applicationStatusOrder` (en `application-status-labels.ts`) y `groupByStatus()` (en `applications-by-status.ts`) agrupan en el orden del ciclo de vida, solo los estados con postulaciones, respetan el orden de la API dentro de cada grupo y ponen al final un estado desconocido; verifica `applications-by-status.spec.ts`.
- [ ] 2.2 [funcionalidad] Red/green: `ApplicationsPage` muestra una sección por grupo con el título «estado (cantidad)», cada fila igual que antes, y «Aún no hay postulaciones.» sin grupos cuando no hay ninguna; verifica `applications-page.spec.ts` (los tests que ya existen siguen pasando) y el e2e de la 1.1 pasa a verde.

⏸ **Pausa 3: frontend.** Corren los tests del frontend y el e2e. Se prueba la página en el navegador (`npm start` y la API arriba): los grupos, el orden y que los enlaces sigan funcionando. Se revisa el diff y se hace el commit: `feat: group the applications by status in the list`.

## 3. Verificación

- [ ] 3.1 [verificación] Verificación final: `./mvnw verify`, los tests del frontend y todos los e2e pasan (con los puertos 8080 y 4200 libres).

## Al terminar

Antes de archivar (son casillas, porque ocurren mientras `tasks.md` aún está vivo):

- [ ] [verificación] `/openspec-verify-change` para revisar que lo implementado calza con la spec.
- [ ] [docs] Ajustar `design.md` a la estructura final del código.
- [ ] [gestión] Archivar el change: sus requirements pasan a `openspec/specs/` y el change, a `openspec/changes/archive/`.

⏸ **Pausa 4: cierre.** Se revisa el diff completo y se hace el commit: `docs: archive the view applications by status change`.

Después de archivar (sin casillas: este archivo ya queda archivado; el avance se ve en el PR y en el board):

1. Push de `18-ver-por-estado`.
2. PR a `main` con `Closes #18`; en GitHub Projects, la #18 pasa a *En revisión*.
3. Revisar el diff y hacer el merge. La issue se cierra sola y pasa a *Terminado*; si no, moverla.
