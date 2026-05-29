# Requirements Document

## Introduction

This feature adds frontend pages for 4 new backend microservices (Customer, Savings Contract, Interest Calculation, Settlement) to the existing React + Vite banking application. The pages follow the same patterns as existing pages (AccountListPage, OpenAccountPage, TransactionListPage) using Ant Design components, React Query for data fetching, and Vietnamese UI labels. Each service gets an API file in `src/api/` and page components in `src/pages/{feature}/`, with corresponding menu items in the MainLayout sidebar.

## Glossary

- **Frontend_App**: The React + Vite single-page application located in `frontend/` using React 19, React Router 7, Ant Design 6, @tanstack/react-query 5, and Axios
- **API_Layer**: JavaScript modules in `src/api/` that wrap Axios calls to backend services through the shared Axios instance (`src/api/axios.js`)
- **Customer_Page**: React page components in `src/pages/customers/` for managing customer records
- **Savings_Contract_Page**: React page components in `src/pages/savings-contracts/` for viewing and managing savings contracts
- **Interest_Calculation_Page**: React page component in `src/pages/interest-calculations/` for calculating interest on savings accounts
- **Settlement_Page**: React page components in `src/pages/settlements/` for creating and viewing settlement transactions
- **MainLayout**: The shared layout component (`src/layouts/MainLayout.jsx`) containing the sidebar navigation menu
- **React_Query**: The @tanstack/react-query library used for server state management (fetching, caching, mutations)
- **Ant_Design**: The UI component library (antd v6) providing Card, Form, Table, Button, Tag, message, Modal, Select, DatePicker, InputNumber components

## Requirements

### Requirement 1: Customer API Layer

**User Story:** As a developer, I want an API module for the Customer Service, so that page components can communicate with the customer backend.

#### Acceptance Criteria

1. THE API_Layer SHALL export functions for creating a customer (POST), listing all customers (GET), getting a customer by customerCode (GET), updating a customer (PUT), and soft-deleting a customer (DELETE) using the base path `/api/v1/customers`
2. WHEN the backend returns an error response, THE API_Layer SHALL reject the promise with the error data from the response
3. THE API_Layer SHALL use the shared Axios instance from `src/api/axios.js` for all HTTP requests

### Requirement 2: Customer List Page

**User Story:** As a bank operator, I want to view a list of all customers, so that I can find and manage customer records.

#### Acceptance Criteria

1. WHEN the Customer_Page list is loaded, THE Frontend_App SHALL fetch and display all customers in a table with columns: Mã KH (customerCode), Tên KH (customerName), Số giấy tờ (documentNumber), Loại giấy tờ (documentType), Loại KH (customerType), Số điện thoại (phone), Trạng thái (status)
2. THE Customer_Page SHALL display the status field as a colored Tag component with green for ACTIVE and red for CLOSED
3. WHEN the operator clicks a customer row action, THE Customer_Page SHALL navigate to the customer detail view
4. WHEN the operator clicks the delete action on an ACTIVE customer, THE Customer_Page SHALL show a confirmation Modal and upon confirmation call the soft-delete API and refresh the list
5. WHEN the API returns an error during data fetching, THE Customer_Page SHALL display an error message using the Ant Design message component

### Requirement 3: Customer Create Page

**User Story:** As a bank operator, I want to create a new customer, so that the bank can onboard new clients.

#### Acceptance Criteria

1. THE Customer_Page create form SHALL include fields: Tên khách hàng (customerName, required), Số giấy tờ (documentNumber, required), Loại giấy tờ (documentType, required Select with CMND/CCCD/PASSPORT), Loại khách hàng (customerType, required Select with INDIVIDUAL/CORPORATE), Ngày sinh (dateOfBirth, required DatePicker), Nơi sinh (placeOfBirth, optional), Giới tính (gender, required Select with MALE/FEMALE/OTHER), Địa chỉ (address, required), Số điện thoại (phone, required), Email (email, optional)
2. WHEN the operator submits a valid form, THE Customer_Page SHALL call the create customer API and display a success message with the returned customerCode
3. IF the API returns a validation error, THEN THE Customer_Page SHALL display the error message using the Ant Design message component
4. WHEN the customer is created successfully, THE Customer_Page SHALL reset the form fields

### Requirement 4: Customer Detail Page

**User Story:** As a bank operator, I want to view and edit a customer's details, so that I can keep customer information up to date.

#### Acceptance Criteria

1. WHEN the Customer_Page detail view is loaded with a customerCode parameter, THE Frontend_App SHALL fetch and display all customer fields in a read-only Card layout
2. WHEN the operator clicks the edit button, THE Customer_Page SHALL switch to an editable Form pre-filled with current customer data
3. WHEN the operator submits the edit form with valid data, THE Customer_Page SHALL call the update customer API and display a success message
4. IF the API returns an error during update, THEN THE Customer_Page SHALL display the error message and retain the form data

### Requirement 5: Savings Contract API Layer

**User Story:** As a developer, I want an API module for the Savings Contract Service, so that page components can communicate with the savings contract backend.

#### Acceptance Criteria

1. THE API_Layer SHALL export functions for listing all savings contracts (GET), listing by acctId filter (GET with query param), updating a savings contract (PUT), and soft-deleting a savings contract (DELETE) using the base path `/api/v1/savings-contracts`
2. WHEN the backend returns an error response, THE API_Layer SHALL reject the promise with the error data from the response
3. THE API_Layer SHALL use the shared Axios instance from `src/api/axios.js` for all HTTP requests

### Requirement 6: Savings Contract List Page

**User Story:** As a bank operator, I want to view savings contracts, so that I can monitor active savings accounts.

#### Acceptance Criteria

1. THE Savings_Contract_Page SHALL display a search input for filtering by Số tài khoản thanh toán (acctId)
2. WHEN the operator enters an acctId and submits the search, THE Savings_Contract_Page SHALL fetch and display matching savings contracts in a table with columns: Số TK tiết kiệm (savingsAccount), Loại sản phẩm (productType), Kỳ hạn (term + termType), Lãi suất (interestRate), Phương thức trả lãi (interestPaymentMethod), Ngày mở (openDate), Ngày đáo hạn (dueDate), Trạng thái (status)
3. WHEN no acctId filter is provided, THE Savings_Contract_Page SHALL fetch and display all savings contracts
4. THE Savings_Contract_Page SHALL display the status field as a colored Tag component with green for ACTIVE and red for CLOSED
5. WHEN the operator clicks the delete action on an ACTIVE savings contract, THE Savings_Contract_Page SHALL show a confirmation Modal and upon confirmation call the soft-delete API and refresh the list
6. WHEN the API returns an error during data fetching, THE Savings_Contract_Page SHALL display an error message using the Ant Design message component

### Requirement 7: Interest Calculation API Layer

**User Story:** As a developer, I want an API module for the Interest Calculation Service, so that page components can communicate with the interest calculation backend.

#### Acceptance Criteria

1. THE API_Layer SHALL export a function for calculating interest (POST) using the base path `/api/v1/interest-calculations` accepting savingsAccount and settlementDate as input
2. WHEN the backend returns an error response, THE API_Layer SHALL reject the promise with the error data from the response
3. THE API_Layer SHALL use the shared Axios instance from `src/api/axios.js` for all HTTP requests

### Requirement 8: Interest Calculation Page

**User Story:** As a bank operator, I want to calculate interest for a savings account, so that I can determine the accrued interest before settlement.

#### Acceptance Criteria

1. THE Interest_Calculation_Page SHALL display a form with fields: Số TK tiết kiệm (savingsAccount, required Input) and Ngày tất toán (settlementDate, required DatePicker)
2. WHEN the operator submits the form with valid data, THE Interest_Calculation_Page SHALL call the interest calculation API and display the result in a Card showing: Số TK tiết kiệm (savingsAccount), Số tiền gốc (principalAmount), Lãi suất năm (annualInterestRate), Ngày mở (openDate), Ngày tất toán (settlementDate), Số tháng gửi (depositMonths), Tiền lãi (interestAmount)
3. IF the API returns an error, THEN THE Interest_Calculation_Page SHALL display the error message using the Ant Design message component
4. WHILE the API request is in progress, THE Interest_Calculation_Page SHALL display a loading state on the submit button

### Requirement 9: Settlement API Layer

**User Story:** As a developer, I want an API module for the Settlement Service, so that page components can communicate with the settlement backend.

#### Acceptance Criteria

1. THE API_Layer SHALL export functions for creating a settlement (POST), listing all settlements (GET), and getting a settlement by transactionNumber (GET) using the base path `/api/v1/settlements`
2. WHEN the backend returns an error response, THE API_Layer SHALL reject the promise with the error data from the response
3. THE API_Layer SHALL use the shared Axios instance from `src/api/axios.js` for all HTTP requests

### Requirement 10: Settlement Create Page

**User Story:** As a bank operator, I want to create a settlement transaction, so that I can close or partially settle a savings account.

#### Acceptance Criteria

1. THE Settlement_Page create form SHALL include fields: Số TK tiết kiệm (savingsAccount, required), Ngày tất toán (settlementDate, required DatePicker), Số TK thanh toán (paymentAccountNumber, required), Số tiền tất toán (settlementAmount, required InputNumber), Loại tất toán (settlementType, required), Mô tả (description, optional), Đơn vị tiền tệ (currency, required Select with VND/USD)
2. WHEN the operator submits a valid form, THE Settlement_Page SHALL call the create settlement API and display a success message with the returned transactionNumber
3. IF the API returns an error, THEN THE Settlement_Page SHALL display the error message using the Ant Design message component
4. WHEN the settlement is created successfully, THE Settlement_Page SHALL display the full settlement result including transactionNumber, executionDate, interestAmount, and updatedBalance in a result Card

### Requirement 11: Settlement List Page

**User Story:** As a bank operator, I want to view all settlement transactions, so that I can track settlement history.

#### Acceptance Criteria

1. WHEN the Settlement_Page list is loaded, THE Frontend_App SHALL fetch and display all settlements in a table with columns: Mã giao dịch (transactionNumber), Số TK tiết kiệm (savingsAccount), Ngày tất toán (settlementDate), Số tiền (settlementAmount), Loại (settlementType), Tiền lãi (interestAmount), Đơn vị tiền tệ (currency)
2. WHEN the operator clicks a settlement row action, THE Settlement_Page SHALL navigate to the settlement detail view showing all fields from the SettlementResponse
3. WHEN the API returns an error during data fetching, THE Settlement_Page SHALL display an error message using the Ant Design message component

### Requirement 12: Navigation and Routing

**User Story:** As a bank operator, I want sidebar menu items and routes for all new pages, so that I can navigate to them easily.

#### Acceptance Criteria

1. THE MainLayout SHALL include menu items for: Khách hàng (customers list), Thêm khách hàng (customer create), Sổ tiết kiệm (savings contracts list), Tính lãi (interest calculation), Tất toán (settlement create), Danh sách tất toán (settlement list)
2. THE Frontend_App SHALL register routes for: /customers, /customers/create, /customers/:customerCode, /savings-contracts, /interest-calculations, /settlements/create, /settlements, /settlements/:transactionNumber
3. WHEN the operator clicks a menu item, THE MainLayout SHALL highlight the active menu item based on the current route path
