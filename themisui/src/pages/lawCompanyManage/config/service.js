import $http from '@/utils/request';

export const companyConfigGet = (params) => {
  return $http.get(`${CONTEXT_PATH}company/config/get`, params);
};
