# Design Document: Frontend Savings Pages

## Overview

This design adds frontend pages for 4 backend microservices (Customer, Savings Contract, Interest Calculation, Settlement) to the existing React + Vite banking application. The implementation follows established patterns from existing pages (AccountListPage, OpenAccountPage, TransactionListPage) using Ant Design components, React Query for server state, and Vietnamese UI labels.

The architecture consists of:
- **API Layer**: One module per service in `src/api/`, using the shared Axios instance
- **Page Components**: Organized in `src/pages/{feature}/` directories
- **Routing**: New routes registered in `App.jsx` under the existing `MainLayout`
- **Navigation**: New sidebar menu items in `MainLayout.jsx`

All 4 services communicate through a single API gateway (base URL from `VITE_API_BASE_URL`, defaulting to `http://localhost:8000`), consistent with the existing `accountApi.js` pattern.

## Architecture

```mermaid
graph TD
    subgraph Frontend ["React Frontend (Vite)"]
        App[App.jsx - Routes]
        Layout[MainLayout.jsx - Sidebar]
        
        subgraph API ["src/api/"]
            CustAPI[customerApi.js]
            ContractAPI[savingsContractApi.js]
            InterestAPI[interestCalculationApi.js]
            SettleAPI[settlementApi.js]
            AxiosInst[axios.js - Shared Instance]
        end
        
        subgraph Pages ["src/pages/"]
            CustPages[customers/]
            ContractPages[savings-contracts/]
            InterestPages[interest-calculations/]
            SettlePages[settlements/]
        end
    end
    
    subgraph Backend ["Backend Services (via API Gateway)"]
        CustSvc[Customer Service :8081]
        ContractSvc[Savings Contract Service :8082]
        InterestSvc[Interest Calculation Service :8083]
        SettleSvc[Settlement Service :8084]
    end
    
    Pages --> API
    API --> AxiosInst
    AxiosInst --> Backend
```

### Design Decisions

1. **Single Axios instance**: All API modules import from `src/api/axios.js` which handles base URL configuration and error response interception. This is consistent with the existing `accountApi.js`.

2. **React Query for server state**: Using `useQuery` for data fetching (with caching and refetch) and `useMutation` for create/update/delete operations. This matches the existing pattern in AccountListPage and TransactionListPage.

3. **No API gateway proxy in Vite**: The existing setup uses `VITE_API_BASE_URL` pointing to a gateway that routes to individual services. No Vite proxy configuration is needed.

4. **Page-per-route pattern**: Each route maps to a single page component. Detail/edit views use URL parameters (e.g., `/customers/:customerCode`).

## Components and Interfaces

### API Layer Modules

#### `src/api/customerApi.js`

```javascript
import api from "./axios";

export const createCustomer = async (payload) => {
  const res = await api.post("/api/v1/customers", payload);
  return res.data;
};

export const listCustomers = async () => {
  const res = await api.get("/api/v1/customers");
  return res.data;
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
```

#### `src/api/savingsContractApi.js`

```javascript
import api from "./axios";

export const listSavingsContracts = async (acctId) => {
  const res = await api.get("/api/v1/savings-contracts", {
    params: acctId?.trim() ? { acctId: acctId.trim() } : undefined,
  });
  return res.data;
};

export const updateSavingsContract = async ({ savingsAccount, payload }) => {
  const res = await api.put(`/api/v1/savings-contracts/${savingsAccount}`, payload);
  return res.data;
};

export const deleteSavingsContract = async (savingsAccount) => {
  const res = await api.delete(`/api/v1/savings-contracts/${savingsAccount}`);
  return res.data;
};
```

#### `src/api/interestCalculationApi.js`

```javascript
import api from "./axios";

export const calculateInterest = async (payload) => {
  const res = await api.post("/api/v1/interest-calculations", payload);
  return res.data;
};
```

#### `src/api/settlementApi.js`

```javascript
import api from "./axios";

export const createSettlement = async (payload) => {
  const res = await api.post("/api/v1/settlements", payload);
  return res.data;
};

export const listSettlements = async () => {
  const res = await api.get("/api/v1/settlements");
  return res.data;
};

export const getSettlementByTransactionNumber = async (transactionNumber) => {
  const res = await api.get(`/api/v1/settlements/${transactionNumber}`);
  return res.data;
};
```

### Page Components

#### Customer Pages (`src/pages/customers/`)

| Component | Route | Description |
|-----------|-------|-------------|
| `CustomerListPage.jsx` | `/customers` | Table of all customers with delete action |
| `CustomerCreatePage.jsx` | `/customers/create` | Form to create a new customer |
| `CustomerDetailPage.jsx` | `/customers/:customerCode` | View/edit customer details |

#### Savings Contract Pages (`src/pages/savings-contracts/`)

| Component | Route | Description |
|-----------|-------|-------------|
| `SavingsContractListPage.jsx` | `/savings-contracts` | Table with optional acctId filter |

#### Interest Calculation Pages (`src/pages/interest-calculations/`)

| Component | Route | Description |
|-----------|-------|-------------|
| `InterestCalculationPage.jsx` | `/interest-calculations` | Form + result card |

#### Settlement Pages (`src/pages/settlements/`)

| Component | Route | Description |
|-----------|-------|-------------|
| `SettlementCreatePage.jsx` | `/settlements/create` | Form to create settlement |
| `SettlementListPage.jsx` | `/settlements` | Table of all settlements |
| `SettlementDetailPage.jsx` | `/settlements/:transactionNumber` | View settlement details |

### Component Patterns

Each page component follows the established pattern:

**List Pages** (e.g., CustomerListPage):
- `useQuery` for fetching data with a query key
- Ant Design `Table` with column definitions
- `useMutation` for delete operations with `queryClient.invalidateQueries`
- Ant Design `Modal.confirm` or `Popconfirm` for delete confirmation
- `message.success` / `message.error` for feedback

**Create Pages** (e.g., CustomerCreatePage):
- `Form.useForm()` for form instance
- `useMutation` for the POST request
- `form.resetFields()` on success
- `message.success` with returned identifier
- `message.error` on failure

**Detail Pages** (e.g., CustomerDetailPage):
- `useParams()` to get the route parameter
- `useQuery` to fetch the single record
- Toggle between read-only `Card` view and editable `Form`
- `useMutation` for the PUT request

### Routing Updates (`App.jsx`)

New routes added under the `MainLayout` route:

```jsx
<Route path="customers" element={<CustomerListPage />} />
<Route path="customers/create" element={<CustomerCreatePage />} />
<Route path="customers/:customerCode" element={<CustomerDetailPage />} />
<Route path="savings-contracts" element={<SavingsContractListPage />} />
<Route path="interest-calculations" element={<InterestCalculationPage />} />
<Route path="settlements/create" element={<SettlementCreatePage />} />
<Route path="settlements" element={<SettlementListPage />} />
<Route path="settlements/:transactionNumber" element={<SettlementDetailPage />} />
```

### Navigation Updates (`MainLayout.jsx`)

New menu items added to the sidebar:

```javascript
{ key: "/customers", icon: <UserOutlined />, label: <Link to="/customers">Khách hàng</Link> },
{ key: "/customers/create", icon: <UserAddOutlined />, label: <Link to="/customers/create">Thêm khách hàng</Link> },
{ key: "/savings-contracts", icon: <FileProtectOutlined />, label: <Link to="/savings-contracts">Sổ tiết kiệm</Link> },
{ key: "/interest-calculations", icon: <CalculatorOutlined />, label: <Link to="/interest-calculations">Tính lãi</Link> },
{ key: "/settlements/create", icon: <DollarOutlined />, label: <Link to="/settlements/create">Tất toán</Link> },
{ key: "/settlements", icon: <UnorderedListOutlined />, label: <Link to="/settlements">Danh sách tất toán</Link> },
```

## Data Models

### Customer

```typescript
// Request: CreateCustomerRequest
{
  customerName: string;       // required, max 100
  documentNumber: string;     // required, max 20
  documentType: "CMND" | "CCCD" | "PASSPORT";  // required
  customerType: "INDIVIDUAL" | "CORPORATE";      // required
  dateOfBirth: string;        // required, ISO date (YYYY-MM-DD)
  placeOfBirth?: string;      // optional
  gender: "MALE" | "FEMALE" | "OTHER";          // required
  address: string;            // required, max 255
  phone: string;              // required, max 15, numeric only
  email?: string;             // optional, valid email
}

// Response: CustomerResponse
{
  customerCode: string;
  customerName: string;
  documentNumber: string;
  documentType: "CMND" | "CCCD" | "PASSPORT";
  customerType: "INDIVIDUAL" | "CORPORATE";
  dateOfBirth: string;
  placeOfBirth: string | null;
  gender: "MALE" | "FEMALE" | "OTHER";
  address: string;
  phone: string;
  email: string | null;
  status: "ACTIVE" | "CLOSED";
  createdDate: string;
}
```

### Savings Contract

```typescript
// Response: SavingsContractResponse
{
  savingsAccount: string;
  currency: string;
  term: number;
  termType: "DAY" | "MONTH" | "YEAR";
  productType: string;
  interestRate: number;
  interestPaymentMethod: "END_OF_TERM" | "MONTHLY" | "UPFRONT";
  acctId: string;
  acctCurr: string;
  tranDate: string;
  tranId: string;
  dueDate: string;
  openDate: string;
  status: "ACTIVE" | "CLOSED";
}
```

### Interest Calculation

```typescript
// Request: InterestCalculationRequest
{
  savingsAccount: string;     // required
  settlementDate: string;     // required, ISO date
}

// Response: InterestCalculationResponse
{
  savingsAccount: string;
  principalAmount: number;
  annualInterestRate: number;
  openDate: string;
  settlementDate: string;
  depositMonths: number;
  interestAmount: number;
}
```

### Settlement

```typescript
// Request: CreateSettlementRequest
{
  savingsAccount: string;         // required
  settlementDate: string;         // required, ISO date
  paymentAccountNumber: string;   // required
  settlementAmount: number;       // required, > 0
  settlementType: string;         // required
  description?: string;           // optional, max 255
  currency: "VND" | "USD";       // required
}

// Response: SettlementResponse
{
  transactionNumber: string;
  executionDate: string;
  savingsAccount: string;
  settlementDate: string;
  paymentAccountNumber: string;
  settlementAmount: number;
  settlementType: string;
  description: string | null;
  currency: string;
  accountingDate: string;
  interestAmount: number;
  updatedBalance: number;
}
```

## Error Handling

### API Layer Error Handling

The shared Axios instance (`src/api/axios.js`) already intercepts error responses and rejects with `error.response?.data || error`. This means:

- API functions reject with the backend error body (typically `{ message: string, ... }`)
- Page components handle errors in `useMutation.onError` or `useQuery` error states

### Page-Level Error Handling

| Scenario | Handling |
|----------|----------|
| List fetch fails | `message.error("Có lỗi khi tải dữ liệu...")` |
| Create/Update mutation fails | `message.error(err.message \|\| "Lỗi...")` |
| Delete mutation fails | `message.error(err.message \|\| "Không thể xóa...")` |
| Form validation fails | Ant Design Form built-in validation messages |
| Network error (no response) | Axios interceptor provides generic error |

### Loading States

- List pages: `Table` component's `loading` prop bound to `isFetching`
- Form submissions: `Button` component's `loading` prop bound to `mutation.isPending`
- Interest calculation: Loading state on submit button while API processes

## Testing Strategy

### Why Property-Based Testing Does Not Apply

This feature consists of:
- **UI rendering** (React components with Ant Design)
- **Simple CRUD operations** (thin API wrappers with no transformation logic)
- **Form handling** (Ant Design Form with built-in validation)

There are no pure functions with complex input/output behavior, no parsers, no serializers, and no algorithmic logic. The API layer functions are direct pass-throughs to Axios. Therefore, property-based testing is not appropriate for this feature.

### Recommended Testing Approach

#### Unit Tests (Example-Based)

- **API modules**: Mock Axios and verify correct URL, method, params, and payload for each function
- **Page components**: Use React Testing Library to verify:
  - Table renders correct columns
  - Form validation rules work (required fields, format validation)
  - Success/error messages display correctly
  - Navigation occurs on row click actions
  - Delete confirmation modal appears and triggers API call

#### Integration Tests

- **Form submission flow**: Render form → fill fields → submit → verify API called with correct payload → verify success message
- **List + delete flow**: Render list → click delete → confirm → verify API called → verify list refreshes
- **Navigation flow**: Verify route changes render correct page components

#### Test Tools

- **Vitest** as test runner (already in Vite ecosystem)
- **React Testing Library** for component tests
- **MSW (Mock Service Worker)** for API mocking in integration tests

#### Test File Structure

```
src/
├── api/__tests__/
│   ├── customerApi.test.js
│   ├── savingsContractApi.test.js
│   ├── interestCalculationApi.test.js
│   └── settlementApi.test.js
├── pages/customers/__tests__/
│   ├── CustomerListPage.test.jsx
│   ├── CustomerCreatePage.test.jsx
│   └── CustomerDetailPage.test.jsx
├── pages/savings-contracts/__tests__/
│   └── SavingsContractListPage.test.jsx
├── pages/interest-calculations/__tests__/
│   └── InterestCalculationPage.test.jsx
└── pages/settlements/__tests__/
    ├── SettlementCreatePage.test.jsx
    ├── SettlementListPage.test.jsx
    └── SettlementDetailPage.test.jsx
```
