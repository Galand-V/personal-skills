```typescript
import { Page } from '@playwright/test';
import NavigationMenu from './navigationMenu';
import OrderPageList from './orderPageList';
import OrderDetailPage from './orderDetailPage';
import LoginPage from './loginPage';

import * as dotenv from 'dotenv';
dotenv.config({
	path: '.env',
	override: true,
});

export async function initAsUserRight(page:Page, userRight: string): Promise<{ page, navigation: NavigationMenu, loginPage: LoginPage, orderPageList: OrderPageList, orderDetailPage: OrderDetailPage}> {
	const loginPage = new LoginPage( page );
	const navigation = new NavigationMenu( page );
	const orderPageList = new OrderPageList ( page );
	const orderDetailPage = new OrderDetailPage ( page );

    const username = process.env.username!;
    const password = process.env.password!;

	await loginPage.loginToApplication(username, password);

	return {page, navigation, orderPageList, orderDetailPage, loginPage};
}
```