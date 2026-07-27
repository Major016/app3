/* eslint-disable no-param-reassign */
import '@dataseed/amis-utils';

import { AlertComponent, ToastComponent } from '@dataseed/amis';
import axios from 'axios';
import * as React from 'react';
import { connect, Outlet, useLocation, useParams } from 'umi';

import Layout from '@/components/Layout';
import Forbbiden from '@/pages/403';
import $http from '@/utils/request';

const THEME = 'antd';
const isDev = NODE_ENV === 'development';

// amis配置信息
const env = {
  enableAMISDebug: isDev,
  theme: THEME,
  fetcher: ({ url, method, data, responseType, config, headers }) => {
    config = config || {};
    config.withCredentials = true;
    responseType && (config.responseType = responseType);

    if (config.cancelExecutor) {
      config.cancelToken = new axios.CancelToken(config.cancelExecutor);
    }

    config.headers = headers || {};

    if (method !== 'post' && method !== 'put' && method !== 'patch') {
      if (data) {
        config.params = data;
      }
      config = {
        url,
        method,
        headers: config.headers,
        params: config.params,
        withCredentials: config.withCredentials,
        cancelToken: config.cancelToken,
        responseType: config.responseType,
      };
      return $http(config);
    } else if (data && data instanceof FormData) {
      config.headers = config.headers || {};
      config.headers['Content-Type'] = 'multipart/form-data';
    } else if (
      data &&
      typeof data !== 'string' &&
      !(data instanceof Blob) &&
      !(data instanceof ArrayBuffer)
    ) {
      data = JSON.stringify(data);
      config.headers = config.headers || {};
      config.headers['Content-Type'] = 'application/json';
    }

    return $http[method](url, data, config);
  },
  isCancel: (value) => axios.isCancel(value),

  // 默认是地址跳转
  jumpTo: (location, action) => {
    const { blank } = action;
    let href = location;
    if (location.indexOf('http') === -1) {
      if (href.endsWith('?')) {
        href = href.slice(0, href.length - 1);
      }
      href = `${window.location.origin}${href}`;
    }
    if (blank) {
      window.open(href, '_blank');
    } else {
      window.open(href);
    }
  },
};

function AppLayout(props) {
  const { dispatch, userInfo, menus = [], menuResource = [] } = props;
  const params = useParams();
  const loc = useLocation();

  React.useEffect(() => {
    dispatch({
      type: 'app/loadUserInfo',
    });
    dispatch({
      type: 'app/loadLayoutData',
    });
  }, [dispatch]);

  const hasAccess = React.useMemo(() => {
    const currentMenu = menuResource?.find((x) => x.url === loc.pathname);
    const isWelcomePage = loc.pathname === '/welcome';
    const isInit = menuResource === undefined; // 处理无角色情况

    const isDetail = !!params?.id;
    const isOrderNo = !!params?.orderNo;

    return (
      currentMenu || isWelcomePage || isDetail || isOrderNo || isInit || isDev
    );
  }, [loc.pathname, menuResource, params?.id, params?.orderNo]);

  return (
    <Layout menus={menus} menuResource={menuResource} userInfo={userInfo}>
      {hasAccess ? <Outlet context={{ env }} /> : <Forbbiden />}
      <ToastComponent key="toast" position={'top-center'} theme={THEME} />
      <AlertComponent key="alert" theme={THEME} />
    </Layout>
  );
}

export default connect(({ app, loading }) => ({ ...app, loading }))(AppLayout);
