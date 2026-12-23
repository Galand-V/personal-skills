In the pages :

```typescript
import {Page, Locator, test} from '@playwright/test';

export class LoginPage {
    readonly page: Page;

    // ✅ Good: Use to role/text when available
    readonly usernameInput: Locator;
    readonly passwordInput: Locator;
    readonly submitButton: Locator;
    readonly errorMessage: Locator;

    // ✅ Good: Fallback to data-testid when role are not available
    readonly forgotPasswordLink: Locator;

    constructor(page: Page) {
        this.page = page;

        // Primary strategy: accessible roles/text
        this.usernameInput = page.getByRole('textbox', {name: 'Username'});
        this.passwordInput = page.getByRole('textbox', {name: 'Password'});
        this.submitButton = page.getByRole('button', {name: 'Login'});
        this.errorMessage = page.getByText(/error|invalid/i);

        // Fallback strategy: data-testid
        this.forgotPasswordLink = page.getByTestId('forgot-password-link');
    }

    async loginToApplication(username: string, password: string) {
        // the description of the method
        await test.step('Given I am authenticated and on the home page', async () => {
            await this.usernameInput.fill(username);
            await this.passwordInput.fill(password);
            await this.submitButton.click();
        });
    }

    async getErrorText(): Promise<string> {
        return await this.errorMessage.textContent() || '';
    }
}
```

In the spec.ts files :
```typescript
import {test} from '@playwright/test';
import {initAsUserRight} from './initialization';

test('As an admin, I can be connected and access to the client page', async ({page}) => {
    const {navigation} = await initAsUserRight(page, 'admin');
    await navigation.accessToClient();
});
```