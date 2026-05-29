import React, { useMemo, useState } from "react";
import {
  Button,
  Card,
  Col,
  DatePicker,
  Form,
  Input,
  InputNumber,
  Modal,
  Popconfirm,
  Row,
  Select,
  Space,
  Table,
  Tag,
  Typography,
  message,
} from "antd";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import dayjs from "dayjs";
import { getProducts } from "../../api/productApi";
import { listAccounts } from "../../api/accountApi";
import {
  createTransaction,
  deleteTransaction,
  getTransactionByTranIdAndDate,
  getTransactions,
  updateTransaction,
} from "../../api/transactionApi";

const { Title, Text } = Typography;

const tenorTypeOptions = [
  { label: "Ngày", value: "DAY" },
  { label: "Tháng", value: "MONTH" },
  { label: "Năm", value: "YEAR" },
];

const payoutOptions = [
  { label: "Cuối kỳ", value: "END_OF_TERM" },
  { label: "Hàng tháng", value: "MONTHLY" },
  { label: "Trả trước", value: "UPFRONT" },
];

export default function TransactionPage() {
  const queryClient = useQueryClient();
  const [customerId, setCustomerId] = useState("");
  const [activeCustomerId, setActiveCustomerId] = useState("");
  const [createForm] = Form.useForm();
  const [searchForm] = Form.useForm();
  const [editForm] = Form.useForm();
  const [editingRecord, setEditingRecord] = useState(null);

  const { data: products = [], isLoading: productsLoading } = useQuery({
    queryKey: ["products"],
    queryFn: getProducts,
  });

  const activeProducts = useMemo(() => products.filter((item) => item.active), [products]);

  const {
    data: paymentAccounts = [],
    isFetching: accountsLoading,
    isError: accountsError,
  } = useQuery({
    queryKey: ["accounts", activeCustomerId],
    queryFn: () => listAccounts(activeCustomerId),
    enabled: !!activeCustomerId,
  });

  const { data: transactions = [], isFetching: transactionsLoading } = useQuery({
    queryKey: ["transactions"],
    queryFn: getTransactions,
  });

  const createMutation = useMutation({
    mutationFn: createTransaction,
    onSuccess: (data) => {
      message.success(`Tạo giao dịch thành công. TranId: ${data.tranId}`);
      createForm.resetFields(["requestUuid", "depositAmount", "tenorValue"]);
      queryClient.invalidateQueries({ queryKey: ["transactions"] });
    },
    onError: (err) => message.error(err?.message || err?.error_description || err?.error || "Không thể tạo giao dịch"),
  });

  const searchMutation = useMutation({
    mutationFn: getTransactionByTranIdAndDate,
    onSuccess: (data) => {
      Modal.info({
        title: "Kết quả tra cứu bút toán",
        content: (
          <div>
            <p><b>AcctId:</b> {data.acctId}</p>
            <p><b>AcctCurr:</b> {data.acctCurr}</p>
            <p><b>TranDate:</b> {data.tranDate}</p>
            <p><b>TranId:</b> {data.tranId}</p>
            <p><b>DueDate:</b> {data.dueDate}</p>
            <p><b>OpenDate:</b> {data.openDate}</p>
          </div>
        ),
      });
    },
    onError: (err) => message.error(err?.message || "Không tìm thấy giao dịch"),
  });

  const updateMutation = useMutation({
    mutationFn: updateTransaction,
    onSuccess: () => {
      message.success("Cập nhật giao dịch thành công");
      setEditingRecord(null);
      queryClient.invalidateQueries({ queryKey: ["transactions"] });
    },
    onError: (err) => message.error(err?.message || "Không thể cập nhật giao dịch"),
  });

  const deleteMutation = useMutation({
    mutationFn: deleteTransaction,
    onSuccess: () => {
      message.success("Xóa giao dịch thành công");
      queryClient.invalidateQueries({ queryKey: ["transactions"] });
    },
    onError: (err) => message.error(err?.message || "Không thể xóa giao dịch"),
  });

  const onLoadAccounts = () => {
    if (!customerId.trim()) {
      message.warning("Vui lòng nhập Customer ID");
      return;
    }
    createForm.setFieldsValue({ paymentAccount: undefined });
    setActiveCustomerId(customerId.trim());
  };

  const onSelectProduct = (productCode) => {
    const selectedProduct = activeProducts.find((item) => item.productCode === productCode);
    if (!selectedProduct) return;

    createForm.setFieldsValue({
      currency: selectedProduct.currency,
      tenorValue: selectedProduct.tenorMonths,
      tenorType: "MONTH",
      interestRate: selectedProduct.interestRate,
      productType: selectedProduct.productCode,
    });
  };

  const onCreate = (values) => {
    createMutation.mutate(values);
  };

  const onSearch = (values) => {
    searchMutation.mutate({
      tranId: values.tranId,
      tranDate: values.tranDate.format("YYYY-MM-DD"),
    });
  };

  const openEdit = (record) => {
    setEditingRecord(record);
    editForm.setFieldsValue({
      paymentAccount: "",
      currency: record.acctCurr,
      depositAmount: 1000000,
      tenorValue: 1,
      tenorType: "MONTH",
      productType: "",
      interestRate: 1,
      interestPayoutMethod: "END_OF_TERM",
    });
  };

  const onEditSubmit = () => {
    editForm
      .validateFields()
      .then((values) => {
        updateMutation.mutate({ tranId: editingRecord.tranId, payload: values });
      })
      .catch(() => {});
  };

  const columns = [
    {
      title: "TranId",
      dataIndex: "tranId",
      key: "tranId",
      render: (value) => <Tag color="blue">{value}</Tag>,
    },
    { title: "AcctId", dataIndex: "acctId", key: "acctId" },
    { title: "Loại tiền", dataIndex: "acctCurr", key: "acctCurr" },
    { title: "Ngày hạch toán", dataIndex: "tranDate", key: "tranDate" },
    { title: "Ngày đến hạn", dataIndex: "dueDate", key: "dueDate" },
    { title: "Ngày mở", dataIndex: "openDate", key: "openDate" },
    {
      title: "Hành động",
      key: "actions",
      render: (_, record) => (
        <Space>
          <Button onClick={() => openEdit(record)}>Sửa</Button>
          <Popconfirm
            title="Xóa giao dịch"
            description={`Bạn chắc chắn muốn xóa TranId ${record.tranId}?`}
            onConfirm={() => deleteMutation.mutate(record.tranId)}
            okText="Xóa"
            cancelText="Hủy"
          >
            <Button danger>Xóa</Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <Space direction="vertical" size={16} style={{ width: "100%" }}>
      <Title level={3} style={{ marginBottom: 0 }}>
        Giao dịch tiết kiệm
      </Title>
      <Text type="secondary">
        Form mở giao dịch lấy dữ liệu từ Account Service (tài khoản thanh toán) và Product Service (sản phẩm tiết kiệm).
      </Text>

      <Card title="B1 - Nạp tài khoản thanh toán theo Customer ID">
        <Space wrap>
          <Input
            placeholder="Nhập Customer ID, ví dụ CUST001"
            value={customerId}
            onChange={(e) => setCustomerId(e.target.value)}
            style={{ width: 280 }}
          />
          <Button type="primary" onClick={onLoadAccounts} loading={accountsLoading}>
            Tải tài khoản thanh toán
          </Button>
          {activeCustomerId && (
            <Tag color="green">
              Customer: {activeCustomerId} — {paymentAccounts.length} tài khoản
            </Tag>
          )}
        </Space>
        {activeCustomerId && !accountsLoading && !accountsError && paymentAccounts.length === 0 && (
          <Text type="warning" style={{ display: "block", marginTop: 8 }}>
            Không tìm thấy tài khoản cho Customer ID này.
          </Text>
        )}
      </Card>

      <Card title="B2 - Mở giao dịch tiết kiệm">
        <Form
          form={createForm}
          layout="vertical"
          onFinish={onCreate}
          initialValues={{
            requestUuid: crypto.randomUUID(),
            tenorType: "MONTH",
            interestPayoutMethod: "END_OF_TERM",
          }}
        >
          <Row gutter={16}>
            <Col span={8}>
              <Form.Item name="requestUuid" label="Request UUID" rules={[{ required: true }]}>
                <Input />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="paymentAccount"
                label="Tài khoản thanh toán"
                rules={[{ required: true, message: "Vui lòng chọn tài khoản thanh toán" }]}
              >
                <Select
                  placeholder="Chọn từ accountservicebank"
                  loading={accountsLoading}
                  showSearch
                  optionFilterProp="label"
                  listHeight={320}
                  options={paymentAccounts.map((item) => ({
                    label: `${item.acctId} - ${item.accountName} (${item.currency}, ${Number(item.balance).toLocaleString()} - ${item.status})`,
                    value: item.acctId,
                    disabled: item.status !== "ACTIVE",
                  }))}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item label="Sản phẩm tiết kiệm" rules={[{ required: true }]}>
                <Select
                  placeholder="Chọn từ productservicebank"
                  loading={productsLoading}
                  onChange={onSelectProduct}
                  options={activeProducts.map((item) => ({
                    label: `${item.productCode} - ${item.productName} (${item.tenorMonths}T, ${item.interestRate}%)`,
                    value: item.productCode,
                  }))}
                />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={8}>
              <Form.Item name="currency" label="Loại tiền" rules={[{ required: true }]}>
                <Input />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="depositAmount"
                label="Số tiền gửi"
                rules={[{ required: true, message: "Nhập số tiền gửi" }]}
              >
                <InputNumber min={1} style={{ width: "100%" }} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="productType" label="Loại sản phẩm" rules={[{ required: true }]}>
                <Input />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={8}>
              <Form.Item name="tenorValue" label="Kỳ hạn" rules={[{ required: true }]}>
                <InputNumber min={1} style={{ width: "100%" }} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="tenorType" label="Loại kỳ hạn" rules={[{ required: true }]}>
                <Select options={tenorTypeOptions} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="interestRate" label="Lãi suất" rules={[{ required: true }]}>
                <InputNumber min={0.0001} step={0.0001} style={{ width: "100%" }} />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={8}>
              <Form.Item
                name="interestPayoutMethod"
                label="Phương thức lãnh lãi"
                rules={[{ required: true }]}
              >
                <Select options={payoutOptions} />
              </Form.Item>
            </Col>
          </Row>

          <Button type="primary" htmlType="submit" loading={createMutation.isPending}>
            Tạo giao dịch
          </Button>
        </Form>
      </Card>

      <Card title="B3 - Tra cứu theo số bút toán">
        <Form form={searchForm} layout="inline" onFinish={onSearch}>
          <Form.Item name="tranId" rules={[{ required: true, message: "Nhập TranId" }]}>
            <Input placeholder="TranId (6 số)" />
          </Form.Item>
          <Form.Item name="tranDate" rules={[{ required: true, message: "Chọn ngày hạch toán" }]}>
            <DatePicker format="YYYY-MM-DD" />
          </Form.Item>
          <Form.Item>
            <Button htmlType="submit" type="primary" loading={searchMutation.isPending}>
              Tra cứu
            </Button>
          </Form.Item>
        </Form>
      </Card>

      <Card title="B4 - Danh sách toàn bộ giao dịch">
        <Table
          rowKey="tranId"
          columns={columns}
          dataSource={transactions}
          loading={transactionsLoading}
          pagination={{ pageSize: 8 }}
        />
      </Card>

      <Modal
        title={`Cập nhật giao dịch ${editingRecord?.tranId ?? ""}`}
        open={!!editingRecord}
        onCancel={() => setEditingRecord(null)}
        onOk={onEditSubmit}
        confirmLoading={updateMutation.isPending}
      >
        <Form form={editForm} layout="vertical">
          <Form.Item name="paymentAccount" label="Tài khoản thanh toán" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item name="currency" label="Loại tiền" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item name="depositAmount" label="Số tiền gửi" rules={[{ required: true }]}>
            <InputNumber min={1} style={{ width: "100%" }} />
          </Form.Item>
          <Form.Item name="tenorValue" label="Kỳ hạn" rules={[{ required: true }]}>
            <InputNumber min={1} style={{ width: "100%" }} />
          </Form.Item>
          <Form.Item name="tenorType" label="Loại kỳ hạn" rules={[{ required: true }]}>
            <Select options={tenorTypeOptions} />
          </Form.Item>
          <Form.Item name="productType" label="Loại sản phẩm" rules={[{ required: true }]}>
            <Input />
          </Form.Item>
          <Form.Item name="interestRate" label="Lãi suất" rules={[{ required: true }]}>
            <InputNumber min={0.0001} step={0.0001} style={{ width: "100%" }} />
          </Form.Item>
          <Form.Item
            name="interestPayoutMethod"
            label="Phương thức lãnh lãi"
            rules={[{ required: true }]}
          >
            <Select options={payoutOptions} />
          </Form.Item>
        </Form>
      </Modal>
    </Space>
  );
}
