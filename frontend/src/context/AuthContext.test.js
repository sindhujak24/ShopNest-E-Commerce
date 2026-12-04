import React, { act } from "react";
import { createRoot } from "react-dom/client";
import { AuthProvider, useAuth } from "./AuthContext";
import api from "../services/api";

let root;
let element;
function Session() {
  return <span>{useAuth().user?.email || "signed out"}</span>;
}

beforeEach(() => {
  global.IS_REACT_ACT_ENVIRONMENT = true;
  element = document.createElement("div");
  root = createRoot(element);
  sessionStorage.setItem("shopnest_token", "this-session");
  sessionStorage.setItem("shopnest_user", JSON.stringify({ email: "buyer@example.test" }));
  act(() => root.render(<AuthProvider><Session /></AuthProvider>));
});
afterEach(() => {
  act(() => root.unmount());
  sessionStorage.clear();
  delete global.IS_REACT_ACT_ENVIRONMENT;
});

test("a 401 for the current token clears the session and updates the UI", async () => {
  expect(element.textContent).toBe("buyer@example.test");
  await act(async () => {
    await expect(api.get("/cart", {
      adapter: config => Promise.reject({ config, response: { status: 401 } })
    })).rejects.toBeDefined();
  });
  expect(sessionStorage.getItem("shopnest_token")).toBeNull();
  expect(element.textContent).toBe("signed out");
});

test("a delayed 401 cannot clear a newer session", async () => {
  await expect(api.get("/cart", {
    adapter: config => {
      sessionStorage.setItem("shopnest_token", "next-session");
      return Promise.reject({ config, response: { status: 401 } });
    }
  })).rejects.toBeDefined();
  expect(sessionStorage.getItem("shopnest_token")).toBe("next-session");
  expect(element.textContent).toBe("buyer@example.test");
});
