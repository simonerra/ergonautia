import { expect, test } from '@playwright/test';

// Pending until the calendar exists (tasks.md 1.1); 6.1 removes the fixme.
test.fixme('a submitted application shows on its day in the calendar and leads to its detail', async ({ page }) => {
  // The e2e tests share one database: a unique company finds this test's entry among the others.
  const company = `Acme ${crypto.randomUUID().slice(0, 8)}`;
  await page.goto('/postulaciones');
  await page.getByRole('button', { name: '+ Nueva' }).click();
  await page.getByRole('link', { name: 'Registrar aviso' }).click();
  await page.getByLabel('Empresa').fill(company);
  await page.getByLabel('Cargo').fill('Backend Developer');
  await page.getByRole('button', { name: 'Guardar' }).click();
  const row = page.getByRole('row').filter({ hasText: company });
  await row.getByRole('link', { name: 'Registrar envío' }).click();
  // The button is disabled only once Angular has bound the form: filling earlier would be overwritten.
  await expect(page.getByRole('button', { name: 'Guardar' })).toBeDisabled();
  await page.getByLabel('Canal').fill('LinkedIn'); // the date defaults to today
  await page.getByRole('button', { name: 'Guardar' }).click();
  await expect(row).toContainText('Enviada');

  await page.getByRole('link', { name: 'Calendario' }).click();

  // Today is selected when the calendar opens. Other tests may submit today too, so the day cell
  // can hide this company behind «+N»: the day panel lists every submission.
  const panel = page.getByRole('complementary', { name: 'Día seleccionado' });
  const entry = panel.getByRole('link').filter({ hasText: company });
  await expect(entry).toContainText('Envío de la postulación');
  await expect(entry).toContainText('Backend Developer');
  await expect(entry).toContainText('LinkedIn');

  await entry.click();
  await expect(page.getByRole('heading', { name: company })).toBeVisible();
});
