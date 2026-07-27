import $http from '@/utils/request';

export const downloadFile = (params) => {
  return $http({
    url: `${CONTEXT_PATH}law/supplement/evidence/list/file?idEn=${params.idEn}`,
    method: 'get',
    responseType: 'blob',
  });
};

export const localDownloadFile = (params) => {
  return $http({
    url: `${CONTEXT_PATH}file/download?fileIdEn=${params.fileIdEn}`,
    method: 'get',
    responseType: 'blob',
  });
};

export const evidenceNatchList = (params) => {
  return $http.get(`${CONTEXT_PATH}law/supplement/evidence/batch/list`, params);
};

export const evidenceNatchAdd = (params) => {
  return $http.post(`${CONTEXT_PATH}law/supplement/evidence/add`, params);
};

export const filePartUpload = (params) => {
  return $http.post(`${CONTEXT_PATH}file/part/upload`, params);
};
