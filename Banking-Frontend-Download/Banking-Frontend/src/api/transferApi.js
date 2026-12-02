import api from "./client";
export const transferMoney = (data) => api.post("/transfers", data).then((r) => r.data);
