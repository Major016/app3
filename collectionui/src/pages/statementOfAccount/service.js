/*
 * @Author: daizigang daizigang@lattebank.com
 * @Date: 2024-03-20 16:01:34
 * @LastEditors: daizigang daizigang@lattebank.com
 * @LastEditTime: 2024-06-13 16:34:06
 * @FilePath: /collectionui/src/pages/statementOfAccount/service.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import $http from '@lattebank/webadmin-http';

export function reconciliation(params) {
  return $http.post(
    '/collectionmeasure/fee/statementAccount/reconciliations',
    params,
  );
}

export function statementAccount(params) {
  return $http.get(
    `/collectionmeasure/fee/statementAccount/${params.statementAccountCode}`,
  );
}

export function reconciliationDetail(params) {
  return $http.get(
    `/collectionmeasure/fee/statementAccount/reconciliation/detail/${params.statementAccountCode}`,
  );
}

export const attachmentDownload = (params) => {
  return $http({
    url: `/collectionmeasure/fee/attachment/download`,
    method: 'get',
    responseType: 'blob',
    params,
  });
};
