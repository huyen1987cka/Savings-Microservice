import React, { useMemo, useState } from "react";
import { Button, Card, Col, Form, Input, InputNumber, Row, Select, Space, Tag, Typography, message } from "antd";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { getProducts } from "../../api/productApi";
import { listAccounts } from "../../api/accountApi";
import { createTransaction } from "../../api/transactionApi";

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

export default function TransactionCreatePage() {
  const queryClient = useQueryClient();
  const [customerId, setCustomerId] = useState("");
  const [activeCustomerId, setActiveCustomerId] = useState("");
  const [form] = Form.useForm();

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

  const createMutation = useMutation({
    mutationFn: createTransaction,
    onSuccess: (data) => {
      message.success(`Tạo giao dịch thành công. TranId: ${data.tranId}`);
      queryClient.invalidateQueries({ queryKey: ["transactions"] });
      form.setFieldsValue({ requestUuid: crypto.randomUUID() });
      form.resetFields(["depositAmount"]);
    },
    onError: (err) => message.error(err?.message || err?.error_description || err?.error || "Không thể tạo giao dịch"),
  });

  const onLoadAccounts = () => {
    if (!customerId.trim()) {
      message.warning("Vui lòng nhập Customer ID");
      return;
    }
    form.setFieldsValue({ paymentAccount: undefined, customerId: customerId.trim() });
    setActiveCustomerId(customerId.trim());
  };

  const onSelectProduct = (productCode) => {
    const selectedProduct = activeProducts.find((item) => item.productCode === productCode);
    if (!selectedProduct) return;
    form.setFieldsValue({
      currency: selectedProduct.currency,
      tenorValue: selectedProduct.tenorMonths,
      tenorType: "MONTH",
      interestRate: selectedProduct.interestRate,
      productType: selectedProduct.productCode,
    });
  };

  return (
    <Space direction="vertical" size={16} style={{ width: "100%" }}>
      <Title level={3} style={{ marginBottom: 0 }}>Mở giao dịch tiết kiệm</Title>
      <Text type="secondary">Lấy tài khoản thanh toán từ `accountservicebank` và sản phẩm từ `productservicebank`.</Text>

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
            Không tìm thấy tài khoản cho Customer ID này. Hãy mở tài khoản trước tại mục &quot;Mở tài khoản&quot;.
          </Text>
        )}
        {accountsError && (
          <Text type="danger" style={{ display: "block", marginTop: 8 }}>
            Không tải được danh sách tài khoản. Kiểm tra Account Service và Kong.
          </Text>
        )}
      </Card>

      <Card title="B2 - Tạo giao dịch">
        <Form
          form={form}
          layout="vertical"
          onFinish={(values) => createMutation.mutate(values)}
          initialValues={{
            requestUuid: crypto.randomUUID(),
            tenorType: "MONTH",
            interestPayoutMethod: "END_OF_TERM",
          }}
        >
          <Row gutter={16}>
            <Col span={8}><Form.Item name="requestUuid" label="Request UUID" rules={[{ required: true }]}><Input /></Form.Item></Col>
            <Col span={8}><Form.Item name="customerId" label="Mã khách hàng" rules={[{ required: true }]}><Input disabled /></Form.Item></Col>
            <Col span={8}>
              <Form.Item name="paymentAccount" label="Tài khoản thanh toán" rules={[{ required: true }]}>
                <Select
                  placeholder="Chọn tài khoản"
                  loading={accountsLoading}
                  showSearch
                  optionFilterProp="label"
                  listHeight={320}
                  notFoundContent={
                    accountsLoading ? "Đang tải..." : "Không có tài khoản phù hợp"
                  }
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
                  placeholder="Chọn sản phẩm"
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
            <Col span={8}><Form.Item name="currency" label="Loại tiền" rules={[{ required: true }]}><Input /></Form.Item></Col>
            <Col span={8}><Form.Item name="depositAmount" label="Số tiền gửi" rules={[{ required: true }]}><InputNumber min={1} style={{ width: "100%" }} /></Form.Item></Col>
            <Col span={8}><Form.Item name="productType" label="Loại sản phẩm" rules={[{ required: true }]}><Input /></Form.Item></Col>
          </Row>

          <Row gutter={16}>
            <Col span={8}><Form.Item name="tenorValue" label="Kỳ hạn" rules={[{ required: true }]}><InputNumber min={1} style={{ width: "100%" }} /></Form.Item></Col>
            <Col span={8}><Form.Item name="tenorType" label="Loại kỳ hạn" rules={[{ required: true }]}><Select options={tenorTypeOptions} /></Form.Item></Col>
            <Col span={8}><Form.Item name="interestRate" label="Lãi suất" rules={[{ required: true }]}><InputNumber min={0.0001} step={0.0001} style={{ width: "100%" }} /></Form.Item></Col>
          </Row>

          <Row gutter={16}>
            <Col span={8}><Form.Item name="interestPayoutMethod" label="Phương thức lãnh lãi" rules={[{ required: true }]}><Select options={payoutOptions} /></Form.Item></Col>
          </Row>

          <Button type="primary" htmlType="submit" loading={createMutation.isPending}>Tạo giao dịch</Button>
        </Form>
      </Card>
    </Space>
  );
}
