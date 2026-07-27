import $http from '@/utils/request';

export const allCaseExport = (params) => {
  return $http({
    url: `${CONTEXT_PATH}case/all/export`,
    method: 'post',
    responseType: 'blob',
    data: params,
  });
};
