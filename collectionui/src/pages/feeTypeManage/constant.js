export const INDEXNAME = /^[a-zA-Z0-9-_]+$/;

export { supplierTypeOptions } from '../supplierManage/constant';

// 计费方式
export const billingModeOptions = [
  {
    label: '单价制',
    value: 'price',
  },
  {
    label: '合同制',
    value: 'contract',
  },
  {
    label: '佣金制',
    value: 'commission',
  },
];

export const billingFrequencyOptions = [
  {
    label: '手动',
    value: 'manual',
  },
  {
    label: '按日',
    value: 'byday',
  },
];

export const reconciliationFrequencyOptions = [
  {
    label: '手动',
    value: 'manual',
  },
  {
    label: '按日',
    value: 'byday',
  },
  {
    label: '按月',
    value: 'bymonth',
  },
];

// 单价模式
export const priceModeOptions = [
  {
    label: '固定值',
    value: 'fixed',
  },
  // 一期不做
  // {
  //   label: '评分制',
  //   value: 'score',
  // },
  // {
  //   label: '系数',
  //   value: 'factor',
  // },
];
