/* eslint-disable no-param-reassign */
// import { ToastComponent, AlertComponent } from 'amis';
/* eslint-disable */
import { AlertComponent, ToastComponent } from '@dataseed/amis';
import $http from '@lattebank/webadmin-http';
import axios from 'axios';
import { pathToRegexp } from 'path-to-regexp';
import { useEffect } from 'react';
import { connect, Outlet } from 'umi';

import Forbbiden from '../pages/403';

// const { Layout } = window['@lattebank/antd-plus-umd'];

const THEME = 'antd';

// amis配置信息
const env = {
  enableAMISDebug: process.env.NODE_ENV === 'development',
  theme: THEME,
  fetcher: ({
    url,
    method,
    data,
    responseType,
    config,
    headers,
    rejectedToFulfilled = false,
  }) => {
    config = config || {};
    // config.withCredentials = true;
    // 特殊处理oss的url，关闭withCredentials
    // 判断data是不是FormData
    if (data instanceof FormData && data.get('OSSAccessKeyId')) {
      config.withCredentials = false;
    } else {
      config.withCredentials = true;
    }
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
        headers: config.headers,
        params: config.params,
        withCredentials: config.withCredentials,
        cancelToken: config.cancelToken,
        responseType: config.responseType,
      };
      // return $http[method](url, config);
      return $http[method](url, data).catch((err) => {
        const { msg, message } = err;
        const error = {
          message: message || msg || '系统繁忙，请稍后重试',
          status: 0,
        };

        return Promise.reject(error);
      });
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
    if (rejectedToFulfilled) {
      return $http[method](url, data, config).then(
        (res) => res,
        (err) => Promise.resolve(err),
      );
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

  // updateLocation: (
  //   location: string /*目标地址*/,
  //   replace: boolean /*是replace，还是push？*/
  // ) => {
  //   // 地址替换，跟 jumpTo 类似
  // },

  // isCurrentUrl: (
  //   url: string /*url地址*/,
  // ) => {
  //   // 用来判断是否目标地址当前地址
  // },
  // notify: (type: 'error' | 'success' /**/, msg: string /*提示内容*/) => {
  //   // 必须要ToastComponent实例，这里只是拦截
  //   toast.info(msg);
  //   toast[type]
  //     ? toast[type](msg, type === 'error' ? '系统错误' : '系统消息')
  //     : console.warn('[Notify]', type, msg);
  // }
  // alert
  // confirm
};

function AppLayout(props) {
  const { dispatch, permitMenuPathData = [] } = props;

  useEffect(() => {
    if (window.mainuiLayoutData) {
      dispatch({
        type: 'app/applyData', // 此处注意原来的model的namespace
        payload: {
          layoutData: window.mainuiLayoutData,
          userInfo: window.mainuiLayoutData.userInfo || {},
          menus: window.mainuiLayoutData.menus || [],
          permitMenuPathData: window.mainuiLayoutData.permitMenuPathV2 || [], // 注意检查layout中判断权限的代码字段是否是permitMenuPathData
        },
      });
    } else {
      dispatch({
        type: 'app/loadLayoutData',
      });
    }
  }, [dispatch]);

  const { location } = window;
  /*
    本地开发环境可以看到所有路由
    layout菜单自动在hash上挂在了查询参数，直接使用匹配不到权限路由
  */
  let hasAccess = process.env.NODE_ENV === 'development';

  if (!hasAccess) {
    for (let i = 0; i < permitMenuPathData.length; i++) {
      const item = permitMenuPathData[i];
      const contextPath = item.split('#')?.[0] || '';
      const menuPath = item.split('#')?.[1]?.split('?')?.[0] || '';
      const hashes = location.hash?.slice(1)?.split('?')?.[0] || '';

      const match = pathToRegexp(menuPath).exec(hashes);

      if (
        match &&
        match.length > 0 &&
        contextPath === window.location.pathname
      ) {
        hasAccess = true;
        break;
      }
    }
  }

  return (
    <div className="qiankun-sub-app-wrapper">
      {hasAccess ? <Outlet context={{ env }} /> : <Forbbiden />}
      <ToastComponent key="toast" position={'top-center'} theme={THEME} />
      <AlertComponent key="alert" theme={THEME} />
    </div>
  );
}

export default connect(({ app, loading }) => ({ ...app, loading }))(AppLayout);
