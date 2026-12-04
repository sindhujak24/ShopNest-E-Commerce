import axios from "axios";

// One shared Axios instance for the whole app. The request interceptor
// attaches the JWT (if we have one) to every outgoing request automatically -
// individual service files never have to remember to add the header themselves.
const api = axios.create({
  baseURL: process.env.REACT_APP_API_URL || "http://localhost:8080/api",
});

api.interceptors.request.use((config) => {
  if (config.url === "/auth/login" || config.url === "/auth/register") return config;
  const token = sessionStorage.getItem("shopnest_token");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// If the backend ever says "your token is invalid/expired" (401), log the
// user out client-side so the UI doesn't sit in a broken half-logged-in state.
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const sentToken = error.config?.headers?.Authorization;
    const token = sessionStorage.getItem("shopnest_token");
    if (error.response?.status === 401 && token && sentToken === "Bearer " + token) {
      sessionStorage.removeItem("shopnest_token");
      sessionStorage.removeItem("shopnest_user");
      window.dispatchEvent(new Event("commerce-session-expired"));
    }
    return Promise.reject(error);
  }
);

export default api;
