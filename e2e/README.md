# Tests end-to-end

Prueban Ergonautia como la usa una persona: abren un navegador, entran a la página y revisan lo que se ve. Pasan por todas las capas a la vez (Angular → API → PostgreSQL). Usan [Playwright](https://playwright.dev).

## Requisitos

- Docker Desktop abierto: el backend usa un PostgreSQL desechable (Testcontainers).
- Las dependencias y el navegador, una sola vez:

```bash
npm install
npx playwright install chromium
```

## Correr

```bash
npm test                                 # todos, sin ventana
npx playwright test --headed             # viendo el navegador
npx playwright test --ui                 # modo interactivo, paso a paso
npx playwright show-report               # reporte HTML de la última ejecución
```

No hace falta levantar nada antes. Playwright lo hace solo (`webServer` en `playwright.config.ts`):

1. Backend con `./mvnw spring-boot:test-run`: la API con un PostgreSQL desechable. Nunca toca tus datos.
2. Frontend con `npm start`, en `http://localhost:4200`.
3. Espera a que los dos respondan, corre los tests y apaga todo.

## Escribir un test

- Un archivo por flujo en `tests/`, con nombre `<flujo>.spec.ts`.
- Busca los elementos como los ve una persona: `getByRole`, `getByText`, `getByLabel`. Nunca por clases CSS.
- `expect(...).toBeVisible()` espera solo; no uses pausas.
- Para empezar rápido, con la app arriba: `npx playwright codegen localhost:4200` graba tus clics y escribe el código.

## Archivos

| Archivo | Qué es |
|---|---|
| `playwright.config.ts` | Navegador, URL base y servidores que se levantan |
| `tests/` | Los tests |
| `tsconfig.json` | Tipos de TypeScript para el editor |
