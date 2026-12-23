`tests/pages/PlaywrightApiClassPage.ts`
```typescript
import { expect, type Page, type Locator } from '@playwright/test';

export class PlaywrightApiClassPage {
  readonly page: Page;
  readonly pageHeading: Locator;
  readonly gotoMethodLink: Locator;

  constructor(page: Page) {
    this.page = page;
    this.pageHeading = page.getByRole('heading', { name: 'Page', level: 1 });
    this.gotoMethodLink = page.getByRole('link', { name: 'page.goto' });
  }

  async goto() {
    await this.page.goto('https://playwright.dev/docs/api/class-page');
  }

  async isAt() {
    await expect(this.page).toHaveURL('https://playwright.dev/docs/api/class-page');
  }
}
```

`tests/api-class-page.spec.ts`
```typescript
import { test, expect } from '@playwright/test';
import { PlaywrightApiClassPage } from './pages/PlaywrightApiClassPage';

test('API class-page should display heading and method list', async ({ page }) => {
  const apiPage = new PlaywrightApiClassPage(page);

  await test.step('Given I navigate to the Page API reference', async () => {
    await apiPage.goto();
    await apiPage.isAt();
  });

  await test.step('Then the main heading should be visible', async () => {
    await expect(apiPage.pageHeading).toBeVisible();
  });

  await test.step('And the page.goto method link should be visible', async () => {
    await expect(apiPage.gotoMethodLink).toBeVisible();
  });
});
```