import React from "react";
import { Layout, Menu, Button, Space, Typography } from "antd";
import { Link, Outlet, useLocation, useNavigate } from "react-router-dom";
import { BankOutlined, ShoppingOutlined, DashboardOutlined, ReadOutlined, SwapOutlined, UserOutlined, UserAddOutlined, FileProtectOutlined, CalculatorOutlined, DollarOutlined, UnorderedListOutlined, LogoutOutlined } from "@ant-design/icons";
import { useAuth } from "../contexts/AuthContext";

const { Header, Content, Sider } = Layout;
const { Text } = Typography;

export default function MainLayout() {
  const location = useLocation();
  const navigate = useNavigate();
  const { user, logout } = useAuth();

  const handleLogout = () => {
    logout();
    navigate("/login", { replace: true });
  };

  const menuItems = [
    { key: "/", icon: <DashboardOutlined />, label: <Link to="/">Dashboard</Link> },
    { key: "/products", icon: <ShoppingOutlined />, label: <Link to="/products">Sản phẩm tiết kiệm</Link> },
    { key: "/accounts", icon: <BankOutlined />, label: <Link to="/accounts">Danh sách tài khoản</Link> },
    { key: "/accounts/open", icon: <BankOutlined />, label: <Link to="/accounts/open">Mở tài khoản</Link> },
    { key: "/transactions/open", icon: <SwapOutlined />, label: <Link to="/transactions/open">Mở giao dịch tiết kiệm</Link> },
    { key: "/transactions/list", icon: <SwapOutlined />, label: <Link to="/transactions/list">Danh sách giao dịch</Link> },
    { key: "/customers", icon: <UserOutlined />, label: <Link to="/customers">Khách hàng</Link> },
    { key: "/customers/create", icon: <UserAddOutlined />, label: <Link to="/customers/create">Thêm khách hàng</Link> },
    { key: "/savings-contracts", icon: <FileProtectOutlined />, label: <Link to="/savings-contracts">Sổ tiết kiệm</Link> },
    { key: "/interest-calculations", icon: <CalculatorOutlined />, label: <Link to="/interest-calculations">Tính lãi</Link> },
    { key: "/settlements/create", icon: <DollarOutlined />, label: <Link to="/settlements/create">Tất toán</Link> },
    { key: "/settlements", icon: <UnorderedListOutlined />, label: <Link to="/settlements">Danh sách tất toán</Link> },
    { key: "/readme", icon: <ReadOutlined />, label: <Link to="/readme">README</Link> },
  ];

  const selectedKey = menuItems.find((item) => location.pathname.startsWith(item.key))?.key ?? location.pathname;

  return (
    <Layout style={{ minHeight: "100vh" }}>
      <Sider collapsible width={260} collapsedWidth={80}>
        <div style={{ height: 32, margin: 16, background: "rgba(255, 255, 255, 0.2)", textAlign: 'center', color: '#fff', lineHeight: '32px', fontWeight: 'bold' }}>
          CORE SAVING
        </div>
        <Menu theme="dark" mode="inline" selectedKeys={[selectedKey]} items={menuItems} />
      </Sider>
      <Layout>
        <Header style={{ background: "#fff", padding: "0 24px", display: "flex", justifyContent: "space-between", alignItems: "center" }}>
          <span style={{ fontSize: "18px", fontWeight: "bold" }}>
            Hệ Thống Quản Lý Tiết Kiệm (Core Banking)
          </span>
          <Space>
            <Text>
              <UserOutlined style={{ marginRight: 6 }} />
              {user?.username}
            </Text>
            <Button
              type="text"
              icon={<LogoutOutlined />}
              onClick={handleLogout}
              danger
            >
              Đăng xuất
            </Button>
          </Space>
        </Header>
        <Content style={{ margin: "24px 16px", padding: 24, background: "#fff", minHeight: 280 }}>
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  );
}
