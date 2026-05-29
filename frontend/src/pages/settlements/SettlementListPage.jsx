import React, { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { Card, Table, Button, message } from "antd";
import { useQuery } from "@tanstack/react-query";
import { listSettlements } from "../../api/settlementApi";

export default function SettlementListPage() {
  const navigate = useNavigate();

  const { data: settlements = [], isFetching, isError } = useQuery({
    queryKey: ["settlements"],
    queryFn: listSettlements,
    staleTime: 1000 * 60,
    retry: 1,
  });

  useEffect(() => {
    if (isError) {
      message.error("Có lỗi khi tải danh sách tất toán.");
    }
  }, [isError]);

  const columns = [
    {
      title: "Mã giao dịch",
      dataIndex: "transactionNumber",
      key: "transactionNumber",
    },
    {
      title: "Số TK tiết kiệm",
      dataIndex: "savingsAccount",
      key: "savingsAccount",
    },
    {
      title: "Ngày tất toán",
      dataIndex: "settlementDate",
      key: "settlementDate",
    },
    {
      title: "Số tiền",
      dataIndex: "settlementAmount",
      key: "settlementAmount",
      render: (value) => value?.toLocaleString() ?? 0,
    },
    {
      title: "Loại",
      dataIndex: "settlementType",
      key: "settlementType",
    },
    {
      title: "Tiền lãi",
      dataIndex: "interestAmount",
      key: "interestAmount",
      render: (value) => value?.toLocaleString() ?? 0,
    },
    {
      title: "Đơn vị tiền tệ",
      dataIndex: "currency",
      key: "currency",
    },
    {
      title: "Hành động",
      key: "actions",
      render: (_, record) => (
        <Button type="link" onClick={() => navigate(`/settlements/${record.transactionNumber}`)}>
          Xem chi tiết
        </Button>
      ),
    },
  ];

  return (
    <Card title="Danh sách tất toán" style={{ maxWidth: 1200, margin: "0 auto" }}>
      <Table
        rowKey="transactionNumber"
        columns={columns}
        dataSource={settlements}
        loading={isFetching}
        pagination={{ pageSize: 10 }}
        locale={{ emptyText: "Không có giao dịch tất toán nào." }}
      />
    </Card>
  );
}
