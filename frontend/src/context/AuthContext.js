import { createContext, useContext, useEffect, useState } from "react";
import { login as loginApi, register as registerApi } from "../services/authService";

// React Context holds the logged-in user's info + token in memory and
// exposes login/register/logout to every component via useAuth(), instead
// of passing props down through every layer of the component tree.
const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    localStorage.removeItem("shopnest_token");
    localStorage.removeItem("shopnest_user");
    const stored = sessionStorage.getItem("shopnest_user");
    try {
      return stored && sessionStorage.getItem("shopnest_token") ? JSON.parse(stored) : null;
    } catch {
      sessionStorage.removeItem("shopnest_token");
      sessionStorage.removeItem("shopnest_user");
      return null;
    }
  });

  useEffect(() => {
    const syncSession = () => {
      if (!sessionStorage.getItem("shopnest_token")) setUser(null);
    };
    window.addEventListener("commerce-session-expired", syncSession);
    return () => {
      window.removeEventListener("commerce-session-expired", syncSession);
    };
  }, []);

  const persistSession = (response) => {
    sessionStorage.setItem("shopnest_token", response.token);
    const userInfo = {
      id: response.id,
      email: response.email,
      fullName: response.fullName,
      roles: response.roles,
    };
    sessionStorage.setItem("shopnest_user", JSON.stringify(userInfo));
    setUser(userInfo);
    return userInfo;
  };

  const login = async (credentials) => {
    const response = await loginApi(credentials);
    return persistSession(response);
  };

  const register = async (data) => {
    const response = await registerApi(data);
    return persistSession(response);
  };

  const logout = () => {
    sessionStorage.removeItem("shopnest_token");
    sessionStorage.removeItem("shopnest_user");
    setUser(null);
  };

  const isAdmin = user?.roles?.includes("ROLE_ADMIN");

  return (
    <AuthContext.Provider value={{ user, login, register, logout, isAdmin }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
