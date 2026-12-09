import { expect, test } from '@playwright/test';

test('registering a job posting of interest shows it in the list as interested', async ({ page }) => {
  await page.goto('/');

  await page.getByRole('link', { name: 'Registrar aviso' }).click();
  await page.getByLabel('Empresa').fill('Acme');
  await page.getByLabel('Cargo').fill('Backend Developer');
  await page.getByLabel('Enlace').fill('https://acme.com/empleos/42');
  await page.getByRole('button', { name: 'Guardar' }).click();

  await expect(page.getByRole('heading', { name: 'Postulaciones' })).toBeVisible();
  await expect(page.getByText('Backend Developer · Acme (Interesado)')).toBeVisible();
});
