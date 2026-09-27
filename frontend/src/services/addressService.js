import api from "./api";

export const getAddresses = () => api.get("/addresses").then((res) => res.data);
export const addAddress = (data) => api.post("/addresses", data).then((res) => res.data);
export const deleteAddress = (id) => api.delete(`/addresses/${id}`).then((res) => res.data);
