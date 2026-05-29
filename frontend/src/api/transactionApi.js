import api from "./axios";

let cachedToken = null;
let tokenExpiredAt = 0;

const getAccessToken = async () => {
  const now = Date.now();
  if (cachedToken && now < tokenExpiredAt - 30_000) {
    return cachedToken;
  }

  try {
    const res = await api.post("/api/v1/auth/token");
    cachedToken = res.data.access_token ?? res.data.accessToken;
    tokenExpiredAt = now + (res.data.expires_in ?? res.data.expiresIn ?? 60) * 1000;
    return cachedToken;
  } catch (error) {
    const data = error.response?.data ?? error;
    const description = data?.message || data?.error_description || data?.error;
    if (description) {
      throw new Error(description);
    }
    if (error.code === "ERR_NETWORK") {
      throw new Error(
        "Không kết nối được API. Hãy chạy docker compose và đợi các dịch vụ sẵn sàng."
      );
    }
    throw new Error(error.message || "Không thể lấy token từ Keycloak");
  }
};

const withTransactionAuth = async () => {
  const token = await getAccessToken();
  return {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  };
};

export const createTransaction = async (payload) => {
  const res = await api.post("/api/v1/transactions", payload, await withTransactionAuth());
  return res.data;
};

export const getTransactionByTranIdAndDate = async ({ tranId, tranDate }) => {
  const res = await api.get("/api/v1/transactions/search", {
    ...(await withTransactionAuth()),
    params: { tranId, tranDate },
  });
  return res.data;
};

export const getTransactions = async () => {
  const res = await api.get("/api/v1/transactions", await withTransactionAuth());
  return res.data;
};

export const updateTransaction = async ({ tranId, payload }) => {
  const res = await api.put(`/api/v1/transactions/${tranId}`, payload, await withTransactionAuth());
  return res.data;
};

export const deleteTransaction = async (tranId) => {
  const res = await api.delete(`/api/v1/transactions/${tranId}`, await withTransactionAuth());
  return res.data;
};
