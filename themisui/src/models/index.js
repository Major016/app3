import { setStorageKey } from '@/utils/index.js';

import * as services from '../services';

const THEMIS_ROOT_ID = 800;

/**
 * 公共数据源
 * 1. 登录信息
 * 2. 菜单、权限信息
 *
 */
export default {
  namespace: 'app',
  state: {
    userInfo: {},
    menuResource: undefined,
    menus: [],
    controlResource: [],
    filterMenuIds: [], // 黑名单
  },
  effects: {
    *loadUserInfo({ payload }, { call, put }) {
      const result = yield call(services.getUserInfo);
      const { data = {} } = result || {};
      const { userId, userName } = data;

      if (window.o_trace_w_$BizConfigs) {
        window.o_trace_w_$BizConfigs.uid = userId;
      } else {
        window.o_trace_w_$BizConfigs = { uid: userId };
      }
      if (window._arms) {
        window._arms.setConfig({
          user: {
            name: userName,
            tags: userId,
          },
        });
      }
      setStorageKey('userInfo', JSON.stringify(data));
      yield put({
        type: 'updateState',
        payload: {
          userInfo: data,
        },
      });
    },
    *loadLayoutData({ payload }, { call, put, select }) {
      const result = yield call(services.getResourceList);
      const { data = {} } = result || {};

      let menus = [];
      const filterMenuIds = yield select((state) => state.app.filterMenuIds);
      const menuResource = data?.menuResourceResponses;
      if (Array.isArray(menuResource)) {
        const filterCondition = (x) =>
          ['DIRECTORY', 'MENU'].includes(x.type) &&
          x.url &&
          filterMenuIds.every((f) => x.id !== f);
        const rescource = menuResource.filter(filterCondition);
        menus = rescource
          .filter((x) => x.type === 'DIRECTORY')
          .map((item) => {
            const children = rescource
              .filter((x) => x.parent === item.id && x.type === 'MENU' && x.url)
              .sort((x, y) => x.resoSort - y.resoSort);

            if (children && children.length) {
              return { ...item, children };
            } else {
              return item;
            }
          })
          .filter(
            (x) =>
              x.children && x.children.length && x.parent === THEMIS_ROOT_ID,
          )
          .sort((x, y) => x.resoSort - y.resoSort);
      }

      yield put({
        type: 'updateState',
        payload: {
          menus,
          menuResource: data?.menuResourceResponses || [],
          controlResource: data?.controlResourceResponses || [],
        },
      });
    },
  },
  reducers: {
    updateState(state, action) {
      return { ...state, ...action.payload };
    },
    initState() {
      return {
        userInfo: {},
        menuResource: undefined,
        menus: [],
        controlResource: [],
        filterMenuIds: [], // 黑名单
      };
    },
  },
};
