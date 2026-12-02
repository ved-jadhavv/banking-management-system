import api from "./client";
export const getProfile = () => api.get("/profile").then((r) => r.data);
export const updateProfile = (data) => api.put("/profile", data).then((r) => r.data);
export const changePassword = (data) => api.put("/profile/password", data);
export const getCustomerDashboard = () => api.get("/customer/dashboard").then((r) => r.data);
