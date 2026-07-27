/*
 * @Author: daizigang daizigang@lattebank.com
 * @Date: 2024-05-29 17:37:41
 * @LastEditors: daizigang daizigang@lattebank.com
 * @LastEditTime: 2024-05-31 16:56:10
 * @FilePath: /collectionui/src/service/statementOfAccountService/index.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */

const PREFIX = '/collectionmeasure';

/**
 * @description: 字段标红
 * @return {*}
 */
export const statementAccountHighLight = `${PREFIX}/fee/statementAccount/highLight`;

/**
 * @description: 新增对账单
 * @return {*}
 */
export const statementAccountAddOrUpdate = `${PREFIX}/fee/statementAccount/addOrUpdate`;

/**
 * @description: 对账单作废
 * @return {*}
 */
export const statementAccountCancel = `${PREFIX}/fee/statementAccount/cancel`;

/**
 * @description: 账单明细金额和计数汇总
 * @return {*}
 */
export const feeCheckSum = `${PREFIX}/fee/check/sum`;

/**
 * @description: 对账单批量对账
 * @return {*}
 */
export const statementAccountReconciliations = `${PREFIX}/fee/statementAccount/reconciliations`;

/**
 * @description: 对账单页面汇总金额
 * @return {*}
 */
export const statementAccountSum = `${PREFIX}/fee/statementAccount/sum`;

/**
 * @description: 结算单页面汇总金额
 * @return {*}
 */
export const finalStatementSum = `${PREFIX}/fee/finalStatement/sum`;

/**
 * @description: 分片上传接口
 * @return {*}
 */
export const feeUploadAttachment = `${PREFIX}/fee/uploadAttachment`;
