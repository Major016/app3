/*
 * @Author: daizigang daizigang@lattebank.com
 * @Date: 2024-06-11 16:53:10
 * @LastEditors: lushuaibing
 * @LastEditTime: 2024-11-13 10:11:00
 * @FilePath: /themisui/src/services/assetAllCasePoolService/request.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import $http from '@/utils/request';

/**
 * @description: 列表
 * @return {*}
 */
export const listApi = `${CONTEXT_PATH}asset/list/all`;

/**
 * @description: 债权主体
 * @return {*}
 */
export const lawTransferSubjectList = `${CONTEXT_PATH}law/transfer/subject/list`;
/**
 * 获取打标统计
 */
export const getTagCountUrl = `${CONTEXT_PATH}asset/case/tag/count`;
/**
 * 打标
 */
export const caseTagUrl = `${CONTEXT_PATH}asset/case/tag`;
/**
 * 获取剔除统计
 */
export const eliminateCountUrl = `${CONTEXT_PATH}asset/case/eliminate/count`;
/**
 * 剔除
 */
export const eliminateUrl = `${CONTEXT_PATH}asset/case/eliminate`;
/**
 * 发送短信统计
 */
export const getSendMsgCountUrl = `${CONTEXT_PATH}asset/sms/send/multiple/case/count`;
/**
 * 批量发送短信
 */
export const batchSendMsgUrl = `${CONTEXT_PATH}asset/sms/send/multiple/case`;
/**
 * 单个发送
 */
export const sendMsgUrl = `${CONTEXT_PATH}asset/sms/send/case`;

/**
 * 导出
 */
export const exportUrl = `${CONTEXT_PATH}asset/list/my/export`;
/**
 * 导出
 */
export const exportAsset = (params) => {
  return $http({
    url: exportUrl,
    method: 'post',
    responseType: 'blob',
    data: params,
  });
};
/**
 * 导出全部
 */
export const exportAllAsset = (params) =>
  $http({
    url: `${CONTEXT_PATH}asset/list/all/export`,
    method: 'post',
    responseType: 'blob',
    data: params,
  });
