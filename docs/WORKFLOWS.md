# ShopNest — Key Workflows

## Registration
1. React `RegisterPage` collects fullName/email/password, calls `authService.register()`.
2. `POST /api/auth/register` hits `AuthController.register()`.
3. `@Valid` checks the DTO (blank fields, email format, password length of at least 12 characters within 72 UTF-8 bytes) — fails fast with a `400` before touching the database.
4. `AuthServiceImpl.register()`: checks `UserRepository.existsByEmail()` — throws `DuplicateResourceException` (409) if taken.
5. `PasswordEncoder.encode()` (BCrypt) hashes the password. The raw password is never stored or logged.
6. User saved with `ROLE_CUSTOMER`; an empty `Cart` is created for them in the same call.
7. `JwtUtil.generateToken()` issues a signed JWT.
8. Response returns the token + user info. React's `AuthContext` stores the token in per-tab `sessionStorage` and the user is now "logged in".

## Login
1. React `LoginPage` submits email/password.
2. `POST /api/auth/login` → `AuthServiceImpl.login()`.
3. `AuthenticationManager.authenticate()` is handed a `UsernamePasswordAuthenticationToken`. Internally, Spring Security calls `CustomUserDetailsService.loadUserByUsername(email)`, then compares the raw password against the stored BCrypt hash using `PasswordEncoder.matches()`.
4. Wrong email or wrong password both throw `BadCredentialsException`, caught and re-thrown as `InvalidCredentialsException` (401) — the message never reveals which one was wrong, to avoid leaking which emails are registered.
5. On success, a new JWT is issued and returned, same as registration.
6. Every subsequent request attaches `Authorization: Bearer <token>` via the Axios interceptor in `services/api.js`.

## Product management (admin)
1. Admin Dashboard → Inventory tab submits the create-product form.
2. `POST /api/products` — `SecurityConfig` requires `ROLE_ADMIN` for this method+path before the request even reaches the controller.
3. `ProductServiceImpl.createProduct()` looks up the `Category` (404 if invalid), builds and saves the `Product`.
4. React reloads the product list from `GET /api/products`.

## Add to cart
1. On `ProductDetailPage`, clicking "Add to Cart" calls `POST /api/cart/items` with `{ productId, quantity }`.
2. `CartServiceImpl.addItem()` finds the user's cart (created at registration), checks if a `CartItem` for this product already exists.
3. If it exists, the new quantity is **added** to the existing one (not replaced) — this is what the unique `(cart_id, product_id)` constraint on `cart_items` protects.
4. Stock is checked (`InsufficientStockException` → 400 if the combined quantity exceeds `product.stockQuantity`). Note: stock isn't decremented yet — only at checkout.
5. Updated cart (with computed subtotals and total) is returned and re-rendered.

## Checkout
1. `CheckoutPage` collects/selects a shipping address and calls `POST /api/orders/checkout` with `{ addressId }`.
2. `OrderServiceImpl.checkout()` runs inside `@Transactional` — everything below either all succeeds or all rolls back:
   - Cart must not be empty (`EmptyCartException` → 400).
   - Address must belong to the logged-in user (`AccessDeniedException` → 403).
   - For each cart item: re-check stock (it could have changed since it was added to cart), create an `OrderItem` that **snapshots** `product.price` into `unitPrice`, add to running total, and decrement `product.stockQuantity`.
   - Save the `Order`, then clear the cart's items.
3. Response returns the created order. React redirects to the order detail page.
4. **Why this must be transactional:** if stock decrement for the 4th item fails partway through, we cannot end up with an `Order` that was saved but didn't actually reserve stock for every item. `@Transactional` guarantees atomicity here — this is one of the most common interview questions about this project.

## Order tracking

The customer's receipt reads `GET /api/orders/{id}`. The admin Orders tab reads `GET /api/admin/orders` from the same backend. It reloads when the tab becomes visible, polls every ten seconds while visible and has a **Refresh orders** button.

`PUT /api/admin/orders/{id}/status` accepts PENDING, CONFIRMED, SHIPPED, DELIVERED or CANCELLED. The service checks the supplied value against the enum. An administrator can select any supported status. Changing the status to CANCELLED leaves stock quantities as they were.
