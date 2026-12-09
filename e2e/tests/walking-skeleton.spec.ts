import { expect, test } from '@playwright/test';

test('opening Ergonautia shows the applications page', async ({ page }) => {
  await page.goto('/');

  // Only the heading: the e2e tests share one database, so the list may already have applications.
  await expect(page.getByRole('heading', { name: 'Postulaciones' })).toBeVisible();
});
