import './index.less';

import { ConfigProvider, Layout as AntdLayout, Watermark } from 'antd';
import locale from 'antd/locale/zh_CN';
import dayjs from 'dayjs';
import { useState } from 'react';

import shuheLogo from '@/assets/images/common/shuhe.png';

import Header from '../Header';
import Menus from '../Menus';

const { Sider, Content } = AntdLayout;

const Layout = ({ children, menus, menuResource, userInfo }) => {
  const [collapsed, setCollapsed] = useState(false);
  const watermarkName = userInfo.userName || 'Themis管理系统';
  const watermarkDate = dayjs().format('YYYYMMDD');
  const waterContent = `${watermarkName}-${watermarkDate}`;

  return (
    <ConfigProvider locale={locale}>
      <AntdLayout>
        <Sider
          trigger={null}
          collapsible
          collapsed={collapsed}
          theme="light"
          className="layout-sider"
        >
          <div className="head-title-box row middle-span center-span">
            <img src={shuheLogo} style={{ width: 40 }} alt="" />
            {!collapsed && <span>Themis管理系统</span>}
          </div>
          <Menus menus={menus} menuResource={menuResource} />
        </Sider>
        <AntdLayout>
          <Header
            userInfo={userInfo}
            menuResource={menuResource}
            collapsed={collapsed}
            setCollapsed={setCollapsed}
          />
          <Watermark content={[waterContent]} font={{ fontSize: 16 }}>
            <Content>{children}</Content>
          </Watermark>
        </AntdLayout>
      </AntdLayout>
    </ConfigProvider>
  );
};
export default Layout;
