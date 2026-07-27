/* eslint-disable */
import '@dataseed/amis-utils';
import '@dataseed/amis/lib/helper.css';
import '@dataseed/amis/lib/themes/antd.css';
import '@dataseed/amis/sdk/iconfont.css';
import '@fortawesome/fontawesome-free/css/all.css';
import '@fortawesome/fontawesome-free/css/v4-shims.css';

import { message } from 'antd';

import { bootstrap, mount, qiankunSdk, unmount, update } from './.qiankunsdk';

qiankunSdk.register({});

export const qiankun = { bootstrap, mount, unmount, update };

// https://github.com/LogRocket/redux-logger
const middlewares = [];

if (process.env.NODE_ENV === 'development') {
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
