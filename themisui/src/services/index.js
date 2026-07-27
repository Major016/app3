import { useRequest } from 'ahooks';

import $http from '@/utils/request';

// 登录
export const useLoginReq = (args) =>
  useRequest((params) => $http.post(`${CONTEXT_PATH}system/login`, params), {
    manual: true,
    throwOnError: true,
    ...args,
  });

// 登出
export const useLogoutReq = (args) =>
  useRequest((params) => $http.post(`${CONTEXT_PATH}system/logout`, params), {
    manual: true,
    throwOnError: true,
    ...args,
  });

// 修改密码
export const useUpdatePasswordReq = (args) =>
  useRequest(
    (params) => $http.post(`${CONTEXT_PATH}system/password/update`, params),
    {
      manual: true,
      throwOnError: true,
      ...args,
    },
  );

// 修改密码
export const updatePassword = (payload) => {
  return $http.post(`${CONTEXT_PATH}system/password/update`, payload);
};

// 获取用户信息
export const getUserInfo = () => {
  return $http.get(`${CONTEXT_PATH}system/user/get`);
};

// 获取菜单、按钮资源
export const getResourceList = () => {
  return $http.get(`${CONTEXT_PATH}system/resource/list`);
};
