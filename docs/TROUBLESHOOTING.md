# Troubleshooting Guide

## Backend won't start

**`Communications link failure` / `Unknown database 'shopnest_db'`**
MySQL isn't running, or the credentials in `application.properties` are wrong. Start MySQL, confirm you can log in with the same username/password via the MySQL CLI or Workbench. The URL includes `createDatabaseIfNotExist=true`, so the database itself will be created automatically once the connection succeeds.

**`Access denied for user 'root'@'localhost'`**
Wrong password in `application.properties`, or that MySQL user genuinely doesn't have that password. Reset it or use the correct one.

**`Table 'shopnest_db.categories' doesn't exist` on first run**
Shouldn't happen with `spring.jpa.hibernate.ddl-auto=update` — Hibernate creates tables automatically from the entities on startup. If it does happen, check the console for a Hibernate schema-generation error above this message (often a bad column mapping).

**`ROLE_CUSTOMER not found - has DataSeeder run?`**
`DataSeeder` seeds roles on every startup — this error means it didn't run, usually because the app crashed before reaching it, or `DataSeeder` was accidentally removed/disabled. Check the startup logs for an earlier exception.

## 401 / 403 responses

**Every request returns 401, even valid ones**
Check the header is exactly `Authorization: Bearer <token>` (capital A, one space after "Bearer"). Also check the token hasn't expired (`jwt.expiration-ms` in `application.properties`, default 24h) — re-login to get a fresh one.

**A logged-in customer gets 403 on `/api/admin/**` or admin product writes**
Expected behavior — that account doesn't have `ROLE_ADMIN`. Log in as `admin@shopnest.com` / `Admin@123` (seeded by `DataSeeder`) to test admin-only endpoints.

**Everything returns 401 immediately after adding `spring-boot-starter-security` but before writing `SecurityConfig`**
This is expected and explained in the Phase 1 notes — Spring Security locks every endpoint by default the moment it's on the classpath. `SecurityConfig` (added from Phase 3 onward) is what opens things back up correctly.

## CORS errors in the browser console

**"has been blocked by CORS policy"**
Confirm the React app is running on exactly `http://localhost:3000` (the origin allowed in `SecurityConfig.corsConfigurationSource()`). Running it on a different port means you need to add that origin too.

## Frontend issues

**`npm start` fails with a dependency error**
Delete `node_modules` and `package-lock.json`, then `npm install` again. Confirm Node.js 20+ (`node -v`).

**Products page shows nothing, no errors**
Open the Network tab — if `GET /api/products` returns an empty `content` array, the DataSeeder likely didn't run (see above) or you're pointing at the wrong `baseURL` in `services/api.js`.

**"Add to Cart" does nothing**
You need to be logged in — the button redirects to `/login` if there's no user in `AuthContext`. Also check the browser console for a CORS or 401 error.

## Checkout issues

**`Cannot checkout with an empty cart` (400) even though the cart looked full**
The cart was likely cleared by a previous successful checkout, or two browser tabs are using different sessions/tokens. Refresh `GET /api/cart` to confirm current state.

**Stock didn't decrease / order wasn't created after a "successful" checkout**
Check the backend console for a transaction rollback — if any exception occurred inside `OrderServiceImpl.checkout()`, `@Transactional` rolls back everything, so you'd see neither the order nor a stock change, which is correct behavior, not a bug.

## Tests

**`mvn test` fails with an H2 dialect error**
Confirm `com.h2database:h2` is present with `test` scope in `pom.xml` and that `src/test/resources/application-test.properties` exists with `@ActiveProfiles("test")` referenced on the integration test class.

## Product images not loading

Product photos are pulled from `picsum.photos` (a free placeholder-image service), seeded by
product ID in `frontend/src/utils/productImage.js` — no image upload/storage was built for this
project, since that's out of scope for a college submission. This means:
- You need an internet connection for images to load (the rest of the app works fully offline
  against your local MySQL/backend).
- If `picsum.photos` is blocked on your network, images will show as broken — the app still works,
  it's cosmetic only.
- To use real per-product images instead, swap the return value of `getProductImageUrl()` for a
  URL you host yourself (e.g. add an `imageUrl` column to `Product` and return that instead).
