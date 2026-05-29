import React, { useState, useEffect } from "react";
import { useParams, useNavigate } from "react-router-dom";
import {
  Card,
  Descriptions,
  Form,
  Input,
  Select,
  DatePicker,
  Button,
  Spin,
  message,
  Space,
} from "antd";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { getCustomerByCode, updateCustomer } from "../../api/customerApi";
import dayjs from "dayjs";

export default function CustomerDetailPage() {
  const { customerCode } = useParams();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const [isEditing, setIsEditing] = useState(false);
  const [form] = Form.useForm();

  const {
    data: customer,
    isLoading,
    error,
  } = useQuery({
    queryKey: ["customer", customerCode],
    queryFn: () => getCustomerByCode(customerCode),
  });

  useEffect(() => {
    if (customer && isEditing) {
      form.setFieldsValue({
        ...customer,
        dateOfBirth: customer.dateOfBirth ? dayjs(customer.dateOfBirth) : null,
      });
    }
  }, [customer, isEditing, form]);

  const mutation = useMutation({
    mutationFn: (payload) => updateCustomer({ customerCode, payload }),
    onSuccess: () => {
      message.success("Cập nhật khách hàng thành công!");
      setIsEditing(false);
      queryClient.invalidateQueries({ queryKey: ["customer", customerCode] });
    },
    onError: (err) => {
      message.error(err.message || "Lỗi khi cập nhật khách hàng");
    },
  });

  const onFinish = (values) => {
    const payload = {
      ...values,
      dateOfBirth: values.dateOfBirth
        ? values.dateOfBirth.format("YYYY-MM-DD")
        : null,
    };
    mutation.mutate(payload);
  };

  const handleEdit = () => {
    setIsEditing(true);
  };

  const handleCancel = () => {
    setIsEditing(false);
    form.resetFields();
  };

  if (isLoading) {
    return (
      <div style={{ textAlign: "center", padding: 50 }}>
        <Spin size="large" />
      </div>
    );
  }

  if (error) {
    return (
      <Card title="Lỗi">
        Không tìm thấy khách hàng hoặc hệ thống xảy ra sự cố.
      </Card>
    );
  }

  if (isEditing) {
    return (
      <Card
        title={`Chỉnh sửa khách hàng: ${customerCode}`}
        extra={
          <Button onClick={() => navigate(-1)}>Quay lại</Button>
        }
        style={{ maxWidth: 700, margin: "0 auto" }}
      >
        <Form form={form} layout="vertical" onFinish={onFinish}>
          <Form.Item
            label="Tên khách hàng"
            name="customerName"
            rules={[{ required: true, message: "Vui lòng nhập tên khách hàng" }]}
          >
            <Input />
          </Form.Item>

          <Form.Item
            label="Số giấy tờ"
            name="documentNumber"
            rules={[{ required: true, message: "Vui lòng nhập số giấy tờ" }]}
          >
            <Input />
          </Form.Item>

          <Form.Item
            label="Loại giấy tờ"
            name="documentType"
            rules={[{ required: true, message: "Vui lòng chọn loại giấy tờ" }]}
          >
            <Select>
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
            <Select>
              <Select.Option value="INDIVIDUAL">INDIVIDUAL</Select.Option>
              <Select.Option value="CORPORATE">CORPORATE</Select.Option>
            </Select>
          </Form.Item>

          <Form.Item
            label="Ngày sinh"
            name="dateOfBirth"
            rules={[{ required: true, message: "Vui lòng chọn ngày sinh" }]}
          >
            <DatePicker style={{ width: "100%" }} format="YYYY-MM-DD" />
          </Form.Item>

          <Form.Item label="Nơi sinh" name="placeOfBirth">
            <Input />
          </Form.Item>

          <Form.Item
            label="Giới tính"
            name="gender"
            rules={[{ required: true, message: "Vui lòng chọn giới tính" }]}
          >
            <Select>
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
            <Input />
          </Form.Item>

          <Form.Item
            label="Số điện thoại"
            name="phone"
            rules={[{ required: true, message: "Vui lòng nhập số điện thoại" }]}
          >
            <Input />
          </Form.Item>

          <Form.Item label="Email" name="email">
            <Input />
          </Form.Item>

          <Form.Item>
            <Space>
              <Button
                type="primary"
                htmlType="submit"
                loading={mutation.isPending}
              >
                Lưu thay đổi
              </Button>
              <Button onClick={handleCancel}>Hủy</Button>
            </Space>
          </Form.Item>
        </Form>
      </Card>
    );
  }

  return (
    <Card
      title={`Chi tiết khách hàng: ${customerCode}`}
      extra={
        <Space>
          <Button type="primary" onClick={handleEdit}>
            Chỉnh sửa
          </Button>
          <Button onClick={() => navigate(-1)}>Quay lại</Button>
        </Space>
      }
    >
      <Descriptions bordered column={1}>
        <Descriptions.Item label="Mã khách hàng">
          {customer.customerCode}
        </Descriptions.Item>
        <Descriptions.Item label="Tên khách hàng">
          {customer.customerName}
        </Descriptions.Item>
        <Descriptions.Item label="Số giấy tờ">
          {customer.documentNumber}
        </Descriptions.Item>
        <Descriptions.Item label="Loại giấy tờ">
          {customer.documentType}
        </Descriptions.Item>
        <Descriptions.Item label="Loại khách hàng">
          {customer.customerType}
        </Descriptions.Item>
        <Descriptions.Item label="Ngày sinh">
          {customer.dateOfBirth}
        </Descriptions.Item>
        <Descriptions.Item label="Nơi sinh">
          {customer.placeOfBirth || "—"}
        </Descriptions.Item>
        <Descriptions.Item label="Giới tính">
          {customer.gender}
        </Descriptions.Item>
        <Descriptions.Item label="Địa chỉ">
          {customer.address}
        </Descriptions.Item>
        <Descriptions.Item label="Số điện thoại">
          {customer.phone}
        </Descriptions.Item>
        <Descriptions.Item label="Email">
          {customer.email || "—"}
        </Descriptions.Item>
        <Descriptions.Item label="Trạng thái">
          {customer.status}
        </Descriptions.Item>
        <Descriptions.Item label="Ngày tạo">
          {customer.createdDate}
        </Descriptions.Item>
      </Descriptions>
    </Card>
  );
}
