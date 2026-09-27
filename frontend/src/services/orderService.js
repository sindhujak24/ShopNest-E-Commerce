import api from "./api";

export const checkout = (addressId) => api.post("/orders/checkout", { addressId }).then((res) => res.data);
export const getMyOrders = () => api.get("/orders").then((res) => res.data);
export const getOrderById = (id) => api.get(`/orders/${id}`).then((res) => res.data);
