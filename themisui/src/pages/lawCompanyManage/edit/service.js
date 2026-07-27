import $http from '@/utils/request';

export const companyGet = (params) => {
  return $http.get(`${CONTEXT_PATH}company/get`, params);
};
