import $http from '@/utils/request';

export const attachmentDownload = (params) => {
  return $http({
    url: `${CONTEXT_PATH}file/template/download`,
    method: 'get',
    responseType: 'blob',
    params,
  });
};

/**
 * 协商还款导出全部
 */
export const exportAll = (params) =>
  $http({
    url: `${CONTEXT_PATH}consult/export`,
    method: 'post',
    responseType: 'blob',
    data: params,
  });

/**
 * 还款流水导出全部
 */
export const paymentExportAll = (params) =>
  $http({
    url: `${CONTEXT_PATH}repayment/export`,
    method: 'post',
    responseType: 'blob',
    data: params,
  });
