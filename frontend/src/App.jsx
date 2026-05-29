import React from "react";
import { BrowserRouter, Routes, Route } from "react-router-dom";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { AuthProvider } from "./contexts/AuthContext";
import ProtectedRoute from "./components/ProtectedRoute";
import MainLayout from "./layouts/MainLayout";
import LoginPage from "./pages/LoginPage";
import DashboardPage from "./pages/DashboardPage";
import ProductListPage from "./pages/products/ProductListPage";
import CreateProductPage from "./pages/products/CreateProductPage";
import OpenAccountPage from "./pages/accounts/OpenAccountPage";
import AccountListPage from "./pages/accounts/AccountListPage";
import AccountDetailPage from "./pages/accounts/AccountDetailPage";
import ReadmePage from "./pages/ReadmePage";
import TransactionCreatePage from "./pages/transactions/TransactionCreatePage";
import TransactionListPage from "./pages/transactions/TransactionListPage";
import CustomerListPage from "./pages/customers/CustomerListPage";
import CustomerCreatePage from "./pages/customers/CustomerCreatePage";
import CustomerDetailPage from "./pages/customers/CustomerDetailPage";
import SavingsContractListPage from "./pages/savings-contracts/SavingsContractListPage";
import InterestCalculationPage from "./pages/interest-calculations/InterestCalculationPage";
import SettlementCreatePage from "./pages/settlements/SettlementCreatePage";
import SettlementListPage from "./pages/settlements/SettlementListPage";
import SettlementDetailPage from "./pages/settlements/SettlementDetailPage";

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      refetchOnWindowFocus: false,
      retry: 1,
    },
  },
});

export default function App() {
  return (
    <AuthProvider>
      <QueryClientProvider client={queryClient}>
        <BrowserRouter>
          <Routes>
            <Route path="/login" element={<LoginPage />} />
            <Route element={<ProtectedRoute />}>
              <Route path="/" element={<MainLayout />}>
                <Route index element={<DashboardPage />} />
                <Route path="products" element={<ProductListPage />} />
                <Route path="products/create" element={<CreateProductPage />} />
                <Route path="accounts" element={<AccountListPage />} />
                <Route path="accounts/open" element={<OpenAccountPage />} />
                <Route path="accounts/:id" element={<AccountDetailPage />} />
                <Route path="transactions" element={<TransactionCreatePage />} />
                <Route path="transactions/open" element={<TransactionCreatePage />} />
                <Route path="transactions/list" element={<TransactionListPage />} />
                <Route path="readme" element={<ReadmePage />} />
                <Route path="customers" element={<CustomerListPage />} />
                <Route path="customers/create" element={<CustomerCreatePage />} />
                <Route path="customers/:customerCode" element={<CustomerDetailPage />} />
                <Route path="savings-contracts" element={<SavingsContractListPage />} />
                <Route path="interest-calculations" element={<InterestCalculationPage />} />
                <Route path="settlements/create" element={<SettlementCreatePage />} />
                <Route path="settlements" element={<SettlementListPage />} />
                <Route path="settlements/:transactionNumber" element={<SettlementDetailPage />} />
              </Route>
            </Route>
          </Routes>
        </BrowserRouter>
      </QueryClientProvider>
    </AuthProvider>
  );
}
