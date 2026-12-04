import React, { act } from "react";
import { createRoot } from "react-dom/client";
import { CartProvider, useCart } from "./CartContext";
import { useAuth } from "./AuthContext";
import { getCart } from "../services/cartService";

jest.mock("./AuthContext", () => ({ useAuth: jest.fn() }));
jest.mock("../services/cartService", () => ({ getCart: jest.fn() }));

function Count() {
  return <span>{useCart().itemCount}</span>;
}

test("a late cart response stays with the account that requested it", async () => {
  global.IS_REACT_ACT_ENVIRONMENT = true;
  const element = document.createElement("div");
  const root = createRoot(element);
  let finishFirst;
  getCart.mockImplementationOnce(() => new Promise(resolve => { finishFirst = resolve; }));
  getCart.mockResolvedValueOnce({ items: [{ quantity: 1 }] });
  try {
    useAuth.mockReturnValue({ user: { id: 1 } });
    await act(async () => root.render(<CartProvider><Count /></CartProvider>));
    useAuth.mockReturnValue({ user: { id: 2 } });
    await act(async () => root.render(<CartProvider><Count /></CartProvider>));
    expect(element.textContent).toBe("1");
    await act(async () => finishFirst({ items: [{ quantity: 8 }] }));
    expect(element.textContent).toBe("1");
  } finally {
    act(() => root.unmount());
    delete global.IS_REACT_ACT_ENVIRONMENT;
  }
});
