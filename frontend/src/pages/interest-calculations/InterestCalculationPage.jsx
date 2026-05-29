import React, { useState } from "react";
import { Form, Input, DatePicker, Button, Card, Descriptions, message } from "antd";
import { useMutation } from "@tanstack/react-query";
import { calculateInterest } from "../../api/interestCalculationApi";

export default function InterestCalculationPage() {
  const [form] = Form.useForm();
  const [result, setResult] = useState(null);

  const mutation = useMutation({
    mutationFn: calculateInterest,
    onSuccess: (data) => {
      setResult(data);
    },
    onError: (err) => {
      message.error(err.message || "Lỗi khi tính lãi");
    },
  });

  const onFinish = (values) => {
    const payload = {
      savingsAccount: values.savingsAccount,
      settlementDate: values.settlementDate.format("YYYY-MM-DD"),
    };
    mutation.mutate(payload);
  };

  return (
    <div style={{ maxWidth: 700, margin: "0 auto" }}>
      <Card title="Tính Lãi Tiết Kiệm" style={{ marginBottom: 24 }}>
        <Form form={form} layout="vertical" onFinish={onFinish}>
          <Form.Item
            label="Số TK tiết kiệm"
            name="savingsAccount"
            rules={[{ required: true, message: "Vui lòng nhập số TK tiết kiệm" }]}
          >
            <Input placeholder="Nhập số tài khoản tiết kiệm" />
          </Form.Item>

          <Form.Item
            label="Ngày tất toán"
            name="settlementDate"
            rules={[{ required: true, message: "Vui lòng chọn ngày tất toán" }]}
          >
            <DatePicker style={{ width: "100%" }} />
          </Form.Item>

          <Form.Item>
            <Button
              type="primary"
              htmlType="submit"
              loading={mutation.isPending}
              block
            >
              Tính Lãi
            </Button>
          </Form.Item>
        </Form>
      </Card>

      {result && (
        <Card title={result.earlySettlement ? "Kết Quả Tính Lãi (Tất toán trước hạn)" : "Kết Quả Tính Lãi (Đúng hạn)"}>
          <Descriptions column={1} bordered>
            <Descriptions.Item label="Số TK tiết kiệm">
              {result.savingsAccount}
            </Descriptions.Item>
            <Descriptions.Item label="Số tiền gốc">
              {result.principalAmount?.toLocaleString()} VND
            </Descriptions.Item>
            <Descriptions.Item label="Lãi suất áp dụng">
              {result.earlySettlement ? "0.3% / ngày (tất toán trước hạn)" : `${result.annualInterestRate}% / năm`}
            </Descriptions.Item>
            <Descriptions.Item label="Ngày mở">
              {result.openDate}
            </Descriptions.Item>
            <Descriptions.Item label="Ngày tất toán">
              {result.settlementDate}
            </Descriptions.Item>
            <Descriptions.Item label="Số ngày gửi">
              {result.depositDays} ngày
            </Descriptions.Item>
            <Descriptions.Item label="Số tháng gửi">
              {result.depositMonths} tháng
            </Descriptions.Item>
            <Descriptions.Item label="Loại tất toán">
              <span style={{ color: result.earlySettlement ? "#ff4d4f" : "#52c41a", fontWeight: "bold" }}>
                {result.earlySettlement ? "⚠️ Trước hạn" : "✅ Đúng hạn"}
              </span>
            </Descriptions.Item>
            <Descriptions.Item label="Tiền lãi">
              <span style={{ fontSize: "16px", fontWeight: "bold", color: "#1890ff" }}>
                {result.interestAmount?.toLocaleString()} VND
              </span>
            </Descriptions.Item>
          </Descriptions>
          {result.earlySettlement && (
            <div style={{ marginTop: 12, padding: 12, background: "#fff7e6", borderRadius: 4, border: "1px solid #ffd591" }}>
              <strong>Công thức:</strong> Tiền lãi = Số tiền gốc × 0.3% × Số ngày gửi = {result.principalAmount?.toLocaleString()} × 0.003 × {result.depositDays} = <strong>{result.interestAmount?.toLocaleString()} VND</strong>
            </div>
          )}
        </Card>
      )}
    </div>
  );
}
