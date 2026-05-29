import api from "./axios";

export const listSavingsContracts = async (acctId) => {
  const res = await api.get("/api/v1/savings-contracts", {
    params: acctId?.trim() ? { acctId: acctId.trim() } : undefined,
  });
  const data = res.data;
  return Array.isArray(data) ? data : [];
};

export const updateSavingsContract = async ({ savingsAccount, payload }) => {
  const res = await api.put(`/api/v1/savings-contracts/${savingsAccount}`, payload);
  return res.data;
};

export const deleteSavingsContract = async (savingsAccount) => {
  const res = await api.delete(`/api/v1/savings-contracts/${savingsAccount}`);
  return res.data;
};
