import api from "./client";
export const getCustomers = (search = "", page = 0) => api.get("/admin/customers", { params: { search, page, size: 15 } }).then((r) => r.data);
export const getAccounts = (page = 0) => api.get("/admin/accounts", { params: { page, size: 15 } }).then((r) => r.data);
export const getTransactions = (page = 0) => api.get("/admin/transactions", { params: { page, size: 15 } }).then((r) => r.data);
export const setAccountStatus = (number, status) => api.patch(`/admin/accounts/${encodeURIComponent(number)}/status`, { status }).then((r) => r.data);
export const setCustomerStatus = (id, enabled) => api.patch(`/admin/customers/${id}/status`, { enabled }).then((r) => r.data);
export const deposit = (number, data) => api.post(`/admin/accounts/${encodeURIComponent(number)}/deposit`, data).then((r) => r.data);
export const withdraw = (number, data) => api.post(`/admin/accounts/${encodeURIComponent(number)}/withdraw`, data).then((r) => r.data);
