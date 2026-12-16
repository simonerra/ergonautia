import { expect, test } from '@playwright/test';

test('opening Ergonautia shows the calendar', async ({ page }) => {
  await page.goto('/');

  // Only the structure: the e2e tests share one database, so the calendar may already have submissions.
  await expect(page.getByRole('heading', { level: 1 })).toHaveText(/^\p{L}+ \d{4}$/u);
  await expect(page.getByRole('complementary', { name: 'Día seleccionado' })).toBeVisible();
});
