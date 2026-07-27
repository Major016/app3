import $http from '@/utils/request';

export const downloadFile = (params) => {
  return $http({
    url: `${CONTEXT_PATH}law/supplement/evidence/download/list/file?idEn=${params.idEn}`,
    method: 'get',
    responseType: 'blob',
  });
};

// 批次材料打包接口
export const packageBatchMaterial = (params) => {
  return $http({
    url: `${CONTEXT_PATH}sftp/push/batch/package`,
    method: 'post',
    data: params,
  });
};
