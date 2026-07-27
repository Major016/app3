/*
 * @Author: daizigang daizigang@lattebank.com
 * @Date: 2024-06-11 18:24:42
 * @LastEditors: daizigang daizigang@lattebank.com
 * @LastEditTime: 2024-06-23 19:36:20
 * @FilePath: /themisui/src/services/workOrderListService/request.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
export const listApi = `${CONTEXT_PATH}work/order/list`;

/**
 * @description: 详情
 * @return {*}
 */
export const detail = `${CONTEXT_PATH}work/order/get`;

/**
 * @description: 下拉获取数据
 * @return {*}
 */
export const getselectOps = `${CONTEXT_PATH}constant/config/get`;

/**
 * @description: 查看明文
 * @return {*}
 */
export const orderMobileDecode = `${CONTEXT_PATH}work/order/mobile/decode`;

/**
 * @description: 回复申请
 * @return {*}
 */
export const workOrderReply = `${CONTEXT_PATH}work/order/reply`;

/**
 * @description: 工单处理
 * @return {*}
 */
export const workOrderHandle = `${CONTEXT_PATH}work/order/handle`;

/**
 * @description: 处理历史
 * @return {*}
 */
export const handleRecordList = `${CONTEXT_PATH}work/order/handle/record/list`;

/**
 * @description: 文件上传
 * @return {*}
 */
export const commonUploadFile = `${CONTEXT_PATH}file/multiple/commonUploadFile`;
