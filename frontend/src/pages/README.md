# Pages

[HomePage](HomePage.js) includes the storefront and collection views. [ProductsPage](ProductsPage.js) and [ProductDetailPage](ProductDetailPage.js) connect browsing to the cart. Login and registration use the shared auth context.

[CheckoutPage](CheckoutPage.js) lets the customer select an address and place an order. It opens the resulting receipt. [OrdersPage](OrdersPage.js) lists past purchases and [OrderDetailPage](OrderDetailPage.js) shows a single order.

[AdminDashboardPage](AdminDashboardPage.js) contains the orders, users and category views. [Inventory](Inventory.js) manages the product list. Open `/admin?section=orders` to go directly to incoming orders.
