import api from "./axios";

export const calculateInterest = async (payload) => {
  const res = await api.post("/api/v1/interest-calculations", payload);
  return res.data;
};
