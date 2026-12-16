import { expect, test } from '@playwright/test';

test('defining the salary expectation of an application shows it in the list', async ({ page }) => {
  // The e2e tests share one database: a unique company finds this test's row among the others.
  const company = `Acme ${crypto.randomUUID().slice(0, 8)}`;
  await page.goto('/postulaciones');
  await page.getByRole('button', { name: '+ Nueva' }).click();
  await page.getByRole('link', { name: 'Registrar aviso' }).click();
  await page.getByLabel('Empresa').fill(company);
  await page.getByLabel('Cargo').fill('Backend Developer');
  await page.getByRole('button', { name: 'Guardar' }).click();
  const row = page.getByRole('row').filter({ hasText: company });
  await expect(row).toContainText('Interesado');

  await row.getByRole('link', { name: 'Expectativa de sueldo' }).click();
  // The button is disabled only once Angular has bound the form: filling earlier would be overwritten.
  await expect(page.getByRole('button', { name: 'Guardar' })).toBeDisabled();
  await page.getByLabel('Monto mensual').fill('2500000');
  await page.getByLabel('Moneda').selectOption('CLP');
  await page.getByLabel('Bruto o líquido').selectOption('NET');
  await page.getByRole('button', { name: 'Guardar' }).click();

  await expect(page.getByRole('heading', { name: 'Postulaciones' })).toBeVisible();
  await expect(row).toContainText('Pide $2.500.000 CLP líquido');
});
