import $http from '@/utils/request';

export const themisCaseDetail = (params) => {
  return $http.get(`${CONTEXT_PATH}case/my/detail`, params);
};

export const evidenceDownload = (params) => {
  return $http({
    url: `${CONTEXT_PATH}case/my/evidence/download`,
    method: 'post',
    responseType: 'blob',
    params,
  });
};

export const evidenceView = (params) => {
  return $http({
    url: `${CONTEXT_PATH}case/my/evidence/view`,
    method: 'get',
    responseType: 'blob',
    params,
  });
};

export const progressNext = (params) => {
  return $http.get(`${CONTEXT_PATH}case/progress/next`, params);
};

export const constantCourt = (params) => {
  return $http.get(`${CONTEXT_PATH}constant/court`, params);
};

export const progressAdd = (params) => {
  return $http.post(`${CONTEXT_PATH}case/my/progress/add`, params);
};

export const progressEdit = (params) => {
  return $http.post(`${CONTEXT_PATH}case/my/progress/edit`, params);
};

export const progressDetail = (params) => {
  return $http.get(`${CONTEXT_PATH}case/my/progress/detail`, params);
};

export const progressAttachView = (params) => {
  return $http({
    url: `${CONTEXT_PATH}case/my/progress/attach/view`,
    method: 'get',
    responseType: 'blob',
    params,
  });
};
