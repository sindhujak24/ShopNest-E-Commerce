# Commerce portfolio security review

4 December 2026 · Upstream baseline `b6f0eee`

## Decision

The inherited shared administrator login and several checkout integrity gaps have been addressed. The local test evidence supports demonstrating these changes in an interview. Public deployment still requires dependency and hosting decisions.

## Changes and evidence

| Area | Inherited behavior | Change and verification |
| --- | --- | --- |
| Administrator provisioning | Startup created a privileged account with a published password and wrote its credentials to the log. | Roles still initialize automatically. Setting a private bootstrap password provisions the standard admin email on a fresh installation. The email can be overridden. Removed the credential from the current login screen, docs and seed code. Existing accounts require separate rotation. |
| Authentication | JWT verification ran twice. Browser storage cleanup could leave React displaying the previous session. | Verify signature, issuer, audience, expiration and subject. Require a configured signing secret. Tokens default to 15 minutes. A missing account returns 401. The browser uses per-tab storage and clears its current session on a matching 401. React tests cover delayed responses and account changes. |
| Access control | Server rules and service ownership checks already existed. | Public entry points are explicit, unknown routes default to denial, and CORS allows a configured origin without browser credentials. Tests checked anonymous, customer and admin access, order and address ownership, and allowed and denied CORS preflights. The suite covers a test principal and a provisioned admin signing in with the standard email. |
| Registration and login | BCrypt and server-assigned customer roles were inherited. Registration and cart creation used separate saves. | Create user and cart in one transaction. New passwords require at least 12 characters and respect BCrypt's 72-byte limit. Login and registration share a bounded per-peer rate limit of 20 requests per fixed minute per application instance. A test verified HTTP 429 and Retry-After. |
| Cart and checkout | An update accepted nonpositive quantities. Concurrent checkouts independently read and wrote inventory. A withdrawn product or removed address could still be selected. | Validate final quantities with widened arithmetic, reject removed records, serialize writes to each cart and lock products in stable ID order at checkout. The two-buyer test on MySQL bought the final unit exactly once. Prices and totals continue to come from server records. |
| Configuration and dependencies | Main runtime configuration was absent from the clone. Frontend API and CORS origins were fixed. | Added backend environment configuration, schema validation by default, an opt-in demo catalog, configurable API origin and exact CORS origin. Updated Spring Boot, JWT and selected transitive dependencies. Added weekly Dependabot configuration for a future GitHub repository. |

## Verification record

- **Backend** — 18 tests passed on H2. The same 18 passed against an isolated MySQL Community Server 8.0.43 instance using a new data directory, a temporary account and a dedicated schema. The temporary server shut down after the run.
- **Customer flow** — MockMvc exercised registration, a separate login, cart addition, address creation, checkout, stock deduction and cart clearing. The original three integration tests had errored during fixture setup. The repaired setup reuses the initialized roles.
- **Frontend** — Three React tests covered expired session cleanup, protection of a newer login from a delayed 401, and isolation of a previous customer's pending cart response. The production bundle compiled. A local SockJS/WebSocket echo check verified the patched WebSocket driver.
- **Dependency review** — npm audit reported 45 affected package entries initially and 31 after updates (17 high, 5 moderate, 9 low, 0 critical). OSV matched three advisories across two of 72 resolved Maven runtime artifacts after updates. These are package-level matches. The tests did not establish whether each advisory is reachable in this deployment.
- **Scope** — The tests exercised local service, HTTP and React boundaries. A complete browser walkthrough, production TLS and proxy configuration, deployed security headers and infrastructure permissions remain unverified.

## Remaining work before public hosting

1. If an earlier installation ran the old seeder, rotate or disable its administrator account. Remove one-time bootstrap settings after provisioning and rotate any shared signing key. Key rotation and the new token claims require users to sign in again. The project README describes startup and environment settings.
2. Review a Create React App replacement and a React Router upgrade together with browser regression tests. npm still flags React Scripts and React Router dependency chains. Serve the compiled static assets for a hosted demo and keep the development server private.
3. Review a supported Spring upgrade path. OSV flags Spring Web and Web MVC 6.2.19 for EscapedErrors, SSE fragment rendering and XSLT views. Source inspection found no application use of those features. Track [GHSA-549f-4rpc-3rw9](https://github.com/advisories/GHSA-549f-4rpc-3rw9), [GHSA-j9f9-w8pj-32f8](https://github.com/advisories/GHSA-j9f9-w8pj-32f8) and [GHSA-pc63-qcmh-9cmg](https://github.com/advisories/GHSA-pc63-qcmh-9cmg).
4. Configure TLS, exact origins, a static-host Content Security Policy and database privileges for the selected host. The built-in throttle uses the direct network peer. Multiple instances need a shared limit, and a reverse proxy needs a trusted client-address policy. Browser storage is accessible to same-origin scripts. Logging out clears the tab session, while previously issued bearer tokens expire on the server.

## Interview walkthrough

Show the baseline test-fixture failure, then trace the repaired checkout through the controller, service and repositories. Explain that a database transaction makes one order atomic. The product lock also makes a second buyer wait and recheck the stock after the first buyer commits. Run the concurrent checkout regression and show the final quantity.

Credit the inherited React storefront, BCrypt, JWT integration, role model and price snapshots. Attribute the security changes to the transformation, and describe which parts you personally reviewed, reproduced and tested.
