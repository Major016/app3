import $http from '@/utils/request';

export const filePartUpload = (params) => {
  return $http.post(`${CONTEXT_PATH}file/part/upload`, params);
};
