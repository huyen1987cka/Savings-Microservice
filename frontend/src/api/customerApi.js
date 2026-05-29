import api from "./axios";

export const createCustomer = async (payload) => {
  const res = await api.post("/api/v1/customers", payload);
  return res.data;
};

export const listCustomers = async () => {
  const res = await api.get("/api/v1/customers");
  const data = res.data;
  return Array.isArray(data) ? data : [];
};

export const getCustomerByCode = async (customerCode) => {
  const res = await api.get(`/api/v1/customers/${customerCode}`);
  return res.data;
};

export const updateCustomer = async ({ customerCode, payload }) => {
  const res = await api.put(`/api/v1/customers/${customerCode}`, payload);
  return res.data;
};

export const deleteCustomer = async (customerCode) => {
  const res = await api.delete(`/api/v1/customers/${customerCode}`);
  return res.data;
};
