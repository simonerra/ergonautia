import { expect, test } from '@playwright/test';

test('an application shows in the group of its status and moves when its status changes', async ({ page }) => {
  // The e2e tests share one database: a unique company finds this test's row among the others.
  const company = `Acme ${crypto.randomUUID().slice(0, 8)}`;
  await page.goto('/postulaciones');
  await page.getByRole('button', { name: '+ Nueva' }).click();
  await page.getByRole('link', { name: 'Registrar aviso' }).click();
  await page.getByLabel('Empresa').fill(company);
  await page.getByLabel('Cargo').fill('Backend Developer');
  await page.getByRole('button', { name: 'Guardar' }).click();

  const interested = page.getByRole('region', { name: /^Interesado \(\d+\)$/ });
  await expect(interested.getByRole('row').filter({ hasText: company })).toBeVisible();

  await interested.getByRole('row').filter({ hasText: company }).getByRole('link', { name: 'Registrar envío' }).click();
  // The button is disabled only once Angular has bound the form: filling earlier would be overwritten.
  await expect(page.getByRole('button', { name: 'Guardar' })).toBeDisabled();
  await page.getByLabel('Canal').fill('LinkedIn');
  await page.getByRole('button', { name: 'Guardar' }).click();

  const submitted = page.getByRole('region', { name: /^Enviada \(\d+\)$/ });
  await expect(submitted.getByRole('row').filter({ hasText: company })).toBeVisible();
  await expect(page.getByRole('region', { name: /^Interesado/ }).getByText(company)).toHaveCount(0);
});
