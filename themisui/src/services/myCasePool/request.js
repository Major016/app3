import $http from '@/utils/request';

export const myCaseExport = (params) => {
  return $http({
    url: `${CONTEXT_PATH}case/my/export`,
    method: 'post',
    responseType: 'blob',
    data: params,
  });
};

export const templateDownload = (params) => {
  console.log('paramsparams', params);
  return $http({
    url: `${CONTEXT_PATH}file/template/download`,
    method: 'get',
    responseType: 'blob',
    params,
  });
};

/**
 * 案件材料打包
 */
export const packageCaseMaterial = (params) => {
  return $http({
    url: `${CONTEXT_PATH}case/my/sftp/push`,
    method: 'post',
    data: params,
  });
};
