# ShopNest — Final Year Project Report

*(Fill in your name, PRN, college, guide's name, and academic year on a title page before submission.)*

## 1. Abstract
ShopNest is a full-stack e-commerce web application built to demonstrate practical understanding of modern web development: a Java Spring Boot REST API backend, a React single-page frontend, and a MySQL relational database, secured with JWT-based authentication. It supports the core workflows of an online store — product browsing and search, cart management, address management, checkout, and order tracking — along with an administrative dashboard for catalog and order management.

## 2. Introduction
E-commerce platforms are one of the most common real-world applications of full-stack web development, combining REST API design, relational database modeling, authentication/authorization, and frontend state management. This project was undertaken to build a working, intermediate-complexity example of such a system end to end, suitable both as an academic deliverable and as a demonstrable portfolio project.

## 3. Problem Statement
Build a web application that allows customers to browse and purchase products online, and allows an administrator to manage the product catalog and fulfill orders, while demonstrating sound software engineering practice: layered architecture, secure authentication, proper database design, and automated testing.

## 4. Objectives
- Design a normalized relational database for an e-commerce domain.
- Implement a secure, stateless REST API using Spring Boot and JWT.
- Build a responsive React frontend consuming that API.
- Apply clean-code and layered-architecture principles throughout.
- Demonstrate testing at both the unit and integration level.

## 5. Existing System
Most students' existing exposure is to standalone CRUD demos (a single entity, no auth) or tutorials that skip authorization and transactional integrity. Production platforms (Amazon, Flipkart) are far beyond academic scope, involving distributed systems, payment gateways, and enterprise-scale infrastructure not appropriate for a learning project.

## 6. Proposed System
ShopNest sits between these two extremes: multiple related entities with real foreign-key relationships, JWT authentication with role-based authorization, a transactional checkout flow, and a working (if intentionally simple) admin panel — while deliberately avoiding microservices, a real payment gateway, or other enterprise complexity that would obscure the fundamentals being demonstrated.

## 7. Scope
**In scope:** customer registration/login, product catalog with search/filter/pagination, cart, address book, checkout, order history and status tracking, and an admin dashboard for products/categories/orders/users.
**Out of scope:** real payment processing, shipping-carrier integration, email notifications, product reviews/ratings, recommendation engines.

## 8. Functional Requirements
- FR1: Users can register and log in.
- FR2: Users can browse, search, and filter products by category.
- FR3: Users can add/update/remove items in a cart.
- FR4: Users can manage multiple saved addresses.
- FR5: Users can check out and place an order against a chosen address.
- FR6: Users can view their order history and individual order status.
- FR7: Admins can perform CRUD on products and categories.
- FR8: Admins can view all users and all orders, and update order status.

## 9. Non-Functional Requirements
- **Security:** passwords hashed (BCrypt), stateless JWT auth, role-based authorization on protected endpoints.
- **Data integrity:** checkout is atomic (`@Transactional`) — stock and order creation cannot partially fail.
- **Usability:** responsive layout usable on both desktop and mobile-width viewports.
- **Maintainability:** strict layered architecture, DTOs separating API contracts from persistence models.

## 10. Technology Stack
Java 21, Spring Boot 3, Spring Data JPA/Hibernate, Spring Security, JWT (auth0 java-jwt), MySQL 8, Maven, React 18, React Router, Axios, JUnit 5, Mockito, H2 (test DB).

## 11. System Architecture
Three-tier architecture: React SPA (presentation) → Spring Boot REST API (application/business logic, itself layered as Controller → Service → Repository) → MySQL (persistence). See `README.md` for the folder structure and `docs/WORKFLOWS.md` for request-by-request walkthroughs.

## 12. Database Design
Ten tables: `users`, `roles`, `user_roles`, `categories`, `products`, `addresses`, `carts`, `cart_items`, `orders`, `order_items`. Full relationship reasoning, constraints, and indexing strategy were covered in an ER diagram walkthrough during development (see chat history / `docs/API_DOCS.md` for the resulting schema in use).

## 13. ER Diagram Explanation
- `users` ↔ `roles`: many-to-many via `user_roles` (a user can be both customer and admin).
- `categories` → `products`: one-to-many.
- `users` → `addresses`: one-to-many.
- `users` ↔ `carts`: one-to-one, enforced by a unique constraint on `carts.user_id`.
- `carts`/`orders` → `cart_items`/`order_items`: one-to-many junction tables carrying a `quantity` (and, for order items, a price snapshot) — not plain many-to-many, since extra data must be stored per pairing.

## 14. Module Design
Auth module (registration/login/JWT), Catalog module (categories/products/search), Cart module, Address module, Order module (checkout/history/status), Admin module (user/order/catalog management).

## 15. API Design
See `docs/API_DOCS.md` for the complete endpoint reference: method, path, auth requirement, request/response shape, and status codes for every route.

## 16. Security
JWT-based stateless authentication; BCrypt password hashing; role-based endpoint authorization configured centrally in `SecurityConfig`; CORS restricted to the frontend's origin; Bean Validation on all incoming request DTOs.

## 17. Implementation
Backend implemented in a strict Controller → Service → Repository layering with DTOs at the controller boundary. Frontend implemented as a React SPA with a shared Axios instance (JWT attached via interceptor), a Context-based auth state, and route protection for logged-in/admin-only pages.

## 18. Testing
Unit tests (JUnit 5 + Mockito) cover service-layer logic in isolation (e.g. `CategoryServiceImplTest`). An integration test (`CheckoutIntegrationTest`, Spring Boot Test + MockMvc + H2) exercises the full register → cart → address → checkout HTTP flow against a real (in-memory) database and the real security filter chain, including a negative case (empty-cart checkout) and an authorization case (no-token request rejected).

## 19. Results
A working full-stack application supporting the complete customer purchase journey and an administrative back office, with automated tests passing for the core checkout workflow and the catalog service layer.

## 20. Limitations
No real payment gateway (checkout is a mock/demo flow); no email notifications; no product reviews; admin accounts are seeded rather than self-service by design; cancelling an order does not currently restore stock automatically.

## 21. Future Scope
Integrate a sandbox payment gateway; add product reviews/ratings; add email notifications on order status change; add refresh tokens; add pagination to admin list views; automatically restore stock on cancellation.

## 22. Conclusion
ShopNest demonstrates a complete, secure, and reasonably realistic full-stack e-commerce workflow while staying within the scope appropriate for a final-year project — prioritizing correctness and explainability of every module over feature breadth.

## 23. References
- Spring Boot Reference Documentation — https://docs.spring.io/spring-boot/
- Spring Security Reference Documentation — https://docs.spring.io/spring-security/
- React Documentation — https://react.dev/
- MySQL 8 Reference Manual — https://dev.mysql.com/doc/
