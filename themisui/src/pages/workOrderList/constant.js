/*
 * @Author: daizigang daizigang@lattebank.com
 * @Date: 2024-06-13 19:25:21
 * @LastEditors: daizigang daizigang@lattebank.com
 * @LastEditTime: 2024-06-13 19:26:28
 * @FilePath: /themisui/src/pages/workOrderList/constant.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
export const resultsOfCommunication = [
  {
    label: '联系到客户',
    value: '联系到客户',
  },
  {
    label: '未联系上',
    value: '未联系上',
  },
  {
    label: '咨询',
    value: '咨询',
  },
];

export const handleTypeOption = [
  {
    label: '处理中',
    value: 'HANDLE_ORDER',
  },
  {
    label: '处理完成',
    value: 'REPLY_APPLY',
  },
  {
    label: '作废',
    value: 'CANCEL_WORKER_ORDER',
  },
];

export const taskResultOption = [
  {
    label: '联系到客户',
    value: '联系到客户',
  },
  {
    label: '未联系上',
    value: '未联系上',
  },
  {
    label: '咨询',
    value: '咨询',
  },
  {
    label: '已停催',
    value: '已停催',
  },
  {
    label: '敏感信息已备注',
    value: '敏感信息已备注',
  },
  {
    label: '安抚成功',
    value: '安抚成功',
  },
  {
    label: '安抚失败',
    value: '安抚失败',
  },
];

export const collectionStageOption = [
  {
    label: '内催',
    value: '内催',
  },
  {
    label: '委外',
    value: '委外',
  },
  {
    label: '法诉',
    value: '法诉',
  },
  {
    label: '出让',
    value: '出让',
  },
  {
    label: 'AI',
    value: 'AI',
  },
  {
    label: '其他',
    value: '其他',
  },
];
