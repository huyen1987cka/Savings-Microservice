import React, { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { Card, Table, Tag, Space, Button, Modal, message } from "antd";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { listCustomers, deleteCustomer } from "../../api/customerApi";

export default function CustomerListPage() {
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const { data: customers = [], isFetching, isError } = useQuery({
    queryKey: ["customers"],
    queryFn: listCustomers,
    staleTime: 1000 * 60,
    retry: 1,
  });

  useEffect(() => {
    if (isError) {
      message.error("Có lỗi khi tải danh sách khách hàng.");
    }
  }, [isError]);

  const deleteMutation = useMutation({
    mutationFn: (customerCode) => deleteCustomer(customerCode),
    onSuccess: () => {
      message.success("Xóa khách hàng thành công.");
      queryClient.invalidateQueries(["customers"]);
    },
    onError: (err) => {
      message.error(err.message || "Không thể xóa khách hàng.");
    },
  });

  const handleDelete = (customerCode) => {
    Modal.confirm({
      title: "Xác nhận xóa",
      content: `Bạn có chắc chắn muốn xóa khách hàng ${customerCode}?`,
      okText: "Xóa",
      cancelText: "Hủy",
      okType: "danger",
      onOk: () => deleteMutation.mutateAsync(customerCode),
    });
  };

  const columns = [
    {
      title: "Mã KH",
      dataIndex: "customerCode",
      key: "customerCode",
    },
    {
      title: "Tên KH",
      dataIndex: "customerName",
      key: "customerName",
    },
    {
      title: "Số giấy tờ",
      dataIndex: "documentNumber",
      key: "documentNumber",
    },
    {
      title: "Loại giấy tờ",
      dataIndex: "documentType",
      key: "documentType",
    },
    {
      title: "Loại KH",
      dataIndex: "customerType",
      key: "customerType",
    },
    {
      title: "Số điện thoại",
      dataIndex: "phone",
      key: "phone",
    },
    {
      title: "Trạng thái",
      dataIndex: "status",
      key: "status",
      render: (status) => {
        const color = status === "ACTIVE" ? "green" : "red";
        const text = status === "ACTIVE" ? "Hoạt động" : "Đã đóng";
        return <Tag color={color}>{text}</Tag>;
      },
    },
    {
      title: "Hành động",
      key: "actions",
      render: (_, record) => (
        <Space>
          <Button type="link" onClick={() => navigate(`/customers/${record.customerCode}`)}>
            Xem chi tiết
          </Button>
          {record.status === "ACTIVE" && (
            <Button type="link" danger onClick={() => handleDelete(record.customerCode)}>
              Xóa
            </Button>
          )}
        </Space>
      ),
    },
  ];

  return (
    <Card title="Danh sách khách hàng" style={{ maxWidth: 1200, margin: "0 auto" }}>
      <Table
        rowKey="customerCode"
        columns={columns}
        dataSource={customers}
        loading={isFetching}
        pagination={{ pageSize: 10 }}
        locale={{ emptyText: "Không có khách hàng nào." }}
      />
    </Card>
  );
}
