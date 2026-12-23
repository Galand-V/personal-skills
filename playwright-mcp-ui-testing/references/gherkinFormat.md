```typescript
test('should navigate to the getting started page', async ({ page }) => {
    await test.step('Given I am on the Playwright homepage', async () => {
        // setup / precondition
    });

    await test.step('When I click the "Get started" button', async () => {
        // action
    });

    await test.step('Then I should be redirected to the intro page', async () => {
        // assertion
    });

    await test.step('And I should see the installation section link', async () => {
        // additional assertion
    });
});
```