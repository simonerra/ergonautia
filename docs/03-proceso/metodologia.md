# Metodología

Cómo trabajamos en Ergonautia. El objetivo es doble: construir el producto y **aprender el proceso**. Los conceptos de cada práctica se nombran en inglés, como en su teoría ([ADR-001](../05-decisiones/001-idioma.md)).

## Qué queremos aprender

| Práctica | Dónde se aplica |
|---|---|
| **Extreme Programming (XP)** | Iterations cortas, user stories pequeñas, TDD, pair programming, simple design |
| **Spec-Driven Development (SDD) con IA** | Cada user story se especifica con OpenSpec antes de programar, y la IA trabaja a partir de esa spec |
| **Domain-Driven Design (DDD)** | Ubiquitous language, bounded contexts y aggregates ([`02-dominio/`](../02-dominio/README.md)) |
| **Event Storming** | Descubrir el dominio con eventos ([big picture](../02-dominio/02-big-picture.md)) |
| **PlantUML** | Diagramas como código ([`diagramas/`](../diagramas/)) |
| **GitHub Issues y Projects** | Backlog, iterations y board |

## Iterations

- **Duran 1 día.** La *Iteration 0* es la preparación: visión, dominio, metodología, arquitectura, backlog y walking skeleton.
- **Planning, al empezar:** se eligen del backlog las issues del día y se les asigna la iteration actual. Aparecen solas en el board, en *Por hacer*.
- **Retrospective, al terminar:** tres preguntas: *¿qué funcionó?, ¿qué no?, ¿qué cambio?* Si sale un cambio concreto, se crea una issue o se ajusta este documento. Se hace aunque la iteration haya sido corta; si no se alcanza al final del día, es lo primero del día siguiente, antes del planning.
  Cada retro queda en [`retrospectives/iteration-NN.md`](retrospectives/), a partir de la [plantilla](retrospectives/template.md).
- **Lo que no se terminó** pasa a la iteration siguiente.

## Niveles de trabajo

```
Epic                  Issue con la etiqueta «epic»
 └─ User story        Sub-issue del epic
     └─ Change        Propuesta de OpenSpec: scenarios, design y tasks
```

- **User story:** *Como* postulante, *quiero* [acción], *para* [beneficio]. Pequeña, valiosa por sí sola y verificable (INVEST). En la issue va **solo** la frase de la story y el enlace a su change de OpenSpec.
- **Acceptance criteria:** scenarios dentro de la propuesta de OpenSpec, en formato *Given* [contexto], *When* [acción], *Then* [resultado].
- **Technical task:** issue sin story ni OpenSpec (configuración, documentación); también cuelga de un epic si corresponde.
- **Idea suelta:** *draft item* en el backlog del board. Cuando madura, se convierte en issue.

## Board

GitHub Projects «Ergonautia». Columnas (campo *Status*): **Por hacer → En curso → En revisión → Terminado**.

Una issue está en el **backlog** cuando no tiene iteration, y está **planificada** cuando tiene una.

| Vista | Filtro | Para qué |
|---|---|---|
| Iteración actual | `iteration:@current` | El board del día |
| Backlog | `no:iteration is:open` | Lo pendiente, ordenado por prioridad |
| Todas | Sin filtro, agrupada por iteration | Historial completo |
| Roadmap | Sin filtro | Lo hecho y lo que viene en el tiempo |

- **WIP limit de 1:** una sola issue *En curso* a la vez.
- Las issues cerradas pasan solas a *Terminado*; no se archivan.

## Ciclo de cada user story

Todo lo que lleva código se especifica con **OpenSpec** (SDD): la spec vive en un solo lugar, el repositorio, y lo que no está ahí no se construye.

1. **Specify.** Se crea el change en `openspec/changes/<change>/`: `proposal.md` (por qué y qué), `specs/` (requirements con sus scenarios), `design.md` (qué cambia en el dominio y en la arquitectura) y `tasks.md` (los pasos). La IA escribe el borrador; la persona lo corrige y lo **aprueba**. Si aparece un término nuevo del dominio, entra primero al [glosario](../02-dominio/01-glosario.md); antes de aprobar se revisa que cada command y domain event nuevo esté ahí.
2. **Acceptance test.** Un scenario se convierte en un test que falla.
3. **TDD.** *Red → green → refactor*: primero el test que falla y después el código mínimo para que pase. Se trabaja **outside-in** (*double loop TDD*): el acceptance test del paso 2 es el loop de afuera, y se baja capa por capa, *infrastructure → application → domain*, con tests unitarios hasta que pasa. Partir por lo que se ve da contexto para entender las capas de adentro. Nunca se escribe código de producción sin un test que falle. Las tasks se marcan en `tasks.md` a medida que se completan, siguiendo la [plantilla de `tasks.md`](#plantilla-de-tasksmd).
4. **Archive.** El change se archiva: sus requirements pasan a `openspec/specs/`, la spec viva de lo que hace el sistema.
5. **Review.** Pull request con su diff revisado.
6. **Integrate.** Merge cuando se cumple la Definition of Done.

### Pair programming con la IA

| Rol | Qué hace |
|---|---|
| **Driver** | Escribe el test o el código |
| **Navigator** | Revisa, piensa en el diseño y en lo que viene, detecta errores |

| Paso | Driver | Navigator |
|---|---|---|
| Specify | IA: escribe el borrador | Persona: corrige y aprueba |
| Acceptance test y TDD | IA, todo el tiempo | Persona: revisa en cada pausa |
| Review e integrate | Persona: revisa el PR y hace merge | IA: review extra si se le pide |

Las decisiones, los commits y los merges son siempre de la persona.

#### Trabajo con pausas

La IA avanza por las tasks sin detenerse y se detiene solo en cuatro **pausas** fijas, marcadas con ⏸ en `tasks.md`, o si algo cambiaría la spec:

| Pausa | Qué revisa la persona | Commit |
|---|---|---|
| 1. Spec | `proposal.md`, `specs/`, `design.md` y `tasks.md`; los aprueba | `docs: propose the … change` |
| 2. Backend y API | Los tests, Swagger UI y Postman | `feat: …` |
| 3. Frontend | Los tests y la página en el navegador | `feat: …` |
| 4. Cierre | Verificación final, `design.md` ajustado y change archivado | `docs: archive the … change` |

- **Un commit por pausa**, que hace la persona. La IA no avanza a la pausa siguiente hasta que la persona confirma el commit de la anterior, para que no se mezclen.
- Una pausa que no aplica (por ejemplo, la 2 en una story solo de frontend) se indica en `tasks.md` y se salta.

### Plantilla de `tasks.md`

1. **Antes de empezar**, en tres bloques: *Gestión en GitHub* (issue en la iteration y *En curso*, branch creada), *Documentación* (glosario) y *OpenSpec* (change aprobado y enlazado desde la issue). Termina en la pausa 1.
2. **Acceptance test en rojo:** el test del flujo del backend o, si la story es solo de frontend, el e2e. Si hay un e2e, se escribe al principio como pendiente (`fixme`).
3. **Base de datos primero**, si la story tiene migración: solo el esquema, pensando en las filas que ya existen.
4. **Backend outside-in:** web → caso de uso → domain → adapter de persistencia, donde el acceptance test pasa a verde.
5. **Documentación del backend:** OpenAPI, Postman, glosario y diagramas. Termina en la pausa 2.
6. **Frontend.** Termina en la pausa 3.
7. **e2e** y **verificación final.**
8. **Al terminar:** casillas solo para verify, ajustar `design.md` y archivar; termina en la pausa 4. Los pasos después de archivar (push, PR y merge) van como lista numerada, sin casillas.

## Git

- **Una branch por issue**, de vida corta: `<número>-descripcion-corta` (por ejemplo, `7-metodologia`).
- **Commits:** [Conventional Commits](https://www.conventionalcommits.org/), en inglés y en imperativo: `type: description`.

  | Type | Para |
  |---|---|
  | `feat` | Funcionalidad nueva |
  | `fix` | Corrección |
  | `test` | Tests |
  | `refactor` | Cambio de código sin cambiar comportamiento |
  | `docs` | Documentación |
  | `chore` | Mantenimiento y configuración |

- **Pull request a `main`** con `Closes #N` en la descripción. Al hacer merge, la issue se cierra y la branch se borra.
- Una corrección mínima de documentación (un typo) puede ir directo a `main`.

## Definition of Ready

Una user story puede entrar a una iteration cuando:

- [ ] La issue tiene la frase de la story y su epic.
- [ ] Es lo bastante pequeña para especificarse y terminarse en una iteration.
- [ ] Los términos del dominio que usa están en el glosario.

## Definition of Done

Una user story está terminada cuando:

- [ ] La propuesta de OpenSpec fue aprobada antes de programar.
- [ ] Cada scenario tiene al menos un test automatizado, y todos pasan.
- [ ] El change está archivado en OpenSpec.
- [ ] El código compila y el linter no reporta errores.
- [ ] La documentación afectada está al día (glosario, dominio, decisiones).
- [ ] El pull request fue revisado y tiene merge.
