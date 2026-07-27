import './index.less';

import { Menu } from 'antd';
import { useEffect, useMemo, useState } from 'react';
import { history, useLocation, useRouteProps } from 'umi';

import { getMenuIcon } from './util';

function getItem(label, key, icon, children, type, url) {
  return {
    key,
    icon,
    children,
    label,
    type,
    url,
  };
}

const Menus = ({ menus = [], menuResource = [] }) => {
  const loc = useLocation();
  const [openKeys, setOpenKeys] = useState([]);
  const [selectedKeys, setSelectedKeys] = useState([]);
  const routeProps = useRouteProps();
  const { meta: routeMeta } = routeProps || {};

  const items = useMemo(
    () =>
      menus.map((item) => {
        return getItem(
          item.name,
          item.id,
          getMenuIcon(item.icon),
          item.children.map((d) =>
            getItem(d.name, d.id, undefined, undefined, undefined, d.url),
          ),
          undefined,
          item.url,
        );
      }),
    [menus],
  );
  const rootSubmenuKeys = useMemo(() => menus.map((d) => d.id), [menus]);

  const onOpenChange = (keys) => {
    const latestOpenKey = keys.find((key) => openKeys.indexOf(key) === -1);

    if (latestOpenKey && rootSubmenuKeys.indexOf(+latestOpenKey) === -1) {
      setOpenKeys(keys);
    } else {
      setOpenKeys(latestOpenKey ? [latestOpenKey] : []);
    }
  };

  const onSelectMenu = (e) => {
    const { props = {} } = e?.item || {};
    const { url } = props;
    history.push(url);
  };

  useEffect(() => {
    // 刷新页面激活当前页菜单
    const { pathname } = loc;
    const { refreshMenu } = routeMeta || {};
    // FIXME: 跳子页面时不改变当前菜单激活状态
    if (refreshMenu === false) {
      return;
    }
    const activeMenu = menuResource.find((d) => d.url === pathname);
    setSelectedKeys([String(activeMenu?.id)]);
    setOpenKeys([String(activeMenu?.parent)]);
  }, [loc, menuResource, routeMeta]);

  return (
    <div className="menus-wrapper">
      <Menu
        mode="inline"
        items={items}
        openKeys={openKeys}
        selectedKeys={selectedKeys}
        onOpenChange={onOpenChange}
        onSelect={onSelectMenu}
      />
    </div>
  );
};
export default Menus;
