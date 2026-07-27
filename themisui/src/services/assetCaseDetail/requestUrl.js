import $http from '@/utils/request';
/**
 * 待出让案件池
 * 证据列表
 * 查看
 */
export const evidenceWaitView = (params, url) => {
  return $http({
    url,
    method: 'get',
    responseType: 'blob',
    params,
  });
};

/**
 * 待出让案件池
 * 证据列表
 * 下载
 */
export const evidenceWaitDownload = (params, url) => {
  return $http({
    url,
    method: 'post',
    responseType: 'blob',
    params,
  });
};
