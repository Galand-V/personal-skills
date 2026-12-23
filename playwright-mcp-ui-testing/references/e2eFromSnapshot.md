`tests/pages/PlaywrightHomePage.ts`
```typescript
import {type Page, type Locator} from '@playwright/test';

export class PlaywrightHomePage {
    readonly page: Page;
    readonly searchButton: Locator;
    readonly searchInput: Locator;

    constructor(page: Page) {
        this.page = page;


        // Note: In your own application, prioritize getByRole() when available for better accessibility
        // Use getByTestId() as a fallback when no suitable role or text selector exists.
        // this.searchButton = page.getByTestId('search-button');
        // this.searchInput = page.getByTestId('search-input');

        this.searchLink = page.getByRole('link', {name: term});
        this.searchButton = page.getByRole('button', {name: 'Search'});
        this.searchInput = page.getByRole('searchbox');
    }

    async goto() {
        await this.page.goto('https://playwright.dev');
    }

    async searchFor(term: string) {
        await this.searchButton.click();
        await this.searchInput.fill(term);
    }

    firstResultLink(term: string | RegExp): Locator {
        return this.page.getByRole('link', {name: term}).first();
    }
}
```

`tests/search.spec.ts`
```typescript
import { test, expect } from '@playwright/test';
import { PlaywrightHomePage } from './pages/PlaywrightHomePage';

test('should search for locators and open first result', async ({ page }) => {
  const homePage = new PlaywrightHomePage(page);

  await test.step('Given I am on the Playwright homepage', async () => {
    await homePage.goto();
  });

  await test.step('When I search for locators', async () => {
    await homePage.searchFor('locators');
  });

  await test.step('Then I should see locator-related results', async () => {
    await expect(homePage.firstResultLink(/locators/i)).toBeVisible();
  });
});
```