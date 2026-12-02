import api from "./client";

export const getMyTransactions = (page = 0, size = 10, filters = {}) =>
  api.get("/transactions/my", { params: { page, size, ...filters } }).then((r) => r.data);

export const getTransaction = (reference) =>
  api.get(`/transactions/${encodeURIComponent(reference)}`).then((r) => r.data);
