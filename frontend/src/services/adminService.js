import api from "./api";

export const getAllUsers = () => api.get("/admin/users").then((res) => res.data);
export const getAllOrders = () => api.get("/admin/orders").then((res) => res.data);
export const updateOrderStatus = (orderId, status) =>
  api.put(`/admin/orders/${orderId}/status`, { status }).then((res) => res.data);
