# Shopnest

Shopnest is a full-stack e-commerce portfolio project built with Java 21, Spring Boot, React and MySQL. A customer can browse the catalog, save a delivery address and place an order. An administrator can see that same order, change its status and check inventory.

![Shopnest storefront with the Reading Desk collection](docs/images/storefront.webp)

## Run it locally

Follow the [setup guide](docs/SETUP.md) to create the database, start both services and provision the administrator. For the default development setup, open the [storefront](http://localhost:3000/) or [admin orders](http://localhost:3000/admin?section=orders). These links work on the computer running the app.

The standard admin email is `admin@shopnest.example`. Set a private password once during setup and sign in through the same login page as customers. Both views must use the same API and database.

## What to try

| As a customer | As an administrator |
| --- | --- |
| Search and filter products, open a product and add it to the cart. | Search the inventory, check stock, add a product or deactivate it. |
| Save an address, check out and open the order receipt. | Open Orders to find the receipt ID and update its status. |
| Reopen the order to see the new status and the price paid at checkout. | Browse categories and registered users. |

![Shopnest admin inventory with product photos and stock levels](docs/images/inventory.webp)

## How an order goes through the system

React sends the cart owner's token and selected address ID to `POST /api/orders/checkout`. Spring Security authenticates the request. The order service checks address ownership and stock, records the purchase price on each order item, updates inventory and clears the cart in one transaction. The admin dashboard reads persisted orders through `GET /api/admin/orders`. Its Orders tab refreshes while visible and includes a manual refresh button.

| Directory | Responsibility |
| --- | --- |
| [backend](backend/) | HTTP controllers and DTOs, service-layer rules, JPA repositories and entities, JWT and authorization configuration. |
| [frontend](frontend/) | React Router pages, auth and cart context, shared components and Axios services. |
| [docs](docs/) | Setup instructions, API reference, workflows and interview notes. |

MySQL holds users, roles and their join table, categories and products, addresses, carts and cart items, and orders and order items. A cart item follows the current catalog price. An order item keeps the price at purchase.

## Portfolio contributions and attribution

This edition extends the existing ShopNest application. The original repository supplied the commerce model, REST services, React app and initial tests. The portfolio changes include the reading-desk storefront, local product imagery, searchable inventory, order refresh in the admin dashboard, tighter authorization and session handling, transactional stock checks and regression coverage. The Git history retains the upstream commit. [Original ShopNest repository](https://github.com/Meet-ux/ShopNest-Full-Stack-E-Commerce-Platform)

## Verification and scope

Run `mvn test` in `backend/`. In `frontend/`, run `npm ci`, `npm test -- --watchAll=false --runInBand` and `npm run build`. The backend tests cover registration, checkout, access controls, concurrent attempts to buy the last item and administrator provisioning. The default integration suite uses H2. The setup guide includes a MySQL walkthrough.

Checkout records a demo purchase. Payment processing and shipment tracking are outside this edition. Cancellation changes the order status without restocking. Read the [security review](docs/SECURITY_REVIEW.md) before hosting.

## More documentation

- [Setup and customer-to-admin demo](docs/SETUP.md)
- [REST API](docs/API_DOCS.md) and [request workflows](docs/WORKFLOWS.md)
- [Architecture and database design](docs/PROJECT_REPORT.md)
- [Troubleshooting](docs/TROUBLESHOOTING.md)
- [Interview preparation](docs/INTERVIEW_PREP.md) and [resume wording](docs/RESUME.md)
