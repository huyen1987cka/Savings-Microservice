# Implementation Plan: Frontend Savings Pages

## Overview

This plan implements frontend pages for 4 backend microservices (Customer, Savings Contract, Interest Calculation, Settlement) in the existing React + Vite banking application. Tasks are grouped by layer: API modules first (independent), then page components (depend on their API module), and finally routing/navigation updates (depend on all pages).

## Tasks

- [x] 1. Create API layer modules
  - [x] 1.1 Create Customer API module (`src/api/customerApi.js`)
    - Export functions: `createCustomer`, `listCustomers`, `getCustomerByCode`, `updateCustomer`, `deleteCustomer`
    - Use shared Axios instance from `src/api/axios.js`
    - Base path: `/api/v1/customers`
    - Follow the same pattern as existing `accountApi.js`
    - _Requirements: 1.1, 1.2, 1.3_

  - [x] 1.2 Create Savings Contract API module (`src/api/savingsContractApi.js`)
    - Export functions: `listSavingsContracts` (with optional `acctId` query param), `updateSavingsContract`, `deleteSavingsContract`
    - Use shared Axios instance from `src/api/axios.js`
    - Base path: `/api/v1/savings-contracts`
    - _Requirements: 5.1, 5.2, 5.3_

  - [x] 1.3 Create Interest Calculation API module (`src/api/interestCalculationApi.js`)
    - Export function: `calculateInterest` (POST with savingsAccount and settlementDate)
    - Use shared Axios instance from `src/api/axios.js`
    - Base path: `/api/v1/interest-calculations`
    - _Requirements: 7.1, 7.2, 7.3_

  - [x] 1.4 Create Settlement API module (`src/api/settlementApi.js`)
    - Export functions: `createSettlement`, `listSettlements`, `getSettlementByTransactionNumber`
    - Use shared Axios instance from `src/api/axios.js`
    - Base path: `/api/v1/settlements`
    - _Requirements: 9.1, 9.2, 9.3_

- [x] 2. Implement Customer pages
  - [x] 2.1 Create CustomerListPage (`src/pages/customers/CustomerListPage.jsx`)
    - Use `useQuery` with key `["customers"]` to fetch all customers via `listCustomers`
    - Render Ant Design `Table` with columns: Mã KH, Tên KH, Số giấy tờ, Loại giấy tờ, Loại KH, Số điện thoại, Trạng thái
    - Display status as colored `Tag` (green=ACTIVE, red=CLOSED)
    - Add "Xem chi tiết" link navigating to `/customers/:customerCode`
    - Add delete action with `Modal.confirm` calling `deleteCustomer` mutation, then invalidate query
    - Handle loading and error states with `message.error`
    - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5_

  - [x] 2.2 Create CustomerCreatePage (`src/pages/customers/CustomerCreatePage.jsx`)
    - Use `Form.useForm()` with fields: customerName (required), documentNumber (required), documentType (Select: CMND/CCCD/PASSPORT), customerType (Select: INDIVIDUAL/CORPORATE), dateOfBirth (DatePicker), placeOfBirth (optional), gender (Select: MALE/FEMALE/OTHER), address (required), phone (required), email (optional)
    - Use `useMutation` calling `createCustomer`
    - On success: show `message.success` with returned customerCode, reset form
    - On error: show `message.error` with error message
    - _Requirements: 3.1, 3.2, 3.3, 3.4_

  - [x] 2.3 Create CustomerDetailPage (`src/pages/customers/CustomerDetailPage.jsx`)
    - Use `useParams()` to get `customerCode`
    - Use `useQuery` to fetch customer via `getCustomerByCode`
    - Display all fields in read-only `Card` layout by default
    - Add edit button to toggle to editable `Form` pre-filled with current data
    - Use `useMutation` calling `updateCustomer` on form submit
    - On success: show `message.success`, switch back to read-only view
    - On error: show `message.error`, retain form data
    - _Requirements: 4.1, 4.2, 4.3, 4.4_

  - [ ]* 2.4 Write unit tests for Customer pages
    - Test CustomerListPage renders table columns and handles delete flow
    - Test CustomerCreatePage form validation and submission
    - Test CustomerDetailPage view/edit toggle
    - _Requirements: 2.1, 3.1, 4.1_

- [x] 3. Implement Savings Contract page
  - [x] 3.1 Create SavingsContractListPage (`src/pages/savings-contracts/SavingsContractListPage.jsx`)
    - Add search input for filtering by acctId (Số tài khoản thanh toán)
    - Use `useQuery` with key `["savings-contracts", acctId]` calling `listSavingsContracts`
    - When no filter provided, fetch all contracts
    - Render `Table` with columns: Số TK tiết kiệm, Loại sản phẩm, Kỳ hạn (term + termType), Lãi suất, Phương thức trả lãi, Ngày mở, Ngày đáo hạn, Trạng thái
    - Display status as colored `Tag` (green=ACTIVE, red=CLOSED)
    - Add delete action with `Modal.confirm` for ACTIVE contracts
    - Handle loading and error states
    - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 6.6_

  - [ ]* 3.2 Write unit tests for SavingsContractListPage
    - Test table renders correct columns
    - Test search filter triggers API call with acctId param
    - Test delete confirmation flow
    - _Requirements: 6.1, 6.2, 6.5_

- [x] 4. Implement Interest Calculation page
  - [x] 4.1 Create InterestCalculationPage (`src/pages/interest-calculations/InterestCalculationPage.jsx`)
    - Use `Form.useForm()` with fields: savingsAccount (required Input), settlementDate (required DatePicker)
    - Use `useMutation` calling `calculateInterest`
    - On success: display result in a `Card` showing savingsAccount, principalAmount, annualInterestRate, openDate, settlementDate, depositMonths, interestAmount
    - On error: show `message.error`
    - Show loading state on submit button while request is in progress
    - _Requirements: 8.1, 8.2, 8.3, 8.4_

  - [ ]* 4.2 Write unit tests for InterestCalculationPage
    - Test form validation (required fields)
    - Test result card renders after successful calculation
    - Test error message on API failure
    - _Requirements: 8.1, 8.2, 8.3_

- [x] 5. Implement Settlement pages
  - [x] 5.1 Create SettlementCreatePage (`src/pages/settlements/SettlementCreatePage.jsx`)
    - Use `Form.useForm()` with fields: savingsAccount (required), settlementDate (DatePicker, required), paymentAccountNumber (required), settlementAmount (InputNumber, required), settlementType (required), description (optional), currency (Select: VND/USD, required)
    - Use `useMutation` calling `createSettlement`
    - On success: show `message.success` with transactionNumber, display result Card with transactionNumber, executionDate, interestAmount, updatedBalance
    - On error: show `message.error`
    - _Requirements: 10.1, 10.2, 10.3, 10.4_

  - [x] 5.2 Create SettlementListPage (`src/pages/settlements/SettlementListPage.jsx`)
    - Use `useQuery` with key `["settlements"]` calling `listSettlements`
    - Render `Table` with columns: Mã giao dịch, Số TK tiết kiệm, Ngày tất toán, Số tiền, Loại, Tiền lãi, Đơn vị tiền tệ
    - Add "Xem chi tiết" action navigating to `/settlements/:transactionNumber`
    - Handle loading and error states
    - _Requirements: 11.1, 11.2, 11.3_

  - [x] 5.3 Create SettlementDetailPage (`src/pages/settlements/SettlementDetailPage.jsx`)
    - Use `useParams()` to get `transactionNumber`
    - Use `useQuery` to fetch settlement via `getSettlementByTransactionNumber`
    - Display all SettlementResponse fields in a read-only `Card` layout
    - Handle loading and error states
    - _Requirements: 11.2_

  - [ ]* 5.4 Write unit tests for Settlement pages
    - Test SettlementCreatePage form validation and result card display
    - Test SettlementListPage table rendering and navigation
    - Test SettlementDetailPage data display
    - _Requirements: 10.1, 11.1, 11.2_

- [x] 6. Update routing and navigation
  - [x] 6.1 Update App.jsx with new routes
    - Import all new page components
    - Add routes under the MainLayout Route: `/customers`, `/customers/create`, `/customers/:customerCode`, `/savings-contracts`, `/interest-calculations`, `/settlements/create`, `/settlements`, `/settlements/:transactionNumber`
    - _Requirements: 12.2_

  - [x] 6.2 Update MainLayout.jsx with new sidebar menu items
    - Import required Ant Design icons (UserOutlined, UserAddOutlined, FileProtectOutlined, CalculatorOutlined, DollarOutlined, UnorderedListOutlined)
    - Add menu items: Khách hàng, Thêm khách hàng, Sổ tiết kiệm, Tính lãi, Tất toán, Danh sách tất toán
    - Ensure active menu item highlighting works with the existing `selectedKey` logic
    - _Requirements: 12.1, 12.3_

- [x] 7. Final checkpoint
  - Ensure all pages render correctly, navigation works between all routes, and API calls are wired properly. Ask the user if questions arise.

## Notes

- Tasks marked with `*` are optional and can be skipped for faster MVP
- Each task references specific requirements for traceability
- The design does not include Correctness Properties since this is a pure UI/CRUD feature — no property-based tests are needed
- All page components follow the established patterns from existing pages (AccountListPage, OpenAccountPage)
- Vietnamese labels are used throughout the UI as specified in requirements
- The shared Axios instance handles base URL and error interception

## Task Dependency Graph

```json
{
  "waves": [
    { "id": 0, "tasks": ["1.1", "1.2", "1.3", "1.4"] },
    { "id": 1, "tasks": ["2.1", "2.2", "2.3", "3.1", "4.1", "5.1", "5.2", "5.3"] },
    { "id": 2, "tasks": ["2.4", "3.2", "4.2", "5.4"] },
    { "id": 3, "tasks": ["6.1", "6.2"] }
  ]
}
```
