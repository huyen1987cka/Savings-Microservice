import api from "./axios";

export const openAccount = async (payload) => {
  const res = await api.post("/api/v1/accounts", payload);
  return res.data;
};

export const getAccountByAcctId = async (acctId) => {
  const res = await api.get(`/api/v1/accounts/${acctId}`);
  return res.data;
};

export const listAccounts = async (customerId) => {
  const res = await api.get("/api/v1/accounts", {
    params: customerId?.trim() ? { customerId: customerId.trim() } : undefined,
  });
  const data = res.data;
  return Array.isArray(data) ? data : [];
};

export const updateAccount = async ({ acctId, payload }) => {
  const res = await api.put(`/api/v1/accounts/${acctId}`, payload);
  return res.data;
};

export const deleteAccount = async (acctId) => {
  const res = await api.delete(`/api/v1/accounts/${acctId}`);
  return res.data;
};
