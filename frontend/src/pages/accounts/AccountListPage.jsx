import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import { Card, Form, Input, Button, Table, Tag, Space, message } from "antd";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { listAccounts, updateAccount } from "../../api/accountApi";

export default function AccountListPage() {
  const [customerId, setCustomerId] = useState("");
  const [searchId, setSearchId] = useState("");
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  // Load all accounts by default, filter by customerId when searched
  const { data: accounts = [], isFetching, isError } = useQuery({
    queryKey: ["accounts", searchId],
    queryFn: () => listAccounts(searchId),
    staleTime: 1000 * 60,
    retry: 1,
  });

  const unfreezeMutation = useMutation({
    mutationFn: ({ acctId, payload }) => updateAccount({ acctId, payload }),
    onSuccess: () => {
      message.success("Tài khoản đã được kích hoạt lại thành công.");
      queryClient.invalidateQueries(["accounts", searchId]);
    },
    onError: (err) => {
      message.error(err.message || "Không thể kích hoạt lại tài khoản.");
    },
  });

  const onFinish = () => {
    setSearchId(customerId.trim());
  };

  const onClear = () => {
    setCustomerId("");
    setSearchId("");
  };

  const columns = [
    {
      title: "Số tài khoản",
      dataIndex: "acctId",
      key: "acctId",
    },
    {
      title: "Mã khách hàng",
      dataIndex: "customerId",
      key: "customerId",
    },
    {
      title: "Tên tài khoản",
      dataIndex: "accountName",
      key: "accountName",
    },
    {
      title: "Số dư",
      key: "balance",
      render: (_, record) => `${Number(record.balance).toLocaleString()} ${record.currency}`,
    },
    {
      title: "Ngày mở",
      dataIndex: "openDate",
      key: "openDate",
    },
    {
      title: "Trạng thái",
      dataIndex: "status",
      key: "status",
      render: (status) => {
        const map = {
          ACTIVE: { color: "green", text: "Đang hoạt động" },
          FROZEN: { color: "blue", text: "Đang tạm khóa" },
          CLOSED: { color: "red", text: "Đã đóng" },
        };
        const item = map[status] || { color: "default", text: status };
        return <Tag color={item.color}>{item.text}</Tag>;
      },
    },
    {
      title: "Hành động",
      key: "actions",
      render: (_, record) => (
        <Space>
          <Button type="link" onClick={() => navigate(`/accounts/${record.acctId}`)}>
            Xem chi tiết
          </Button>
          {record.status === "FROZEN" && (
            <Button
              type="primary"
              onClick={() =>
                unfreezeMutation.mutate({
                  acctId: record.acctId,
                  payload: {
                    accountName: record.accountName,
                    currency: record.currency,
                    balance: record.balance,
                    status: "ACTIVE",
                  },
                })
              }
              loading={unfreezeMutation.isLoading}
            >
              Kích hoạt lại
            </Button>
          )}
        </Space>
      ),
    },
  ];

  return (
    <Card title="Danh sách tài khoản" style={{ maxWidth: 1100, margin: "0 auto" }}>
      <Form layout="inline" onFinish={onFinish} style={{ marginBottom: 16 }}>
        <Form.Item>
          <Input
            placeholder="Nhập Mã khách hàng để lọc (hoặc để trống xem tất cả)"
            value={customerId}
            onChange={(e) => setCustomerId(e.target.value)}
            allowClear
            onClear={onClear}
            style={{ minWidth: 360 }}
          />
        </Form.Item>
        <Form.Item>
          <Button type="primary" htmlType="submit">
            Tìm tài khoản
          </Button>
        </Form.Item>
      </Form>

      {isError && (
        <p style={{ color: "red" }}>Có lỗi khi tải danh sách tài khoản.</p>
      )}

      <Table
        rowKey="acctId"
        columns={columns}
        dataSource={accounts}
        loading={isFetching}
        pagination={{ pageSize: 10 }}
        locale={{ emptyText: "Không tìm thấy tài khoản nào." }}
      />
    </Card>
  );
}
