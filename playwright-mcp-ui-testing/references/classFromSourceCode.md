`src/pages/ShoppingCart.tsx` (code source example):
```typescript
// Agent would analyze this existing code
export function ShoppingCart() {
  return (
    <div data-testid="shopping-cart-container">
      <h1 data-testid="cart-title">Shopping Cart</h1>
      
      <div data-testid="cart-items-section">
        {items.map(item => (
          <div key={item.id} data-testid={`cart-item-${item.id}`}>
            <img data-testid="product-image" src={item.image} />
            <span data-testid="product-name">{item.name}</span>
            <span data-testid="product-price">{item.price}€</span>
            <button data-testid="quantity-decrease">-</button>
            <input data-testid="quantity-input" value={item.quantity} />
            <button data-testid="quantity-increase">+</button>
            <button data-testid="remove-item">Remove</button>
          </div>
        ))}
      </div>

      <div data-testid="cart-summary">
        <span data-testid="subtotal">Subtotal: {subtotal}€</span>
        <span data-testid="shipping-cost">Shipping: {shipping}€</span>
        <span data-testid="total-price">Total: {total}€</span>
      </div>

      <div data-testid="promo-section">
        <input data-testid="promo-code-input" placeholder="Promo code" />
        <button data-testid="apply-promo-button">Apply</button>
        <span data-testid="promo-error-message" />
      </div>

      <div data-testid="checkout-section">
        <button data-testid="continue-shopping">Continue Shopping</button>
        <button data-testid="proceed-checkout">Proceed to Checkout</button>
      </div>
    </div>
  );
}
```

**Generated Page Object class:**

`tests/pages/ShoppingCartPage.ts`
```typescript
import { type Page, type Locator, expect, test } from '@playwright/test';

export class ShoppingCartPage {
  readonly page: Page;

  // Container
  readonly cartContainer: Locator;
  readonly cartTitle: Locator;

  // Items section
  readonly cartItemsSection: Locator;
  readonly productImages: Locator;
  readonly productNames: Locator;
  readonly productPrices: Locator;
  readonly quantityDecreaseButtons: Locator;
  readonly quantityInputs: Locator;
  readonly quantityIncreaseButtons: Locator;
  readonly removeItemButtons: Locator;

  // Summary section
  readonly cartSummary: Locator;
  readonly subtotal: Locator;
  readonly shippingCost: Locator;
  readonly totalPrice: Locator;

  // Promo section
  readonly promoSection: Locator;
  readonly promoCodeInput: Locator;
  readonly applyPromoButton: Locator;
  readonly promoErrorMessage: Locator;

  // Checkout section
  readonly checkoutSection: Locator;
  readonly continueShoppingButton: Locator;
  readonly proceedCheckoutButton: Locator;

  constructor(page: Page) {
    this.page = page;

    // Container elements
    this.cartContainer = page.getByTestId('shopping-cart-container');
    this.cartTitle = page.getByTestId('cart-title');

    // Items section - all elements related to cart items
    this.cartItemsSection = page.getByTestId('cart-items-section');
    this.productImages = page.getByTestId('product-image');
    this.productNames = page.getByTestId('product-name');
    this.productPrices = page.getByTestId('product-price');
    this.quantityDecreaseButtons = page.getByTestId('quantity-decrease');
    this.quantityInputs = page.getByTestId('quantity-input');
    this.quantityIncreaseButtons = page.getByTestId('quantity-increase');
    this.removeItemButtons = page.getByTestId('remove-item');

    // Summary section - pricing information
    this.cartSummary = page.getByTestId('cart-summary');
    this.subtotal = page.getByTestId('subtotal');
    this.shippingCost = page.getByTestId('shipping-cost');
    this.totalPrice = page.getByTestId('total-price');

    // Promo section - discount codes
    this.promoSection = page.getByTestId('promo-section');
    this.promoCodeInput = page.getByTestId('promo-code-input');
    this.applyPromoButton = page.getByTestId('apply-promo-button');
    this.promoErrorMessage = page.getByTestId('promo-error-message');

    // Checkout section - navigation actions
    this.checkoutSection = page.getByTestId('checkout-section');
    this.continueShoppingButton = page.getByTestId('continue-shopping');
    this.proceedCheckoutButton = page.getByTestId('proceed-checkout');
  }

  // Navigation methods
  async goto() {
    await test.step('When I navigate to shopping cart page', async () => {
      await this.page.goto('/cart');
    });
  }

  async isAt() {
    await test.step('Then I should be on the shopping cart page', async () => {
      await expect(this.cartContainer).toBeVisible();
      await expect(this.cartTitle).toContainText('Shopping Cart');
    });
  }

  // Item manipulation methods
  async getCartItemLocator(itemId: string): Promise<Locator> {
    return this.page.getByTestId(`cart-item-${itemId}`);
  }

  async updateItemQuantity(itemId: string, newQuantity: number) {
    await test.step(`When I update item ${itemId} quantity to ${newQuantity}`, async () => {
      const itemContainer = await this.getCartItemLocator(itemId);
      const quantityInput = itemContainer.getByTestId('quantity-input');
      await quantityInput.fill(newQuantity.toString());
    });
  }

  async increaseItemQuantity(itemId: string) {
    await test.step(`When I increase quantity for item ${itemId}`, async () => {
      const itemContainer = await this.getCartItemLocator(itemId);
      await itemContainer.getByTestId('quantity-increase').click();
    });
  }

  async decreaseItemQuantity(itemId: string) {
    await test.step(`When I decrease quantity for item ${itemId}`, async () => {
      const itemContainer = await this.getCartItemLocator(itemId);
      await itemContainer.getByTestId('quantity-decrease').click();
    });
  }

  async removeItem(itemId: string) {
    await test.step(`When I remove item ${itemId} from cart`, async () => {
      const itemContainer = await this.getCartItemLocator(itemId);
      await itemContainer.getByTestId('remove-item').click();
    });
  }

  // Promo code methods
  async applyPromoCode(code: string) {
    await test.step(`When I apply promo code: ${code}`, async () => {
      await this.promoCodeInput.fill(code);
      await this.applyPromoButton.click();
    });
  }

  async getPromoError(): Promise<string> {
    return await test.step('Then I should get promo code error message', async () => {
      return await this.promoErrorMessage.textContent() || '';
    });
  }

  // Checkout methods
  async continueShopping() {
    await test.step('When I continue shopping', async () => {
      await this.continueShoppingButton.click();
    });
  }

  async proceedToCheckout() {
    await test.step('When I proceed to checkout', async () => {
      await this.proceedCheckoutButton.click();
    });
  }

  // Utility methods for price extraction
  async getSubtotalValue(): Promise<number> {
    return await test.step('Then I should get cart subtotal value', async () => {
      const text = await this.subtotal.textContent();
      return parseFloat(text?.replace(/[^\d,.]/, '') || '0');
    });
  }

  async getTotalValue(): Promise<number> {
    return await test.step('Then I should get cart total value', async () => {
      const text = await this.totalPrice.textContent();
      return parseFloat(text?.replace(/[^\d,.]/, '') || '0');
    });
  }

  // Verification methods
  async verifyCartIsEmpty() {
    await test.step('Then I should see that shopping cart is empty', async () => {
      await expect(this.cartItemsSection).toBeHidden();
    });
  }

  async verifyItemCount(expectedCount: number) {
    await test.step(`Then I should see that cart contains ${expectedCount} items`, async () => {
      await expect(this.productNames).toHaveCount(expectedCount);
    });
  }
}
```

**Usage in test files:**

```typescript
import { test, expect } from '@playwright/test';
import { ShoppingCartPage } from './pages/ShoppingCartPage';

test('should update item quantity in shopping cart', async ({ page }) => {
  const cartPage = new ShoppingCartPage(page);

  await test.step('Given I am on the shopping cart page', async () => {
    await cartPage.goto();
    await cartPage.isAt();
  });

  await test.step('When I increase the quantity of item 123', async () => {
    await cartPage.increaseItemQuantity('123');
  });

  await test.step('Then the total price should be updated', async () => {
    const total = await cartPage.getTotalValue();
    expect(total).toBeGreaterThan(0);
  });
});
```