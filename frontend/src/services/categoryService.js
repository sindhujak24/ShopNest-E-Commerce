import api from "./api";

export const getCategories = () => api.get("/categories").then((res) => res.data);
export const createCategory = (data) => api.post("/categories", data).then((res) => res.data);
