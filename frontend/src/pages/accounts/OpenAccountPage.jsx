import React from "react";
import { Form, Input, InputNumber, Button, Select, message, Card } from "antd";
import { useMutation } from "@tanstack/react-query";
import { useNavigate } from "react-router-dom";
import { openAccount } from "../../api/accountApi";

export default function OpenAccountPage() {
  const navigate = useNavigate();
  const [form] = Form.useForm();

  const mutation = useMutation({
    mutationFn: openAccount,
    onSuccess: (data) => {
      message.success(`Mở tài khoản thành công! Số TK: ${data.acctId}`);
      navigate(`/accounts/${data.acctId}`);
    },
    onError: (err) => message.error(err.message || "Lỗi khi mở tài khoản")
  });

  const onFinish = (values) => {
    const payload = {
      customerId: values.customerId,
      accountName: values.accountName,
      currency: values.currency,
      balance: values.balance,
      status: values.status
    };
    mutation.mutate(payload);
  };

  return (
    <Card title="Mở Tài Khoản Thanh Toán" style={{ maxWidth: 600, margin: "0 auto" }}>
      <Form form={form} layout="vertical" onFinish={onFinish}>
        <Form.Item label="Mã Khách Hàng (Customer ID)" name="customerId" rules={[{ required: true, message: "Vui lòng nhập Customer ID" }]}>
          <Input placeholder="Ví dụ: CUS001" />
        </Form.Item>

        <Form.Item label="Tên tài khoản" name="accountName" rules={[{ required: true, message: "Vui lòng nhập tên tài khoản" }]}>
          <Input placeholder="Ví dụ: Tài khoản thanh toán" />
        </Form.Item>

        <Form.Item label="Số dư" name="balance" rules={[{ required: true, type: "number", min: 0, message: "Số dư không hợp lệ" }]}>
          <InputNumber formatter={value => `${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',')} parser={value => value.replace(/\$\s?|(,*)/g, '')} style={{ width: "100%" }} />
        </Form.Item>

        <Form.Item label="Đơn Vị Tiền Tệ" name="currency" initialValue="VND" rules={[{ required: true }]}>
          <Select>
            <Select.Option value="VND">VND</Select.Option>
            <Select.Option value="USD">USD</Select.Option>
          </Select>
        </Form.Item>

        <Form.Item label="Trạng thái" name="status" initialValue="ACTIVE" rules={[{ required: true }]}>
          <Select>
            <Select.Option value="ACTIVE">ACTIVE</Select.Option>
            <Select.Option value="FROZEN">FROZEN</Select.Option>
            <Select.Option value="PENDING_APPROVAL">PENDING_APPROVAL</Select.Option>
            <Select.Option value="CLOSED">CLOSED</Select.Option>
          </Select>
        </Form.Item>

        <Form.Item>
          <Button type="primary" htmlType="submit" loading={mutation.isPending} block>
            Xác Nhận Mở Tài Khoản
          </Button>
        </Form.Item>
      </Form>
    </Card>
  );
}
