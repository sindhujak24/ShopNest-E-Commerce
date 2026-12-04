# Routing

[AppRoutes](AppRoutes.js) maps URLs to pages. Storefront, product, collection and sign-in routes are public. [ProtectedRoute](ProtectedRoute.js) wraps cart, checkout, orders and administration pages. The admin route also checks the signed-in user's role. The API enforces authorization independently of these navigation checks.
