import React, { useEffect } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { Card, Descriptions, Spin, Button, message } from "antd";
import { useQuery } from "@tanstack/react-query";
import { getSettlementByTransactionNumber } from "../../api/settlementApi";

export default function SettlementDetailPage() {
  const { transactionNumber } = useParams();
  const navigate = useNavigate();

  const { data: settlement, isLoading, error } = useQuery({
    queryKey: ["settlement", transactionNumber],
    queryFn: () => getSettlementByTransactionNumber(transactionNumber),
  });

  useEffect(() => {
    if (error) {
      message.error("Có lỗi khi tải thông tin giao dịch tất toán");
    }
  }, [error]);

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
        Không tìm thấy giao dịch tất toán hoặc hệ thống xảy ra sự cố.
      </Card>
    );
  }

  return (
    <Card
      title={`Chi tiết tất toán: ${settlement.transactionNumber}`}
      extra={<Button onClick={() => navigate(-1)}>Quay lại</Button>}
    >
      <Descriptions bordered column={1}>
        <Descriptions.Item label="Mã giao dịch">
          {settlement.transactionNumber}
        </Descriptions.Item>
        <Descriptions.Item label="Ngày thực hiện">
          {settlement.executionDate}
        </Descriptions.Item>
        <Descriptions.Item label="Số TK tiết kiệm">
          {settlement.savingsAccount}
        </Descriptions.Item>
        <Descriptions.Item label="Ngày tất toán">
          {settlement.settlementDate}
        </Descriptions.Item>
        <Descriptions.Item label="Số TK thanh toán">
          {settlement.paymentAccountNumber}
        </Descriptions.Item>
        <Descriptions.Item label="Số tiền tất toán">
          {settlement.settlementAmount?.toLocaleString()}
        </Descriptions.Item>
        <Descriptions.Item label="Loại tất toán">
          {settlement.settlementType}
        </Descriptions.Item>
        <Descriptions.Item label="Mô tả">
          {settlement.description || "—"}
        </Descriptions.Item>
        <Descriptions.Item label="Đơn vị tiền tệ">
          {settlement.currency}
        </Descriptions.Item>
        <Descriptions.Item label="Ngày hạch toán">
          {settlement.accountingDate}
        </Descriptions.Item>
        <Descriptions.Item label="Tiền lãi">
          {settlement.interestAmount?.toLocaleString()}
        </Descriptions.Item>
        <Descriptions.Item label="Số dư cập nhật">
          {settlement.updatedBalance?.toLocaleString()}
        </Descriptions.Item>
      </Descriptions>
    </Card>
  );
}
