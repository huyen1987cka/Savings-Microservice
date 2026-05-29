import api from "./axios";

export const createSettlement = async (payload) => {
  const res = await api.post("/api/v1/settlements", payload);
  return res.data;
};

export const listSettlements = async () => {
  const res = await api.get("/api/v1/settlements");
  const data = res.data;
  return Array.isArray(data) ? data : [];
};

export const getSettlementByTransactionNumber = async (transactionNumber) => {
  const res = await api.get(`/api/v1/settlements/${transactionNumber}`);
  return res.data;
};
