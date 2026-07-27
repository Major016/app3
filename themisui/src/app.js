// import $http from '@/utils/request';
import * as Sentry from '@sentry/react';
import { initArms } from '@shuhejs/arms-sdk';
import { message } from 'antd';
import { match } from 'path-to-regexp';

import { getStorageKey } from '@/utils/index';

// 跳转到登录页面
// $http
//   .get('/mokamgr/innersso/api/ping')
//   .then()
//   .catch((err) => {
//     if (err && err.status === 401 && err.code === 8063) {
//       const redirect = encodeURIComponent(
//         `${window.location.pathname}${window.location.hash}`,
//       );
//       window.location.href = `/mokamgr/login?redirect=${redirect}`;
//     }
//   });

// https://github.com/LogRocket/redux-logger
const middlewares = [];

if (NODE_ENV === 'development') {
  const { createLogger } = require('redux-logger');
  middlewares.push(
    createLogger({
      predicate: (getState, action) => action.type.indexOf('@@') === -1,
    }),
  );
}

// https://umijs.org/zh-CN/plugins/plugin-dva
export const dva = {
  skipModelValidate: true,
  config: {
    onAction: middlewares,
    onError(err) {
      if (err.message) {
        message.destroy();
        message.error(err.message);
      }
    },
  },
};

export function onRouteChange({
  location,
  clientRoutes,
  routes,
  action,
  basename,
  isFirst,
}) {
  const path = location.pathname.replace(basename, '/');
  const activeRoute = Object.values(routes)?.find((route) => {
    try {
      const isMatch = match(route.path, { decode: decodeURIComponent });
      return isMatch(path);
    } catch (error) {
      // match匹配不存在的路由时可能会抛错
      console.log('match error:', error);
      return false;
    }
  });
  // 当未匹配到路由时使用unknown标识
  const pageName = activeRoute?.name || 'unknown';
  if (window.o_trace_w_$BizConfigs) {
    window.o_trace_w_$BizConfigs.pageName = pageName;
  } else {
    window.o_trace_w_$BizConfigs = { pageName };
  }
}

// eslint-disable-next-line
if (SENTRY_ENABLED) {
  Sentry.init({
    dsn: 'http://5d70026984ca4044abdde5c8fd3f23b7@sentry.api.lattebank.com/56', // 填写 Client Keys DSN
    tracesSampleRate: 1.0,
    environment: UI_RUNTIME_ENV || 'temp',
    ignoreErrors: [
      /^(\[mobx-state-tree\] Cannot modify)(.)+(the object is protected and can only be modified by using an action\.)$/,
    ],
    beforeSend: (event) => {
      const exceptionValue = event?.exception?.values?.[0];
      /**
       * 判断 status 存在时 + 为 4xx 和 5xx 和 0
       *  请求主动取消后，__serialized__ 为 {}
       */
      const __serialized__ = event?.extra?.__serialized__;
      const _status = __serialized__?.status ?? '-';
      const isEmptyObj =
        __serialized__ &&
        Object.prototype.toString.call(__serialized__) === '[object Object]' &&
        JSON.stringify(__serialized__) === '{}';
      if (
        isEmptyObj ||
        _status?.toString()?.startsWith('4') ||
        _status?.toString()?.startsWith('5') ||
        _status?.toString()?.startsWith('2') ||
        _status?.toString()?.startsWith('0')
      ) {
        // 接口异常都标记为 warning 等级
        event.level = 'warning';
        // 按状态码分类
        event.fingerprint = ['httpError', `${isEmptyObj ? 0 : _status}`];
        event.message = `接口异常，状态码${isEmptyObj ? 0 : _status}`;
        exceptionValue.type = `HttpError:${isEmptyObj ? 0 : _status}`;
        // 设置为 false 使得 type 生效
        exceptionValue.mechanism.synthetic = false;
        exceptionValue.value = `url：${event.request.url || '无'}，状态码：${
          isEmptyObj ? 0 : _status
        }`;
      }

      // 收敛网络问题，先变成warning
      const loadErrorArr = [
        'Request aborted',
        'Network Error',
        'Failed to fetch',
        'chunkId is not defined',
        'timeout of 0ms exceeded',
        'Load failed',
        'Loading chunk',
        'Request failed with status code',
        'NetworkError when attempting to fetch resource',
        'Loading CSS chunk',
        '已取消',
      ];
      if (
        loadErrorArr.filter((v) => exceptionValue?.value.indexOf(v) > -1)
          ?.length
      ) {
        // 标记为 warning 等级
        event.level = 'warning';
        // 按状态码分类
        event.fingerprint = loadErrorArr;
        event.message = `网络异常：${exceptionValue.value}`;
        exceptionValue.type = `networkError:${exceptionValue.value}`;
        // 设置为 false 使得 type 生效
        exceptionValue.mechanism.synthetic = false;
        exceptionValue.value = `网络异常：${exceptionValue.value}`;
      }

      return event;
    },
  });
}

// eslint-disable-next-line
if (ARMS_ENABLED && NODE_ENV !== 'development' && UI_RUNTIME_ENV !== 'dev') {
  let user = {};
  try {
    const userInfo = JSON.parse(getStorageKey('userInfo'));
    user = {
      name: userInfo.userName,
      tags: userInfo.userId,
    };
  } catch (e) {
    console.error(e);
  }
  try {
    window._arms = initArms({
      ...(window.ARMS_OPTIONS || {}),
      user,
    });
  } catch (e) {
    console.error(e);
  }
}
