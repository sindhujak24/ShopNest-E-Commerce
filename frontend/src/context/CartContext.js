import { createContext, useContext, useState, useEffect, useCallback } from "react";
import { useAuth } from "./AuthContext";
import * as cartApi from "../services/cartService";

// Centralizes cart state so the Navbar's item-count badge stays in sync
// with whatever any page does (add/update/remove/checkout), instead of
// each page fetching its own copy that goes stale the moment another
// page changes it.
const CartContext = createContext(null);

export function CartProvider({ children }) {
  const { user } = useAuth();
  // A late response from a previous account can only update its unmounted provider.
  return <AccountCartProvider key={user?.id ?? "guest"} user={user}>{children}</AccountCartProvider>;
}

function AccountCartProvider({ user, children }) {
  const [cart, setCart] = useState(null);
  const [bump, setBump] = useState(false); // triggers the badge "pop" animation

  const refreshCart = useCallback(() => {
    if (!user) {
      setCart(null);
      return;
    }
    cartApi.getCart().then(setCart).catch(() => {});
  }, [user]);

  useEffect(() => {
    refreshCart();
  }, [refreshCart]);

  const triggerBump = () => {
    setBump(true);
    setTimeout(() => setBump(false), 400);
  };

  const addItem = async (productId, quantity) => {
    const updated = await cartApi.addToCart(productId, quantity);
    setCart(updated);
    triggerBump();
    return updated;
  };

  const updateItem = async (productId, quantity) => {
    const updated = await cartApi.updateCartItem(productId, quantity);
    setCart(updated);
    return updated;
  };

  const removeItem = async (productId) => {
    const updated = await cartApi.removeCartItem(productId);
    setCart(updated);
    return updated;
  };

  const clearAfterCheckout = () => {
    setCart((prev) => (prev ? { ...prev, items: [], totalAmount: 0 } : prev));
  };

  const itemCount = cart?.items?.reduce((sum, i) => sum + i.quantity, 0) || 0;

  return (
    <CartContext.Provider value={{ cart, itemCount, bump, refreshCart, addItem, updateItem, removeItem, clearAfterCheckout }}>
      {children}
    </CartContext.Provider>
  );
}

export function useCart() {
  return useContext(CartContext);
}
