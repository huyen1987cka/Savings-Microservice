import React from "react";
import { Form, Input, Button, Select, DatePicker, message, Card } from "antd";
import { useMutation } from "@tanstack/react-query";
import { createCustomer } from "../../api/customerApi";

export default function CustomerCreatePage() {
  const [form] = Form.useForm();

  const mutation = useMutation({
    mutationFn: createCustomer,
    onSuccess: (data) => {
      message.success(`Tạo khách hàng thành công! Mã KH: ${data.customerCode}`);
      form.resetFields();
    },
    onError: (err) => message.error(err.message || "Lỗi khi tạo khách hàng"),
  });

  const onFinish = (values) => {
    const payload = {
      ...values,
      dateOfBirth: values.dateOfBirth
        ? values.dateOfBirth.format("YYYY-MM-DD")
        : undefined,
    };
    mutation.mutate(payload);
  };

  return (
    <Card title="Thêm khách hàng mới" style={{ maxWidth: 600, margin: "0 auto" }}>
      <Form form={form} layout="vertical" onFinish={onFinish}>
        <Form.Item
          label="Tên khách hàng"
          name="customerName"
          rules={[{ required: true, message: "Vui lòng nhập tên khách hàng" }]}
        >
          <Input placeholder="Nhập tên khách hàng" />
        </Form.Item>

        <Form.Item
          label="Số giấy tờ"
          name="documentNumber"
          rules={[{ required: true, message: "Vui lòng nhập số giấy tờ" }]}
        >
          <Input placeholder="Nhập số giấy tờ" />
        </Form.Item>

        <Form.Item
          label="Loại giấy tờ"
          name="documentType"
          rules={[{ required: true, message: "Vui lòng chọn loại giấy tờ" }]}
        >
          <Select placeholder="Chọn loại giấy tờ">
            <Select.Option value="CMND">CMND</Select.Option>
            <Select.Option value="CCCD">CCCD</Select.Option>
            <Select.Option value="PASSPORT">PASSPORT</Select.Option>
          </Select>
        </Form.Item>

        <Form.Item
          label="Loại khách hàng"
          name="customerType"
          rules={[{ required: true, message: "Vui lòng chọn loại khách hàng" }]}
        >
          <Select placeholder="Chọn loại khách hàng">
            <Select.Option value="INDIVIDUAL">INDIVIDUAL</Select.Option>
            <Select.Option value="CORPORATE">CORPORATE</Select.Option>
          </Select>
        </Form.Item>

        <Form.Item
          label="Ngày sinh"
          name="dateOfBirth"
          rules={[{ required: true, message: "Vui lòng chọn ngày sinh" }]}
        >
          <DatePicker style={{ width: "100%" }} placeholder="Chọn ngày sinh" />
        </Form.Item>

        <Form.Item label="Nơi sinh" name="placeOfBirth">
          <Input placeholder="Nhập nơi sinh" />
        </Form.Item>

        <Form.Item
          label="Giới tính"
          name="gender"
          rules={[{ required: true, message: "Vui lòng chọn giới tính" }]}
        >
          <Select placeholder="Chọn giới tính">
            <Select.Option value="MALE">MALE</Select.Option>
            <Select.Option value="FEMALE">FEMALE</Select.Option>
            <Select.Option value="OTHER">OTHER</Select.Option>
          </Select>
        </Form.Item>

        <Form.Item
          label="Địa chỉ"
          name="address"
          rules={[{ required: true, message: "Vui lòng nhập địa chỉ" }]}
        >
          <Input placeholder="Nhập địa chỉ" />
        </Form.Item>

        <Form.Item
          label="Số điện thoại"
          name="phone"
          rules={[{ required: true, message: "Vui lòng nhập số điện thoại" }]}
        >
          <Input placeholder="Nhập số điện thoại" />
        </Form.Item>

        <Form.Item label="Email" name="email">
          <Input placeholder="Nhập email" />
        </Form.Item>

        <Form.Item>
          <Button
            type="primary"
            htmlType="submit"
            loading={mutation.isPending}
            block
          >
            Tạo Khách Hàng
          </Button>
        </Form.Item>
      </Form>
    </Card>
  );
}
