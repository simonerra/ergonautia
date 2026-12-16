import { expect, test } from '@playwright/test';

test('opening an application from the list shows its detail', async ({ page }) => {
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

  await row.getByRole('link', { name: 'Detalle' }).click();

  await expect(page.getByRole('heading', { name: company })).toBeVisible();
  await expect(page.getByText('Interesado')).toBeVisible();
  await expect(page.getByText('Sin registrar')).toHaveCount(2);
});
