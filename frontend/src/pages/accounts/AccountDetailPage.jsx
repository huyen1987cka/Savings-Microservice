import React from "react";
import { useParams, useNavigate } from "react-router-dom";
import { Card, Descriptions, Button, Space, Tag, Spin, message, Modal } from "antd";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { deleteAccount, getAccountByAcctId, updateAccount } from "../../api/accountApi";

export default function AccountDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const queryClient = useQueryClient();

  const { data: account, isLoading, error } = useQuery({
    queryKey: ["account", id],
    queryFn: () => getAccountByAcctId(id),
  });

  const mutationConfig = (successMsg) => ({
    onSuccess: () => {
      message.success(successMsg);
      queryClient.invalidateQueries(["account", id]);
    },
    onError: (err) => message.error(err.message || "Thao tác thất bại")
  });

  const updateStatusMutate = useMutation({
    mutationFn: ({ acctId, status }) =>
      updateAccount({
        acctId,
        payload: {
          accountName: account.accountName,
          currency: account.currency,
          balance: account.balance,
          status,
        },
      }),
    ...mutationConfig("Cập nhật trạng thái tài khoản thành công"),
  });

  const deleteMutate = useMutation({
    mutationFn: deleteAccount,
    onSuccess: () => {
      message.success("Đã xóa tài khoản thành công");
      navigate("/accounts");
    },
    onError: (err) => message.error(err.message || "Không thể xóa tài khoản"),
  });

  if (isLoading) return <div style={{ textAlign: "center", padding: 50 }}><Spin size="large" /></div>;
  if (error) return <Card title="Lỗi">Không tìm thấy tài khoản hoặc hệ thống xảy ra sự cố.</Card>;

  const getStatusTag = (status) => {
    const config = {
      ACTIVE: { color: "green", text: "Đang Hoạt Động" },
      FROZEN: { color: "blue", text: "Đang Phong Tỏa" },
      CLOSED: { color: "red", text: "Đã Đóng / Tất Toán" },
      PENDING_APPROVAL: { color: "orange", text: "Chờ Duyệt" },
      MATURED: { color: "purple", text: "Đến Hạn" }
    };
    const item = config[status] || { color: "default", text: status };
    return <Tag color={item.color}>{item.text}</Tag>;
  };

  return (
    <Card title={`Chi Tiết Tài Khoản: ${account.acctId}`} extra={<Button onClick={() => navigate(-1)}>Quay lại</Button>}>
      <Descriptions bordered column={1}>
        <Descriptions.Item label="Số Tài Khoản">{account.acctId}</Descriptions.Item>
        <Descriptions.Item label="Mã Khách Hàng">{account.customerId}</Descriptions.Item>
        <Descriptions.Item label="Tên tài khoản">{account.accountName}</Descriptions.Item>
        <Descriptions.Item label="Số Dư Hiện Tại">
          **{account.balance.toLocaleString()} {account.currency}**
        </Descriptions.Item>
        <Descriptions.Item label="Trạng Thái Vòng Đời">{getStatusTag(account.status)}</Descriptions.Item>
        <Descriptions.Item label="Ngày mở tài khoản">{account.openDate || "Chưa xác định"}</Descriptions.Item>
      </Descriptions>

      <div style={{ marginTop: 24, textAlign: "right" }}>
        <Space size="middle">
          {account.status === "ACTIVE" && (
            <Button
              type="primary"
              danger
              onClick={() =>
                Modal.confirm({
                  title: "Xác nhận phong tỏa",
                  content: "Bạn chắc chắn muốn phong tỏa tài khoản này?",
                  onOk: () => updateStatusMutate.mutate({ acctId: id, status: "FROZEN" }),
                })
              }
            >
              Phong Tỏa (Freeze)
            </Button>
          )}

          {account.status === "FROZEN" && (
            <Button
              type="primary"
              style={{ backgroundColor: "#52c41a", borderColor: "#52c41a" }}
              onClick={() => updateStatusMutate.mutate({ acctId: id, status: "ACTIVE" })}
            >
              Giải Tỏa (Unfreeze)
            </Button>
          )}

          {account.status !== "CLOSED" && (
            <Button
              danger
              onClick={() =>
                Modal.confirm({
                  title: "Xác nhận đóng tài khoản",
                  content: "Đóng tài khoản này? Hành động không thể hoàn tác.",
                  onOk: () => updateStatusMutate.mutate({ acctId: id, status: "CLOSED" }),
                })
              }
            >
              Tất Toán Đóng Tài Khoản (Close)
            </Button>
          )}

          <Button
            danger
            type="primary"
            onClick={() =>
              Modal.confirm({
                title: "Xác nhận xóa tài khoản",
                content: "Bạn chắc chắn muốn xóa tài khoản này?",
                okText: "Xóa",
                okButtonProps: { danger: true },
                onOk: () => deleteMutate.mutate(id),
              })
            }
            loading={deleteMutate.isPending}
          >
            Xóa
          </Button>
        </Space>
      </div>
    </Card>
  );
}
