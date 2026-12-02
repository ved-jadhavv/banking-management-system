import api from "./client";
export const getMyAccounts = () => api.get("/accounts/my").then((r) => r.data);
export const getAccount = (number) => api.get(`/accounts/${encodeURIComponent(number)}`).then((r) => r.data);
export const createAccount = (accountType) => api.post("/accounts", { accountType }).then((r) => r.data);
