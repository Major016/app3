/*
 * @Author: daizigang daizigang@lattebank.com
 * @Date: 2024-08-12 18:07:28
 * @LastEditors: daizigang daizigang@lattebank.com
 * @LastEditTime: 2024-08-12 18:08:58
 * @FilePath: /themisui/src/services/myApplicationService/request.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import $http from '@/utils/request';

export const approvalFileGet = (params) => {
  console.log('paramsparams', params);
  return $http({
    url: `${CONTEXT_PATH}approval/file/get`,
    method: 'get',
    responseType: 'blob',
    params,
  });
};
