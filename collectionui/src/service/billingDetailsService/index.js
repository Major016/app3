/*
 * @Author: daizigang daizigang@lattebank.com
 * @Date: 2024-05-28 15:39:54
 * @LastEditors: daizigang daizigang@lattebank.com
 * @LastEditTime: 2024-05-30 16:16:13
 * @FilePath: /collectionui/src/service/billingDetailsService/index.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */

const PREFIX = '/collectionmeasure';

/**
 * @description: 账单明细新增
 * @return {*}
 */
export const addModal = `${PREFIX}/fee/check/add`;

/**
 * @description: 账单明细修改
 * @return {*}
 */
export const editModal = `${PREFIX}/fee/check/update`;

/**
 * @description: 账单作废
 * @return {*}
 */
export const feeCheckCancel = `${PREFIX}/fee/check/cancel`;

/**
 * @description: 账单明细分页接口
 * @return {*}
 */
export const feeCheckPage = `${PREFIX}/fee/check/page`;
