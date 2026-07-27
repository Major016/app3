import './index.less';

import {
  AppstoreOutlined,
  MenuFoldOutlined,
  MenuUnfoldOutlined,
} from '@ant-design/icons';
import { Breadcrumb, Button, Col, Dropdown, Layout, Row } from 'antd';
import { useMemo, useState } from 'react';
import { history, useLocation } from 'umi';

import { useLogoutReq } from '@/services';
import { isDetailPage } from '@/utils/routerDetail';

import UpdatePasswordModal from '../UpdatePasswordModal';

const { Header: AntdHeader } = Layout;
const FIRST_LOGIN_CODE = 0;

const Header = ({
  collapsed,
  setCollapsed,
  userInfo = {},
  menuResource = [],
}) => {
  const loc = useLocation();
  const [open, setOpen] = useState(false);
  const logoutReq = useLogoutReq();

  const handleMenuClick = async (e) => {
    switch (e.key) {
      case 'changePassword':
        setOpen(true);
        break;
      case 'logout':
        try {
          await logoutReq.runAsync();
          history.push('/login');
        } catch (error) {
          console.error(error);
        }
        break;
      default:
        break;
    }
  };

  const onUpdatePasswordOk = () => {
    setOpen(false);
    history.push('/login');
  };

  const breadcrumbItems = useMemo(() => {
    const routeInfos = [];
    const { pathname } = loc;
    if (pathname && Array.isArray(menuResource)) {
      const isPage = isDetailPage(pathname);
      if (isPage?.length) return isPage;

      let info = menuResource.find((x) => x.url === pathname);
      if (!info) return;
      routeInfos.unshift(info);
      info = menuResource.find((x) => x.id === info.parent);
      if (!info) return;
      routeInfos.unshift(info);
    }
    return routeInfos?.map((d) => ({ title: d.name }));
  }, [loc, menuResource]);

  // const roles = useMemo(
  //   () => userInfo?.roles?.map((d) => d.roleName) || [],
  //   [userInfo?.roles],
  // );

  const items = [
    {
      key: 'changePassword',
      label: '修改密码',
    },
    {
      key: 'logout',
      label: '退出',
    },
  ];

  const menuProps = {
    items,
    onClick: handleMenuClick,
  };

  // 第一次登录
  const isFirstLogin = userInfo.passwordOverdueDay === FIRST_LOGIN_CODE;
  if (isFirstLogin && !open) {
    setOpen(true);
  }

  return (
    <>
      <AntdHeader className="layout-header" theme="light">
        <Row justify="space-between">
          <Col
            flex={1}
            style={{
              display: 'flex',
              alignItems: 'center',
              paddingRight: 16,
            }}
          >
            <Button
              type="text"
              icon={collapsed ? <MenuUnfoldOutlined /> : <MenuFoldOutlined />}
              onClick={() => setCollapsed(!collapsed)}
              className="collapsed-btn"
            />
            <Breadcrumb items={breadcrumbItems} />
          </Col>
          <Col
            flex={1}
            style={{
              display: 'flex',
              justifyContent: 'flex-end',
              alignItems: 'center',
              paddingRight: 16,
            }}
          >
            <div className="user-last-name">{userInfo.realName?.[0]}</div>
            <div className="user-info">{userInfo.realName}</div>
            {/* 暂时隐藏角色信息 */}
            {/* <Divider
              type="vertical"
              style={{ borderInlineStartColor: '#666' }}
            />
            <Tooltip
              color="#fff"
              overlayInnerStyle={{ color: '#333' }}
              title={roles?.length > 1 ? roles?.join(' | ') : null}
            >
              <div
                className={`user-roles ${roles?.length > 1 ? 'ellipsis' : ''}`}
              >
                {roles?.length === 0 ? '-' : roles?.[0]}
              </div>
            </Tooltip> */}
            <Dropdown
              menu={menuProps}
              placement="bottomLeft"
              trigger="click"
              arrow
            >
              <AppstoreOutlined style={{ fontSize: 20 }} />
            </Dropdown>
          </Col>
        </Row>
      </AntdHeader>
      <UpdatePasswordModal
        open={open}
        onOk={onUpdatePasswordOk}
        onCancel={() => setOpen(false)}
        hideClose={isFirstLogin}
      />
    </>
  );
};

export default Header;
