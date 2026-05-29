import React, { useState } from "react";
import { Button, Card, DatePicker, Form, Input, InputNumber, Modal, Popconfirm, Select, Space, Table, Tag, message } from "antd";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { deleteTransaction, getTransactionByTranIdAndDate, getTransactions, updateTransaction } from "../../api/transactionApi";

const tenorTypeOptions = [
  { label: "Ngày", value: "DAY" },
  { label: "Tháng", value: "MONTH" },
  { label: "Năm", value: "YEAR" },
];
const payoutOptions = [
  { label: "Cuối kỳ", value: "END_OF_TERM" },
  { label: "Hàng tháng", value: "MONTHLY" },
  { label: "Trả trước", value: "UPFRONT" },
];

export default function TransactionListPage() {
  const queryClient = useQueryClient();
  const [searchForm] = Form.useForm();
  const [editForm] = Form.useForm();
  const [editingRecord, setEditingRecord] = useState(null);

  const { data: transactions = [], isFetching } = useQuery({
    queryKey: ["transactions"],
    queryFn: getTransactions,
  });

  const searchMutation = useMutation({
    mutationFn: getTransactionByTranIdAndDate,
    onSuccess: (data) => {
      Modal.info({
        title: "Kết quả tra cứu bút toán",
        content: (
          <div>
            <p><b>AcctId:</b> {data.acctId}</p>
            <p><b>AcctCurr:</b> {data.acctCurr}</p>
            <p><b>TranDate:</b> {data.tranDate}</p>
            <p><b>TranId:</b> {data.tranId}</p>
            <p><b>DueDate:</b> {data.dueDate}</p>
            <p><b>OpenDate:</b> {data.openDate}</p>
            <p><b>PaymentAccount:</b> {data.paymentAccount}</p>
            <p><b>DepositAmount:</b> {formatCurrency(data.depositAmount)} {data.acctCurr}</p>
            <p><b>Tenor:</b> {data.tenorValue} {data.tenorType}</p>
            <p><b>ProductType:</b> {data.productType}</p>
            <p><b>InterestRate:</b> {data.interestRate}</p>
            <p><b>InterestPayoutMethod:</b> {data.interestPayoutMethod}</p>
          </div>
        ),
      });
    },
    onError: (err) => message.error(err?.message || "Không tìm thấy giao dịch"),
  });

  const updateMutation = useMutation({
    mutationFn: updateTransaction,
    onSuccess: () => {
      message.success("Cập nhật giao dịch thành công");
      setEditingRecord(null);
      queryClient.invalidateQueries({ queryKey: ["transactions"] });
    },
    onError: (err) => message.error(err?.message || "Không thể cập nhật giao dịch"),
  });

  const deleteMutation = useMutation({
    mutationFn: deleteTransaction,
    onSuccess: () => {
      message.success("Xóa giao dịch thành công");
      queryClient.invalidateQueries({ queryKey: ["transactions"] });
    },
    onError: (err) => message.error(err?.message || "Không thể xóa giao dịch"),
  });

  const openEdit = (record) => {
    setEditingRecord(record);
    editForm.setFieldsValue({
      paymentAccount: record.paymentAccount,
      currency: record.acctCurr,
      depositAmount: record.depositAmount,
      tenorValue: record.tenorValue,
      tenorType: record.tenorType,
      productType: record.productType,
      interestRate: record.interestRate,
      interestPayoutMethod: record.interestPayoutMethod,
    });
  };

  const formatCurrency = (amount) => {
    if (amount == null) return "-";
    return new Intl.NumberFormat("vi-VN").format(amount);
  };

  const columns = [
    { title: "TranId", dataIndex: "tranId", key: "tranId", render: (v) => <Tag color="blue">{v}</Tag> },
    { title: "AcctId", dataIndex: "acctId", key: "acctId" },
    { title: "Loại tiền", dataIndex: "acctCurr", key: "acctCurr" },
    {
      title: "Số tiền gửi",
      dataIndex: "depositAmount",
      key: "depositAmount",
      render: (value, record) => `${formatCurrency(value)} ${record.acctCurr ?? ""}`.trim(),
    },
    { title: "Ngày hạch toán", dataIndex: "tranDate", key: "tranDate" },
    { title: "Ngày đến hạn", dataIndex: "dueDate", key: "dueDate" },
    { title: "Ngày mở", dataIndex: "openDate", key: "openDate" },
    {
      title: "Hành động",
      key: "actions",
      render: (_, record) => (
        <Space>
          <Button onClick={() => openEdit(record)}>Sửa</Button>
          <Popconfirm
            title="Xóa giao dịch"
            description={`Bạn chắc chắn muốn xóa TranId ${record.tranId}?`}
            onConfirm={() => deleteMutation.mutate(record.tranId)}
            okText="Xóa"
            cancelText="Hủy"
          >
            <Button danger>Xóa</Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <Space direction="vertical" size={16} style={{ width: "100%" }}>
      <Card title="Tra cứu theo số bút toán">
        <Form
          form={searchForm}
          layout="inline"
          onFinish={(values) =>
            searchMutation.mutate({
              tranId: values.tranId,
              tranDate: values.tranDate.format("YYYY-MM-DD"),
            })
          }
        >
          <Form.Item name="tranId" rules={[{ required: true, message: "Nhập TranId" }]}><Input placeholder="TranId (6 số)" /></Form.Item>
          <Form.Item name="tranDate" rules={[{ required: true, message: "Chọn ngày hạch toán" }]}><DatePicker format="YYYY-MM-DD" /></Form.Item>
          <Form.Item><Button htmlType="submit" type="primary" loading={searchMutation.isPending}>Tra cứu</Button></Form.Item>
        </Form>
      </Card>

      <Card title="Danh sách toàn bộ giao dịch">
        <Table rowKey="tranId" columns={columns} dataSource={transactions} loading={isFetching} pagination={{ pageSize: 8 }} />
      </Card>

      <Modal
        title={`Cập nhật giao dịch ${editingRecord?.tranId ?? ""}`}
        open={!!editingRecord}
        onCancel={() => setEditingRecord(null)}
        onOk={() => {
          editForm.validateFields().then((values) => {
            updateMutation.mutate({ tranId: editingRecord.tranId, payload: values });
          });
        }}
        confirmLoading={updateMutation.isPending}
      >
        <Form form={editForm} layout="vertical">
          <Form.Item name="paymentAccount" label="Tài khoản thanh toán" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="currency" label="Loại tiền" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="depositAmount" label="Số tiền gửi" rules={[{ required: true }]}><InputNumber min={1} style={{ width: "100%" }} /></Form.Item>
          <Form.Item name="tenorValue" label="Kỳ hạn" rules={[{ required: true }]}><InputNumber min={1} style={{ width: "100%" }} /></Form.Item>
          <Form.Item name="tenorType" label="Loại kỳ hạn" rules={[{ required: true }]}><Select options={tenorTypeOptions} /></Form.Item>
          <Form.Item name="productType" label="Loại sản phẩm" rules={[{ required: true }]}><Input /></Form.Item>
          <Form.Item name="interestRate" label="Lãi suất" rules={[{ required: true }]}><InputNumber min={0.0001} step={0.0001} style={{ width: "100%" }} /></Form.Item>
          <Form.Item name="interestPayoutMethod" label="Phương thức lãnh lãi" rules={[{ required: true }]}><Select options={payoutOptions} /></Form.Item>
        </Form>
      </Modal>
    </Space>
  );
}
