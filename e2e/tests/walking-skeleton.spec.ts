import { expect, test } from '@playwright/test';

test('opening Ergonautia shows the applications page', async ({ page }) => {
  await page.goto('/');

  await expect(page.getByRole('heading', { name: 'Postulaciones' })).toBeVisible();
  await expect(page.getByText('Aún no hay postulaciones.')).toBeVisible();
});
