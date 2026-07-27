/*
 * @Author: daizigang daizigang@lattebank.com
 * @Date: 2024-06-06 14:19:21
 * @LastEditors: daizigang daizigang@lattebank.com
 * @LastEditTime: 2024-06-12 11:07:46
 * @FilePath: /collectionui/src/pages/billingDetails/constant.js
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
export const RULE_CODE = /^[A-Za-z0-9]+$/;

export const NUM_PRICE_PRICE = /^\d+(\.\d{1,2})?$/;

export const QUEUE_REGEX = {
  msg: '输入内容不能超过15个字',
  reg: /^.{1,15}$/,
};

export const statusOptions = [
  {
    label: '已作废',
    value: 0,
  },
  {
    label: '待入账',
    value: 1,
  },
  {
    label: '已纳入对账单',
    value: 2,
  },
];

// 计费方式
export const billingModeOptions = [
  {
    label: '合同制',
    value: 'contract',
  },
  {
    label: '单价制',
    value: 'price',
  },
  {
    label: '佣金制',
    value: 'commission',
  },
];
