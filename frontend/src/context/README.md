# React context

[AuthContext](AuthContext.js) handles registration, sign-in, sign-out and session expiry. It stores the token and user information in the current browser tab. [CartContext](CartContext.js) exposes cart data and synchronizes it with the signed-in user's API session. The colocated tests exercise session expiry and cart state changes.

Pages and components access these providers through `useAuth` and `useCart`. Spring Security checks role permissions again on every protected backend request.
