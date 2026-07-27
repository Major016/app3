import $http from '@/utils/request';

export const downloadFile = (params) => {
  return $http({
    url: `${CONTEXT_PATH}/work/order/download?fileIdEn=${params.fileIdEn}`,
    method: 'get',
    responseType: 'blob',
  });
};
