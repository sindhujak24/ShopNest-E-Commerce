import axios from "axios";

// One shared Axios instance for the whole app. The request interceptor
// attaches the JWT (if we have one) to every outgoing request automatically -
// individual service files never have to remember to add the header themselves.
const api = axios.create({
  baseURL: "http://localhost:8080/api",
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem("shopnest_token");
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
    if (error.response && error.response.status === 401) {
      localStorage.removeItem("shopnest_token");
      localStorage.removeItem("shopnest_user");
    }
    return Promise.reject(error);
  }
);

export default api;
