# ADR-001: Idioma del dominio, del código y de la interfaz

- **Estado:** aceptada
- **Fecha:** 2026-12-07

## Contexto

El dominio lo pensamos y conversamos en español, pero el código se escribe en inglés. Además, la interfaz podría ofrecerse en varios idiomas. Si cada persona traduce los términos a su manera, el lenguaje ubicuo se pierde entre la conversación y el código.

## Decisión

| Capa | Idioma | Cómo |
|---|---|---|
| Conversación, documentación, user stories e issues | Español | Con las palabras del [glosario del dominio](../02-dominio/01-glosario.md) |
| Código (clases, métodos, variables, eventos, tablas) | Inglés | Cada término del glosario tiene **una sola traducción fija**, en la columna «En código». No se inventan sinónimos |
| Commits | Inglés | Conventional Commits |
| Conceptos de metodología y de teoría (XP, SDD, DDD, Event Storming) | Inglés | Se usan con su nombre original: *pair programming*, *user story*, *bounded context*, *aggregate*. No se traducen |
| Interfaz | Varios idiomas (i18n) | Los textos salen de archivos de traducción por clave (por ejemplo, `application.stage.submitted`), separados de los nombres del código. Español primero |

Un término nuevo entra primero al glosario, con su traducción, y después al código.

## Consecuencias

- ✅ Se puede pasar de una user story en español al código en inglés sin adivinar nombres.
- ✅ Agregar un idioma a la interfaz no toca el dominio.
- ✅ Los conceptos se reconocen igual que en libros, cursos y herramientas.
- ⚠️ Hay que mantener el glosario al día: es la fuente de verdad de los nombres.
