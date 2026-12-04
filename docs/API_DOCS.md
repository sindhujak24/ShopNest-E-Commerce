# ShopNest API Documentation

Base URL: `http://localhost:8080/api`

All authenticated endpoints require the header:
```
Authorization: Bearer <jwt-token>
```
The token comes from `/auth/register` or `/auth/login`.

---

## Auth

### POST /auth/register
Public. Creates a customer account and immediately logs them in.

**Request body**
```json
{ "fullName": "Demo Shopper", "email": "shopper@example.test", "password": "example-passphrase" }
```
**Response `201 Created`**
```json
{
  "token": "eyJhbGciOi...",
  "type": "Bearer",
  "id": 3,
  "email": "shopper@example.test",
  "fullName": "Demo Shopper",
  "roles": ["ROLE_CUSTOMER"]
}
```
**Errors:** `400` validation failure, `409` email already registered.

### POST /auth/login
Public.

**Request body**
```json
{ "email": "shopper@example.test", "password": "example-passphrase" }
```
**Response `200 OK`** — same shape as register.
**Errors:** `401` invalid email or password.

---

## Categories

### GET /categories
Public. Returns all categories.
**Response `200 OK`**: `[{ "id": 1, "name": "Electronics", "description": "..." }]`

### GET /categories/{id}
Public. `200 OK` or `404` if not found.

### POST /categories — Admin only
**Request body**: `{ "name": "Toys", "description": "Kids toys" }`
**Response**: `201 Created`. Errors: `400` validation, `403` not admin, `409` duplicate name.

### PUT /categories/{id} — Admin only
Same body as POST. `200 OK`, `404`, `409`.

### DELETE /categories/{id} — Admin only
`204 No Content`, `404` if not found.

---

## Products

### GET /products
Public. Query params (all optional): `keyword`, `categoryId`, `page` (default 0), `size` (default 12).

Example: `GET /products?keyword=phone&categoryId=1&page=0&size=8`

**Response `200 OK`** — a Spring `Page` object:
```json
{
  "content": [{ "id": 1, "name": "Wireless Mouse", "description": "...", "price": 699.00,
                 "stockQuantity": 50, "active": true, "categoryId": 1, "categoryName": "Electronics" }],
  "totalElements": 6, "totalPages": 1, "number": 0, "size": 8
}
```

### GET /products/{id}
Public. `200 OK` or `404`.

### POST /products — Admin only
**Request body**
```json
{ "name": "Keyboard", "description": "Mechanical", "price": 2999.00, "stockQuantity": 20, "categoryId": 1 }
```
`201 Created`. Errors: `400` validation, `403`, `404` bad categoryId.

### PUT /products/{id} — Admin only
Same body. `200 OK`, `404`.

### DELETE /products/{id} — Admin only
Soft-delete (sets `active=false`). `204 No Content`.

---

## Cart — all endpoints require login

### GET /cart
**Response `200 OK`**
```json
{ "id": 5, "items": [{ "id": 1, "productId": 1, "productName": "Wireless Mouse",
   "unitPrice": 699.00, "quantity": 2, "subtotal": 1398.00 }], "totalAmount": 1398.00 }
```

### POST /cart/items
**Request body**: `{ "productId": 1, "quantity": 2 }`
`200 OK` — returns the updated cart. `400` if quantity exceeds stock, `404` bad productId.

### PUT /cart/items/{productId}?quantity=3
`200 OK` — returns updated cart. `400` if quantity exceeds stock.

### DELETE /cart/items/{productId}
`200 OK` — returns updated cart.

---

## Addresses — all endpoints require login

### GET /addresses
`200 OK` — the logged-in user's active addresses.

### POST /addresses
**Request body**: `{ "line1": "123 MG Road", "city": "Pune", "pincode": "411001" }`
`201 Created`.

### PUT /addresses/{id}
Same body. `200 OK`, `403` if it's not your address, `404` if it doesn't exist.

### DELETE /addresses/{id}
Soft-delete. `204 No Content`.

---

## Orders — all endpoints require login

### POST /orders/checkout
**Request body**: `{ "addressId": 7 }`
Creates an order from the current cart, decrements stock, clears the cart. All in one DB transaction.

**Response `201 Created`**
```json
{
  "id": 12, "status": "PENDING", "totalAmount": 1398.00,
  "placedAt": "2026-09-26T10:15:00",
  "shippingAddress": "123 MG Road, Pune - 411001",
  "items": [{ "productId": 1, "productName": "Wireless Mouse", "quantity": 2,
              "unitPrice": 699.00, "subtotal": 1398.00 }]
}
```
**Errors:** `400` empty cart or insufficient stock, `403` address not yours, `404` bad addressId.

### GET /orders
`200 OK` — the logged-in user's order history, newest first.

### GET /orders/{id}
`200 OK`, or `403` if the order belongs to someone else, `404` if it doesn't exist.

---

## Admin — all endpoints require `ROLE_ADMIN`

### GET /admin/users
`200 OK` — list of all registered users (no password hashes returned).

### GET /admin/orders
`200 OK` — every order in the system.

### PUT /admin/orders/{id}/status
**Request body**: `{ "status": "SHIPPED" }`
Valid values: `PENDING`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, `CANCELLED`.
`200 OK`, `400` invalid status value, `404` bad order id.

---

## Standard error shape

Every error (except validation errors) returns:
```json
{ "timestamp": "2026-09-26T10:15:00", "status": 404, "error": "Not Found", "message": "Product not found with id: 99" }
```
Validation errors (`400` from `@Valid` failures) return a field→message map instead:
```json
{ "email": "Email must be valid", "password": "Use 12 to 72 characters for your password" }
```
