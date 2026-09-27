# ShopNest

Full-stack e-commerce final-year project: Spring Boot (Java 21) + React + MySQL, JWT auth, role-based
authorization, cart/checkout, and an admin dashboard.

## Features

**Customer:** register/login (JWT), browse/search/filter/paginate products, cart, saved addresses,
checkout, order history with status tracking.
**Admin:** product & category CRUD, view all users, view all orders, update order status.

## Structure

```
shopnest/
├── backend/    Spring Boot REST API (Maven)
├── frontend/   React app (Create React App)
└── docs/       API docs, workflows, project report, interview prep, resume, troubleshooting
```

Backend packages (`backend/src/main/java/com/shopnest/`): `controller/`, `service/`, `repository/`,
`entity/`, `dto/`, `exception/`, `security/`, `config/`, `util/` — each has a `package-info.java`
explaining its role.

## Running the backend

1. Install JDK 21 and MySQL 8.
2. Edit `backend/src/main/resources/application.properties` and set your MySQL `username`/`password`.
   The database itself (`shopnest_db`) is created automatically on first run.
3. From `backend/`:
   ```
   mvn spring-boot:run
   ```
4. API runs at `http://localhost:8080`. On first run, `DataSeeder` automatically creates:
   - Roles `ROLE_CUSTOMER` and `ROLE_ADMIN`
   - An admin account: **admin@shopnest.com / Admin@123**
   - 3 sample categories and 6 sample products

## Running the frontend

1. Install Node.js 20+.
2. From `frontend/`:
   ```
   npm install
   npm start
   ```
3. App runs at `http://localhost:3000`.

## Running tests

From `backend/`:
```
mvn test
```
Runs both the unit tests (Mockito, mocked repositories) and the integration test (MockMvc + H2,
full register → cart → checkout HTTP flow).

## Environment variables / config

All config lives in `application.properties` for simplicity (appropriate for a college project):
`spring.datasource.*` (MySQL connection), `jwt.secret` and `jwt.expiration-ms` (change the secret
before any real deployment).

## Documentation

- [`docs/API_DOCS.md`](docs/API_DOCS.md) — complete API reference
- [`docs/WORKFLOWS.md`](docs/WORKFLOWS.md) — registration/login/cart/checkout/order flows explained
- [`docs/PROJECT_REPORT.md`](docs/PROJECT_REPORT.md) — final-year report structure, ready to expand
- [`docs/INTERVIEW_PREP.md`](docs/INTERVIEW_PREP.md) — Q&A and "tell me about your project" answers
- [`docs/RESUME.md`](docs/RESUME.md) — resume bullets, GitHub/LinkedIn descriptions
- [`docs/TROUBLESHOOTING.md`](docs/TROUBLESHOOTING.md) — common setup/runtime errors and fixes

## Database

MySQL, 10 tables: `users`, `roles`, `user_roles`, `categories`, `products`, `addresses`, `carts`,
`cart_items`, `orders`, `order_items`. Key design decisions (why `cart_items`/`order_items` are real
entities, why `order_items.unit_price` snapshots the price at purchase time, how the one-to-one
`users`↔`carts` is enforced) are covered in `docs/INTERVIEW_PREP.md` under "Database".

## Screenshots

*(Add screenshots here once you've run the app — Products page, Cart, Checkout, Admin Dashboard.)*

## Future enhancements

Real payment gateway integration, email notifications, product reviews/ratings, automatic stock
restoration on order cancellation, refresh tokens, pagination on admin list views.

## Sample login accounts

| Role | Email | Password |
|---|---|---|
| Admin | admin@shopnest.com | Admin@123 |
| Customer | *(register your own via the app)* | — |
