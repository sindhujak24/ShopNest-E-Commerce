# Shopnest architecture

This portfolio edition builds on the original ShopNest codebase. The inherited foundation includes the commerce schema, Spring service layers, JWT login and the React purchase flow. The [project README](../README.md) describes the changes made in this edition.

## From browser to database

| Layer | Example in checkout |
| --- | --- |
| React page and Axios service | Checkout submits the selected address ID and the customer's session token. |
| Spring Security and controller | The filter authenticates the caller. The controller validates the request and passes the signed-in identity to the service. |
| Service | The transaction checks the address belongs to the buyer, locks the relevant records, checks available stock and records the order. |
| JPA and MySQL | Repositories persist order lines, stock levels and the emptied cart together. An exception rolls back the transaction. |

## Why these tables exist

- `users`, `roles` and `user_roles` separate identity from permissions. An administrator can also hold the customer role.
- `categories` group `products`. Stock and current price belong to each product.
- `addresses` belong to users. Checkout verifies ownership before accepting the selected shipping address.
- Each user has a `carts` row. Its `cart_items` reference products and hold quantities.
- `orders` belong to buyers. Each `order_items` row stores a product reference, quantity and purchase-time unit price, so later catalog price changes leave the receipt total intact.

## How to demonstrate it

Run the [customer-to-admin walkthrough](SETUP.md#4-verify-a-purchase-from-both-accounts). Explain why an admin needs a separate store-wide orders endpoint, how the React view refreshes and what happens if two customers try to buy the last item. The backend integration tests cover authorization and competing checkouts.
