# API services

[api](api.js) creates the shared Axios client, uses `REACT_APP_API_URL` or the local API default, attaches the active session token and handles session expiry. Resource-specific modules call this client and expose operations to React.

[authService](authService.js) covers sign-in and registration. The product and category services read and manage the catalog. Cart, address and order services handle the customer purchase flow. [adminService](adminService.js) reads registered users and store-wide orders and submits order status changes. See the [API reference](../../../docs/API_DOCS.md) for request bodies and endpoint paths.
