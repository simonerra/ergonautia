import { expect, test } from '@playwright/test';

test('closing an application shows it in the list as closed, with only the detail link', async ({ page }) => {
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

  await row.getByRole('link', { name: 'Cerrar' }).click();
  // The button is disabled only once Angular has bound the form: choosing earlier would be overwritten.
  await expect(page.getByRole('button', { name: 'Cerrar postulación' })).toBeDisabled();
  await page.getByLabel('Motivo de cierre').selectOption('NOT_INTERESTED');
  await page.getByRole('button', { name: 'Cerrar postulación' }).click();

  await expect(page.getByRole('heading', { name: 'Postulaciones' })).toBeVisible();
  await expect(row).toContainText('Cerrada');
  await expect(row.getByRole('link')).toHaveCount(1);
  await expect(row.getByRole('link', { name: 'Detalle' })).toBeVisible();
});
