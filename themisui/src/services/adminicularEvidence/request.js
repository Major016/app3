import $http from '@/utils/request';

export const transferSubjectList = (params) => {
  return $http.get(`${CONTEXT_PATH}law/transfer/subject/list`, params);
};
