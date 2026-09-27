# ShopNest — Interview Preparation

## "Tell me about your project"

**60 seconds:**
"ShopNest is a full-stack e-commerce app I built as my final year project — Spring Boot REST API on the backend, React on the frontend, MySQL for the database. Customers can browse and search products, add them to a cart, save addresses, and check out to place an order. There's JWT-based authentication with two roles — customers and admins — and admins get a dashboard to manage products, categories, and update order status. I focused on getting the architecture right: a clean layered backend, DTOs so I'm not exposing entities directly, proper database relationships, and global exception handling — rather than piling on features I couldn't explain."

**2 minutes:** Add — the layered architecture (Controller → Service → Repository), the ten-table schema and why cart_items/order_items exist as real entities with a quantity column rather than plain many-to-many, and that order_items snapshots the price at purchase time so historic orders don't change if a product's price changes later.

**5 minutes (technical):** Add — JWT flow end to end (stateless auth, filter chain, `SecurityContextHolder`), the `@Transactional` checkout that decrements stock and clears the cart atomically, BCrypt password hashing, and the testing approach (Mockito unit tests for service logic, a MockMvc integration test for the full checkout flow against an in-memory H2 database).

## Architecture

**Q: Why a layered architecture instead of putting logic in the controller?**
Short: Separation of concerns — each layer has one job, and it's easier to test and maintain.
Detailed: Controllers only translate HTTP ↔ DTOs. Services hold business rules (stock checks, price snapshotting, duplicate checks) and are what unit tests target directly, mocking the repository. Repositories only talk to the database. If I later swapped MySQL for PostgreSQL, only the repository config would change — services and controllers wouldn't know.

**Q: Why DTOs instead of returning entities directly from the controller?**
Short: To control exactly what the API exposes.
Detailed: Returning a `User` entity directly would serialize the BCrypt password hash into the JSON response. DTOs also decouple the API contract from the database schema — I can add an internal column to `Product` without breaking every frontend call, and I can shape `ProductResponse` to include `categoryName` directly instead of forcing the frontend to make a second request.

## Database

**Q: Why is `cart_items` its own table instead of a `@ManyToMany` between Cart and Product?**
A plain many-to-many only lets you say "this cart contains this product" — it can't store *how many*. `cart_items` is a "join table with extra data," so it has to be a real entity with its own `quantity` column, referencing both `Cart` and `Product` via `@ManyToOne`. Same reasoning applies to `order_items`.

**Q: Why store `unit_price` on `order_items` when `products` already has a price?**
Because product prices change over time, but a receipt for an order placed last month must always show what the customer actually paid then. `order_items.unit_price` is a **snapshot** taken at checkout — the single most important design decision in this schema, and the question I'd expect to be asked first.

**Q: How is the one-to-one between User and Cart enforced?**
Not really by the `@OneToOne` annotation alone — that's just how JPA maps object references. The actual enforcement is a `UNIQUE` constraint on `carts.user_id` at the database level.

**Q: Why `BigDecimal` for money instead of `double`?**
`double`/`float` are binary floating point and can't represent decimals like 0.10 exactly, so totals accumulate rounding errors. `BigDecimal` with `DECIMAL(10,2)` in MySQL represents money exactly.

## Security

**Q: How does JWT authentication work here, end to end?**
Login verifies credentials via `AuthenticationManager` (which delegates to `CustomUserDetailsService` + `PasswordEncoder.matches()`), then `JwtUtil` signs a token (HMAC256) containing the user's email as the subject and an expiry. The frontend stores it and attaches it as `Authorization: Bearer <token>` on every request via an Axios interceptor. On the backend, `JwtAuthFilter` runs once per request, verifies the token's signature and expiry, and if valid, manually populates `SecurityContextHolder` so the rest of the request pipeline treats it as an authenticated user — with no server-side session at all, which is what makes this stateless.

**Q: Why BCrypt instead of storing plain passwords or using MD5/SHA?**
BCrypt is a one-way, slow-by-design hash with a random salt baked into each hash, so identical passwords produce different hashes and brute-forcing is deliberately expensive. MD5/SHA-256 are fast general-purpose hashes — great for checksums, bad for passwords, since attackers can brute-force them quickly.

**Q: How did you prevent a customer from hitting admin-only endpoints?**
`SecurityConfig` declares `requestMatchers("/api/admin/**").hasRole("ADMIN")` (and per-method rules for product/category writes) before the general `.anyRequest().authenticated()` catch-all. A customer's JWT resolves to authorities that don't include `ROLE_ADMIN`, so Spring Security returns `403 Forbidden` before the request reaches the controller at all — the controller code never has to check this itself.

**Q: What's the difference between 401 and 403 in your API, and did you have to do anything special for that?**
401 = not authenticated (no token, invalid token, expired token). 403 = authenticated but not permitted (valid customer token hitting an admin endpoint). By default, Spring Security actually returns 403 for *both* cases unless you configure an explicit `AuthenticationEntryPoint` — I added one in `SecurityConfig` specifically so a missing/invalid token returns 401, keeping the distinction meaningful.

## Cart & Checkout

**Q: Walk me through what happens when a user clicks "Add to Cart."**
See `docs/WORKFLOWS.md` — in short: find or create a `CartItem` for that product in the user's cart, add the requested quantity to whatever's already there, validate against current stock, save.

**Q: Why is checkout wrapped in `@Transactional`?**
Checkout touches four things — the cart, several products' stock, a new order, and several order items. If stock update for the 3rd item fails after the order was already partially built, without a transaction we'd be left with a broken half-created order and no way to know which items were actually reserved. `@Transactional` makes the whole method atomic: it all commits, or none of it does.

**Q: What did you find hardest to get right?**
A fair answer: making the stock check happen twice — once optimistically when adding to cart, and again authoritatively at checkout — since stock can change between those two moments if multiple users are shopping concurrently. (True answer for any project of this kind; don't memorize word-for-word, explain it in your own terms.)

## Testing

**Q: What's the difference between your unit test and your integration test?**
`CategoryServiceImplTest` is a pure unit test — Mockito mocks `CategoryRepository`, so the real database is never touched; it only proves `CategoryServiceImpl`'s own logic (duplicate check, not-found handling) is correct in isolation. `CheckoutIntegrationTest` is a full Spring Boot integration test using MockMvc against a real (in-memory H2) database and the real security filter chain — it proves the whole register → cart → checkout HTTP flow actually works together, not just each piece separately.

**Q: What would you unit test vs. integration/API test?**
Unit test: service-layer business logic with mocked dependencies (validation rules, calculations, edge cases like duplicate names or empty carts). Integration/API test: things that only make sense end-to-end — authentication actually working through the filter chain, a transaction actually rolling back, an HTTP status code actually being what the API contract promises.

## Common "what would you do differently" answers

- Add pagination to admin order/user lists once data grows.
- Restore stock automatically on order cancellation (currently a manual admin action).
- Add refresh tokens instead of a single long-lived JWT.
- Move from manual entity↔DTO mapping to MapStruct if the project grew larger.
