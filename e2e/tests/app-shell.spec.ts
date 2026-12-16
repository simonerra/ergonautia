import { expect, test } from '@playwright/test';

test('the header navigates between the existing pages', async ({ page }) => {
  // The e2e tests share one database: a unique company finds this test's row among the others.
  const company = `Acme ${crypto.randomUUID().slice(0, 8)}`;
  const header = page.getByRole('banner');

  await page.goto('/');
  await header.getByRole('button', { name: '+ Nueva' }).click();
  await header.getByRole('link', { name: 'Registrar aviso' }).click();
  await expect(page).toHaveURL('/avisos/nuevo');

  await header.getByRole('link', { name: 'Postulaciones' }).click();
  await expect(page).toHaveURL('/postulaciones');

  await header.getByRole('button', { name: '+ Nueva' }).click();
  await header.getByRole('link', { name: 'Registrar aviso' }).click();
  await page.getByLabel('Empresa').fill(company);
  await page.getByLabel('Cargo').fill('Backend Developer');
  await page.getByRole('button', { name: 'Guardar' }).click();
  await page
    .getByRole('row')
    .filter({ hasText: company })
    .getByRole('link', { name: 'Detalle' })
    .click();
  await expect(page.getByRole('heading', { name: company })).toBeVisible();

  await header.getByRole('link', { name: 'Ergonautia' }).click();
  await expect(page).toHaveURL('/');

  await header.getByRole('link', { name: 'Postulaciones' }).click();
  await header.getByRole('link', { name: 'Calendario' }).click();
  await expect(page).toHaveURL('/');
});

test('the header does not link to pages that do not exist yet', async ({ page }) => {
  await page.goto('/');
  const header = page.getByRole('banner');

  for (const name of ['Avisos', 'Documentos', 'Configuración']) {
    await expect(header.getByRole('link', { name })).toHaveCount(0);
  }
});
