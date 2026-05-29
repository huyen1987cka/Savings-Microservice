import React, { useState, useEffect } from "react";
import { Card, Form, Input, Button, Table, Space, Modal, message } from "antd";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { listSavingsContracts, deleteSavingsContract } from "../../api/savingsContractApi";

export default function SavingsContractListPage() {
  const [searchValue, setSearchValue] = useState("");
  const [searchKey, setSearchKey] = useState("");
  const queryClient = useQueryClient();

  const { data: contracts = [], isFetching, isError } = useQuery({
    queryKey: ["savings-contracts"],
    queryFn: () => listSavingsContracts(""),
    staleTime: 1000 * 60,
    retry: 1,
  });

  useEffect(() => {
    if (isError) {
      message.error("Có lỗi khi tải danh sách sổ tiết kiệm.");
    }
  }, [isError]);

  const deleteMutation = useMutation({
    mutationFn: (savingsAccount) => deleteSavingsContract(savingsAccount),
    onSuccess: () => {
      message.success("Xóa sổ tiết kiệm thành công.");
      queryClient.invalidateQueries(["savings-contracts"]);
    },
    onError: (err) => {
      message.error(err.message || "Không thể xóa sổ tiết kiệm.");
    },
  });

  const handleDelete = (record) => {
    Modal.confirm({
      title: "Xác nhận xóa",
      content: `Bạn có chắc chắn muốn xóa sổ tiết kiệm ${record.savingsAccount}?`,
      okText: "Xóa",
      okType: "danger",
      cancelText: "Hủy",
      onOk: () => deleteMutation.mutateAsync(record.savingsAccount),
    });
  };

  const onFinish = () => {
    setSearchKey(searchValue.trim());
  };

  // Only show ACTIVE contracts, then filter by savingsAccount search
  const activeContracts = contracts.filter(c => c.status === "ACTIVE");
  const filteredContracts = searchKey
    ? activeContracts.filter(c => c.savingsAccount?.includes(searchKey))
    : activeContracts;

  const columns = [
    {
      title: "Số TK tiết kiệm",
      dataIndex: "savingsAccount",
      key: "savingsAccount",
    },
    {
      title: "Mã khách hàng",
      dataIndex: "customerId",
      key: "customerId",
    },
    {
      title: "Loại sản phẩm",
      dataIndex: "productType",
      key: "productType",
    },
    {
      title: "Số tiền tiết kiệm",
      dataIndex: "principalAmount",
      key: "principalAmount",
      render: (value) => value ? `${Number(value).toLocaleString()} VND` : "—",
    },
    {
      title: "Kỳ hạn",
      key: "term",
      render: (_, record) => `${record.term} ${record.termType}`,
    },
    {
      title: "Lãi suất",
      dataIndex: "interestRate",
      key: "interestRate",
      render: (value) => `${value}%`,
    },
    {
      title: "Ngày mở",
      dataIndex: "openDate",
      key: "openDate",
    },
    {
      title: "Ngày đáo hạn",
      dataIndex: "dueDate",
      key: "dueDate",
    },
    {
      title: "Hành động",
      key: "actions",
      render: (_, record) => (
        <Space>
          {record.status === "ACTIVE" && (
            <Button type="link" danger onClick={() => handleDelete(record)}>
              Xóa
            </Button>
          )}
        </Space>
      ),
    },
  ];

  return (
    <Card title="Danh sách sổ tiết kiệm" style={{ maxWidth: 1200, margin: "0 auto" }}>
      <Form layout="inline" onFinish={onFinish} style={{ marginBottom: 16 }}>
        <Form.Item>
          <Input
            placeholder="Nhập số tài khoản tiết kiệm"
            value={searchValue}
            onChange={(e) => setSearchValue(e.target.value)}
            allowClear
            onClear={() => { setSearchValue(""); setSearchKey(""); }}
            style={{ minWidth: 320 }}
          />
        </Form.Item>
        <Form.Item>
          <Button type="primary" htmlType="submit">
            Tìm kiếm
          </Button>
        </Form.Item>
      </Form>

      <Table
        rowKey="savingsAccount"
        columns={columns}
        dataSource={filteredContracts}
        loading={isFetching}
        pagination={{ pageSize: 10 }}
        locale={{ emptyText: "Không tìm thấy sổ tiết kiệm nào." }}
      />
    </Card>
  );
}
