import $http from '@/utils/request';

export const contractDownload = (params) => {
  return $http({
    url: `${CONTEXT_PATH}contract/download`,
    method: 'get',
    responseType: 'blob',
    params,
  });
};

export const contractView = (params) => {
  return $http({
    url: `${CONTEXT_PATH}contract/view`,
    method: 'get',
    responseType: 'blob',
    params,
  });
};
