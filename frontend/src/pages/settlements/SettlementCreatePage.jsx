import React, { useState } from "react";
import { Button, Card, Col, DatePicker, Descriptions, Form, Input, InputNumber, Row, Select, Space, Tag, Typography, message } from "antd";
import { useMutation, useQuery } from "@tanstack/react-query";
import { createSettlement } from "../../api/settlementApi";
import { listSavingsContracts } from "../../api/savingsContractApi";
import { listAccounts } from "../../api/accountApi";
import dayjs from "dayjs";

const { Title, Text } = Typography;

const currencyOptions = [
  { label: "VND", value: "VND" },
  { label: "USD", value: "USD" },
];

export default function SettlementCreatePage() {
  const [form] = Form.useForm();
  const [result, setResult] = useState(null);
  const [customerId, setCustomerId] = useState("");
  const [activeCustomerId, setActiveCustomerId] = useState("");

  // Load savings contracts (all, then filter by customerId)
  const { data: allContracts = [], isFetching: contractsLoading } = useQuery({
    queryKey: ["savings-contracts"],
    queryFn: () => listSavingsContracts(""),
    staleTime: 1000 * 60,
  });

  // Filter contracts by customerId
  const savingsContracts = activeCustomerId
    ? allContracts.filter(c => c.customerId === activeCustomerId && c.status === "ACTIVE")
    : [];

  // Load payment accounts by customerId
  const { data: paymentAccounts = [], isFetching: accountsLoading } = useQuery({
    queryKey: ["accounts", activeCustomerId],
    queryFn: () => listAccounts(activeCustomerId),
    enabled: !!activeCustomerId,
    staleTime: 1000 * 60,
  });

  const mutation = useMutation({
    mutationFn: createSettlement,
    onSuccess: (data) => {
      message.success(`Tạo tất toán thành công. Mã giao dịch: ${data.transactionNumber}`);
      setResult(data);
    },
    onError: (err) => {
      message.error(err?.message || err?.error_description || err?.error || "Không thể tạo tất toán");
    },
  });

  const onLoadCustomer = () => {
    if (!customerId.trim()) {
      message.warning("Vui lòng nhập Mã khách hàng");
      return;
    }
    form.setFieldsValue({ savingsAccount: undefined, paymentAccountNumber: undefined, settlementAmount: undefined });
    setActiveCustomerId(customerId.trim());
    setResult(null);
  };

  const onSelectSavingsAccount = (savingsAccount) => {
    const contract = allContracts.find(c => c.savingsAccount === savingsAccount);
    if (contract) {
      form.setFieldsValue({
        settlementAmount: contract.principalAmount,
        currency: contract.currency || "VND",
      });
    }
  };

  const onFinish = (values) => {
    const payload = {
      ...values,
      settlementDate: values.settlementDate.format("YYYY-MM-DD"),
    };
    mutation.mutate(payload);
  };

  return (
    <Space direction="vertical" size={16} style={{ width: "100%" }}>
      <Title level={3} style={{ marginBottom: 0 }}>Tạo tất toán</Title>

      <Card title="B1 - Nhập Mã khách hàng">
        <Space wrap>
          <Input
            placeholder="Nhập Mã khách hàng"
            value={customerId}
            onChange={(e) => setCustomerId(e.target.value)}
            style={{ width: 280 }}
          />
          <Button type="primary" onClick={onLoadCustomer} loading={contractsLoading || accountsLoading}>
            Tải thông tin
          </Button>
          {activeCustomerId && (
            <Tag color="green">
              KH: {activeCustomerId} — {savingsContracts.length} sổ TK, {paymentAccounts.length} TK thanh toán
            </Tag>
          )}
        </Space>
        {activeCustomerId && savingsContracts.length === 0 && !contractsLoading && (
          <Text type="warning" style={{ display: "block", marginTop: 8 }}>
            Không tìm thấy sổ tiết kiệm đang hoạt động cho khách hàng này.
          </Text>
        )}
      </Card>

      <Card title="B2 - Thông tin tất toán">
        <Form form={form} layout="vertical" onFinish={onFinish}>
          <Row gutter={16}>
            <Col span={8}>
              <Form.Item
                name="savingsAccount"
                label="Số TK tiết kiệm"
                rules={[{ required: true, message: "Vui lòng chọn số TK tiết kiệm" }]}
              >
                <Select
                  placeholder="Chọn TK tiết kiệm"
                  loading={contractsLoading}
                  onChange={onSelectSavingsAccount}
                  options={savingsContracts.map((c) => ({
                    label: `${c.savingsAccount} - ${Number(c.principalAmount).toLocaleString()} ${c.currency || "VND"}`,
                    value: c.savingsAccount,
                  }))}
                  disabled={!activeCustomerId}
                />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="settlementDate"
                label="Ngày tất toán"
                rules={[{ required: true, message: "Vui lòng chọn ngày tất toán" }]}
                initialValue={dayjs()}
              >
                <DatePicker style={{ width: "100%" }} disabled format="YYYY-MM-DD" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="paymentAccountNumber"
                label="Số TK thanh toán"
                rules={[{ required: true, message: "Vui lòng chọn số TK thanh toán" }]}
              >
                <Select
                  placeholder="Chọn TK thanh toán"
                  loading={accountsLoading}
                  options={paymentAccounts.map((a) => ({
                    label: `${a.acctId} - ${Number(a.balance).toLocaleString()} ${a.currency}`,
                    value: a.acctId,
                    disabled: a.status !== "ACTIVE",
                  }))}
                  disabled={!activeCustomerId}
                />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={8}>
              <Form.Item
                name="settlementAmount"
                label="Số tiền tất toán"
                rules={[{ required: true, message: "Vui lòng nhập số tiền tất toán" }]}
              >
                <InputNumber min={1} style={{ width: "100%" }} placeholder="Nhập số tiền" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="settlementType"
                label="Loại tất toán"
                rules={[{ required: true, message: "Vui lòng nhập loại tất toán" }]}
                initialValue="TAT_TOAN"
              >
                <Input placeholder="Nhập loại tất toán" />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item
                name="currency"
                label="Đơn vị tiền tệ"
                rules={[{ required: true, message: "Vui lòng chọn đơn vị tiền tệ" }]}
                initialValue="VND"
              >
                <Select placeholder="Chọn đơn vị tiền tệ" options={currencyOptions} />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={8}>
              <Form.Item
                name="description"
                label="Mô tả"
                rules={[{ max: 255, message: "Mô tả không được vượt quá 255 ký tự" }]}
              >
                <Input placeholder="Nhập mô tả (không bắt buộc)" />
              </Form.Item>
            </Col>
          </Row>

          <Button type="primary" htmlType="submit" loading={mutation.isPending} disabled={!activeCustomerId}>
            Tạo tất toán
          </Button>
        </Form>
      </Card>

      {result && (
        <Card title="Kết quả tất toán">
          <Descriptions bordered column={2}>
            <Descriptions.Item label="Mã giao dịch">{result.transactionNumber}</Descriptions.Item>
            <Descriptions.Item label="Ngày thực hiện">{result.executionDate}</Descriptions.Item>
            <Descriptions.Item label="Tiền lãi">{result.interestAmount?.toLocaleString()} VND</Descriptions.Item>
            <Descriptions.Item label="Số dư TK thanh toán">{result.updatedBalance?.toLocaleString()} VND</Descriptions.Item>
          </Descriptions>
        </Card>
      )}
    </Space>
  );
}
